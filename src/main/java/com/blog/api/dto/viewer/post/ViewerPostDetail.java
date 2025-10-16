package com.blog.api.dto.viewer.post;

import java.time.Instant;
import java.util.Set;

public record ViewerPostDetail(
        String title,
        String slug,
        String content,
        String excerpt,
        boolean featured,
        Long viewCount,
        Instant createdAt,
        Instant publishedAt,
        String coverImageUrl,
        CategorySummary category,
        Set<TagSummary> tags) {

    public record CategorySummary(String name, String slug) {}

    public record TagSummary(String name, String slug) {}
}
