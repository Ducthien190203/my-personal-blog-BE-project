package com.blog.api.repository;

import com.blog.api.entity.Post;
import com.blog.api.entity.PostStatus;
import com.blog.api.entity.Tag;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostRepository extends JpaRepository<Post, Long> {
    Optional<Post> findBySlug(String slug);

    boolean existsBySlug(String slug);

    long countByStatus(PostStatus status);

    Page<Post> findAllByStatusNot(PostStatus status, Pageable pageable);

    Page<Post> findAllByStatus(PostStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"category", "tags"})
    Optional<Post> findBySlugAndStatus(String slug, PostStatus status);

    @EntityGraph(attributePaths = {"category", "tags"})
    @Query(
            "SELECT DISTINCT p FROM Post p "
                    + "LEFT JOIN p.category c "
                    + "LEFT JOIN p.tags t "
                    + "WHERE p.status = :status "
                    + "AND (:keyword IS NULL OR LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%'))) "
                    + "AND (:categorySlug IS NULL OR c.slug = :categorySlug) "
                    + "AND (:tagSlug IS NULL OR t.slug = :tagSlug)"
                    + " ORDER BY p.publishedAt DESC, p.createdAt DESC")
    Page<Post> searchPublished(
            @Param("status") PostStatus status,
            @Param("keyword") String keyword,
            @Param("categorySlug") String categorySlug,
            @Param("tagSlug") String tagSlug,
            Pageable pageable);

    @EntityGraph(attributePaths = {"category", "tags"})
    @Query(
            "SELECT p FROM Post p "
                    + "WHERE p.status = :status AND p.featured = true "
                    + "ORDER BY p.publishedAt DESC, p.createdAt DESC")
    List<Post> findFeatured(@Param("status") PostStatus status, Pageable pageable);

    @Modifying
    @Query("UPDATE Post p SET p.viewCount = p.viewCount + 1 WHERE p.id = :postId")
    void incrementViewCount(@Param("postId") Long postId);

    @Query(
            "SELECT COUNT(p) FROM Post p "
                    + "WHERE p.status = :status AND p.featured = true "
                    + "AND (:excludeId IS NULL OR p.id <> :excludeId)")
    long countFeaturedByStatusExcludingId(
            @Param("status") PostStatus status, @Param("excludeId") Long excludeId);

    long countByCategoryId(Long categoryId);

    @Query("SELECT count(p) FROM Post p WHERE :tag MEMBER OF p.tags")
    long countByTag(@Param("tag") Tag tag);

    @Query("SELECT COALESCE(SUM(p.viewCount), 0) FROM Post p WHERE p.status <> :status")
    long sumViewCountExcludingStatus(@Param("status") PostStatus status);

    List<Post> findTop5ByStatusOrderByViewCountDesc(PostStatus status);

    List<Post> findTop10ByStatusNotOrderByUpdatedAtDesc(PostStatus status);
}
