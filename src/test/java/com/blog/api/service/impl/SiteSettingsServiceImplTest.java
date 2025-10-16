package com.blog.api.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.blog.api.dto.settings.SiteSettingsPublicResponse;
import com.blog.api.dto.settings.SiteSettingsRequest;
import com.blog.api.dto.settings.SiteSettingsResponse;
import com.blog.api.entity.SiteSettings;
import com.blog.api.exception.ResourceNotFoundException;
import com.blog.api.repository.SiteSettingsRepository;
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
class SiteSettingsServiceImplTest {

    @Mock
    private SiteSettingsRepository siteSettingsRepository;

    @InjectMocks
    private SiteSettingsServiceImpl siteSettingsService;

    private SiteSettings existing;

    @BeforeEach
    void setUp() {
        existing = SiteSettings.create();
        existing.setId(1L);
        existing.setSiteTitle("My Personal Blog");
        existing.setSiteSubtitle("Stories of building products");
        existing.setAuthorName("Trương Đức Thiện");
        existing.setHeroTitle("Let's work together");
        existing.setHeroDescription("I love collaborating");
        existing.setHeroImageUrl("https://images/hero.png");
        existing.setContactEmail("ducthien@example.com");
        existing.setLoginEndpoint("/admin/login");
        existing.setUpdatedAt(Instant.now());
    }

    @Test
    void getSettingsShouldReturnLatest() {
        when(siteSettingsRepository.findTopByOrderByUpdatedAtDesc()).thenReturn(Optional.of(existing));

        SiteSettingsResponse response = siteSettingsService.getAdminSettings();

        assertThat(response.loginEndpoint()).isEqualTo("/admin/login");
        assertThat(response.loginSecret()).isNull(); // Assuming default is null
    }

    // @Test
    // void getSettingsShouldThrowWhenMissing() {
    //     when(siteSettingsRepository.findTopByOrderByUpdatedAtDesc()).thenReturn(Optional.empty());
    //
    //     assertThatThrownBy(() -> siteSettingsService.getAdminSettings())
    //             .isInstanceOf(ResourceNotFoundException.class);
    // }

    @Test
    void getPublicSettingsShouldReturnSubset() {
        when(siteSettingsRepository.findTopByOrderByUpdatedAtDesc()).thenReturn(Optional.of(existing));

        SiteSettingsPublicResponse response = siteSettingsService.getPublicSettings();

        assertThat(response.blogTitle()).isEqualTo("My Personal Blog");
        assertThat(response.authorName()).isEqualTo("Trương Đức Thiện");
    }

    @Test
    void updateSettingsShouldCreateWhenEmpty() {
        SiteSettingsRequest request = new SiteSettingsRequest(
                "/custom-login",
                "new-secret");

        when(siteSettingsRepository.findTopByOrderByUpdatedAtDesc()).thenReturn(Optional.empty());
        when(siteSettingsRepository.save(any(SiteSettings.class))).thenAnswer(invocation -> {
            SiteSettings saved = invocation.getArgument(0);
            saved.setId(10L);
            saved.setUpdatedAt(Instant.now());
            return saved;
        });

        SiteSettingsResponse response = siteSettingsService.updateSettings(request);

        assertThat(response.loginEndpoint()).isEqualTo("/custom-login");
        assertThat(response.loginSecret()).isEqualTo("new-secret");
        verify(siteSettingsRepository).save(any(SiteSettings.class));
    }
}
