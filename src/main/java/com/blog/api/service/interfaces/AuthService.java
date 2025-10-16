package com.blog.api.service.interfaces;

import com.blog.api.dto.auth.AuthUserResponse;
import com.blog.api.dto.auth.ChangePasswordRequest;
import com.blog.api.dto.auth.ForgotPasswordRequest;
import com.blog.api.dto.auth.LoginRequest;
import com.blog.api.dto.auth.LoginResponse;
import com.blog.api.dto.auth.ResetPasswordRequest;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    LoginResponse refreshToken(String refreshToken);

    void logout(String refreshToken);

    void forgotPassword(ForgotPasswordRequest request);

    void changePassword(ChangePasswordRequest request);

    void resetPassword(ResetPasswordRequest request);

    AuthUserResponse getCurrentUser();
}
