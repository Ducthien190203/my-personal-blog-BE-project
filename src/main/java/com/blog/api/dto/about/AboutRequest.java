package com.blog.api.dto.about;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record AboutRequest(
        @NotBlank(message = "Full name is required")
                @Size(max = 255, message = "Full name must not exceed 255 characters")
                String fullName,
        @Size(max = 255, message = "Headline must not exceed 255 characters")
                String headline,
        @NotBlank(message = "Bio is required")
                String bio,
        @NotBlank(message = "Avatar URL is required")
                String avatarUrl,
        String heroImageUrl,
        @Size(max = 255, message = "SEO description must not exceed 255 characters")
                String seoDescription,
        @Size(max = 255, message = "Email link must not exceed 255 characters")
                String emailLink,
        String githubLink,
        String facebookLink,
        String youtubeLink,
        @Valid List<EducationItem> education,
        @Valid List<ExperienceItem> experience,
        List<String> interests,
        List<String> techStack,
        List<String> funFacts) {

    public AboutRequest {
        education = education != null ? education : List.of();
        experience = experience != null ? experience : List.of();
        interests = sanitiseList(interests);
        techStack = sanitiseList(techStack);
        funFacts = sanitiseList(funFacts);
    }

    private static List<String> sanitiseList(List<String> values) {
        if (values == null) {
            return List.of();
        }
        return values.stream()
                .map(value -> value == null ? "" : value.trim())
                .filter(value -> !value.isEmpty())
                .distinct()
                .toList();
    }

    public record EducationItem(
            @NotBlank(message = "Institution is required")
                    String institution,
            @NotBlank(message = "Degree is required")
                    String degree,
            String description,
            @NotBlank(message = "Start date is required")
                    String startDate,
            String endDate) {}

    public record ExperienceItem(
            @NotBlank(message = "Title is required")
                    String title,
            @NotBlank(message = "Company is required")
                    String company,
            String description,
            @NotBlank(message = "Start date is required")
                    String startDate,
            String endDate) {}
}
