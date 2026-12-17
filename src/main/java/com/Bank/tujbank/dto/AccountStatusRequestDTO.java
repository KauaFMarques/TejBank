package com.Bank.tujbank.dto;

import com.Bank.tujbank.enums.AccountStatus;
import jakarta.validation.constraints.NotNull;

public record AccountStatusRequestDTO(
        @NotNull(message = "O status é obrigatório")
        AccountStatus status
) {}