package com.blog.api.dto.tag;

import java.time.Instant;

public record TagListItem(Long id, String name, String slug, Instant createdAt, Instant updatedAt, long postCount) {}
