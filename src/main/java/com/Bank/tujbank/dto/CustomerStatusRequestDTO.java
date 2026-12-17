package com.Bank.tujbank.dto;

import com.Bank.tujbank.enums.CustomerStatus;
import jakarta.validation.constraints.NotNull;

public record CustomerStatusRequestDTO(
        @NotNull(message = "O status é obrigatório")
        CustomerStatus status
) {}