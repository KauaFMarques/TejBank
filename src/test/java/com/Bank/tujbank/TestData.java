package com.Bank.tujbank;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Gera dados únicos para cada teste, evitando colisão de e-mail, CPF,
 * número de conta e chave de idempotência entre execuções.
 */
final class TestData {

    private TestData() {
    }

    static String uniqueEmail() {
        return "teste-" + UUID.randomUUID().toString().substring(0, 8) + "@teste.com";
    }

    /** Número de conta com 10 dígitos, no mesmo formato que você já usava. */
    static String accountNumber() {
        return String.format("%010d", ThreadLocalRandom.current().nextLong(10_000_000_000L));
    }

    static String idempotencyKey() {
        return "teste-" + UUID.randomUUID();
    }

    /** CPF com dígitos verificadores válidos (caso você valide o CPF). */
    static String validCpf() {
        int[] d = new int[11];
        for (int i = 0; i < 9; i++) {
            d[i] = ThreadLocalRandom.current().nextInt(10);
        }
        d[9] = checkDigit(d, 9);
        d[10] = checkDigit(d, 10);

        StringBuilder sb = new StringBuilder();
        for (int digit : d) {
            sb.append(digit);
        }
        return sb.toString();
    }

    private static int checkDigit(int[] d, int length) {
        int sum = 0;
        for (int i = 0; i < length; i++) {
            sum += d[i] * (length + 1 - i);
        }
        int result = (sum * 10) % 11;
        return result == 10 ? 0 : result;
    }
}