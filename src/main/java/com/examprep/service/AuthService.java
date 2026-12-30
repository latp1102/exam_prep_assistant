package com.examprep.service;

import com.examprep.dto.request.LoginRequest;
import com.examprep.dto.request.RefreshTokenRequest;
import com.examprep.dto.request.RegisterRequest;
import com.examprep.dto.response.AuthResponse;
import com.examprep.dto.response.UserResponse;

public interface AuthService {
    UserResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse loginWithGoogle(String credential);
    AuthResponse loginWithFacebook(String accessToken);
    AuthResponse refresh(RefreshTokenRequest request);
    void logout(RefreshTokenRequest request);
}
