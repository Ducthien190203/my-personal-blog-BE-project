package com.blog.api.controller;

import com.blog.api.dto.ApiResponse;
import com.blog.api.dto.auth.AuthResponse;
import com.blog.api.config.AppProperties;
import com.blog.api.dto.ApiResponse;
import com.blog.api.dto.auth.AuthUserResponse;
import com.blog.api.dto.auth.ChangePasswordRequest;
import com.blog.api.dto.auth.ForgotPasswordRequest;
import com.blog.api.dto.auth.LoginRequest;
import com.blog.api.dto.auth.LoginResponse;
import com.blog.api.dto.auth.RefreshTokenRequest;
import com.blog.api.dto.auth.ResetPasswordRequest;
import com.blog.api.exception.BadRequestException;
import com.blog.api.service.interfaces.AuthService;
import com.blog.api.util.ResponseUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.time.Duration;
import java.util.Arrays;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final AppProperties appProperties;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        LoginResponse loginResponse = authService.login(request);
        setRefreshTokenCookie(response, loginResponse.refreshToken(), loginResponse.refreshExpiresIn());
        return ResponseEntity.ok(stripRefreshToken(loginResponse));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refreshToken(
            @RequestBody(required = false) RefreshTokenRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {
        String refreshToken = resolveRefreshToken(httpRequest, request, true);
        LoginResponse refreshed = authService.refreshToken(refreshToken);
        setRefreshTokenCookie(httpResponse, refreshed.refreshToken(), refreshed.refreshExpiresIn());
        return ResponseEntity.ok(stripRefreshToken(refreshed));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestBody(required = false) RefreshTokenRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {
        String refreshToken = resolveRefreshToken(httpRequest, request, false);
        if (refreshToken != null) {
            authService.logout(refreshToken);
        }
        clearRefreshTokenCookie(httpResponse);
        return ResponseUtil.noContent("Logged out successfully.");
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return ResponseUtil.noContent("If an account exists for that email, reset instructions have been sent.");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseUtil.noContent("Your password has been reset successfully.");
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(request);
        return ResponseUtil.noContent("Password changed successfully.");
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<AuthUserResponse>> me() {
        return ResponseUtil.ok(authService.getCurrentUser());
    }

    private void setRefreshTokenCookie(HttpServletResponse response, String refreshToken, long refreshExpiresIn) {
        if (refreshToken == null) {
            return;
        }

        Duration maxAge = Duration.ofSeconds(Math.max(refreshExpiresIn, 0));
        ResponseCookie cookie = ResponseCookie.from(appProperties.getSecurity().getRefresh().getCookieName(), refreshToken)
                .httpOnly(true)
                .secure(appProperties.getSecurity().getRefresh().isCookieSecure())
                .sameSite(appProperties.getSecurity().getRefresh().getSameSite())
                .path(appProperties.getSecurity().getRefresh().getCookiePath())
                .maxAge(maxAge)
                .build();
        response.addHeader("Set-Cookie", cookie.toString());
    }

    private void clearRefreshTokenCookie(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(appProperties.getSecurity().getRefresh().getCookieName(), "")
                .httpOnly(true)
                .secure(appProperties.getSecurity().getRefresh().isCookieSecure())
                .sameSite(appProperties.getSecurity().getRefresh().getSameSite())
                .path(appProperties.getSecurity().getRefresh().getCookiePath())
                .maxAge(Duration.ZERO)
                .build();
        response.addHeader("Set-Cookie", cookie.toString());
    }

    private LoginResponse stripRefreshToken(LoginResponse response) {
        return new LoginResponse(
                response.accessToken(),
                response.tokenType(),
                response.expiresIn(),
                null,
                response.refreshExpiresIn(),
                response.adminInfo());
    }

    private String resolveRefreshToken(HttpServletRequest request, RefreshTokenRequest body, boolean required) {
        String cookieName = appProperties.getSecurity().getRefresh().getCookieName();
        String cookieToken = Optional.ofNullable(request.getCookies())
                .flatMap(cookies -> Arrays.stream(cookies)
                        .filter(cookie -> cookie.getName().equals(cookieName))
                        .map(jakarta.servlet.http.Cookie::getValue)
                        .findFirst())
                .orElse(null);

        String requestToken = body != null ? body.refreshToken() : null;
        String resolved = cookieToken != null ? cookieToken : requestToken;

        if ((resolved == null || resolved.isBlank())) {
            if (!required) {
                return null;
            }
            throw new BadRequestException("Missing refresh token");
        }
        return resolved;
    }
}
