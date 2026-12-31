package com.medcart.auth.exception;

import lombok.Getter;

@Getter
public class InvalidCredentialsException extends RuntimeException {

    private final Integer remainingAttempts;

    public InvalidCredentialsException(String message) {
        super(message);
        this.remainingAttempts = null;
    }

    public InvalidCredentialsException(String message, int remainingAttempts) {
        super(message);
        this.remainingAttempts = remainingAttempts;
    }
}
