package com.blog.api.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PostServiceImplTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private TagRepository tagRepository;

    @InjectMocks
    private PostServiceImpl postService;

    private Category category;
    private Tag tag;

    @BeforeEach
    void setUp() {
        category = new Category("Tech", "tech", "Technology");
        category.setId(1L);
        tag = new Tag("Java", "java", "Java articles");
        tag.setId(10L);
    }

    @Test
    void createShouldPersistPostAndReturnResponse() {
        PostRequest request = new PostRequest(
                "Spring Tips",
                "spring-tips",
                "Short intro",
                "Full content for estimating read time",
                "PUBLISHED",
                category.getId(),
                Set.of(tag.getId()),
                "https://cdn/img.png",
                true);

        when(postRepository.findBySlug(request.slug())).thenReturn(Optional.empty());
        when(categoryRepository.findById(category.getId())).thenReturn(Optional.of(category));
        when(tagRepository.findById(tag.getId())).thenReturn(Optional.of(tag));
        when(postRepository.countFeaturedByStatusExcludingId(PostStatus.PUBLISHED, null)).thenReturn(0L);
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> {
            Post toSave = invocation.getArgument(0);
            toSave.setId(100L);
            return toSave;
        });

        PostResponse response = postService.create(request);

        assertThat(response.id()).isEqualTo(100L);
        assertThat(response.status()).isEqualTo(PostStatus.PUBLISHED.name());
        assertThat(response.category()).isNotNull();
        assertThat(response.tags()).hasSize(1);
        assertThat(response.publishedAt()).isNotNull();
        assertThat(response.featured()).isTrue();

        verify(postRepository).save(any(Post.class));
    }

    @Test
    void createShouldThrowWhenStatusInvalid() {
        PostRequest request = new PostRequest(
                "Title",
                "slug",
                null,
                "content",
                "INVALID",
                null,
                null,
                null,
                null);

        when(postRepository.findBySlug(request.slug())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> postService.create(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Invalid post status");
    }

    @Test
    void updateShouldReuseExistingSlug() {
        Long postId = 5L;
        Post existing = new Post("Old title", "existing-slug", "content");
        existing.setId(postId);
        existing.setStatus(PostStatus.DRAFT);

        PostRequest request = new PostRequest(
                "Updated",
                "existing-slug",
                null,
                "content updated for read time",
                "DRAFT",
                null,
                null,
                null,
                null);

        when(postRepository.findById(postId)).thenReturn(Optional.of(existing));
        when(postRepository.save(existing)).thenReturn(existing);
        when(postRepository.save(existing)).thenReturn(existing);
        when(postRepository.findBySlug(request.slug())).thenReturn(Optional.of(existing));
        when(postRepository.save(existing)).thenReturn(existing);

        PostResponse response = postService.update(postId, request);

        assertThat(response.slug()).isEqualTo("existing-slug");
        assertThat(response.featured()).isFalse();
        verify(postRepository).save(existing);
    }

    @Test
    void softDeleteShouldUpdateStatus() {
        Long postId = 2L;
        Post existing = new Post("some", "slug", "content");
        existing.setId(postId);
        existing.setStatus(PostStatus.PUBLISHED);
        existing.setFeatured(true);

        when(postRepository.findById(postId)).thenReturn(Optional.of(existing));
        when(postRepository.save(existing)).thenReturn(existing);

        postService.softDelete(postId);

        verify(postRepository).save(existing);
        assertThat(existing.getStatus()).isEqualTo(PostStatus.DELETED);
        assertThat(existing.getDeletedAt()).isNotNull();
        assertThat(existing.isFeatured()).isFalse();
        assertThat(existing.getPreviousStatus()).isEqualTo(PostStatus.PUBLISHED);
    }

    @Test
    void actionsShouldThrowWhenNotFound() {
        when(postRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> postService.softDelete(999L))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> postService.restore(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void restoreShouldUsePreviousStatusWhenAvailable() {
        Long postId = 30L;
        Post existing = new Post("title", "slug", "content");
        existing.setId(postId);
        existing.setStatus(PostStatus.DELETED);
        existing.setDeletedAt(Instant.now());
        existing.setPreviousStatus(PostStatus.PUBLISHED);
        existing.setPublishedAt(Instant.now());

        when(postRepository.findById(postId)).thenReturn(Optional.of(existing));
        when(postRepository.save(existing)).thenReturn(existing);

        PostResponse response = postService.restore(postId);

        assertThat(existing.getStatus()).isEqualTo(PostStatus.PUBLISHED);
        assertThat(existing.getDeletedAt()).isNull();
        assertThat(existing.getPreviousStatus()).isNull();
        assertThat(response.status()).isEqualTo(PostStatus.PUBLISHED.name());
        assertThat(response.slug()).isEqualTo(existing.getSlug());
        verify(postRepository).save(existing);
    }

    @Test
    void restoreShouldReturnToDraftWhenNeverPublished() {
        Long postId = 31L;
        Post existing = new Post("title", "slug", "content");
        existing.setId(postId);
        existing.setStatus(PostStatus.DELETED);
        existing.setDeletedAt(Instant.now());
        existing.setPublishedAt(null);

        when(postRepository.findById(postId)).thenReturn(Optional.of(existing));
        when(postRepository.save(existing)).thenReturn(existing);

        PostResponse response = postService.restore(postId);

        assertThat(existing.getStatus()).isEqualTo(PostStatus.DRAFT);
        assertThat(existing.getDeletedAt()).isNull();
        assertThat(existing.getPreviousStatus()).isNull();
        assertThat(response.status()).isEqualTo(PostStatus.DRAFT.name());
        assertThat(response.slug()).isEqualTo(existing.getSlug());
        verify(postRepository).save(existing);
    }

    @Test
    void createShouldFailWhenFeaturedLimitReached() {
        PostRequest request = new PostRequest(
                "Spring Tips",
                "spring-tips",
                null,
                "Full content",
                "PUBLISHED",
                null,
                null,
                null,
                true);

        when(postRepository.findBySlug(request.slug())).thenReturn(Optional.empty());
        when(postRepository.countFeaturedByStatusExcludingId(PostStatus.PUBLISHED, null))
                .thenReturn(3L);

        assertThatThrownBy(() -> postService.create(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Featured post limit reached");
    }

    @Test
    void updateShouldAllowKeepingFeaturedWhenWithinLimit() {
        Long postId = 20L;
        Post existing = new Post("Title", "slug", "content");
        existing.setId(postId);
        existing.setStatus(PostStatus.PUBLISHED);
        existing.setFeatured(true);
        existing.setPublishedAt(Instant.now());

        PostRequest request = new PostRequest(
                "Title",
                "slug",
                null,
                "content updated",
                "PUBLISHED",
                null,
                null,
                null,
                true);

        when(postRepository.findById(postId)).thenReturn(Optional.of(existing));
        when(postRepository.findBySlug(request.slug())).thenReturn(Optional.of(existing));
        when(postRepository.countFeaturedByStatusExcludingId(PostStatus.PUBLISHED, postId)).thenReturn(2L);
        when(postRepository.save(existing)).thenReturn(existing);

        PostResponse response = postService.update(postId, request);

        assertThat(response.featured()).isTrue();
        verify(postRepository).save(existing);
    }
}
