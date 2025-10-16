package com.blog.api.service.interfaces;

import com.blog.api.entity.SiteSettings;
import com.blog.api.dto.settings.PublicSecuritySettingsResponse;
import com.blog.api.dto.settings.SiteSettingsPublicResponse;
import com.blog.api.dto.settings.SiteSettingsRequest;
import com.blog.api.dto.settings.SiteSettingsResponse;

public interface SiteSettingsService {

    SiteSettingsResponse getAdminSettings();

    SiteSettingsResponse updateSettings(SiteSettingsRequest request);

    SiteSettingsPublicResponse getPublicSettings();

    PublicSecuritySettingsResponse getPublicSecuritySettings();

    SiteSettings getSiteSettingsEntity();
}
