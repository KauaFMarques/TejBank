package com.Bank.tujbank.dto;

import com.Bank.tujbank.model.Transaction;
import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponseDTO(
        Long id,
        String type,
        BigDecimal amount,
        String description,
        Instant createdAt
) {
    public static TransactionResponseDTO from(Transaction tx) {
        return new TransactionResponseDTO(
                tx.getId(),
                tx.getType() != null ? tx.getType().name() : null,
                tx.getAmount(),
                tx.getDescription(),
                tx.getCreatedAt()
        );
    }
}