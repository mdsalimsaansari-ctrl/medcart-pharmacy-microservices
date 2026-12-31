package com.medcart.auth.exception;

import lombok.Getter;

@Getter
public class AccountLockedException extends RuntimeException {

    private final long retryAfterSeconds;
    private final int lockLevel;

    public AccountLockedException(String message, long retryAfterSeconds, int lockLevel) {
        super(message);
        this.retryAfterSeconds = Math.max(retryAfterSeconds, 1);
        this.lockLevel = lockLevel;
    }
}
