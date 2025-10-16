package com.blog.api.service.impl;

import com.blog.api.entity.NewsletterSubscription;
import com.blog.api.repository.NewsletterSubscriptionRepository;
import com.blog.api.service.interfaces.NewsletterSubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NewsletterSubscriptionServiceImpl implements NewsletterSubscriptionService {

    private final NewsletterSubscriptionRepository newsletterSubscriptionRepository;

    @Override
    @Transactional
    public void subscribe(String email) {
        String normalizedEmail = email.trim().toLowerCase();
        if (newsletterSubscriptionRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            return;
        }

        NewsletterSubscription subscription = new NewsletterSubscription(normalizedEmail);
        newsletterSubscriptionRepository.save(subscription);
    }
}
