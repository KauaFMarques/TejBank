package com.Bank.tujbank.exception;

public class CustomerNotFoundException extends RuntimeException {
    public CustomerNotFoundException(Long id) {
        super("Cliente não encontrado com o ID: " + id);
    }

    // Adicione este construtor:
    public CustomerNotFoundException(String email) {
        super("Cliente não encontrado com o e-mail: " + email);
    }
}