package com.template.springboot.service.auth.impl;

import com.template.springboot.dto.request.auth.LoginRequest;
import com.template.springboot.dto.request.auth.RefreshTokenRequest;
import com.template.springboot.dto.request.auth.RegisterRequest;
import com.template.springboot.dto.response.AuthResponse;
import com.template.springboot.dto.response.UserResponse;
import com.template.springboot.entity.RefreshToken;
import com.template.springboot.entity.User;
import com.template.springboot.enums.Role;
import com.template.springboot.exception.AppException;
import com.template.springboot.exception.ErrorCode;
import com.template.springboot.mapper.UserMapper;
import com.template.springboot.repository.RefreshTokenRepository;
import com.template.springboot.repository.UserRepository;
import com.template.springboot.security.JwtTokenProvider;
import com.template.springboot.security.UserPrincipal;
import com.template.springboot.service.auth.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new AppException(ErrorCode.USERNAME_ALREADY_EXISTS);
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AppException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .role(Role.USER)
                .enabled(true)
                .build();

        user = userRepository.save(user);
        log.info("New user registered: {}", user.getUsername());

        UserPrincipal userPrincipal = UserPrincipal.create(user);
        String accessToken = tokenProvider.generateAccessToken(userPrincipal);
        String refreshTokenStr = tokenProvider.generateRefreshToken(userPrincipal);

        saveRefreshToken(user, refreshTokenStr);

        return buildAuthResponse(accessToken, refreshTokenStr, user);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsernameOrEmail(),
                        request.getPassword()
                )
        );

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        User user = userRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        // Revoke old refresh tokens
        refreshTokenRepository.revokeAllUserTokens(user);

        String accessToken = tokenProvider.generateAccessToken(userPrincipal);
        String refreshTokenStr = tokenProvider.generateRefreshToken(userPrincipal);
        saveRefreshToken(user, refreshTokenStr);

        log.info("User logged in: {}", user.getUsername());
        return buildAuthResponse(accessToken, refreshTokenStr, user);
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository
                .findByToken(request.getRefreshToken())
                .orElseThrow(() -> new AppException(ErrorCode.REFRESH_TOKEN_INVALID));

        if (refreshToken.isRevoked()) {
            throw new AppException(ErrorCode.REFRESH_TOKEN_INVALID, "Refresh token has been revoked");
        }
        if (refreshToken.isExpired()) {
            throw new AppException(ErrorCode.REFRESH_TOKEN_INVALID, "Refresh token has expired");
        }

        User user = refreshToken.getUser();

        // Rotate refresh token
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);

        UserPrincipal userPrincipal = UserPrincipal.create(user);
        String newAccessToken = tokenProvider.generateAccessToken(userPrincipal);
        String newRefreshTokenStr = tokenProvider.generateRefreshToken(userPrincipal);
        saveRefreshToken(user, newRefreshTokenStr);

        log.info("Tokens refreshed for user: {}", user.getUsername());
        return buildAuthResponse(newAccessToken, newRefreshTokenStr, user);
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        refreshTokenRepository.findByToken(refreshToken).ifPresent(token -> {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
            log.info("User logged out, token revoked for user id: {}", token.getUser().getId());
        });
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private void saveRefreshToken(User user, String tokenValue) {
        RefreshToken refreshToken = RefreshToken.builder()
                .token(tokenValue)
                .user(user)
                .expiresAt(LocalDateTime.now().plusSeconds(
                        tokenProvider.getRefreshTokenExpirationMs() / 1000))
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshToken);
    }

    private AuthResponse buildAuthResponse(String accessToken, String refreshToken, User user) {
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getAccessTokenExpirationMs() / 1000)
                .user(userMapper.toResponse(user))
                .build();
    }
}
