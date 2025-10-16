package com.blog.api.controller;

import com.blog.api.dto.ApiResponse;
import com.blog.api.dto.newsletter.NewsletterSubscriptionRequest;
import com.blog.api.service.interfaces.NewsletterSubscriptionService;
import com.blog.api.util.ResponseUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/viewer/newsletter-subscriptions")
@RequiredArgsConstructor
public class ViewerNewsletterController {

    private final NewsletterSubscriptionService newsletterSubscriptionService;

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> subscribe(
            @Valid @RequestBody NewsletterSubscriptionRequest request) {
        newsletterSubscriptionService.subscribe(request.email());
        return ResponseUtil.noContent("Subscription saved");
    }
}
