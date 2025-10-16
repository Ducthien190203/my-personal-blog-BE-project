package com.blog.api.controller;

import com.blog.api.dto.ApiResponse;
import com.blog.api.dto.viewer.tag.ViewerTagResponse;
import com.blog.api.service.interfaces.TagQueryService;
import com.blog.api.util.ResponseUtil;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/viewer/tags")
@RequiredArgsConstructor
public class ViewerTagController {

    private final TagQueryService tagQueryService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ViewerTagResponse>>> getTags() {
        return ResponseUtil.ok(tagQueryService.getAllWithPublishedCount());
    }
}
