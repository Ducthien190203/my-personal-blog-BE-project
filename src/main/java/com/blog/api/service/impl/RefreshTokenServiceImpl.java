package com.blog.api.service.impl;

import com.blog.api.config.AppProperties;
import com.blog.api.entity.RefreshToken;
import com.blog.api.entity.User;
import com.blog.api.exception.BadRequestException;
import com.blog.api.repository.RefreshTokenRepository;
import com.blog.api.service.interfaces.RefreshTokenService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final RefreshTokenRepository refreshTokenRepository;
    private final AppProperties appProperties;

    @Override
    @Transactional
    public IssuedRefreshToken create(User user) {
        refreshTokenRepository.deleteAllByUser(user);
        String tokenValue = generateTokenValue();
        String tokenHash = hashToken(tokenValue);
        Instant expiresAt = Instant.now().plusSeconds(appProperties.getSecurity().getJwt().getRefreshExpirationSeconds());

        RefreshToken refreshToken = new RefreshToken(user, tokenHash, expiresAt);
        refreshTokenRepository.save(refreshToken);
        return new IssuedRefreshToken(tokenValue, expiresAt);
    }

    @Override
    @Transactional(readOnly = true)
    public RefreshToken validate(String refreshTokenValue) {
        String tokenHash = hashToken(refreshTokenValue);
        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() -> new BadRequestException("Invalid refresh token."));

        if (refreshToken.isRevoked()) {
            throw new BadRequestException("Refresh token has been revoked.");
        }

        if (refreshToken.isExpired()) {
            refreshTokenRepository.delete(refreshToken);
            throw new BadRequestException("Refresh token has expired.");
        }

        return refreshToken;
    }

    @Override
    @Transactional
    public IssuedRefreshToken rotate(RefreshToken refreshToken) {
        revoke(refreshToken);
        return create(refreshToken.getUser());
    }

    @Override
    @Transactional
    public void revoke(RefreshToken refreshToken) {
        refreshToken.setRevokedAt(Instant.now());
        refreshTokenRepository.save(refreshToken);
    }

    @Override
    @Transactional
    public void revokeAllForUser(User user) {
        refreshTokenRepository.deleteAllByUser(user);
    }

    @Override
    @Transactional
    public void revokeByValue(String refreshTokenValue) {
        if (refreshTokenValue == null || refreshTokenValue.isBlank()) {
            return;
        }
        String tokenHash = hashToken(refreshTokenValue);
        refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(this::revoke);
    }

    private String generateTokenValue() {
        byte[] randomBytes = new byte[64];
        SECURE_RANDOM.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    private String hashToken(String tokenValue) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(tokenValue.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Unable to hash refresh token", e);
        }
    }
}
