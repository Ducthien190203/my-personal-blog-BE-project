package com.blog.api.service.impl;

import com.blog.api.dto.dashboard.DashboardSummaryResponse;
import com.blog.api.dto.dashboard.DashboardSummaryResponse.RecentActivity;
import com.blog.api.dto.dashboard.DashboardSummaryResponse.Stats;
import com.blog.api.dto.dashboard.DashboardSummaryResponse.TopPost;
import com.blog.api.entity.Post;
import com.blog.api.entity.PostStatus;
import com.blog.api.repository.PostRepository;
import com.blog.api.service.interfaces.AdminDashboardService;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private final PostRepository postRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary() {
        long publishedPosts = postRepository.countByStatus(PostStatus.PUBLISHED);
        long draftPosts = postRepository.countByStatus(PostStatus.DRAFT);
        long archivedPosts = postRepository.countByStatus(PostStatus.ARCHIVED);

        long totalPosts = publishedPosts + draftPosts + archivedPosts;
        long totalViews = postRepository.sumViewCountExcludingStatus(PostStatus.DELETED);

        List<TopPost> topPosts = postRepository
                .findTop5ByStatusOrderByViewCountDesc(PostStatus.PUBLISHED)
                .stream()
                .map(post -> new TopPost(
                        post.getId(),
                        post.getTitle(),
                        post.getViewCount(),
                        post.getPublishedAt()))
                .toList();

        List<RecentActivity> recentActivities = postRepository
                .findTop10ByStatusNotOrderByUpdatedAtDesc(PostStatus.DELETED)
                .stream()
                .map(this::mapToRecentActivity)
                .toList();

        Stats stats = new Stats(totalPosts, publishedPosts, draftPosts, archivedPosts, totalViews);

        return new DashboardSummaryResponse(stats, recentActivities, topPosts);
    }

    private RecentActivity mapToRecentActivity(Post post) {
        Instant occurredAt = post.getUpdatedAt() != null ? post.getUpdatedAt() : post.getCreatedAt();
        String activity = switch (post.getStatus()) {
            case PUBLISHED -> "Published";
            case ARCHIVED -> "Archived";
            case DELETED -> "Deleted";
            case DRAFT -> post.getPublishedAt() != null ? "Scheduled" : "Draft saved";
        };
        return new RecentActivity(post.getId(), post.getTitle(), post.getStatus().name(), activity, occurredAt);
    }
}
