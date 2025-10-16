package com.blog.api.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.blog.api.config.AppProperties;
import com.blog.api.dto.auth.ChangePasswordRequest;
import com.blog.api.dto.auth.LoginRequest;
import com.blog.api.dto.auth.LoginResponse;
import com.blog.api.dto.auth.LoginResponse.AdminInfo;
import com.blog.api.entity.RefreshToken;
import com.blog.api.entity.User;
import com.blog.api.exception.BadRequestException;
import com.blog.api.repository.UserRepository;
import com.blog.api.security.jwt.JwtService;
import com.blog.api.security.CustomUserDetailsService;
import com.blog.api.service.interfaces.RefreshTokenService;
import com.blog.api.service.interfaces.RefreshTokenService.IssuedRefreshToken;
import java.time.Instant;
import java.util.Optional;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AppProperties appProperties;

    @Mock
    private AppProperties.Security mockSecurity;

    @Mock
    private AppProperties.Jwt mockJwt;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private CustomUserDetailsService userDetailsService;

    @InjectMocks
    private AuthServiceImpl authService;

    private com.blog.api.entity.User testUser;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        testUser = new com.blog.api.entity.User("admin@myblog.local", "$2a$10$hashedOldPassword", "Admin");
        testUser.setId(1L);
        testUser.setCreatedAt(Instant.now());
        testUser.setUpdatedAt(Instant.now());

        userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(testUser.getEmail())
                .password(testUser.getPasswordHash())
                .roles("ADMIN")
                .build();

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @Test
    void loginShouldReturnTokenAndUpdateLastLogin() {
        LoginRequest request = new LoginRequest("admin@myblog.local", "Admin@123");

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userDetails, userDetails.getPassword(), userDetails.getAuthorities());

        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
        when(appProperties.getSecurity()).thenReturn(mockSecurity);
        when(mockSecurity.getJwt()).thenReturn(mockJwt);
        when(mockJwt.getExpirationSeconds()).thenReturn(3600L);

        when(userRepository.findByEmail(request.username())).thenReturn(Optional.of(testUser));
        when(jwtService.generateToken(userDetails)).thenReturn("JWT_TOKEN");

        IssuedRefreshToken issuedRefreshToken = new IssuedRefreshToken("REFRESH_TOKEN", Instant.now().plusSeconds(604800));
        when(refreshTokenService.create(testUser)).thenReturn(issuedRefreshToken);

        LoginResponse response = authService.login(request);

        assertThat(response.accessToken()).isEqualTo("JWT_TOKEN");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.expiresIn()).isGreaterThan(0L);
        assertThat(response.refreshToken()).isEqualTo("REFRESH_TOKEN");
        assertThat(response.refreshExpiresIn()).isGreaterThan(0L);
        assertThat(response.adminInfo()).isNotNull();
        assertThat(response.adminInfo().email()).isEqualTo("admin@myblog.local");
        verify(userRepository).save(argThat(user -> user.getLastLoginAt() != null));
        verify(jwtService).generateToken(userDetails);
        verify(refreshTokenService).create(testUser);
    }

    @Test
    void changePasswordShouldUpdatePasswordSuccessfully() {
        ChangePasswordRequest request = new ChangePasswordRequest("oldPassword", "newPassword123");

        when(userRepository.findByEmail(userDetails.getUsername())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(request.oldPassword(), testUser.getPasswordHash())).thenReturn(true);
        when(passwordEncoder.encode(request.newPassword())).thenReturn("$2a$10$hashedNewPassword");

        authService.changePassword(request);

        assertThat(testUser.getPasswordHash()).isEqualTo("$2a$10$hashedNewPassword");
        verify(userRepository).save(testUser);
    }

    @Test
    void changePasswordShouldThrowExceptionWhenOldPasswordIsIncorrect() {
        ChangePasswordRequest request = new ChangePasswordRequest("wrongOldPassword", "newPassword123");

        when(userRepository.findByEmail(userDetails.getUsername())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(request.oldPassword(), testUser.getPasswordHash())).thenReturn(false);

        assertThatThrownBy(() -> authService.changePassword(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Incorrect old password");

        verify(userRepository, never()).save(any(com.blog.api.entity.User.class));
    }

    @Test
    void refreshTokenShouldRotateAndReturnNewAccessToken() {
        RefreshToken refreshToken = new RefreshToken(testUser, "hashed-refresh", Instant.now().plus(Duration.ofDays(7)));

        when(appProperties.getSecurity()).thenReturn(mockSecurity);
        when(mockSecurity.getJwt()).thenReturn(mockJwt);
        when(mockJwt.getExpirationSeconds()).thenReturn(3600L);

        when(refreshTokenService.validate("valid-refresh")).thenReturn(refreshToken);
        when(userDetailsService.loadUserByUsername(testUser.getEmail())).thenReturn(userDetails);
        when(jwtService.generateToken(userDetails)).thenReturn("NEW_ACCESS_TOKEN");

        IssuedRefreshToken rotated = new IssuedRefreshToken("ROTATED_REFRESH", Instant.now().plusSeconds(604800));
        when(refreshTokenService.rotate(refreshToken)).thenReturn(rotated);

        LoginResponse response = authService.refreshToken("valid-refresh");

        assertThat(response.accessToken()).isEqualTo("NEW_ACCESS_TOKEN");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.refreshToken()).isEqualTo("ROTATED_REFRESH");
        assertThat(response.adminInfo()).isNull();
        assertThat(response.refreshExpiresIn()).isGreaterThan(0L);

        verify(refreshTokenService).validate("valid-refresh");
        verify(refreshTokenService).rotate(refreshToken);
        verify(jwtService).generateToken(userDetails);
    }

    @Test
    void logoutShouldRevokeRefreshToken() {
        authService.logout("any-refresh-token");

        verify(refreshTokenService).revokeByValue("any-refresh-token");
    }
}
