package com.blog.api.dto.auth;

import java.time.Instant;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        String refreshToken,
        long refreshExpiresIn,
        AdminInfo adminInfo) {

    public record AdminInfo(
            Long id,
            String username,
            String email,
            String fullName,
            String avatarUrl,
            Instant createdAt,
            Instant updatedAt) {}
}
