package com.medcart.auth.service.impl;

import com.medcart.auth.exception.AccountLockedException;
import com.medcart.auth.exception.InvalidCredentialsException;
import com.medcart.auth.exception.TooManyRequestsException;
import com.medcart.auth.model.User;
import com.medcart.auth.repository.UserRepository;
import com.medcart.auth.service.AccountLockoutService;
import com.medcart.auth.service.LoginAuditDaoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountLockoutServiceImpl implements AccountLockoutService {

    private final UserRepository userRepository;
    private final LoginAuditDaoService loginAuditDaoService;

    @Value("${application.security.max-failed-attempts:5}")
    private int maxFailedAttempts = 5;

    @Value("${application.security.lockout-tiers-seconds:300,900,3600}")
    private List<Integer> lockoutTiersSeconds = List.of(300, 900, 3600);

    @Value("${application.security.ip-rate-limit.max-failed-attempts:15}")
    private int ipMaxFailedAttempts = 15;

    @Value("${application.security.ip-rate-limit.window-seconds:300}")
    private int ipWindowSeconds = 300;

    @Override
    public void validateIpRateLimit(String email, String clientIpAddress) {
        LocalDateTime windowStart = LocalDateTime.now().minusSeconds(ipWindowSeconds);
        long recentFailures = loginAuditDaoService.countRecentFailedAttemptsByIp(clientIpAddress, windowStart);
        if (recentFailures >= ipMaxFailedAttempts) {
            loginAuditDaoService.recordLoginAttempt(email, clientIpAddress, false, "IP_RATE_LIMITED");
            throw new TooManyRequestsException(
                    String.format("Too many failed login attempts from IP %s. Please try again in %d second(s).",
                            clientIpAddress, ipWindowSeconds),
                    ipWindowSeconds
            );
        }
    }

    @Override
    public User ensureAccountNotLocked(User user, String clientIpAddress) {
        if (!user.isAccountLocked() || user.getLockoutUntil() == null) {
            return user;
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(user.getLockoutUntil())) {
            long remainingSeconds = Duration.between(now, user.getLockoutUntil()).getSeconds();
            loginAuditDaoService.recordLoginAttempt(user.getEmail(), clientIpAddress, false, "ACCOUNT_LOCKED");
            throw new AccountLockedException(
                    String.format("Account is temporarily locked (tier %d). Please try again in %d second(s).",
                            user.getLockLevel(), Math.max(remainingSeconds, 1)),
                    remainingSeconds,
                    user.getLockLevel()
            );
        }
        // Keep lockLevel so consecutive lockout cycles escalate progressively.
        userRepository.clearExpiredLock(user.getEmail());
        return userRepository.findByEmailIgnoreCase(user.getEmail()).orElse(user);
    }

    @Override
    public void recordFailedAttemptAndLockIfThresholdReached(User user, String clientIpAddress) {
        String email = user.getEmail();
        userRepository.incrementFailedAttempts(email);
        User updated = userRepository.findByEmailIgnoreCase(email).orElse(user);

        loginAuditDaoService.recordLoginAttempt(email, clientIpAddress, false, "INVALID_PASSWORD");

        if (updated.getFailedAttempts() >= maxFailedAttempts) {
            int nextLockLevel = updated.getLockLevel() + 1;
            int lockSeconds = resolveLockSeconds(nextLockLevel);
            LocalDateTime lockoutUntil = LocalDateTime.now().plusSeconds(lockSeconds);
            userRepository.lockAccount(email, nextLockLevel, lockoutUntil);

            log.warn("Account '{}' locked at tier {} for {} second(s) after {} failed attempts",
                    email, nextLockLevel, lockSeconds, updated.getFailedAttempts());
            throw new AccountLockedException(
                    String.format("Account locked (tier %d) due to %d consecutive failed login attempts. Try again in %d second(s).",
                            nextLockLevel, maxFailedAttempts, lockSeconds),
                    lockSeconds,
                    nextLockLevel
            );
        }

        int remainingAttempts = Math.max(maxFailedAttempts - updated.getFailedAttempts(), 0);
        throw new InvalidCredentialsException(
                String.format("Invalid email or password. %d attempt(s) remaining before account lock.", remainingAttempts),
                remainingAttempts
        );
    }

    @Override
    public void resetAccountLockout(String email) {
        userRepository.resetLockout(email);
    }

    private int resolveLockSeconds(int lockLevel) {
        List<Integer> tiers = (lockoutTiersSeconds == null || lockoutTiersSeconds.isEmpty())
                ? List.of(300, 900, 3600)
                : lockoutTiersSeconds;
        int index = Math.min(Math.max(lockLevel - 1, 0), tiers.size() - 1);
        return tiers.get(index);
    }
}
