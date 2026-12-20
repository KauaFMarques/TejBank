package com.Bank.tujbank;

import com.Bank.tujbank.dto.TransferRequestDTO;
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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class TransferIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AccountHolderRepository accountHolderRepository;

    private String email;
    private Long fromAccountId;
    private Long toAccountId;

    @BeforeEach
    void setUp() {
        // Dados únicos por teste: nada colide com execuções anteriores
        email = TestData.uniqueEmail();

        Customer customer = new Customer();
        customer.setName("Ferreira Teste");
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

        fromAccountId = from.getId();
        toAccountId = to.getId();
    }

    @Test
    void transfer_shouldReturn200AndUpdateBalance() throws Exception {
        TransferRequestDTO dto = new TransferRequestDTO(
                fromAccountId, toAccountId, new BigDecimal("10.00"), "teste integracao");

        mockMvc.perform(post("/api/contas/transfers")
                        .with(user(email))
                        .header("Idempotency-Key", TestData.idempotencyKey())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("TRANSFER"))
                .andExpect(jsonPath("$.amount").value(10.00));

        Account fromAfter = accountRepository.findById(fromAccountId).orElseThrow();
        Account toAfter = accountRepository.findById(toAccountId).orElseThrow();
        assertEquals(new BigDecimal("90.00"), fromAfter.getBalance());
        assertEquals(new BigDecimal("10.00"), toAfter.getBalance());
    }

    @Test
    void transfer_shouldBeIdempotent_whenSameKeyAndSameBody() throws Exception {
        TransferRequestDTO dto = new TransferRequestDTO(
                fromAccountId, toAccountId, new BigDecimal("10.00"), "teste idempotencia");
        String json = objectMapper.writeValueAsString(dto);
        String key = TestData.idempotencyKey();

        // Primeira requisição
        mockMvc.perform(post("/api/contas/transfers")
                        .with(user(email))
                        .header("Idempotency-Key", key)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());

        // Repetição: mesma chave, mesmo corpo
        mockMvc.perform(post("/api/contas/transfers")
                        .with(user(email))
                        .header("Idempotency-Key", key)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());

        // O dinheiro só se moveu UMA vez
        Account fromAfter = accountRepository.findById(fromAccountId).orElseThrow();
        Account toAfter = accountRepository.findById(toAccountId).orElseThrow();
        assertEquals(new BigDecimal("90.00"), fromAfter.getBalance());
        assertEquals(new BigDecimal("10.00"), toAfter.getBalance());
    }
}