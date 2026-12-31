package com.medcart.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserResponseDTO {
    private Long id;
    private String name;
    private String email;
    private String role;
    private int failedAttempts;
    private boolean accountLocked;
    private int lockLevel;
    private LocalDateTime lockoutUntil;
    private LocalDateTime createdAt;
}
