package com.blog.api.dto.settings;

// Simplified to only return fields needed by the new Admin Settings UI
public record SiteSettingsResponse(
        String loginEndpoint,
        String loginSecret
) {}