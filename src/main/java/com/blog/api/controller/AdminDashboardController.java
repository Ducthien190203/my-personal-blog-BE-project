package com.blog.api.controller;

import com.blog.api.dto.ApiResponse;
import com.blog.api.dto.dashboard.DashboardSummaryResponse;
import com.blog.api.service.interfaces.AdminDashboardService;
import com.blog.api.util.ResponseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> getSummary() {
        return ResponseUtil.ok(adminDashboardService.getSummary());
    }
}
