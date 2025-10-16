package com.blog.api.dto.settings;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SiteSettingsRequest(
        @Pattern(regexp = "^/.*", message = "loginEndpoint must start with '/'")
        @Size(max = 120, message = "Login endpoint must not exceed 120 characters")
        String loginEndpoint,

        @Size(max = 100, message = "Login secret must not exceed 100 characters")
        String loginSecret
) {}

