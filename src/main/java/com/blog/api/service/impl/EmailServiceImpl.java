package com.blog.api.service.impl;

import com.blog.api.config.AppProperties;
import com.blog.api.service.interfaces.EmailService;
import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;
import org.thymeleaf.context.Context;
import org.thymeleaf.TemplateEngine;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final AppProperties appProperties;
    private final TemplateEngine templateEngine;

    @Value("${app.email.sendgrid.api-key}")
    private String sendGridApiKey;

    @Value("${app.email.from-address:no-reply@myblog.site}")
    private String fromAddress;

    @Override
    public void sendPasswordResetEmail(String to, String token) {
        if (!StringUtils.hasText(to)) {
            log.warn("Skip sending password reset email: recipient address is empty");
            return;
        }

        if (!StringUtils.hasText(sendGridApiKey)) {
            log.error("SendGrid API key is not configured; abort sending password reset email");
            return;
        }

        String baseUrl =
                StringUtils.hasText(appProperties.getFrontendBaseUrl())
                        ? appProperties.getFrontendBaseUrl()
                        : "http://localhost:5173";

        String resetUrl = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .path("/reset-password")
                .queryParam("token", token)
                .build()
                .toUriString();

        Context context = new Context();
        context.setVariable("resetUrl", resetUrl);

        String htmlContent = templateEngine.process("email/password-reset", context);

        Email from = new Email(fromAddress);
        Email toEmail = new Email(to);
        String subject = "Password Reset Request";
        Content content = new Content("text/html", htmlContent);
        Mail mail = new Mail(from, subject, toEmail, content);

        Request request = new Request();
        try {
            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");
            request.setBody(mail.build());

            SendGrid client = new SendGrid(sendGridApiKey);
            Response response = client.api(request);

            if (response.getStatusCode() >= 200 && response.getStatusCode() < 300) {
                log.info("Password reset email sent to {}", to);
            } else {
                log.error(
                        "Failed to send password reset email to {}. Status: {}, body: {}",
                        to,
                        response.getStatusCode(),
                        response.getBody());
            }
        } catch (IOException e) {
            log.error("Failed to send password reset email to {}: {}", to, e.getMessage());
        }
    }
}
