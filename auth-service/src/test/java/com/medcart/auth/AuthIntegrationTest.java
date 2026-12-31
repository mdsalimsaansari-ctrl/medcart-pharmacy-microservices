package com.medcart.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Full Enterprise Auth Flow: ApiResponse, BCrypt, @PreAuthorize, 423 Lockout, Admin Unlock")
    void fullAuthSecurityAndLockoutFlow() throws Exception {
        // 1. Unauthenticated request to admin-protected endpoint -> 401
        mockMvc.perform(get("/api/auth/users"))
                .andExpect(status().isUnauthorized());

        // 2. Public registration returns 201 + ApiResponse<AuthResponseDTO>
        String signupBody = """
                {
                  "name": "Test User",
                  "email": "testuser@medcart.com",
                  "password": "password123"
                }
                """;
        MvcResult signupResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(signupBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.role").value("CUSTOMER"))
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andReturn();

        String customerToken = objectMapper.readTree(signupResult.getResponse().getContentAsString())
                .path("data").path("token").asText();

        // 3. CUSTOMER token denied by @PreAuthorize("hasRole('ADMIN')") -> 403
        mockMvc.perform(get("/api/auth/users")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());

        // 4. 5 consecutive bad passwords lock testuser@medcart.com -> 423 Locked
        String badLogin = """
                {
                  "email": "testuser@medcart.com",
                  "password": "wrongPassword"
                }
                """;
        for (int i = 0; i < 4; i++) {
            int expectedRemaining = 4 - i;
            mockMvc.perform(post("/api/auth/login")
                            .header("X-Forwarded-For", "192.168.1.50")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(badLogin))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.errors.remainingAttempts").value(expectedRemaining));
        }
        mockMvc.perform(post("/api/auth/login")
                        .header("X-Forwarded-For", "192.168.1.50")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badLogin))
                .andExpect(status().isLocked())
                .andExpect(header().exists("Retry-After"))
                .andExpect(jsonPath("$.errors.lockLevel").value(1));

        // 5. Seeded ADMIN logs in and unlocks the locked user
        String adminLogin = """
                {
                  "email": "admin@medcart.com",
                  "password": "admin123"
                }
                """;
        MvcResult adminResult = mockMvc.perform(post("/api/auth/login")
                        .header("X-Forwarded-For", "192.168.1.10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(adminLogin))
                .andExpect(status().isOk())
                .andReturn();

        String adminToken = objectMapper.readTree(adminResult.getResponse().getContentAsString())
                .path("data").path("token").asText();

        mockMvc.perform(post("/api/auth/admin/unlock/testuser@medcart.com")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accountLocked").value(false))
                .andExpect(jsonPath("$.data.lockLevel").value(0));

        // 6. Unlocked user logs in successfully
        String goodLogin = """
                {
                  "email": "testuser@medcart.com",
                  "password": "password123"
                }
                """;
        mockMvc.perform(post("/api/auth/login")
                        .header("X-Forwarded-For", "192.168.1.50")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(goodLogin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").isNotEmpty());

        // 7. Admin views audit history
        mockMvc.perform(get("/api/auth/admin/audit/testuser@medcart.com")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].success").value(true));
    }
}
