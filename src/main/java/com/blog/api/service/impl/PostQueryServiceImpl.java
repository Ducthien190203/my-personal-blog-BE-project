package com.blog.api.service.impl;

import com.blog.api.dto.viewer.post.ViewerPostDetail;
import com.blog.api.dto.viewer.post.ViewerPostListItem;
import com.blog.api.entity.Post;
import com.blog.api.entity.PostStatus;
import com.blog.api.exception.ResourceNotFoundException;
import com.blog.api.repository.PostRepository;
import com.blog.api.service.interfaces.PostQueryService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PostQueryServiceImpl implements PostQueryService {

    private final PostRepository postRepository;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "viewerPosts", key = "T(java.util.Objects).hash(#keyword, #categorySlug, #tagSlug, #pageable.pageNumber, #pageable.pageSize, #pageable.sort)")
    public Page<ViewerPostListItem> search(String keyword, String categorySlug, String tagSlug, Pageable pageable) {
        Page<Post> page = postRepository.searchPublished(PostStatus.PUBLISHED, emptyToNull(keyword), emptyToNull(categorySlug), emptyToNull(tagSlug), pageable);
        return new PageImpl<>(
                page.stream().map(this::mapToListItem).collect(Collectors.toList()),
                pageable,
                page.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "viewerPostDetail", key = "#slug")
    public ViewerPostDetail getBySlug(String slug) {
        Post post = postRepository
                .findBySlugAndStatus(slug, PostStatus.PUBLISHED)
                .orElseThrow(() -> new ResourceNotFoundException("Published post not found for slug " + slug));
        return mapToDetail(post);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "viewerFeaturedPosts", key = "#limit")
    public List<ViewerPostListItem> getFeatured(int limit) {
        int effectiveLimit = limit > 0 ? Math.min(limit, 12) : 3;
        List<Post> featuredPosts =
                postRepository.findFeatured(PostStatus.PUBLISHED, PageRequest.of(0, effectiveLimit));
        return featuredPosts.stream().map(this::mapToListItem).collect(Collectors.toList());
    }

    @Override
    @Async
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "viewerPostDetail", key = "#slug"),
            @CacheEvict(value = "viewerPosts", allEntries = true),
            @CacheEvict(value = "viewerFeaturedPosts", allEntries = true)
    })
    public void incrementViewCount(String slug) {
        postRepository
                .findBySlug(slug)
                .ifPresent(post -> postRepository.incrementViewCount(post.getId()));
    }

    private ViewerPostListItem mapToListItem(Post post) {
        ViewerPostListItem.CategorySummary categorySummary = null;
        if (post.getCategory() != null) {
            categorySummary = new ViewerPostListItem.CategorySummary(post.getCategory().getName(), post.getCategory().getSlug());
        }

        return new ViewerPostListItem(
                post.getTitle(),
                post.getSlug(),
                post.getExcerpt(),
                post.isFeatured(),
                post.getViewCount(),
                post.getCreatedAt(),
                post.getCoverImageUrl(),
                post.getPublishedAt(),
                categorySummary,
                post.getTags().stream()
                        .map(tag -> new ViewerPostListItem.TagSummary(tag.getName(), tag.getSlug()))
                        .collect(Collectors.toSet()));
    }

    private ViewerPostDetail mapToDetail(Post post) {
        ViewerPostDetail.CategorySummary categorySummary = null;
        if (post.getCategory() != null) {
            categorySummary = new ViewerPostDetail.CategorySummary(post.getCategory().getName(), post.getCategory().getSlug());
        }

        return new ViewerPostDetail(
                post.getTitle(),
                post.getSlug(),
                post.getContent(),
                post.getExcerpt(),
                post.isFeatured(),
                post.getViewCount(),
                post.getCreatedAt(),
                post.getPublishedAt(),
                post.getCoverImageUrl(),
                categorySummary,
                post.getTags().stream()
                        .map(tag -> new ViewerPostDetail.TagSummary(tag.getName(), tag.getSlug()))
                        .collect(Collectors.toSet()));
    }

    private String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
