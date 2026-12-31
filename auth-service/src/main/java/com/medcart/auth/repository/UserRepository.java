package com.medcart.auth.repository;

import com.medcart.auth.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    /**
     * Atomic DB increment prevents race conditions when concurrent brute-force requests arrive.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("UPDATE User u SET u.failedAttempts = u.failedAttempts + 1 WHERE LOWER(u.email) = LOWER(:email)")
    int incrementFailedAttempts(@Param("email") String email);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("UPDATE User u SET u.accountLocked = true, u.lockLevel = :lockLevel, u.lockoutUntil = :lockoutUntil " +
           "WHERE LOWER(u.email) = LOWER(:email)")
    int lockAccount(@Param("email") String email,
                    @Param("lockLevel") int lockLevel,
                    @Param("lockoutUntil") LocalDateTime lockoutUntil);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("UPDATE User u SET u.failedAttempts = 0, u.accountLocked = false, u.lockLevel = 0, u.lockoutUntil = null " +
           "WHERE LOWER(u.email) = LOWER(:email)")
    int resetLockout(@Param("email") String email);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("UPDATE User u SET u.failedAttempts = 0, u.accountLocked = false, u.lockoutUntil = null " +
           "WHERE LOWER(u.email) = LOWER(:email)")
    int clearExpiredLock(@Param("email") String email);
}
