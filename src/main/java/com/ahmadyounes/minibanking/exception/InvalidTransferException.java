package com.ahmadyounes.minibanking.exception;

public class InvalidTransferException extends InvalidTransactionException {

    public InvalidTransferException(String message) {
        super(message);
    }
}
