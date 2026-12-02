package com.Bank.tujbank.dto;

import java.math.BigDecimal;

public record TransferRequestDTO(Long fromAccountId,
                                 Long toAccountId,
                                 BigDecimal amount,
                                 String description) {

}