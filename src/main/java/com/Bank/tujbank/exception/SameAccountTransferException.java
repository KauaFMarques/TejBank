package com.Bank.tujbank.exception;

public class SameAccountTransferException extends RuntimeException {
    public SameAccountTransferException() {
        super("Não é permitido transferir para a mesma conta");
    }
}