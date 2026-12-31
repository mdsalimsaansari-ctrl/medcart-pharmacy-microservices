package com.medcart.auth.mapper;

import com.medcart.auth.dto.AuthResponseDTO;
import com.medcart.auth.dto.LoginAuditResponseDTO;
import com.medcart.auth.dto.UserRegistrationRequestDTO;
import com.medcart.auth.dto.UserResponseDTO;
import com.medcart.auth.model.LoginAuditLog;
import com.medcart.auth.model.User;
import org.springframework.stereotype.Component;

/**
 * Dedicated Entity <-> DTO mapper for auth-service.
 */
@Component
public class AuthMapper {

    /**
     * Converts a public registration DTO into a new CUSTOMER User entity.
     */
    public User toEntity(UserRegistrationRequestDTO requestDTO, String normalizedEmail, String encodedPassword) {
        return User.builder()
                .name(requestDTO.getName().trim())
                .email(normalizedEmail)
                .password(encodedPassword)
                .role("CUSTOMER")
                .build();
    }

    /**
     * Converts a User entity into a safe UserResponseDTO (never exposing password).
     */
    public UserResponseDTO toDTO(User user) {
        return UserResponseDTO.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .failedAttempts(user.getFailedAttempts())
                .accountLocked(user.isAccountLocked())
                .lockLevel(user.getLockLevel())
                .lockoutUntil(user.getLockoutUntil())
                .createdAt(user.getCreatedAt())
                .build();
    }

    /**
     * Builds an AuthResponseDTO from an authenticated User and issued JWT token.
     */
    public AuthResponseDTO toAuthResponseDTO(User user, String token, long expiresInSeconds) {
        return AuthResponseDTO.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(expiresInSeconds)
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }

    /**
     * Converts a LoginAuditLog entity into a LoginAuditResponseDTO.
     */
    public LoginAuditResponseDTO toDTO(LoginAuditLog logEntry) {
        return LoginAuditResponseDTO.builder()
                .id(logEntry.getId())
                .email(logEntry.getEmail())
                .ipAddress(logEntry.getIpAddress())
                .success(logEntry.isSuccess())
                .failureReason(logEntry.getFailureReason())
                .attemptedAt(logEntry.getAttemptedAt())
                .build();
    }
}
