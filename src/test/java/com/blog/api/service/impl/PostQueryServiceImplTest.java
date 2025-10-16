package com.blog.api.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.blog.api.dto.viewer.post.ViewerPostDetail;
import com.blog.api.dto.viewer.post.ViewerPostListItem;
import com.blog.api.entity.Category;
import com.blog.api.entity.Post;
import com.blog.api.entity.PostStatus;
import com.blog.api.entity.Tag;
import com.blog.api.exception.ResourceNotFoundException;
import com.blog.api.repository.PostRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class PostQueryServiceImplTest {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private PostQueryServiceImpl postQueryService;

    private Post publishedPost;

    @BeforeEach
    void setUp() {
        publishedPost = new Post("Viewer Title", "viewer-slug", "content");
        publishedPost.publish(Instant.parse("2024-01-01T10:00:00Z"));
        publishedPost.setExcerpt("excerpt");
        publishedPost.setCoverImageUrl("https://cdn/cover.png");
        publishedPost.setCreatedAt(Instant.parse("2023-12-31T10:00:00Z"));

        Category category = new Category("Tech", "tech", null);
        category.setId(1L);
        publishedPost.setCategory(category);

        Tag tag = new Tag("Java", "java", null);
        tag.setId(2L);
        publishedPost.getTags().add(tag);
    }

    @Test
    void searchShouldMapResults() {
        Page<Post> page = new PageImpl<>(List.of(publishedPost));
        when(postRepository.searchPublished(
                        eq(PostStatus.PUBLISHED),
                        eq("java"),
                        eq("tech"),
                        eq("spring"),
                        any(PageRequest.class)))
                .thenReturn(page);

        Page<ViewerPostListItem> response = postQueryService.search("java", "tech", "spring", PageRequest.of(0, 10));

        assertThat(response.getTotalElements()).isEqualTo(1);
        ViewerPostListItem item = response.getContent().get(0);
        assertThat(item.slug()).isEqualTo("viewer-slug");
        assertThat(item.category().name()).isEqualTo("Tech");
        assertThat(item.tags()).extracting(ViewerPostListItem.TagSummary::name).containsExactly("Java");
    }

    @Test
    void getBySlugShouldReturnDetail() {
        when(postRepository.findBySlugAndStatus("viewer-slug", PostStatus.PUBLISHED)).thenReturn(Optional.of(publishedPost));

        ViewerPostDetail detail = postQueryService.getBySlug("viewer-slug");

        assertThat(detail.slug()).isEqualTo("viewer-slug");
        assertThat(detail.tags()).hasSize(1);
        assertThat(detail.category().slug()).isEqualTo("tech");
    }

    @Test
    void getBySlugShouldThrowWhenMissing() {
        when(postRepository.findBySlugAndStatus("missing", PostStatus.PUBLISHED)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> postQueryService.getBySlug("missing"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
