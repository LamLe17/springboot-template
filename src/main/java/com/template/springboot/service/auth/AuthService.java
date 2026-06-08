package com.template.springboot.service.auth;

import com.template.springboot.dto.request.auth.LoginRequest;
import com.template.springboot.dto.request.auth.RefreshTokenRequest;
import com.template.springboot.dto.request.auth.RegisterRequest;
import com.template.springboot.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(RefreshTokenRequest request);

    void logout(String refreshToken);
}
