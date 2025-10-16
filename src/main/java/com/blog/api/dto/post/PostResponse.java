package com.blog.api.dto.post;

import java.time.Instant;
import java.util.Set;

public record PostResponse(
        Long id,
        String title,
        String slug,
        String excerpt,
        String content,
        String status,
        boolean featured,
        String coverImageUrl,
        Instant publishedAt,
        Instant createdAt,
        Instant updatedAt,
        CategorySummary category,
        Set<TagSummary> tags) {

    public record CategorySummary(Long id, String name, String slug) {}

    public record TagSummary(Long id, String name, String slug) {}
}
