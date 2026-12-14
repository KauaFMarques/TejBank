package com.Bank.tujbank.dto;

import com.Bank.tujbank.model.LedgerEntry;

import java.math.BigDecimal;
import java.time.Instant;

public record StatementResponseDTO(
        Long entryId,
        Long transactionId,
        String type,
        String entryType,
        BigDecimal amount,
        String description,
        Instant createdAt
) {
    public static StatementResponseDTO from(LedgerEntry entry) {
        return new StatementResponseDTO(
                entry.getId(),
                entry.getTransaction().getId(),
                entry.getTransaction().getType().name(),
                entry.getEntryType().name(),
                entry.getAmount(),
                entry.getTransaction().getDescription(),
                entry.getTransaction().getCreatedAt()
        );
    }
}