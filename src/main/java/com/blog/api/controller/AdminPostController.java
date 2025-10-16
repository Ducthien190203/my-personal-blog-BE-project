package com.blog.api.controller;

import com.blog.api.dto.ApiResponse;
import com.blog.api.dto.PagedResponse;
import com.blog.api.dto.post.PostListItem;
import com.blog.api.dto.post.PostRequest;
import com.blog.api.dto.post.PostResponse;
import com.blog.api.service.interfaces.PostService;
import com.blog.api.util.ResponseUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/posts")
@RequiredArgsConstructor
public class AdminPostController {

    private final PostService postService;

    @PostMapping
    public ResponseEntity<ApiResponse<PostResponse>> create(@Valid @RequestBody PostRequest request) {
        return ResponseUtil.ok(postService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PostResponse>> update(@PathVariable Long id, @Valid @RequestBody PostRequest request) {
        return ResponseUtil.ok(postService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> softDelete(@PathVariable Long id) {
        postService.softDelete(id);
        return ResponseUtil.noContent("Post moved to trash");
    }

    @DeleteMapping("/{id}/permanent")
    public ResponseEntity<ApiResponse<Void>> deletePermanently(@PathVariable Long id) {
        postService.deletePermanently(id);
        return ResponseUtil.noContent("Post permanently deleted");
    }

    @PostMapping("/{id}/restore")
    public ResponseEntity<ApiResponse<PostResponse>> restore(@PathVariable Long id) {
        return ResponseUtil.ok(postService.restore(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PostResponse>> getById(@PathVariable Long id) {
        return ResponseUtil.ok(postService.getById(id));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<PostListItem>>> getAll(
            @PageableDefault(size = 10)
            @SortDefault(sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseUtil.paged(postService.getAll(pageable));
    }
}
