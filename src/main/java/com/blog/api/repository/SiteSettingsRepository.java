package com.blog.api.repository;

import com.blog.api.entity.SiteSettings;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SiteSettingsRepository extends JpaRepository<SiteSettings, Long> {

    @EntityGraph(attributePaths = "highlights")
    Optional<SiteSettings> findTopByOrderByUpdatedAtDesc();
}
