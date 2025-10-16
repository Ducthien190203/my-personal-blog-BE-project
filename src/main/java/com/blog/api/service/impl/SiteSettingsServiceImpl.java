package com.blog.api.service.impl;

import com.blog.api.dto.settings.PublicSecuritySettingsResponse;
import com.blog.api.dto.settings.SiteSettingsPublicResponse;
import com.blog.api.dto.settings.SiteSettingsRequest;
import com.blog.api.dto.settings.SiteSettingsResponse;
import com.blog.api.entity.SiteSettings;
import com.blog.api.exception.ResourceNotFoundException;
import com.blog.api.repository.SiteSettingsRepository;
import com.blog.api.service.interfaces.SiteSettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SiteSettingsServiceImpl implements SiteSettingsService {

    private final SiteSettingsRepository siteSettingsRepository;

    @Override
    @Transactional
    public SiteSettingsResponse getAdminSettings() {
        SiteSettings settings = siteSettingsRepository
                .findTopByOrderByUpdatedAtDesc()
                .orElseGet(() -> {
                    SiteSettings newSettings = SiteSettings.create();
                    return siteSettingsRepository.save(newSettings);
                });
        return mapToResponse(settings);
    }

    @Override
    @Transactional
    @CacheEvict(value = "viewerSettings", allEntries = true)
    public SiteSettingsResponse updateSettings(SiteSettingsRequest request) {
        SiteSettings settings = siteSettingsRepository
                .findTopByOrderByUpdatedAtDesc()
                .orElseGet(SiteSettings::create);

        // Only update security-related fields
        if (request.loginEndpoint() != null && !request.loginEndpoint().isBlank()) {
            settings.setLoginEndpoint(request.loginEndpoint());
        } else if (settings.getLoginEndpoint() == null) {
            settings.setLoginEndpoint("/admin/login");
        }
        
        if (request.loginSecret() != null) {
            settings.setLoginSecret(request.loginSecret());
        }

        return mapToResponse(siteSettingsRepository.save(settings));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "viewerSettings")
    public SiteSettingsPublicResponse getPublicSettings() {
        SiteSettings settings = siteSettingsRepository
                .findTopByOrderByUpdatedAtDesc()
                .orElseThrow(() -> new ResourceNotFoundException("Site settings not found"));
        // This response DTO is different and remains unchanged
        return new SiteSettingsPublicResponse(
                settings.getSiteTitle(),
                settings.getSiteSubtitle(),
                settings.getAuthorName(),
                settings.getContactEmail(),
                settings.getTwitterLink(),
                settings.getGithubLink(),
                settings.getLinkedinLink());
    }

    @Override
    @Transactional(readOnly = true)
    public PublicSecuritySettingsResponse getPublicSecuritySettings() {
        SiteSettings settings = siteSettingsRepository
                .findTopByOrderByUpdatedAtDesc()
                .orElseGet(SiteSettings::create); // Create if not found
        return PublicSecuritySettingsResponse.builder()
                .loginEndpoint(settings.getLoginEndpoint())
                .secretCode(settings.getLoginSecret())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public SiteSettings getSiteSettingsEntity() {
        return siteSettingsRepository
                .findTopByOrderByUpdatedAtDesc()
                .orElseThrow(() -> new ResourceNotFoundException("Site settings not found"));
    }

    private SiteSettingsResponse mapToResponse(SiteSettings settings) {
        // Maps to the new, simplified SiteSettingsResponse
        return new SiteSettingsResponse(
                settings.getLoginEndpoint(),
                settings.getLoginSecret()
        );
    }
}
