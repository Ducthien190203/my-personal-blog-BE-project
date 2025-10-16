package com.blog.api.service.interfaces;

import com.blog.api.entity.RefreshToken;
import com.blog.api.entity.User;
import java.time.Instant;

public interface RefreshTokenService {

    record IssuedRefreshToken(String value, Instant expiresAt) {}

    IssuedRefreshToken create(User user);

    RefreshToken validate(String refreshTokenValue);

    IssuedRefreshToken rotate(RefreshToken refreshToken);

    void revoke(RefreshToken refreshToken);

    void revokeAllForUser(User user);

    void revokeByValue(String refreshTokenValue);
}
