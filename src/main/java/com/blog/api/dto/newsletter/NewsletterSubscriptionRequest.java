package com.blog.api.dto.newsletter;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record NewsletterSubscriptionRequest(
        @NotBlank(message = "Email is required") @Email(message = "Email address is invalid") String email) {}
