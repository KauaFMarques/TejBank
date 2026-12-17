package com.Bank.tujbank.controller;

import com.Bank.tujbank.dto.*;
import com.Bank.tujbank.enums.AccountStatus;
import com.Bank.tujbank.model.IdempotencyRecord;
import com.Bank.tujbank.service.AccountService;
import com.Bank.tujbank.service.IdempotencyService;
import com.Bank.tujbank.service.LedgerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.ObjectMapper;


import java.time.Instant;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/contas")
public class AccountController {

    private final AccountService accountService;
    private final LedgerService ledgerService;
    private final IdempotencyService idempotencyService;
    private final ObjectMapper objectMapper;


    public AccountController(AccountService accountService,
                             LedgerService ledgerService,
                             IdempotencyService idempotencyService,
                             ObjectMapper objectMapper) {
        this.accountService = accountService;
        this.ledgerService = ledgerService;
        this.idempotencyService = idempotencyService;
        this.objectMapper = objectMapper;
    }

    @PostMapping
    public AccountResponseDTO create(@Valid @RequestBody AccountRequestDTO dto) {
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
                                          @Valid @RequestBody DepositRequestDTO dto) {
        return TransactionResponseDTO.from(
                ledgerService.deposit(accountId, dto.amount(), dto.description()));
    }

    @PostMapping("/{accountId}/withdrawals")
    public TransactionResponseDTO withdraw(@PathVariable Long accountId,
                                           @Valid @RequestBody WithdrawRequestDTO dto) {
        return TransactionResponseDTO.from(
                ledgerService.withdraw(accountId, dto.amount(), dto.description()));
    }

    @PostMapping("/transfers")
    public TransactionResponseDTO transfer(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody TransferRequestDTO dto) {

        // 1. Gera um hash do corpo da requisição para detectar reuso indevido da key
        String requestHash = idempotencyService.hashRequest(
                dto.fromAccountId() + ":" + dto.toAccountId() + ":" + dto.amount() + ":" + dto.description());

        // 2. Verifica se a key já foi usada
        Optional<IdempotencyRecord> existing = idempotencyService.findExisting(idempotencyKey);
        if (existing.isPresent()) {
            IdempotencyRecord record = existing.get();
            // Se o hash do corpo for diferente, rejeita (mesma key, requisição diferente)
            if (!record.getRequestHash().equals(requestHash)) {
                throw new IllegalArgumentException(
                        "Idempotency-Key já utilizada com um corpo de requisição diferente.");
            }
            // Se for igual, retorna a resposta salva (desserializa o JSON)
            try {
                return objectMapper.readValue(record.getResponseBody(), TransactionResponseDTO.class);
            } catch (Exception e) {
                throw new RuntimeException("Erro ao ler resposta salva", e);
            }
        }

        // 3. Executa a transferência (transação)
        var tx = ledgerService.transfer(
                dto.fromAccountId(), dto.toAccountId(), dto.amount(), dto.description());
        TransactionResponseDTO response = TransactionResponseDTO.from(tx);

        // 4. Salva o registro de idempotência (na mesma transação do service, se possível)
        try {
            String json = objectMapper.writeValueAsString(response);
            idempotencyService.save(idempotencyKey, requestHash, json, "200");
        } catch (Exception e) {
            throw new RuntimeException("Erro ao salvar idempotência", e);
        }

        return response;
    }


    @GetMapping("/{accountId}/statement")
    public Page<StatementResponseDTO> getStatement(
            @PathVariable Long accountId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant dataFim,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        if (size > 100) {
            throw new IllegalArgumentException("O tamanho da página não pode exceder 100.");
        }

        Pageable pageable = PageRequest.of(page, size);
        return ledgerService.getStatement(accountId, dataInicio, dataFim, pageable);
    }

    @PatchMapping("/{accountId}/status")
    public AccountResponseDTO updateStatus(@PathVariable Long accountId,
                                           @Valid @RequestBody AccountStatusRequestDTO dto) {
        return accountService.updateStatus(accountId, dto.status());
    }
}
