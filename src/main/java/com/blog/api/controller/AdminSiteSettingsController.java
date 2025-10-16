package com.blog.api.controller;

import com.blog.api.dto.ApiResponse;
import com.blog.api.dto.settings.SiteSettingsRequest;
import com.blog.api.dto.settings.SiteSettingsResponse;
import com.blog.api.service.interfaces.SiteSettingsService;
import com.blog.api.util.ResponseUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/settings")
@RequiredArgsConstructor
public class AdminSiteSettingsController {

    private final SiteSettingsService siteSettingsService;

    @GetMapping
    public ResponseEntity<ApiResponse<SiteSettingsResponse>> getSettings() {
        return ResponseUtil.ok(siteSettingsService.getAdminSettings());
    }

    @PutMapping
    public ResponseEntity<ApiResponse<SiteSettingsResponse>> updateSettings(@Valid @RequestBody SiteSettingsRequest request) {
        return ResponseUtil.ok(siteSettingsService.updateSettings(request));
    }
}
