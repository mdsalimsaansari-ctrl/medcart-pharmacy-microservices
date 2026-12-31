package com.medcart.auth.service;

import com.medcart.auth.dto.ApiResponse;
import com.medcart.auth.dto.AuthResponseDTO;
import com.medcart.auth.dto.LoginAuditResponseDTO;
import com.medcart.auth.dto.LoginRequestDTO;
import com.medcart.auth.dto.UserRegistrationRequestDTO;
import com.medcart.auth.dto.UserResponseDTO;

import java.util.List;
import java.util.Map;

public interface AuthenticationApiService {

    ApiResponse<AuthResponseDTO> registerCustomerAccount(UserRegistrationRequestDTO requestDTO);

    ApiResponse<AuthResponseDTO> authenticateUserCredentials(LoginRequestDTO requestDTO);

    ApiResponse<Map<String, Boolean>> validateAccessToken(String token);

    ApiResponse<List<UserResponseDTO>> fetchAllRegisteredUsers();

    ApiResponse<UserResponseDTO> fetchUserProfileByEmail(String email);

    ApiResponse<UserResponseDTO> unlockLockedUserAccount(String email);

    ApiResponse<List<LoginAuditResponseDTO>> fetchUserLoginAuditHistory(String email);
}
