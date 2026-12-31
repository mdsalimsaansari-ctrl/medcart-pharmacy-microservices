package com.medcart.gateway.service;

import com.medcart.gateway.service.impl.JwtServiceImpl;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private JwtServiceImpl jwtService;

    private static final String TEST_SECRET = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";
    private static final long TEST_EXPIRATION_MS = 3600000; // 1 hour

    @BeforeEach
    void setUp() {
        jwtService = new JwtServiceImpl();
        ReflectionTestUtils.setField(jwtService, "secret", TEST_SECRET);
        ReflectionTestUtils.setField(jwtService, "expirationMs", TEST_EXPIRATION_MS);
    }

    @Test
    @DisplayName("Should generate valid JWT token with subject and role claims")
    void generateToken_Success() {
        String token = jwtService.generateToken("user@example.com", "CUSTOMER");

        assertThat(token).isNotBlank();

        Claims claims = jwtService.extractClaims(token);
        assertThat(claims.getSubject()).isEqualTo("user@example.com");
        assertThat(claims.get("role", String.class)).isEqualTo("CUSTOMER");
    }

    @Test
    @DisplayName("Should validate token successfully without throwing exception")
    void validateToken_Success() {
        String token = jwtService.generateToken("admin@example.com", "ADMIN");

        assertThatCode(() -> jwtService.validateToken(token))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Should fail validation for tampered or invalid token")
    void validateToken_InvalidToken_ThrowsException() {
        String invalidToken = "eyJhbGciOiJIUzI1NiJ9.invalid.payload.signature";

        assertThatThrownBy(() -> jwtService.validateToken(invalidToken))
                .isInstanceOf(Exception.class);
    }
}
