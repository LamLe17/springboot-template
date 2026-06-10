package com.template.springboot.service.auth.impl;

import com.template.springboot.config.JwtProperties;
import com.template.springboot.dto.request.auth.LoginRequest;
import com.template.springboot.dto.request.auth.RefreshTokenRequest;
import com.template.springboot.dto.request.auth.RegisterRequest;
import com.template.springboot.dto.response.AuthResponse;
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
    private final JwtProperties jwtProperties;
    private final AuthenticationManager authenticationManager;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        validateUserDoesNotExist(request.getUsername(), request.getEmail());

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
        log.info("New user registered: username={}", user.getUsername());

        return issueTokenPair(user);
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

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        // Revoke all existing tokens to enforce single-session per login
        refreshTokenRepository.revokeAllUserTokens(user);

        log.info("User logged in: username={}", user.getUsername());
        return issueTokenPair(user);
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken stored = refreshTokenRepository
                .findByToken(request.getRefreshToken())
                .orElseThrow(() -> new AppException(ErrorCode.REFRESH_TOKEN_INVALID));

        validateRefreshToken(stored);

        // Rotate: revoke the old token and issue a fresh pair
        stored.setRevoked(true);
        refreshTokenRepository.save(stored);

        log.info("Tokens rotated for user id={}", stored.getUser().getId());
        return issueTokenPair(stored.getUser());
    }

    @Override
    @Transactional
    public void logout(String refreshTokenValue) {
        refreshTokenRepository.findByToken(refreshTokenValue).ifPresentOrElse(
                token -> {
                    token.setRevoked(true);
                    refreshTokenRepository.save(token);
                    log.info("Logout: refresh token revoked for user id={}", token.getUser().getId());
                },
                () -> log.warn("Logout attempted with unknown refresh token")
        );
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    /**
     * Generates a new access + refresh token pair, persists the refresh token,
     * and builds the {@link AuthResponse}.
     */
    private AuthResponse issueTokenPair(User user) {
        UserPrincipal principal = UserPrincipal.create(user);
        String accessToken  = tokenProvider.generateAccessToken(principal);
        String refreshToken = tokenProvider.generateRefreshToken(principal);

        persistRefreshToken(user, refreshToken);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtProperties.getAccessTokenExpirationMs() / 1_000)
                .user(userMapper.toResponse(user))
                .build();
    }

    private void persistRefreshToken(User user, String tokenValue) {
        LocalDateTime expiresAt = LocalDateTime.now()
                .plusSeconds(jwtProperties.getRefreshTokenExpirationMs() / 1_000);

        RefreshToken refreshToken = RefreshToken.builder()
                .token(tokenValue)
                .user(user)
                .expiresAt(expiresAt)
                .revoked(false)
                .build();

        refreshTokenRepository.save(refreshToken);
    }

    private void validateUserDoesNotExist(String username, String email) {
        if (userRepository.existsByUsername(username)) {
            throw new AppException(ErrorCode.USERNAME_ALREADY_EXISTS);
        }
        if (userRepository.existsByEmail(email)) {
            throw new AppException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }
    }

    private void validateRefreshToken(RefreshToken token) {
        if (token.isRevoked()) {
            throw new AppException(ErrorCode.REFRESH_TOKEN_INVALID, "Refresh token has been revoked");
        }
        if (token.isExpired()) {
            throw new AppException(ErrorCode.REFRESH_TOKEN_INVALID, "Refresh token has expired");
        }
    }
}
