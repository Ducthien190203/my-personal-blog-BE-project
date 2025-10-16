package com.blog.api.service.interfaces;

public interface EmailService {
    void sendPasswordResetEmail(String to, String token);
}
