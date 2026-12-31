package com.medcart.gateway.service;

import io.jsonwebtoken.Claims;

public interface JwtService {

    String generateToken(String email, String role);

    void validateToken(String token);

    Claims extractClaims(String token);
}
