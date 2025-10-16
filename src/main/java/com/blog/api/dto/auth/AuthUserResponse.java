package com.blog.api.dto.auth;

import java.time.Instant;

public record AuthUserResponse(
        Long id,
        String username,
        String email,
        String fullName,
        String avatarUrl,
        String role,
        Instant createdAt,
        Instant updatedAt) {}
