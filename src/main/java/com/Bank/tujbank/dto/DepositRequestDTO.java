package com.Bank.tujbank.dto;

import java.math.BigDecimal;

public record DepositRequestDTO(BigDecimal amount, String description) {

}
