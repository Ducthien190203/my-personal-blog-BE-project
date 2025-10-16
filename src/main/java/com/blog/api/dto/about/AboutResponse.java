package com.blog.api.dto.about;

import java.time.Instant;
import java.util.List;

public record AboutResponse(
        Long id,
        String fullName,
        String headline,
        String bio,
        String avatarUrl,
        String heroImageUrl,
        String seoDescription,
        String emailLink,
        String githubLink,
        String facebookLink,
        String youtubeLink,
        Instant updatedAt,
        List<EducationItem> education,
        List<ExperienceItem> experience,
        List<String> interests,
        List<String> techStack,
        List<String> funFacts) {

    public record EducationItem(
            Long id,
            String institution,
            String degree,
            String description,
            String startDate,
            String endDate) {}

    public record ExperienceItem(
            Long id,
            String title,
            String company,
            String description,
            String startDate,
            String endDate) {}
}
