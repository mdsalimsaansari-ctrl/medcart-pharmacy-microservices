package com.medcart.gateway.filter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;

import static org.assertj.core.api.Assertions.assertThat;

class RouteValidatorTest {

    private RouteValidator routeValidator;

    @BeforeEach
    void setUp() {
        routeValidator = new RouteValidator();
    }

    @Test
    @DisplayName("Should recognize /api/auth/signup and /api/auth/register as open endpoints")
    void isSecured_SignupEndpoints_ShouldNotBeSecured() {
        MockServerHttpRequest signupReq = MockServerHttpRequest.post("/api/auth/signup").build();
        MockServerHttpRequest registerReq = MockServerHttpRequest.post("/api/auth/register").build();

        assertThat(routeValidator.isSecured.test(signupReq)).isFalse();
        assertThat(routeValidator.isSecured.test(registerReq)).isFalse();
    }

    @Test
    @DisplayName("Should recognize /api/auth/login and /api/auth/users as open endpoints")
    void isSecured_LoginAndUsersEndpoints_ShouldNotBeSecured() {
        MockServerHttpRequest loginReq = MockServerHttpRequest.post("/api/auth/login").build();
        MockServerHttpRequest usersReq = MockServerHttpRequest.get("/api/auth/users").build();

        assertThat(routeValidator.isSecured.test(loginReq)).isFalse();
        assertThat(routeValidator.isSecured.test(usersReq)).isFalse();
    }

    @Test
    @DisplayName("Should recognize Swagger UI and OpenAPI docs as open endpoints")
    void isSecured_SwaggerEndpoints_ShouldNotBeSecured() {
        MockServerHttpRequest swaggerReq = MockServerHttpRequest.get("/swagger-ui/index.html").build();
        MockServerHttpRequest apiDocsReq = MockServerHttpRequest.get("/v3/api-docs").build();

        assertThat(routeValidator.isSecured.test(swaggerReq)).isFalse();
        assertThat(routeValidator.isSecured.test(apiDocsReq)).isFalse();
    }

    @Test
    @DisplayName("Should recognize /api/auth/token and /api/auth/validate as open endpoints")
    void isSecured_AuthEndpoints_ShouldNotBeSecured() {
        MockServerHttpRequest tokenReq = MockServerHttpRequest.post("/api/auth/token").build();
        MockServerHttpRequest validateReq = MockServerHttpRequest.get("/api/auth/validate").build();

        assertThat(routeValidator.isSecured.test(tokenReq)).isFalse();
        assertThat(routeValidator.isSecured.test(validateReq)).isFalse();
    }

    @Test
    @DisplayName("Should recognize GET /api/products as public (not secured)")
    void isSecured_GetProducts_ShouldNotBeSecured() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/products").build();
        boolean secured = routeValidator.isSecured.test(request);
        assertThat(secured).isFalse();
    }

    @Test
    @DisplayName("Should recognize POST /api/orders as secured")
    void isSecured_PostOrders_ShouldBeSecured() {
        MockServerHttpRequest request = MockServerHttpRequest.post("/api/orders").build();
        boolean secured = routeValidator.isSecured.test(request);
        assertThat(secured).isTrue();
    }
}
