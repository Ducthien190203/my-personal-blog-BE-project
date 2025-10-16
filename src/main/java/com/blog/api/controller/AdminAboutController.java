package com.blog.api.controller;

import com.blog.api.dto.ApiResponse;
import com.blog.api.dto.about.AboutRequest;
import com.blog.api.dto.about.AboutResponse;
import com.blog.api.service.interfaces.AboutService;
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
@RequestMapping("/api/admin/about")
@RequiredArgsConstructor
public class AdminAboutController {

    private final AboutService aboutService;

    @GetMapping
    public ResponseEntity<ApiResponse<AboutResponse>> getAbout() {
        return ResponseUtil.ok(aboutService.getAbout());
    }

    @PutMapping
    public ResponseEntity<ApiResponse<AboutResponse>> updateAbout(@Valid @RequestBody AboutRequest request) {
        return ResponseUtil.ok(aboutService.updateAbout(request));
    }
}
