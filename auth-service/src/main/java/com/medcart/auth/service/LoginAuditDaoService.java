package com.medcart.auth.service;

import com.medcart.auth.dto.LoginAuditResponseDTO;

import java.time.LocalDateTime;
import java.util.List;

public interface LoginAuditDaoService {

    void recordLoginAttempt(String email, String clientIpAddress, boolean success, String failureReason);

    long countRecentFailedAttemptsByIp(String clientIpAddress, LocalDateTime since);

    List<LoginAuditResponseDTO> fetchRecentAuditHistoryByEmail(String email);
}
