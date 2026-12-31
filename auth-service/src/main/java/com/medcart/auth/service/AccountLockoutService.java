package com.medcart.auth.service;

import com.medcart.auth.model.User;

public interface AccountLockoutService {

    void validateIpRateLimit(String email, String clientIpAddress);

    User ensureAccountNotLocked(User user, String clientIpAddress);

    void recordFailedAttemptAndLockIfThresholdReached(User user, String clientIpAddress);

    void resetAccountLockout(String email);
}
