package com.medcart.auth.service.impl;

import com.medcart.auth.dto.LoginAuditResponseDTO;
import com.medcart.auth.mapper.AuthMapper;
import com.medcart.auth.model.LoginAuditLog;
import com.medcart.auth.repository.LoginAuditRepository;
import com.medcart.auth.service.LoginAuditDaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoginAuditDaoServiceImpl implements LoginAuditDaoService {

    private final LoginAuditRepository loginAuditRepository;
    private final AuthMapper authMapper;

    @Override
    public void recordLoginAttempt(String email, String clientIpAddress, boolean success, String failureReason) {
        loginAuditRepository.save(LoginAuditLog.builder()
                .email(email)
                .ipAddress(clientIpAddress)
                .success(success)
                .failureReason(failureReason)
                .build());
    }

    @Override
    public long countRecentFailedAttemptsByIp(String clientIpAddress, LocalDateTime since) {
        return loginAuditRepository.countByIpAddressAndSuccessFalseAndAttemptedAtAfter(clientIpAddress, since);
    }

    @Override
    public List<LoginAuditResponseDTO> fetchRecentAuditHistoryByEmail(String email) {
        return loginAuditRepository.findTop20ByEmailIgnoreCaseOrderByAttemptedAtDesc(email.trim()).stream()
                .map(authMapper::toDTO)
                .toList();
    }
}
