package com.medcart.auth.service;

import com.medcart.auth.dto.ApiResponse;
import com.medcart.auth.dto.AuthResponseDTO;
import com.medcart.auth.dto.LoginRequestDTO;
import com.medcart.auth.dto.UserRegistrationRequestDTO;
import com.medcart.auth.dto.UserResponseDTO;
import com.medcart.auth.exception.UserAlreadyExistsException;
import com.medcart.auth.mapper.AuthMapper;
import com.medcart.auth.model.User;
import com.medcart.auth.repository.UserRepository;
import com.medcart.auth.service.impl.AuthenticationApiServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationApiServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtService jwtService;

    @Mock
    private AccountLockoutService accountLockoutService;

    @Mock
    private LoginAuditDaoService loginAuditDaoService;

    private PasswordEncoder passwordEncoder;
    private AuthenticationApiServiceImpl authenticationApiService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        authenticationApiService = new AuthenticationApiServiceImpl(
                userRepository, passwordEncoder, jwtService, accountLockoutService, loginAuditDaoService, new AuthMapper());
    }

    @Test
    @DisplayName("registerCustomerAccount hashes password with BCrypt and returns ApiResponse<AuthResponseDTO>")
    void registerCustomerAccount_Success() {
        when(userRepository.existsByEmailIgnoreCase("jane@medcart.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtService.generateToken("jane@medcart.com", "CUSTOMER")).thenReturn("jwt.token");

        ApiResponse<AuthResponseDTO> response = authenticationApiService.registerCustomerAccount(
                UserRegistrationRequestDTO.builder()
                        .name("Jane Doe")
                        .email("Jane@MedCart.com")
                        .password("secret123")
                        .build()
        );

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());

        assertThat(captor.getValue().getPassword()).startsWith("$2");
        assertThat(passwordEncoder.matches("secret123", captor.getValue().getPassword())).isTrue();
        assertThat(captor.getValue().getRole()).isEqualTo("CUSTOMER");
        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getStatus()).isEqualTo(201);
        assertThat(response.getData().getToken()).isEqualTo("jwt.token");
    }

    @Test
    @DisplayName("Duplicate registration throws UserAlreadyExistsException")
    void registerCustomerAccount_Duplicate_Throws() {
        when(userRepository.existsByEmailIgnoreCase("dup@medcart.com")).thenReturn(true);

        assertThatThrownBy(() -> authenticationApiService.registerCustomerAccount(
                UserRegistrationRequestDTO.builder()
                        .name("Dup")
                        .email("dup@medcart.com")
                        .password("secret123")
                        .build()))
                .isInstanceOf(UserAlreadyExistsException.class);
    }

    @Test
    @DisplayName("authenticateUserCredentials resets lockout and logs success audit")
    void authenticateUserCredentials_ResetsLockoutOnSuccess() {
        User lockedHistoryUser = User.builder()
                .email("jane@medcart.com")
                .password(passwordEncoder.encode("secret123"))
                .role("CUSTOMER")
                .failedAttempts(2)
                .lockLevel(1)
                .accountLocked(false)
                .build();

        when(userRepository.findByEmailIgnoreCase("jane@medcart.com")).thenReturn(Optional.of(lockedHistoryUser));
        when(accountLockoutService.ensureAccountNotLocked(lockedHistoryUser, "unknown")).thenReturn(lockedHistoryUser);
        when(jwtService.generateToken("jane@medcart.com", "CUSTOMER")).thenReturn("jwt.login.token");

        ApiResponse<AuthResponseDTO> response = authenticationApiService.authenticateUserCredentials(
                new LoginRequestDTO("jane@medcart.com", "secret123"));

        verify(accountLockoutService).resetAccountLockout("jane@medcart.com");
        verify(loginAuditDaoService).recordLoginAttempt("jane@medcart.com", "unknown", true, null);
        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData().getToken()).isEqualTo("jwt.login.token");
    }

    @Test
    @DisplayName("unlockLockedUserAccount resets lockout and returns UserResponseDTO")
    void unlockLockedUserAccount_Success() {
        when(userRepository.existsByEmailIgnoreCase("locked@medcart.com")).thenReturn(true);
        when(userRepository.findByEmailIgnoreCase("locked@medcart.com")).thenReturn(Optional.of(
                User.builder()
                        .id(1L)
                        .name("Locked User")
                        .email("locked@medcart.com")
                        .role("CUSTOMER")
                        .failedAttempts(0)
                        .accountLocked(false)
                        .lockLevel(0)
                        .build()
        ));

        ApiResponse<UserResponseDTO> response = authenticationApiService.unlockLockedUserAccount("locked@medcart.com");

        verify(accountLockoutService).resetAccountLockout("locked@medcart.com");
        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData().isAccountLocked()).isFalse();
        assertThat(response.getData().getLockLevel()).isEqualTo(0);
    }
}
