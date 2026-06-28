package com.ahmadyounes.minibanking.exception;

public class AccountNotFoundException extends RuntimeException {

    public AccountNotFoundException(String accountNumber) {
        super("No account found with number: " + accountNumber);
    }
}
