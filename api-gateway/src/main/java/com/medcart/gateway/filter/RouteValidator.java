package com.medcart.gateway.filter;

import org.springframework.http.HttpMethod;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Predicate;

@Component
public class RouteValidator {

    public static final List<String> OPEN_API_ENDPOINTS = List.of(
            "/api/auth/signup",
            "/api/auth/register",
            "/api/auth/login",
            "/api/auth/users",
            "/api/auth/token",
            "/api/auth/admin-token",
            "/api/auth/validate",
            "/swagger-ui",
            "/v3/api-docs",
            "/webjars",
            "/swagger-resources",
            "/eureka",
            "/actuator"
    );

    public Predicate<ServerHttpRequest> isSecured = request -> {
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();

        // 1. Any endpoint in OPEN_API_ENDPOINTS is publicly accessible
        if (OPEN_API_ENDPOINTS.stream().anyMatch(path::startsWith)) {
            return false;
        }

        // 2. GET requests to products or inventory are publicly readable (catalog browsing)
        if (HttpMethod.GET.equals(method) && (path.startsWith("/api/products") || path.startsWith("/api/inventory"))) {
            return false;
        }

        // 3. All order operations and all catalog/inventory mutations require authentication
        return true;
    };
}
