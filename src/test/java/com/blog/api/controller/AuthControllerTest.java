package com.blog.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.blog.api.dto.auth.AuthUserResponse;
import com.blog.api.dto.auth.ChangePasswordRequest;
import com.blog.api.dto.auth.LoginRequest;
import com.blog.api.dto.auth.LoginResponse;
import com.blog.api.dto.auth.LoginResponse.AdminInfo;
import com.blog.api.dto.auth.RefreshTokenRequest;
import com.blog.api.exception.BadRequestException;
import com.blog.api.security.jwt.JwtService;
import com.blog.api.service.interfaces.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtService jwtService; // Mocked because AuthServiceImpl uses it, but we're testing controller

    private static final String MOCKED_JWT_TOKEN = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c";

    @Test
    void loginShouldReturnTokenOnSuccess() throws Exception {
        LoginRequest loginRequest = new LoginRequest("test@example.com", "password123");
        AdminInfo adminInfo = new AdminInfo(1L, "test@example.com", "test@example.com", "Test Admin", null, null, null);
        LoginResponse loginResponse = new LoginResponse("mocked-jwt-token", "Bearer", 3600, "mocked-refresh-token", 604800, adminInfo);

        when(authService.login(any(LoginRequest.class))).thenReturn(loginResponse);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header().string(org.springframework.http.HttpHeaders.SET_COOKIE, org.hamcrest.Matchers.containsString("refreshToken")))
                .andExpect(jsonPath("$.accessToken").value("mocked-jwt-token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(3600L))
                .andExpect(jsonPath("$.refreshExpiresIn").value(604800))
                .andExpect(jsonPath("$.adminInfo.email").value("test@example.com"));
    }

    @Test
    void loginShouldReturnUnauthorizedOnInvalidCredentials() throws Exception {
        LoginRequest loginRequest = new LoginRequest("test@example.com", "wrongpassword");

        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new BadRequestException("Invalid credentials"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid credentials"));
    }

    @Test
    @WithMockUser(username = "admin@myblog.local", roles = {"ADMIN"})
    void changePasswordShouldReturnNoContentOnSuccess() throws Exception {
        ChangePasswordRequest changePasswordRequest = new ChangePasswordRequest("oldPassword", "newPassword123");

        doNothing().when(authService).changePassword(any(ChangePasswordRequest.class));

        mockMvc.perform(post("/api/auth/change-password")
                        .header("Authorization", MOCKED_JWT_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(changePasswordRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Password changed successfully."));
    }

    @Test
    @WithMockUser(username = "admin@myblog.local", roles = {"ADMIN"})
    void changePasswordShouldReturnBadRequestOnIncorrectOldPassword() throws Exception {
        ChangePasswordRequest changePasswordRequest = new ChangePasswordRequest("wrongOldPassword", "newPassword123");

        doThrow(new BadRequestException("Incorrect old password"))
                .when(authService)
                .changePassword(any(ChangePasswordRequest.class));

        mockMvc.perform(post("/api/auth/change-password")
                        .header("Authorization", MOCKED_JWT_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(changePasswordRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Incorrect old password"));
    }

    @Test
    void changePasswordShouldReturnUnauthorizedWhenUnauthenticated() throws Exception {
        ChangePasswordRequest changePasswordRequest = new ChangePasswordRequest("oldPassword", "newPassword123");

        mockMvc.perform(post("/api/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(changePasswordRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "admin@myblog.local", roles = {"ADMIN"})
    void meShouldReturnCurrentUserOnAuthenticatedRequest() throws Exception {
        AuthUserResponse authUserResponse = new AuthUserResponse(
                1L, "admin@myblog.local", "admin@myblog.local", "Admin", null, "ADMIN", null, null);

        when(authService.getCurrentUser()).thenReturn(authUserResponse);

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", MOCKED_JWT_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("admin@myblog.local"));
    }

    @Test
    void meShouldReturnUnauthorizedOnUnauthenticatedRequest() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refreshShouldReturnNewAccessTokenAndSetCookie() throws Exception {
        LoginResponse refreshed = new LoginResponse(
                "new-access-token",
                "Bearer",
                3600L,
                "rotated-refresh-token",
                604800L,
                null);

        when(authService.refreshToken("existing-refresh-token")).thenReturn(refreshed);

        mockMvc.perform(post("/api/auth/refresh")
                        .cookie(new Cookie("refreshToken", "existing-refresh-token")))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
                        .string(org.springframework.http.HttpHeaders.SET_COOKIE, org.hamcrest.Matchers.containsString("rotated-refresh-token")))
                .andExpect(jsonPath("$.accessToken").value("new-access-token"))
                .andExpect(jsonPath("$.refreshToken").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void refreshShouldSupportTokenFromRequestBodyWhenCookieMissing() throws Exception {
        LoginResponse refreshed = new LoginResponse(
                "body-access-token",
                "Bearer",
                3600L,
                "body-rotated-refresh-token",
                604800L,
                null);

        when(authService.refreshToken("provided-refresh-token")).thenReturn(refreshed);

        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RefreshTokenRequest("provided-refresh-token"))))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
                        .string(org.springframework.http.HttpHeaders.SET_COOKIE, org.hamcrest.Matchers.containsString("body-rotated-refresh-token")))
                .andExpect(jsonPath("$.accessToken").value("body-access-token"))
                .andExpect(jsonPath("$.refreshToken").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void refreshShouldReturnBadRequestWhenTokenMissing() throws Exception {
        mockMvc.perform(post("/api/auth/refresh"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Missing refresh token"));
    }

    @Test
    void logoutShouldRevokeRefreshTokenWhenPresent() throws Exception {
        mockMvc.perform(post("/api/auth/logout")
                        .cookie(new Cookie("refreshToken", "logout-refresh-token")))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
                        .string(org.springframework.http.HttpHeaders.SET_COOKIE, org.hamcrest.Matchers.containsString("Max-Age=0")))
                .andExpect(jsonPath("$.message").value("Logged out successfully."));

        verify(authService).logout("logout-refresh-token");
    }

    @Test
    void logoutShouldSucceedWithoutToken() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Logged out successfully."));

        verify(authService, never()).logout(org.mockito.ArgumentMatchers.anyString());
    }
}
