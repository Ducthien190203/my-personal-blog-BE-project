package com.blog.api.dto.dashboard;

import java.time.Instant;
import java.util.List;

public record DashboardSummaryResponse(
        Stats stats,
        List<RecentActivity> recentActivities,
        List<TopPost> topPosts) {

    public record Stats(
            long totalPosts,
            long publishedPosts,
            long draftPosts,
            long archivedPosts,
            long totalViews) {}

    public record RecentActivity(
            Long postId,
            String title,
            String status,
            String activity,
            Instant occurredAt) {}

    public record TopPost(
            Long postId,
            String title,
            long viewCount,
            Instant publishedAt) {}
}
