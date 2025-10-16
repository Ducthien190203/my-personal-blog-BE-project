package com.blog.api.dto.post;

import java.time.Instant;

public record PostListItem(
        Long id,
        String title,
        String slug,
        String status,
        boolean featured,
        String categoryName,
        Instant publishedAt,
        Instant createdAt) {}
