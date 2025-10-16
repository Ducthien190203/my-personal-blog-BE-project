package com.blog.api.controller;

import com.blog.api.dto.ApiResponse;
import com.blog.api.dto.viewer.post.ViewerPostDetail;
import com.blog.api.dto.viewer.post.ViewerPostListItem;
import com.blog.api.service.interfaces.PostQueryService;
import com.blog.api.util.ResponseUtil;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/viewer/posts")
@RequiredArgsConstructor
public class ViewerPostController {

    private final PostQueryService postQueryService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<ViewerPostListItem>>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, name = "category") String categorySlug,
            @RequestParam(required = false, name = "tag") String tagSlug,
            Pageable pageable) {
        return ResponseUtil.ok(postQueryService.search(keyword, categorySlug, tagSlug, pageable));
    }

    @GetMapping("/featured")
    public ResponseEntity<ApiResponse<List<ViewerPostListItem>>> featured(
            @RequestParam(name = "limit", defaultValue = "3") int limit) {
        return ResponseUtil.ok(postQueryService.getFeatured(limit));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<ViewerPostDetail>> getBySlug(@PathVariable String slug) {
        return ResponseUtil.ok(postQueryService.getBySlug(slug));
    }

    @PostMapping("/{slug}/view")
    public ResponseEntity<ApiResponse<Void>> incrementView(@PathVariable String slug) {
        postQueryService.incrementViewCount(slug);
        return ResponseUtil.noContent("View count updated.");
    }
}
