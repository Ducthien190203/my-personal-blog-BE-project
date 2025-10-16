package com.blog.api.service.impl;

import com.blog.api.dto.post.PostListItem;
import com.blog.api.dto.post.PostRequest;
import com.blog.api.dto.post.PostResponse;
import com.blog.api.entity.Category;
import com.blog.api.entity.Post;
import com.blog.api.entity.PostStatus;
import com.blog.api.entity.Tag;
import com.blog.api.exception.BadRequestException;
import com.blog.api.exception.ResourceNotFoundException;
import com.blog.api.repository.CategoryRepository;
import com.blog.api.repository.PostRepository;
import com.blog.api.repository.TagRepository;
import com.blog.api.service.interfaces.PostService;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private static final int FEATURED_LIMIT = 3;

    private final PostRepository postRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;

    @Override
    @Transactional
    @CacheEvict(value = {"viewerPosts", "viewerPostDetail", "viewerFeaturedPosts"}, allEntries = true)
    public PostResponse create(PostRequest request) {
        validateSlugUnique(null, request.slug());
        Post post = mapToPostEntity(new Post(request.title(), request.slug(), request.content()), request);
        return mapToResponse(postRepository.save(post));
    }

    @Override
    @Transactional
    @CacheEvict(value = {"viewerPosts", "viewerPostDetail", "viewerFeaturedPosts"}, allEntries = true)
    public PostResponse update(Long id, PostRequest request) {
        Post post = postRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id " + id));
        validateSlugUnique(id, request.slug());
        mapToPostEntity(post, request);
        return mapToResponse(postRepository.save(post));
    }

    @Override
    @Transactional
    @CacheEvict(value = {"viewerPosts", "viewerPostDetail", "viewerFeaturedPosts"}, allEntries = true)
    public void softDelete(Long id) {
        Post post = postRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id " + id));
        post.setPreviousStatus(post.getStatus());
        post.setStatus(PostStatus.DELETED);
        post.setDeletedAt(Instant.now());
        post.setFeatured(false);
        postRepository.save(post);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"viewerPosts", "viewerPostDetail", "viewerFeaturedPosts"}, allEntries = true)
    public void deletePermanently(Long id) {
        postRepository.deleteById(id);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"viewerPosts", "viewerPostDetail", "viewerFeaturedPosts"}, allEntries = true)
    public PostResponse restore(Long id) {
        Post post = postRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id " + id));
        PostStatus previous = post.getPreviousStatus();
        PostStatus targetStatus = (previous != null && previous != PostStatus.DELETED)
                ? previous
                : (post.getPublishedAt() != null ? PostStatus.PUBLISHED : PostStatus.DRAFT);
        post.setStatus(targetStatus);
        post.setDeletedAt(null);
        post.setPreviousStatus(null);
        return mapToResponse(postRepository.save(post));
    }

    @Override
    @Transactional(readOnly = true)
    public PostResponse getById(Long id) {
        Post post = postRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id " + id));
        return mapToResponse(post);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PostListItem> getAll(Pageable pageable) {
        Page<Post> posts = postRepository.findAll(pageable);
        return new PageImpl<>(
                posts.stream()
                        .map(post -> new PostListItem(
                                post.getId(),
                                post.getTitle(),
                                post.getSlug(),
                                post.getStatus().name(),
                                post.isFeatured(),
                                post.getCategory() != null ? post.getCategory().getName() : null,
                                post.getPublishedAt(),
                                post.getCreatedAt()))
                        .collect(Collectors.toList()),
                pageable,
                posts.getTotalElements());
    }

    private Post mapToPostEntity(Post post, PostRequest request) {
        post.setTitle(request.title());
        post.setSlug(request.slug());
        post.setExcerpt(request.excerpt());
        post.setContent(request.content());
        PostStatus newStatus = parseStatus(request.status());
        post.setStatus(newStatus);
        post.setCoverImageUrl(request.coverImageUrl());

        boolean wantsFeatured = Boolean.TRUE.equals(request.featured());
        if (newStatus == PostStatus.PUBLISHED && wantsFeatured) {
            long count = postRepository.countFeaturedByStatusExcludingId(PostStatus.PUBLISHED, post.getId());
            if (count >= FEATURED_LIMIT) {
                throw new BadRequestException("Featured post limit reached (" + FEATURED_LIMIT + ").");
            }
            post.setFeatured(true);
        } else {
            post.setFeatured(false);
        }

        if (newStatus == PostStatus.PUBLISHED) {
            if (post.getPublishedAt() == null) {
                post.setPublishedAt(Instant.now());
            }
        } else {
            post.setPublishedAt(null);
        }

        if (request.categoryId() != null) {
            Category category = categoryRepository
                    .findById(request.categoryId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Category not found with id " + request.categoryId()));
            post.setCategory(category);
        } else {
            post.setCategory(null);
        }

        Set<Tag> tags = new HashSet<>();
        if (request.tagIds() != null && !request.tagIds().isEmpty()) {
            for (Long tagId : request.tagIds()) {
                Tag tag = tagRepository
                        .findById(tagId)
                        .orElseThrow(() -> new ResourceNotFoundException("Tag not found with id " + tagId));
                tags.add(tag);
            }
        }
        post.setTags(tags);

        return post;
    }

    private void validateSlugUnique(Long postId, String slug) {
        postRepository
                .findBySlug(slug)
                .filter(existing -> postId == null || !existing.getId().equals(postId))
                .ifPresent(existing -> {
                    throw new BadRequestException("Slug already in use: " + slug);
                });
    }

    private PostResponse mapToResponse(Post post) {
        PostResponse.CategorySummary categorySummary = null;
        if (post.getCategory() != null) {
            categorySummary = new PostResponse.CategorySummary(
                    post.getCategory().getId(), post.getCategory().getName(), post.getCategory().getSlug());
        }

        Set<PostResponse.TagSummary> tagSummaries = post.getTags().stream()
                .map(tag -> new PostResponse.TagSummary(tag.getId(), tag.getName(), tag.getSlug()))
                .collect(Collectors.toSet());

        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getSlug(),
                post.getExcerpt(),
                post.getContent(),
                post.getStatus().name(),
                post.isFeatured(),
                post.getCoverImageUrl(),
                post.getPublishedAt(),
                post.getCreatedAt(),
                post.getUpdatedAt(),
                categorySummary,
                tagSummaries);
    }

    private PostStatus parseStatus(String status) {
        try {
            return PostStatus.valueOf(status.toUpperCase());
        } catch (Exception ex) {
            throw new BadRequestException("Invalid post status: " + status);
        }
    }
}
