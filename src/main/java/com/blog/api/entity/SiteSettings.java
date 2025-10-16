package com.blog.api.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "site_settings")
public class SiteSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "site_title", nullable = false, length = 120)
    private String siteTitle;

    @Column(name = "site_subtitle", length = 255)
    private String siteSubtitle;

    @Column(name = "hero_title", length = 255)
    private String heroTitle;

    @Column(name = "hero_description", columnDefinition = "TEXT")
    private String heroDescription;

    @Column(name = "hero_image_url", length = 255)
    private String heroImageUrl;

    @Column(name = "contact_email", length = 255)
    private String contactEmail;

    @Column(name = "contact_phone", length = 50)
    private String contactPhone;

    @Column(length = 255)
    private String location;

    @Column(name = "author_name", length = 255)
    private String authorName;

    @Column(name = "twitter_link", length = 255)
    private String twitterLink;

    @Column(name = "github_link", length = 255)
    private String githubLink;

    @Column(name = "linkedin_link", length = 255)
    private String linkedinLink;

    @Column(name = "facebook_link", length = 255)
    private String facebookLink;

    @Column(name = "youtube_link", length = 255)
    private String youtubeLink;

    @Column(name = "primary_color", length = 20)
    private String primaryColor;

    @Column(name = "secondary_color", length = 20)
    private String secondaryColor;

    @Column(name = "articles_published")
    private Integer articlesPublished;

    @Column(name = "total_views")
    private Long totalViews;

    @Column(name = "years_blog")
    private Integer yearsBlog;

    @Column(name = "coffees_consumed")
    private Integer coffeesConsumed;

    @Column(name = "login_endpoint", length = 120)
    private String loginEndpoint;

    @Column(name = "login_secret", length = 255)
    private String loginSecret;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @OneToMany(mappedBy = "settings", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @jakarta.persistence.OrderBy("sortOrder ASC")
    private List<SiteSettingsHighlight> highlights = new ArrayList<>();

    public static SiteSettings create() {
        SiteSettings settings = new SiteSettings();
        settings.setLoginEndpoint("/admin/login");
        return settings;
    }
}
