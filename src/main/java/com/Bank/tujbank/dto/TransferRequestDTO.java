package com.Bank.tujbank.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransferRequestDTO(
        @NotNull(message = "A conta de origem é obrigatória")
        Long fromAccountId,

        @NotNull(message = "A conta de destino é obrigatória")
        Long toAccountId,

        @NotNull(message = "O valor da transferência é obrigatório")
        @Positive(message = "O valor deve ser maior que zero")
        BigDecimal amount,

        String description
) {}