package com.blog.api.repository;

import com.blog.api.entity.About;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AboutRepository extends JpaRepository<About, Long> {
    Optional<About> findTopByOrderByUpdatedAtDesc();
}
