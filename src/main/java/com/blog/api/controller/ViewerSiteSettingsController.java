package com.blog.api.controller;

import com.blog.api.dto.ApiResponse;
import com.blog.api.dto.settings.SiteSettingsPublicResponse;
import com.blog.api.service.interfaces.SiteSettingsService;
import com.blog.api.util.ResponseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/viewer/settings", "/api/settings"})
@RequiredArgsConstructor
public class ViewerSiteSettingsController {

    private final SiteSettingsService siteSettingsService;

    @GetMapping
    public ResponseEntity<ApiResponse<SiteSettingsPublicResponse>> getSettings() {
        return ResponseUtil.ok(siteSettingsService.getPublicSettings());
    }
}
