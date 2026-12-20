package com.Bank.tujbank;

import com.Bank.tujbank.enums.AccountStatus;
import com.Bank.tujbank.enums.AccountType;
import com.Bank.tujbank.enums.HolderType;
import com.Bank.tujbank.enums.MandateType;
import com.Bank.tujbank.model.Account;
import com.Bank.tujbank.model.AccountHolder;
import com.Bank.tujbank.model.Customer;
import com.Bank.tujbank.repository.AccountHolderRepository;
import com.Bank.tujbank.repository.AccountRepository;
import com.Bank.tujbank.repository.CustomerRepository;
import com.Bank.tujbank.service.LedgerService;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.concurrent.DelegatingSecurityContextExecutorService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.math.BigDecimal;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class TransferConcurrencyTest {

    @Autowired
    private LedgerService ledgerService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AccountHolderRepository accountHolderRepository;

    private Long fromId;
    private Long toId;

    @BeforeEach
    void setUp() {
        String email = TestData.uniqueEmail();

        Customer customer = new Customer();
        customer.setName("Ferreira");
        customer.setEmail(email);
        customer.setCpf(TestData.validCpf());
        customer.setPassword("senha123");
        customer = customerRepository.save(customer);

        Account from = new Account();
        from.setAccountNumber(TestData.accountNumber());
        from.setBalance(new BigDecimal("100.00"));
        from.setType(AccountType.CHECKING);
        from.setStatus(AccountStatus.ACTIVE);
        from = accountRepository.save(from);

        Account to = new Account();
        to.setAccountNumber(TestData.accountNumber());
        to.setBalance(BigDecimal.ZERO);
        to.setType(AccountType.CHECKING);
        to.setStatus(AccountStatus.ACTIVE);
        to = accountRepository.save(to);

        AccountHolder holder = new AccountHolder();
        holder.setAccount(from);
        holder.setCustomer(customer);
        holder.setHolderType(HolderType.PRIMARY);
        holder.setMandateType(MandateType.OR);
        accountHolderRepository.save(holder);

        fromId = from.getId();
        toId = to.getId();

        // Usuário autenticado (na thread do teste)
        UserDetails user = User.withUsername(email)
                .password("x").roles("USER").build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void twoConcurrentTransfers_shouldNotCorruptBalance() throws Exception {
        int threads = 2;

        // Este executor copia o usuário autenticado para as threads filhas
        ExecutorService executor = new DelegatingSecurityContextExecutorService(
                Executors.newFixedThreadPool(threads));

        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threads);
        AtomicInteger successCount = new AtomicInteger();
        AtomicInteger failureCount = new AtomicInteger();
        Queue<Throwable> errors = new ConcurrentLinkedQueue<>();

        try {
            for (int i = 0; i < threads; i++) {
                executor.submit(() -> {
                    try {
                        startLatch.await(); // todas esperam o mesmo sinal
                        ledgerService.transfer(fromId, toId,
                                new BigDecimal("30.00"), "concorrencia");
                        successCount.incrementAndGet();
                    } catch (Exception e) {
                        errors.add(e);
                        failureCount.incrementAndGet();
                    } finally {
                        doneLatch.countDown();
                    }
                });
            }

            startLatch.countDown(); // dispara as duas ao mesmo tempo
            assertTrue(doneLatch.await(30, TimeUnit.SECONDS),
                    "As threads não terminaram a tempo");
        } finally {
            executor.shutdown();
        }

        Account fromAfter = accountRepository.findById(fromId).orElseThrow();
        Account toAfter = accountRepository.findById(toId).orElseThrow();

        // 1) Todas as threads terminaram (sucesso + falha = 2)
        assertEquals(threads, successCount.get() + failureCount.get(),
                "Todas as threads devem ter terminado");

        // 2) Pelo menos uma deu certo. Se der 0, o motivo real está em 'errors'
        //    (ex.: usuário sem permissão), e o teste não estaria provando nada.
        assertTrue(successCount.get() >= 1,
                "Nenhuma transferência teve sucesso. Erros: " + errors);

        // 3) Conservação: o dinheiro total continua 100.00
        BigDecimal total = fromAfter.getBalance().add(toAfter.getBalance());
        assertEquals(0, new BigDecimal("100.00").compareTo(total),
                "Saldo total deve ser conservado mesmo com concorrência");

        // 4) O saldo bate com o número de sucessos (cada um move 30.00)
        BigDecimal moved = new BigDecimal("30.00").multiply(BigDecimal.valueOf(successCount.get()));
        assertEquals(0, new BigDecimal("100.00").subtract(moved).compareTo(fromAfter.getBalance()),
                "Origem deve ter perdido 30.00 por transferência bem-sucedida");
        assertEquals(0, moved.compareTo(toAfter.getBalance()),
                "Destino deve ter recebido 30.00 por transferência bem-sucedida");

        // 5) Nunca negativo
        assertTrue(fromAfter.getBalance().compareTo(BigDecimal.ZERO) >= 0,
                "Saldo da conta de origem não pode ficar negativo");
    }
}