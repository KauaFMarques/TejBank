package com.Bank.tujbank.service;

import com.Bank.tujbank.enums.AccountType;

import java.math.BigDecimal;

/**
 * Regras de negócio por tipo de conta.
 *
 * DECISÃO DE MODELAGEM: usamos strategy (esta classe) em vez de herança JPA
 * (SINGLE_TABLE / JOINED). Motivo: o escopo atual tem só dois tipos e regras
 * simples; herança JPA adicionaria complexidade de schema sem ganho.
 * Se o número de tipos crescer, esta classe evolui para um Map<AccountType, Rule>
 * ou para Strategy pattern com interfaces — sem tocar em Account.
 */
public final class AccountRules {

    private AccountRules() {}

    /** Conta corrente permite cheque especial; poupança não. */
    public static boolean permiteChequeEspecial(AccountType type) {
        return type == AccountType.CHECKING;
        // TODO: implementar limite (ex.: 500.00) quando a fase 4 pedir
    }

    /** Poupança rende; corrente não. */
    public static boolean rende(AccountType type) {
        return type == AccountType.SAVINGS;
        // TODO: implementar taxa mensal (ex.: 0.5%) quando a fase 4 pedir
    }

    /** Limite de cheque especial (0 se não permitido). */
    public static BigDecimal limiteChequeEspecial(AccountType type) {
        return permiteChequeEspecial(type) ? BigDecimal.ZERO : BigDecimal.ZERO;
        // TODO: retornar limite real quando a fase 4 pedir
    }
}