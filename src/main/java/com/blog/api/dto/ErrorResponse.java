package com.blog.api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;

public record ErrorResponse(
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")
                Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<FieldErrorResponse> fieldErrors) {

    public ErrorResponse(
            HttpStatus status,
            String message,
            String path,
            List<FieldErrorResponse> fieldErrors) {
        this(Instant.now(), status.value(), status.getReasonPhrase(), message, path, fieldErrors);
    }

    public ErrorResponse(HttpStatus status, String message, String path) {
        this(Instant.now(), status.value(), status.getReasonPhrase(), message, path, null);
    }

    public record FieldErrorResponse(String field, String message) {}
}
