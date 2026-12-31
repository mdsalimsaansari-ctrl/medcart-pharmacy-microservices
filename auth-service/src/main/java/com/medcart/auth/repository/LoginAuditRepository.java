package com.medcart.auth.repository;

import com.medcart.auth.model.LoginAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface LoginAuditRepository extends JpaRepository<LoginAuditLog, Long> {

    long countByIpAddressAndSuccessFalseAndAttemptedAtAfter(String ipAddress, LocalDateTime since);

    List<LoginAuditLog> findTop20ByEmailIgnoreCaseOrderByAttemptedAtDesc(String email);
}
