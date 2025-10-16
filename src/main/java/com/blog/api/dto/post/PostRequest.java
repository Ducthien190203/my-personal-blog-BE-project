package com.blog.api.dto.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record PostRequest(
        @NotBlank(message = "Title is required")
                @Size(max = 200, message = "Title must not exceed 200 characters")
                String title,
        @NotBlank(message = "Slug is required")
                @Size(max = 200, message = "Slug must not exceed 200 characters")
                String slug,
        @Size(max = 500, message = "Excerpt must not exceed 500 characters")
                String excerpt,
        @NotBlank(message = "Content is required")
                String content,
        @NotNull(message = "Status is required")
                String status,
        Long categoryId,
        Set<Long> tagIds,
        String coverImageUrl,
        Boolean featured) {}
