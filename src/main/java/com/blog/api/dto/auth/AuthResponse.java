package com.blog.api.dto.auth;

public record AuthResponse(boolean success, String message, String token) {

    public static AuthResponse success(String token) {
        return new AuthResponse(true, "Login successful", token);
    }

    public static AuthResponse failure(String message) {
        return new AuthResponse(false, message, null);
    }
}
