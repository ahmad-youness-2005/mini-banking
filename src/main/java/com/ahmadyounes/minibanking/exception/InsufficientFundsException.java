package com.ahmadyounes.minibanking.exception;

public class InsufficientFundsException extends InvalidTransactionException {

    public InsufficientFundsException() {
        super("Insufficient balance to complete this transaction");
    }
}
