package com.Bank.tujbank;

import com.Bank.tujbank.enums.AccountStatus;
import com.Bank.tujbank.exception.InsuficienceBalanceException;
import com.Bank.tujbank.model.Account;
import com.Bank.tujbank.repository.AccountRepository;
import com.Bank.tujbank.repository.LedgerEntryRepository;
import com.Bank.tujbank.repository.TransactionRepository;
import com.Bank.tujbank.service.LedgerService;
import com.Bank.tujbank.service.SecurityService;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LedgeServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private LedgerEntryRepository ledgerEntryRepository;

    @Mock
    private SecurityService securityService;

    @InjectMocks
    private LedgerService ledgerService;

    @Test
    void transfer_shouldThrowWhenBalanceIsInsufficient_andNotPersistAnything() {
        // Arrange
        Account from = new Account();
        from.setId(1L);
        from.setBalance(new BigDecimal("10.00"));
        from.setStatus(AccountStatus.ACTIVE);

        Account to = new Account();
        to.setId(2L);
        to.setBalance(BigDecimal.ZERO);
        to.setStatus(AccountStatus.ACTIVE);

        when(securityService.getAuthenticatedUserEmail()).thenReturn("ferreira@teste.com");
        when(accountRepository.existsByAccountIdAndCustomerEmail(1L, "ferreira@teste.com"))
                .thenReturn(true);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(from));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(to));

        // Act & Assert
        assertThrows(InsuficienceBalanceException.class, () ->
                ledgerService.transfer(1L, 2L, new BigDecimal("50.00"), "teste"));

        // Verifica que NADA foi persistido
        verify(transactionRepository, never()).save(any());
        verify(accountRepository, never()).save(any());
        verify(ledgerEntryRepository, never()).save(any());

        // Verifica que os saldos não mudaram
        org.junit.jupiter.api.Assertions.assertEquals(new BigDecimal("10.00"), from.getBalance());
        org.junit.jupiter.api.Assertions.assertEquals(BigDecimal.ZERO, to.getBalance());
    }
}