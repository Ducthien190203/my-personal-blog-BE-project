package com.blog.api.controller;

import com.blog.api.dto.ApiResponse;
import com.blog.api.util.ResponseUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminProbeController {

    @GetMapping("/secure-check")
    public ResponseEntity<ApiResponse<Void>> secureCheck() {
        return ResponseUtil.noContent("Authentication verified");
    }
}
