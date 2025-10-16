package com.blog.api.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.blog.api.dto.dashboard.DashboardSummaryResponse;
import com.blog.api.entity.Post;
import com.blog.api.entity.PostStatus;
import com.blog.api.repository.PostRepository;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AdminDashboardServiceImplTest {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private AdminDashboardServiceImpl adminDashboardService;

    @Test
    void getSummaryShouldAggregateStatsAndLists() {
        // Arrange
        when(postRepository.countByStatus(PostStatus.PUBLISHED)).thenReturn(4L);
        when(postRepository.countByStatus(PostStatus.DRAFT)).thenReturn(2L);
        when(postRepository.countByStatus(PostStatus.ARCHIVED)).thenReturn(1L);
        when(postRepository.sumViewCountExcludingStatus(PostStatus.DELETED)).thenReturn(1234L);

        Post topPost = new Post("Top Post", "top-post", "content");
        topPost.setId(10L);
        topPost.setStatus(PostStatus.PUBLISHED);
        topPost.setViewCount(9000L);
        topPost.setPublishedAt(Instant.parse("2024-01-01T00:00:00Z"));

        Post recent = new Post("Recent Draft", "recent-draft", "content");
        recent.setId(20L);
        recent.setStatus(PostStatus.DRAFT);
        recent.setUpdatedAt(Instant.parse("2024-01-02T12:00:00Z"));

        when(postRepository.findTop5ByStatusOrderByViewCountDesc(PostStatus.PUBLISHED))
                .thenReturn(List.of(topPost));
        when(postRepository.findTop10ByStatusNotOrderByUpdatedAtDesc(PostStatus.DELETED))
                .thenReturn(List.of(recent));

        // Act
        DashboardSummaryResponse summary = adminDashboardService.getSummary();

        // Assert
        assertThat(summary.stats().totalPosts()).isEqualTo(7);
        assertThat(summary.stats().publishedPosts()).isEqualTo(4);
        assertThat(summary.stats().draftPosts()).isEqualTo(2);
        assertThat(summary.stats().archivedPosts()).isEqualTo(1);
        assertThat(summary.stats().totalViews()).isEqualTo(1234);

        assertThat(summary.topPosts()).hasSize(1);
        assertThat(summary.topPosts().get(0).title()).isEqualTo("Top Post");

        assertThat(summary.recentActivities()).hasSize(1);
        DashboardSummaryResponse.RecentActivity activity = summary.recentActivities().get(0);
        assertThat(activity.title()).isEqualTo("Recent Draft");
        assertThat(activity.activity()).isEqualTo("Draft saved");
        assertThat(activity.status()).isEqualTo(PostStatus.DRAFT.name());
    }
}
