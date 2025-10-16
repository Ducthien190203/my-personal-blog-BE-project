package com.blog.api.dto.settings;

import lombok.Builder;

@Builder
public record PublicSecuritySettingsResponse(
        String loginEndpoint,
        String secretCode
) {
}
