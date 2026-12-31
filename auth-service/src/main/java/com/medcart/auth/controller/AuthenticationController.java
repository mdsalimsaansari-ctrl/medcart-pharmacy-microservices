package com.medcart.auth.controller;

import com.medcart.auth.dto.ApiResponse;
import com.medcart.auth.dto.AuthResponseDTO;
import com.medcart.auth.dto.LoginAuditResponseDTO;
import com.medcart.auth.dto.LoginRequestDTO;
import com.medcart.auth.dto.UserRegistrationRequestDTO;
import com.medcart.auth.dto.UserResponseDTO;
import com.medcart.auth.service.AuthenticationApiService;
import com.medcart.auth.util.RequestUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationApiService authenticationApiService;

    @PostMapping({"/register", "/signup"})
    public ResponseEntity<ApiResponse<AuthResponseDTO>> registerCustomerAccount(@Valid @RequestBody UserRegistrationRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authenticationApiService.registerCustomerAccount(requestDTO));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponseDTO>> authenticateUserCredentials(@Valid @RequestBody LoginRequestDTO requestDTO) {
        return ResponseEntity.ok(authenticationApiService.authenticateUserCredentials(requestDTO));
    }

    @GetMapping("/validate")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> validateAccessToken(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam(name = "token", required = false) String queryToken) {
        String token = RequestUtils.extractBearerOrQueryToken(authHeader, queryToken);
        if (token == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST.value(), "No token provided", Map.of("valid", false)));
        }
        return ResponseEntity.ok(authenticationApiService.validateAccessToken(token));
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponseDTO>>> fetchAllRegisteredUsers() {
        return ResponseEntity.ok(authenticationApiService.fetchAllRegisteredUsers());
    }

    @GetMapping("/users/{email}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponseDTO>> fetchUserProfileByEmail(
            @PathVariable(name = "email") String email) {
        return ResponseEntity.ok(authenticationApiService.fetchUserProfileByEmail(email));
    }

    @PostMapping("/admin/unlock/{email}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponseDTO>> unlockLockedUserAccount(
            @PathVariable(name = "email") String email) {
        return ResponseEntity.ok(authenticationApiService.unlockLockedUserAccount(email));
    }

    @GetMapping("/admin/audit/{email}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<LoginAuditResponseDTO>>> fetchUserLoginAuditHistory(
            @PathVariable(name = "email") String email) {
        return ResponseEntity.ok(authenticationApiService.fetchUserLoginAuditHistory(email));
    }
}
