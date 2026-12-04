package com.Bank.tujbank.controller;

import com.Bank.tujbank.dto.*;
import com.Bank.tujbank.service.AccountService;
import com.Bank.tujbank.service.LedgerService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contas")
public class AccountController {

    private final AccountService accountService;
    private final LedgerService ledgerService;

    public AccountController(AccountService accountService,
                             LedgerService ledgerService) {
        this.accountService = accountService;
        this.ledgerService = ledgerService;
    }

    @PostMapping
    public AccountResponseDTO create(@RequestBody AccountRequestDTO dto) {
        return accountService.createAccount(dto);
    }

    @GetMapping("/{accountId}/holders")
    public List<AccountHolderResponseDTO> getHolders(@PathVariable Long accountId) {
        return accountService.findHoldersByAccount(accountId);
    }

    @GetMapping("/{accountId}/balance")
    public AccountResponseDTO getBalance(@PathVariable Long accountId) {
        return accountService.findAccountById(accountId);
    }

    @PostMapping("/{accountId}/deposits")
    public TransactionResponseDTO deposit(@PathVariable Long accountId,
                                          @RequestBody DepositRequestDTO dto) {
        return TransactionResponseDTO.from(
                ledgerService.deposit(accountId, dto.amount(), dto.description()));
    }

    @PostMapping("/{accountId}/withdrawals")
    public TransactionResponseDTO withdraw(@PathVariable Long accountId,
                                           @RequestBody WithdrawRequestDTO dto) {
        return TransactionResponseDTO.from(
                ledgerService.withdraw(accountId, dto.amount(), dto.description()));
    }

    @PostMapping("/transfers")
    public TransactionResponseDTO transfer(@RequestBody TransferRequestDTO dto) {
        return TransactionResponseDTO.from(
                ledgerService.transfer(
                        dto.fromAccountId(), dto.toAccountId(),
                        dto.amount(), dto.description()));
    }

    @GetMapping("/{accountId}/statement")
    public Page<StatementResponseDTO> getStatement(
            @PathVariable Long accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ledgerService.getStatement(accountId, pageable);
    }
}