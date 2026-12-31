package com.medcart.auth.service.impl;

import com.medcart.auth.dto.ApiResponse;
import com.medcart.auth.dto.AuthResponseDTO;
import com.medcart.auth.dto.LoginAuditResponseDTO;
import com.medcart.auth.dto.LoginRequestDTO;
import com.medcart.auth.dto.UserRegistrationRequestDTO;
import com.medcart.auth.dto.UserResponseDTO;
import com.medcart.auth.exception.InvalidCredentialsException;
import com.medcart.auth.exception.ResourceNotFoundException;
import com.medcart.auth.exception.UserAlreadyExistsException;
import com.medcart.auth.mapper.AuthMapper;
import com.medcart.auth.model.User;
import com.medcart.auth.repository.UserRepository;
import com.medcart.auth.service.AccountLockoutService;
import com.medcart.auth.service.AuthenticationApiService;
import com.medcart.auth.service.JwtService;
import com.medcart.auth.service.LoginAuditDaoService;
import com.medcart.auth.util.RequestUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationApiServiceImpl implements AuthenticationApiService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AccountLockoutService accountLockoutService;
    private final LoginAuditDaoService loginAuditDaoService;
    private final AuthMapper authMapper;

    @Value("${application.jwt.expiration-ms:86400000}")
    private long expirationMs = 86400000L;

    @Override
    public ApiResponse<AuthResponseDTO> registerCustomerAccount(UserRegistrationRequestDTO requestDTO) {
        String email = requestDTO.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new UserAlreadyExistsException("An account with email '" + email + "' already exists");
        }

        // Public registration always assigns CUSTOMER to prevent privilege escalation.
        User userEntity = authMapper.toEntity(requestDTO, email, passwordEncoder.encode(requestDTO.getPassword()));
        User savedUser = userRepository.save(userEntity);
        String token = jwtService.generateToken(savedUser.getEmail(), savedUser.getRole());

        return ApiResponse.created("User registered successfully", authMapper.toAuthResponseDTO(savedUser, token, expirationMs / 1000));
    }

    @Override
    public ApiResponse<AuthResponseDTO> authenticateUserCredentials(LoginRequestDTO requestDTO) {
        String email = requestDTO.getEmail().trim().toLowerCase();
        String ip = RequestUtils.extractClientIpAddress();

        accountLockoutService.validateIpRateLimit(email, ip);

        User user = userRepository.findByEmailIgnoreCase(email).orElse(null);
        if (user == null) {
            loginAuditDaoService.recordLoginAttempt(email, ip, false, "USER_NOT_FOUND");
            throw new InvalidCredentialsException("Invalid email or password");
        }

        user = accountLockoutService.ensureAccountNotLocked(user, ip);

        if (!passwordEncoder.matches(requestDTO.getPassword(), user.getPassword())) {
            accountLockoutService.recordFailedAttemptAndLockIfThresholdReached(user, ip);
        }

        if (user.getFailedAttempts() > 0 || user.isAccountLocked() || user.getLockLevel() > 0) {
            accountLockoutService.resetAccountLockout(email);
        }

        loginAuditDaoService.recordLoginAttempt(email, ip, true, null);
        String token = jwtService.generateToken(user.getEmail(), user.getRole());
        return ApiResponse.ok("Login successful", authMapper.toAuthResponseDTO(user, token, expirationMs / 1000));
    }

    @Override
    public ApiResponse<Map<String, Boolean>> validateAccessToken(String token) {
        boolean isValid;
        try {
            jwtService.validateToken(token);
            isValid = true;
        } catch (Exception ex) {
            log.warn("Token validation failed: {}", ex.getMessage());
            isValid = false;
        }
        return ApiResponse.ok(isValid ? "Token is valid" : "Token is invalid", Map.of("valid", isValid));
    }

    @Override
    public ApiResponse<List<UserResponseDTO>> fetchAllRegisteredUsers() {
        List<UserResponseDTO> users = userRepository.findAll().stream()
                .map(authMapper::toDTO)
                .toList();
        return ApiResponse.ok("Fetched registered users", users);
    }

    @Override
    public ApiResponse<UserResponseDTO> fetchUserProfileByEmail(String email) {
        User user = userRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
        return ApiResponse.ok("Fetched user profile", authMapper.toDTO(user));
    }

    @Override
    public ApiResponse<UserResponseDTO> unlockLockedUserAccount(String email) {
        String normalized = email.trim().toLowerCase();
        if (!userRepository.existsByEmailIgnoreCase(normalized)) {
            throw new ResourceNotFoundException("User not found: " + normalized);
        }
        accountLockoutService.resetAccountLockout(normalized);
        log.info("Admin unlocked account '{}'", normalized);
        User unlocked = userRepository.findByEmailIgnoreCase(normalized)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + normalized));
        return ApiResponse.ok("Account unlocked successfully", authMapper.toDTO(unlocked));
    }

    @Override
    public ApiResponse<List<LoginAuditResponseDTO>> fetchUserLoginAuditHistory(String email) {
        List<LoginAuditResponseDTO> history = loginAuditDaoService.fetchRecentAuditHistoryByEmail(email);
        return ApiResponse.ok("Fetched login audit history", history);
    }
}
