package com.blog.api.dto.settings;

public record SiteSettingsPublicResponse(
        String blogTitle,
        String blogDescription,
        String authorName,
        String email,
        String twitter,
        String github,
        String linkedin) {}
