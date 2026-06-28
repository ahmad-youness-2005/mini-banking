package com.ahmadyounes.minibanking.exception;

public class UnauthorizedAccountAccessException extends RuntimeException {

    public UnauthorizedAccountAccessException(String accountNumber) {
        super("You do not have permission to access account " + accountNumber);
    }
}
