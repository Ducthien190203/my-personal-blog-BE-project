package com.blog.api.dto;

import java.util.List;
import org.springframework.data.domain.Page;

/**
 * Generic pagination payload that exposes content and key metadata required by the frontend.
 */
public record PagedResponse<T>(
        List<T> content,
        long totalElements,
        int totalPages,
        int number,
        int size,
        boolean first,
        boolean last,
        long numberOfElements,
        boolean empty) {

    public static <T> PagedResponse<T> from(Page<T> page) {
        return new PagedResponse<>(
                page.getContent(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber(),
                page.getSize(),
                page.isFirst(),
                page.isLast(),
                page.getNumberOfElements(),
                page.isEmpty());
    }
}
