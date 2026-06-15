package com.example.todoserver.dto.auth;

public record AuthTokenResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {
}
