
package com.tiffinflow.auth.dto;

public record AuthResponse(
        Long userId,
        String displayName,
        String role,
        String accessToken,
        String tokenType,
        long expiresInSeconds
) {}
