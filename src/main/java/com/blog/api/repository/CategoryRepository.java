package com.blog.api.repository;

import com.blog.api.entity.Category;
import com.blog.api.entity.PostStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findBySlug(String slug);

    Optional<Category> findByNameIgnoreCase(String name);

    boolean existsBySlug(String slug);

    boolean existsByNameIgnoreCase(String name);

    @Query("SELECT c, COUNT(p) FROM Category c LEFT JOIN Post p ON p.category = c AND p.status = :status GROUP BY c")
    List<Object[]> findAllWithPostCount(@Param("status") PostStatus status);
}
