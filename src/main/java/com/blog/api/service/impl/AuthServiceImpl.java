package com.blog.api.service.impl;

import com.blog.api.config.AppProperties;
import com.blog.api.dto.auth.AuthUserResponse;
import com.blog.api.dto.auth.ChangePasswordRequest;
import com.blog.api.dto.auth.ForgotPasswordRequest;
import com.blog.api.dto.auth.LoginRequest;
import com.blog.api.dto.auth.LoginResponse;
import com.blog.api.dto.auth.LoginResponse.AdminInfo;
import com.blog.api.dto.auth.ResetPasswordRequest;
import com.blog.api.entity.PasswordResetToken;
import com.blog.api.entity.RefreshToken;
import com.blog.api.entity.User;
import com.blog.api.exception.BadRequestException;
import com.blog.api.repository.PasswordResetTokenRepository;
import com.blog.api.repository.UserRepository;
import com.blog.api.security.jwt.JwtService;
import com.blog.api.service.interfaces.AuthService;
import com.blog.api.service.interfaces.EmailService;
import com.blog.api.service.interfaces.RefreshTokenService;
import com.blog.api.security.CustomUserDetailsService;
import com.blog.api.service.interfaces.RefreshTokenService.IssuedRefreshToken;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties appProperties;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailService emailService;
    private final RefreshTokenService refreshTokenService;
    private final CustomUserDetailsService userDetailsService;

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        UserDetails principal = (UserDetails) authentication.getPrincipal();
        User user = userRepository
                .findByEmail(principal.getUsername())
                .orElseThrow(() -> new org.springframework.security.core.userdetails.UsernameNotFoundException("User not found"));

        user.markLastLogin(Instant.now());
        userRepository.save(user);

        String accessToken = jwtService.generateToken(principal);
        long expiresIn = appProperties.getSecurity().getJwt().getExpirationSeconds();

        IssuedRefreshToken issuedRefreshToken = refreshTokenService.create(user);
        long refreshExpiresIn = Math.max(0, issuedRefreshToken.expiresAt().getEpochSecond() - Instant.now().getEpochSecond());

        AdminInfo adminInfo = new AdminInfo(
                user.getId(),
                user.getEmail(),
                user.getEmail(),
                user.getFullName(),
                user.getAvatarUrl(),
                user.getCreatedAt(),
                user.getUpdatedAt());

        return new LoginResponse(accessToken, "Bearer", expiresIn, issuedRefreshToken.value(), refreshExpiresIn, adminInfo);
    }

    @Override
    @Transactional
    public LoginResponse refreshToken(String refreshTokenValue) {
        RefreshToken refreshToken = refreshTokenService.validate(refreshTokenValue);
        User user = refreshToken.getUser();

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String accessToken = jwtService.generateToken(userDetails);
        long expiresIn = appProperties.getSecurity().getJwt().getExpirationSeconds();

        IssuedRefreshToken rotatedToken = refreshTokenService.rotate(refreshToken);
        long refreshExpiresIn = Math.max(0, rotatedToken.expiresAt().getEpochSecond() - Instant.now().getEpochSecond());

        return new LoginResponse(accessToken, "Bearer", expiresIn, rotatedToken.value(), refreshExpiresIn, null);
    }

    @Override
    @Transactional
    public void logout(String refreshTokenValue) {
        refreshTokenService.revokeByValue(refreshTokenValue);
    }

    @Override
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        userRepository.findByEmail(request.email()).ifPresentOrElse(
                user -> {
                    String token = UUID.randomUUID().toString();
                    PasswordResetToken resetToken = new PasswordResetToken(
                            token,
                            user,
                            Instant.now().plus(1, ChronoUnit.HOURS)); // Token valid for 1 hour
                    passwordResetTokenRepository.save(resetToken);
                    emailService.sendPasswordResetEmail(user.getEmail(), token);
                    log.info("Password reset requested for user id={} email={}", user.getId(), user.getEmail());
                },
                () -> log.info("Password reset requested for unknown email={}", request.email()));
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserDetails userDetails)) {
            throw new IllegalStateException("Unauthenticated");
        }

        User user = userRepository
                .findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new org.springframework.security.core.userdetails.UsernameNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.oldPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Incorrect old password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = passwordResetTokenRepository
                .findByToken(request.token())
                .orElseThrow(() -> new BadRequestException("Invalid or expired password reset token."));

        if (resetToken.isExpired()) {
            passwordResetTokenRepository.delete(resetToken);
            throw new BadRequestException("Password reset token has expired.");
        }

        User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        passwordResetTokenRepository.delete(resetToken);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthUserResponse getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserDetails userDetails)) {
            throw new IllegalStateException("Unauthenticated");
        }

        User user = userRepository
                .findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new org.springframework.security.core.userdetails.UsernameNotFoundException("User not found"));

        return new AuthUserResponse(
                user.getId(),
                user.getEmail(),
                user.getEmail(),
                user.getFullName(),
                user.getAvatarUrl(),
                "ADMIN",
                user.getCreatedAt(),
                user.getUpdatedAt());
    }
}
