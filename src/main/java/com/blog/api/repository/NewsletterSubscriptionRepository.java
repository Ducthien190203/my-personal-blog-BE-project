package com.blog.api.repository;

import com.blog.api.entity.NewsletterSubscription;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NewsletterSubscriptionRepository extends JpaRepository<NewsletterSubscription, Long> {

    boolean existsByEmailIgnoreCase(String email);

    Optional<NewsletterSubscription> findByEmailIgnoreCase(String email);
}
