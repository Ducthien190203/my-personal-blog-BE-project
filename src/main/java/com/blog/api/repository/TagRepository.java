package com.blog.api.repository;

import com.blog.api.entity.Tag;
import com.blog.api.entity.PostStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TagRepository extends JpaRepository<Tag, Long> {
    Optional<Tag> findBySlug(String slug);

    Optional<Tag> findByNameIgnoreCase(String name);

    boolean existsBySlug(String slug);

    boolean existsByNameIgnoreCase(String name);

    @Query("SELECT t, COUNT(p) FROM Tag t LEFT JOIN t.posts p WITH p.status = :status GROUP BY t")
    List<Object[]> findAllWithPostCount(@Param("status") PostStatus status);
}
