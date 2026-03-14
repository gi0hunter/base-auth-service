package com.company.auth.dto;

import java.util.Set;

public record AuthResponse(String accessToken,
                           String refreshToken,
                           String tokenType,
                           long expiresInSeconds,
                           UserResponse user) {
    public record UserResponse(Long id, String email, Set<String> roles) {}
}
