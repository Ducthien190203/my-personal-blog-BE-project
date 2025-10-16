package com.blog.api.controller;

import com.blog.api.dto.ApiResponse;
import com.blog.api.dto.viewer.category.ViewerCategoryResponse;
import com.blog.api.service.interfaces.CategoryQueryService;
import com.blog.api.util.ResponseUtil;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/viewer/categories")
@RequiredArgsConstructor
public class ViewerCategoryController {

    private final CategoryQueryService categoryQueryService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ViewerCategoryResponse>>> getCategories() {
        return ResponseUtil.ok(categoryQueryService.getAllWithPublishedCount());
    }
}
