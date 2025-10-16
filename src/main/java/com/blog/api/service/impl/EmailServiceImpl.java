package com.blog.api.service.impl;

import com.blog.api.service.interfaces.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Override
    public void sendPasswordResetEmail(String to, String token) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Password Reset Request");
        // In a real application, this URL would point to your frontend's reset password page
        // and include the token as a query parameter.
        String resetUrl = "http://localhost:5173/reset-password?token=" + token;
        message.setText("To reset your password, click the link below:\n" + resetUrl);

        try {
            mailSender.send(message);
            log.info("Password reset email sent to {}", to);
        } catch (Exception e) {
            log.error("Failed to send password reset email to {}: {}", to, e.getMessage());
            // Depending on requirements, you might rethrow or handle more gracefully
        }
    }
}
