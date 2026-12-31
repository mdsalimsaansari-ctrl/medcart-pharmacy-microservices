package com.medcart.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "JWT authentication response payload")
public class AuthResponseDTO {
    private String token;
    private String tokenType;
    private long expiresIn;
    private String email;
    private String role;
}
