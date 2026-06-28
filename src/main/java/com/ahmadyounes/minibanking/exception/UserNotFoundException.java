package com.ahmadyounes.minibanking.exception;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(String username) {
        super("No user found with username: " + username);
    }
}
