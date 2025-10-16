package com.blog.api.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.blog.api.dto.about.AboutRequest;
import com.blog.api.dto.about.AboutResponse;
import com.blog.api.entity.About;
import com.blog.api.entity.AboutFunFact;
import com.blog.api.entity.AboutInterest;
import com.blog.api.entity.AboutTechStack;
import com.blog.api.exception.ResourceNotFoundException;
import com.blog.api.repository.AboutRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AboutServiceImplTest {

    @Mock
    private AboutRepository aboutRepository;

    @InjectMocks
    private AboutServiceImpl aboutService;

    private About existing;

    @BeforeEach
    void setUp() {
        existing = new About("Truong Duc Thien", "Bio", "avatar.png", "hero.png", "SEO");
        existing.setHeadline("Full-Stack Developer");
        existing.setEmailLink("mailto:ducthien@example.com");
        existing.setGithubLink("https://github.com/Ducthien190203");
        existing.setFacebookLink("https://facebook.com/ducthien");
        existing.setYoutubeLink("https://youtube.com/@ducthien");
        existing.getInterests().add(new AboutInterest(existing, "Music", 0));
        existing.getTechStack().add(new AboutTechStack(existing, "Java", 0));
        existing.getFunFacts().add(new AboutFunFact(existing, "Coffee keeps me coding", 0));
        existing.setId(1L);
        existing.setUpdatedAt(Instant.now());
    }

    @Test
    void getAboutShouldReturnLatest() {
        when(aboutRepository.findTopByOrderByUpdatedAtDesc()).thenReturn(Optional.of(existing));

        AboutResponse response = aboutService.getAbout();

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.fullName()).isEqualTo("Truong Duc Thien");
        assertThat(response.interests()).containsExactly("Music");
    }

    @Test
    void getAboutShouldThrowWhenMissing() {
        when(aboutRepository.findTopByOrderByUpdatedAtDesc()).thenReturn(Optional.empty());

        assertThatThrownBy(() -> aboutService.getAbout())
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateAboutShouldCreateWhenMissing() {
        AboutRequest request = new AboutRequest(
                "New Name",
                "Creator & Blogger",
                "New bio",
                "avatar.png",
                "hero.png",
                "SEO",
                "mailto:new@example.com",
                "https://github.com/new",
                "https://facebook.com/new",
                "https://youtube.com/@new",
                List.of(new AboutRequest.EducationItem("CodeGym", "Bootcamp", "Intensive program", "2022-01-01", "2022-06-01")),
                List.of(new AboutRequest.ExperienceItem("Engineer", "Acme", "Building things", "2022-07-01", null)),
                List.of("Music"),
                List.of("Java"),
                List.of("Coffee lover"));
        when(aboutRepository.findTopByOrderByUpdatedAtDesc()).thenReturn(Optional.empty());
        when(aboutRepository.save(any(About.class))).thenAnswer(invocation -> {
            About saved = invocation.getArgument(0);
            saved.setId(2L);
            saved.setUpdatedAt(Instant.now());
            return saved;
        });

        AboutResponse response = aboutService.updateAbout(request);

        assertThat(response.id()).isEqualTo(2L);
        assertThat(response.fullName()).isEqualTo("New Name");
        assertThat(response.education()).hasSize(1);
        assertThat(response.techStack()).containsExactly("Java");
        verify(aboutRepository).save(any(About.class));
    }
}
