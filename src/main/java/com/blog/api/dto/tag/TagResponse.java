package com.blog.api.dto.tag;

import java.time.Instant;

public record TagResponse(Long id, String name, String slug, String description, Instant createdAt, Instant updatedAt) {}
