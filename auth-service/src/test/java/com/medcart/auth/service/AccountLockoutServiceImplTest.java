package com.medcart.auth.service;

import com.medcart.auth.exception.AccountLockedException;
import com.medcart.auth.exception.InvalidCredentialsException;
import com.medcart.auth.exception.TooManyRequestsException;
import com.medcart.auth.model.User;
import com.medcart.auth.repository.UserRepository;
import com.medcart.auth.service.impl.AccountLockoutServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountLockoutServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private LoginAuditDaoService loginAuditDaoService;

    private AccountLockoutServiceImpl lockoutService;

    @BeforeEach
    void setUp() {
        lockoutService = new AccountLockoutServiceImpl(userRepository, loginAuditDaoService);
    }

    @Test
    @DisplayName("Progressive lockout escalates from Tier 1 (5m) to Tier 2 (15m) after lock expiry")
    void recordFailedAttempt_EscalatesLockoutTiers() {
        User baseUser = User.builder()
                .email("jane@medcart.com")
                .role("CUSTOMER")
                .failedAttempts(0)
                .lockLevel(0)
                .accountLocked(false)
                .build();

        AtomicInteger attempts = new AtomicInteger(0);
        when(userRepository.incrementFailedAttempts("jane@medcart.com"))
                .thenAnswer(inv -> attempts.incrementAndGet());
        when(userRepository.findByEmailIgnoreCase("jane@medcart.com"))
                .thenAnswer(inv -> Optional.of(User.builder()
                        .email(baseUser.getEmail())
                        .role(baseUser.getRole())
                        .failedAttempts(attempts.get())
                        .lockLevel(baseUser.getLockLevel())
                        .accountLocked(baseUser.isAccountLocked())
                        .lockoutUntil(baseUser.getLockoutUntil())
                        .build()));

        // Attempts 1-4 fail with InvalidCredentialsException and decrement remaining attempts (4 -> 1)
        for (int i = 0; i < 4; i++) {
            int expectedRemaining = 4 - i;
            assertThatThrownBy(() -> lockoutService.recordFailedAttemptAndLockIfThresholdReached(baseUser, "127.0.0.1"))
                    .isInstanceOf(InvalidCredentialsException.class)
                    .satisfies(ex -> assertThat(((InvalidCredentialsException) ex).getRemainingAttempts())
                            .isEqualTo(expectedRemaining));
        }

        // 5th attempt triggers Tier 1 (300s)
        assertThatThrownBy(() -> lockoutService.recordFailedAttemptAndLockIfThresholdReached(baseUser, "127.0.0.1"))
                .isInstanceOf(AccountLockedException.class)
                .satisfies(ex -> {
                    AccountLockedException locked = (AccountLockedException) ex;
                    assertThat(locked.getLockLevel()).isEqualTo(1);
                    assertThat(locked.getRetryAfterSeconds()).isEqualTo(300L);
                });

        // Expired Tier 1 clears lock but preserves lockLevel = 1
        baseUser.setAccountLocked(true);
        baseUser.setLockLevel(1);
        baseUser.setLockoutUntil(LocalDateTime.now().minusMinutes(1));
        when(userRepository.clearExpiredLock("jane@medcart.com")).thenAnswer(inv -> {
            baseUser.setAccountLocked(false);
            baseUser.setLockoutUntil(null);
            attempts.set(0);
            return 1;
        });

        User refreshed = lockoutService.ensureAccountNotLocked(baseUser, "127.0.0.1");
        assertThat(refreshed.getLockLevel()).isEqualTo(1);

        // Next 5 failures escalate to Tier 2 (900s = 15m)
        for (int i = 0; i < 4; i++) {
            assertThatThrownBy(() -> lockoutService.recordFailedAttemptAndLockIfThresholdReached(refreshed, "127.0.0.1"))
                    .isInstanceOf(InvalidCredentialsException.class);
        }
        assertThatThrownBy(() -> lockoutService.recordFailedAttemptAndLockIfThresholdReached(refreshed, "127.0.0.1"))
                .isInstanceOf(AccountLockedException.class)
                .satisfies(ex -> {
                    AccountLockedException locked = (AccountLockedException) ex;
                    assertThat(locked.getLockLevel()).isEqualTo(2);
                    assertThat(locked.getRetryAfterSeconds()).isEqualTo(900L);
                });
        verify(userRepository).lockAccount(eq("jane@medcart.com"), eq(2), any(LocalDateTime.class));
    }

    @Test
    @DisplayName("IP exceeding failure threshold throws TooManyRequestsException")
    void validateIpRateLimit_ExceedsThreshold_Throws() {
        when(loginAuditDaoService.countRecentFailedAttemptsByIp(eq("10.0.0.5"), any())).thenReturn(15L);

        assertThatThrownBy(() -> lockoutService.validateIpRateLimit("any@medcart.com", "10.0.0.5"))
                .isInstanceOf(TooManyRequestsException.class);
    }
}
