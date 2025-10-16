package com.blog.api.controller;

import com.blog.api.dto.ApiResponse;
import com.blog.api.dto.PagedResponse;
import com.blog.api.dto.tag.TagListItem;
import com.blog.api.dto.tag.TagRequest;
import com.blog.api.dto.tag.TagResponse;
import com.blog.api.service.interfaces.TagService;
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
@RequestMapping("/api/admin/tags")
@RequiredArgsConstructor
public class AdminTagController {

    private final TagService tagService;

    @PostMapping
    public ResponseEntity<ApiResponse<TagResponse>> create(@Valid @RequestBody TagRequest request) {
        return ResponseUtil.ok(tagService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TagResponse>> update(@PathVariable Long id, @Valid @RequestBody TagRequest request) {
        return ResponseUtil.ok(tagService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        tagService.delete(id);
        return ResponseUtil.noContent("Tag removed successfully");
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TagResponse>> getById(@PathVariable Long id) {
        return ResponseUtil.ok(tagService.getById(id));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<TagListItem>>> getAll(
            @PageableDefault(size = 10)
            @SortDefault(sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseUtil.paged(tagService.getAll(pageable));
    }
}
