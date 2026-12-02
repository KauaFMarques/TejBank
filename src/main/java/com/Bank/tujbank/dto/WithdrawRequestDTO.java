package com.Bank.tujbank.dto;

import java.math.BigDecimal;

public record WithdrawRequestDTO(BigDecimal amount, String description) {
}
