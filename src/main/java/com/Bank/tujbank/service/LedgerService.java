package com.Bank.tujbank.service;

import com.Bank.tujbank.dto.StatementResponseDTO;
import com.Bank.tujbank.enums.AccountStatus;
import com.Bank.tujbank.enums.EntryType;
import com.Bank.tujbank.enums.TransactionStatus;
import com.Bank.tujbank.enums.TransactionType;
import com.Bank.tujbank.exception.InsuficienceBalanceException;
import com.Bank.tujbank.exception.SameAccountTransferException;
import com.Bank.tujbank.model.Account;
import com.Bank.tujbank.model.LedgerEntry;
import com.Bank.tujbank.model.Transaction;
import com.Bank.tujbank.repository.AccountRepository;
import com.Bank.tujbank.repository.LedgerEntryRepository;
import com.Bank.tujbank.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.Bank.tujbank.exception.AccountNotFoundException;
import java.math.BigDecimal;
import java.time.Instant;

@Service
public class LedgerService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final SecurityService securityService;

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("O valor deve ser maior que zero");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("O valor deve ter no máximo 2 casas decimais");
        }
    }


    public LedgerService(AccountRepository accountRepository,
                         TransactionRepository transactionRepository,
                         LedgerEntryRepository ledgerEntryRepository,
                         SecurityService securityService) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.securityService = securityService;
    }

    private Account loadAccount(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }

    private void checkAccountOwnership(Long accountId) {
        String userEmail = securityService.getAuthenticatedUserEmail();
        if (!accountRepository.existsByAccountIdAndCustomerEmail(accountId, userEmail)) {
            throw new AccessDeniedException("Acesso negado: Você não é titular desta conta.");
        }
    }

    @Transactional(readOnly = true)
    public Page<StatementResponseDTO> getStatement(Long accountId, Instant dataInicio, Instant dataFim, Pageable pageable) {
        checkAccountOwnership(accountId); // mantendo a segurança!

        if (!accountRepository.existsById(accountId)) {
            throw new AccountNotFoundException(accountId);
        }

        if (dataInicio != null && dataFim != null && dataInicio.isAfter(dataFim)) {
            throw new IllegalArgumentException("A data de início não pode ser posterior à data de fim.");
        }

        return ledgerEntryRepository.findByAccountIdAndPeriod(accountId, dataInicio, dataFim, pageable)
                .map(StatementResponseDTO::from);
    }

    @Transactional
    public Transaction deposit(Long accountId, BigDecimal amount, String description) {
        checkAccountOwnership(accountId);
        validateAmount(amount);
        Account account = loadAccount(accountId);

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalArgumentException("Operação não permitida para conta com status " + account.getStatus());
        }

        Transaction tx = new Transaction();
        tx.setType(TransactionType.DEPOSIT);
        tx.setStatus(TransactionStatus.COMPLETED); // <-- ADICIONADO
        tx.setAmount(amount);
        tx.setDescription(description);

        LedgerEntry entry = new LedgerEntry();
        entry.setTransaction(tx);
        entry.setAccount(account);
        entry.setEntryType(EntryType.CREDIT);
        entry.setAmount(amount);
        tx.getEntries().add(entry);

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);
        return transactionRepository.save(tx);
    }

    @Transactional
    public Transaction withdraw(Long accountId, BigDecimal amount, String description) {
        checkAccountOwnership(accountId);
        validateAmount(amount);
        Account account = loadAccount(accountId);
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalArgumentException("Operação não permitida para conta com status " + account.getStatus());
        }
        if (account.getBalance().compareTo(amount) < 0)
            throw new InsuficienceBalanceException(account.getId(), account.getBalance(), amount);

        Transaction tx = new Transaction();
        tx.setType(TransactionType.WITHDRAWAL);
        tx.setStatus(TransactionStatus.COMPLETED); // <-- ADICIONADO
        tx.setAmount(amount);
        tx.setDescription(description);

        LedgerEntry entry = new LedgerEntry();
        entry.setTransaction(tx);
        entry.setAccount(account);
        entry.setEntryType(EntryType.DEBIT);
        entry.setAmount(amount);
        tx.getEntries().add(entry);

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);
        return transactionRepository.save(tx);
    }

    @Transactional
    public Transaction transfer(Long fromId, Long toId, BigDecimal amount, String description) {
        checkAccountOwnership(fromId);
        validateAmount(amount);

        if (fromId.equals(toId)) throw new SameAccountTransferException();

        Account from = loadAccount(fromId);
        Account to = loadAccount(toId);

        if (from.getBalance().compareTo(amount) < 0)
            throw new InsuficienceBalanceException(from.getId(), from.getBalance(), amount);

        if (from.getStatus() != AccountStatus.ACTIVE || to.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalArgumentException("Transferências só são permitidas entre contas ACTIVE.");
        }

        Transaction tx = new Transaction();
        tx.setType(TransactionType.TRANSFER);
        tx.setStatus(TransactionStatus.COMPLETED); // <-- ADICIONADO
        tx.setAmount(amount);
        tx.setDescription(description);

        LedgerEntry debit = new LedgerEntry();
        debit.setTransaction(tx);
        debit.setAccount(from);
        debit.setEntryType(EntryType.DEBIT);
        debit.setAmount(amount);

        LedgerEntry credit = new LedgerEntry();
        credit.setTransaction(tx);
        credit.setAccount(to);
        credit.setEntryType(EntryType.CREDIT);
        credit.setAmount(amount);

        tx.getEntries().add(debit);
        tx.getEntries().add(credit);

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));
        accountRepository.save(from);
        accountRepository.save(to);

        return transactionRepository.save(tx);
    }
}