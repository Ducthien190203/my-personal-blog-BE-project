package com.blog.api.service.impl;

import com.blog.api.dto.about.AboutRequest;
import com.blog.api.dto.about.AboutResponse;
import com.blog.api.entity.About;
import com.blog.api.entity.AboutEducation;
import com.blog.api.entity.AboutExperience;
import com.blog.api.entity.AboutFunFact;
import com.blog.api.entity.AboutInterest;
import com.blog.api.entity.AboutTechStack;
import com.blog.api.exception.BadRequestException;
import com.blog.api.exception.ResourceNotFoundException;
import com.blog.api.repository.AboutRepository;
import com.blog.api.service.interfaces.AboutService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AboutServiceImpl implements AboutService {

    private final AboutRepository aboutRepository;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "viewerAbout")
    public AboutResponse getAbout() {
        About about = aboutRepository
                .findTopByOrderByUpdatedAtDesc()
                .orElseThrow(() -> new ResourceNotFoundException("About information not found"));
        return mapToResponse(about);
    }

    @Override
    @Transactional
    @CacheEvict(value = "viewerAbout", allEntries = true)
    public AboutResponse updateAbout(AboutRequest request) {
        About about = aboutRepository
                .findTopByOrderByUpdatedAtDesc()
                .orElseGet(() -> new About(
                        request.fullName(),
                        request.bio(),
                        request.avatarUrl(),
                        request.heroImageUrl(),
                        request.seoDescription()));

        about.setFullName(request.fullName());
        about.setHeadline(request.headline());
        about.setBio(request.bio());
        about.setAvatarUrl(request.avatarUrl());
        about.setHeroImageUrl(request.heroImageUrl());
        about.setSeoDescription(request.seoDescription());
        about.setEmailLink(request.emailLink());
        about.setGithubLink(request.githubLink());
        about.setFacebookLink(request.facebookLink());
        about.setYoutubeLink(request.youtubeLink());

        applyEducation(request.education(), about);
        applyExperience(request.experience(), about);
        applyInterests(request.interests(), about);
        applyTechStack(request.techStack(), about);
        applyFunFacts(request.funFacts(), about);

        return mapToResponse(aboutRepository.save(about));
    }

    private AboutResponse mapToResponse(About about) {
        return new AboutResponse(
                about.getId(),
                about.getFullName(),
                about.getHeadline(),
                about.getBio(),
                about.getAvatarUrl(),
                about.getHeroImageUrl(),
                about.getSeoDescription(),
                about.getEmailLink(),
                about.getGithubLink(),
                about.getFacebookLink(),
                about.getYoutubeLink(),
                about.getUpdatedAt(),
                about.getEducation().stream()
                        .map(item -> new AboutResponse.EducationItem(
                                item.getId(),
                                item.getInstitution(),
                                item.getDegree(),
                                item.getDescription(),
                                formatDate(item.getStartDate()),
                                formatDate(item.getEndDate())))
                        .collect(Collectors.toList()),
                about.getExperience().stream()
                        .map(item -> new AboutResponse.ExperienceItem(
                                item.getId(),
                                item.getTitle(),
                                item.getCompany(),
                                item.getDescription(),
                                formatDate(item.getStartDate()),
                                formatDate(item.getEndDate())))
                        .collect(Collectors.toList()),
                about.getInterests().stream().map(AboutInterest::getName).collect(Collectors.toList()),
                about.getTechStack().stream().map(AboutTechStack::getName).collect(Collectors.toList()),
                about.getFunFacts().stream().map(AboutFunFact::getFact).collect(Collectors.toList()));
    }

    private void applyEducation(List<AboutRequest.EducationItem> items, About about) {
        about.getEducation().clear();
        List<AboutEducation> education = new ArrayList<>();
        int order = 0;
        for (AboutRequest.EducationItem item : items) {
            LocalDate start = parseDate(item.startDate(), "education startDate");
            LocalDate end = parseOptionalDate(item.endDate(), "education endDate");
            validateDateOrder(start, end, "education");
            education.add(new AboutEducation(about, item.institution(), item.degree(), item.description(), start, end, order++));
        }
        about.getEducation().addAll(education);
    }

    private void applyExperience(List<AboutRequest.ExperienceItem> items, About about) {
        about.getExperience().clear();
        List<AboutExperience> experience = new ArrayList<>();
        int order = 0;
        for (AboutRequest.ExperienceItem item : items) {
            LocalDate start = parseDate(item.startDate(), "experience startDate");
            LocalDate end = parseOptionalDate(item.endDate(), "experience endDate");
            validateDateOrder(start, end, "experience");
            experience.add(new AboutExperience(about, item.title(), item.company(), item.description(), start, end, order++));
        }
        about.getExperience().addAll(experience);
    }

    private void applyInterests(List<String> interests, About about) {
        about.getInterests().clear();
        int order = 0;
        for (String interest : interests) {
            about.getInterests().add(new AboutInterest(about, interest, order++));
        }
    }

    private void applyTechStack(List<String> techStack, About about) {
        about.getTechStack().clear();
        int order = 0;
        for (String tech : techStack) {
            about.getTechStack().add(new AboutTechStack(about, tech, order++));
        }
    }

    private void applyFunFacts(List<String> funFacts, About about) {
        about.getFunFacts().clear();
        int order = 0;
        for (String fact : funFacts) {
            about.getFunFacts().add(new AboutFunFact(about, fact, order++));
        }
    }

    private LocalDate parseDate(String date, String field) {
        try {
            return LocalDate.parse(date);
        } catch (Exception ex) {
            throw new BadRequestException("Invalid date format for " + field + ". Expected yyyy-MM-dd");
        }
    }

    private LocalDate parseOptionalDate(String date, String field) {
        if (date == null || date.isBlank()) {
            return null;
        }
        return parseDate(date, field);
    }

    private void validateDateOrder(LocalDate start, LocalDate end, String type) {
        if (end != null && end.isBefore(start)) {
            throw new BadRequestException("End date must be after start date for " + type);
        }
    }

    private String formatDate(LocalDate date) {
        return date != null ? date.toString() : null;
    }
}
