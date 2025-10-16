package com.blog.api.dto.tag;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TagRequest(
        @NotBlank(message = "Name is required")
                @Size(max = 120, message = "Name must not exceed 120 characters")
                String name,
        @NotBlank(message = "Slug is required")
                @Size(max = 150, message = "Slug must not exceed 150 characters")
                String slug,
        String description) {}
