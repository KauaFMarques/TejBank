package com.Bank.tujbank.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record WithdrawRequestDTO(
        @NotNull(message = "O valor do saque é obrigatório")
        @Positive(message = "O valor deve ser maior que zero")
        BigDecimal amount,

        String description
) {}