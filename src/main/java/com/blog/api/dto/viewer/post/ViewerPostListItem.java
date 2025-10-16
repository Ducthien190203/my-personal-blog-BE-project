package com.blog.api.dto.viewer.post;

import java.time.Instant;
import java.util.Set;

public record ViewerPostListItem(
        String title,
        String slug,
        String excerpt,
        boolean featured,
        Long viewCount,
        Instant createdAt,
        String coverImageUrl,
        Instant publishedAt,
        CategorySummary category,
        Set<TagSummary> tags) {

    public record CategorySummary(String name, String slug) {}

    public record TagSummary(String name, String slug) {}
}
