package com.Bank.tujbank.dto;

import com.Bank.tujbank.enums.HolderType;
import com.Bank.tujbank.enums.MandateType;

public record AccountHolderResponseDTO(
        Long id,
        Long customerId,
        String customerName,
        HolderType holderType,
        MandateType mandateType
) {}