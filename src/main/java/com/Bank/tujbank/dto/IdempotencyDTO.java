package com.Bank.tujbank.dto;

import java.time.Instant;

public record IdempotencyDTO(
        Long id,
        String idempotencyKey,
        String requestHash,
        String responseBody,
        String statusCode,
        Instant createdAt
) {}