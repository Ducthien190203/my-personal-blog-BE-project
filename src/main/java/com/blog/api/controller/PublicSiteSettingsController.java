package com.blog.api.controller;

import com.blog.api.dto.ApiResponse;
import com.blog.api.dto.settings.PublicSecuritySettingsResponse;
import com.blog.api.service.interfaces.SiteSettingsService;
import com.blog.api.util.ResponseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicSiteSettingsController {

    private final SiteSettingsService siteSettingsService;

    @GetMapping("/security-info")
    public ResponseEntity<ApiResponse<PublicSecuritySettingsResponse>> getPublicSecurityInfo() {
        return ResponseUtil.ok(siteSettingsService.getPublicSecuritySettings());
    }
}
