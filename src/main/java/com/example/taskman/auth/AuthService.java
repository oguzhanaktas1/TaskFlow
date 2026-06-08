package com.example.taskman.auth;

import com.example.taskman.auth.dto.*;
import com.example.taskman.common.exception.ApiException;
import com.example.taskman.common.security.JwtService;
import com.example.taskman.user.User;
import com.example.taskman.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    @Value("${app.jwt.access-ttl}")
    private long accessTtl;

    @Transactional
    public void register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.email())) {
            throw ApiException.conflict("Email already registered");
        }
        User user = User.builder()
                .email(req.email())
                .passwordHash(passwordEncoder.encode(req.password()))
                .fullName(req.fullName())
                .build();
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> ApiException.unauthorized("Invalid credentials"));

        if (!user.isActive()) {
            throw ApiException.forbidden("Account is disabled");
        }
        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw ApiException.unauthorized("Invalid credentials");
        }

        return buildTokens(user);
    }

    @Transactional(readOnly = true)
    public TokenResponse refresh(RefreshRequest req) {
        String token = req.refreshToken();

        if (!jwtService.isTokenValid(token)) {
            throw ApiException.unauthorized("Refresh token is invalid or expired");
        }

        Long userId = jwtService.extractUserId(token);
        String jti = jwtService.extractJti(token);

        if (!refreshTokenService.exists(userId, jti)) {
            throw ApiException.unauthorized("Refresh token has been revoked");
        }

        // Rotate: eski token'ı sil, yeni token çift üret
        refreshTokenService.revoke(userId, jti);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.unauthorized("User not found"));

        return buildTokens(user);
    }

    public void logout(String rawRefreshToken) {
        try {
            Long userId = jwtService.extractUserId(rawRefreshToken);
            String jti = jwtService.extractJti(rawRefreshToken);
            refreshTokenService.revoke(userId, jti);
        } catch (Exception ignored) {
            // Geçersiz token'da sessizce devam — logout her koşulda başarılı sayılır
        }
    }

    public void logoutAll(Long userId) {
        refreshTokenService.revokeAll(userId);
    }

    private TokenResponse buildTokens(User user) {
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail());
        String refreshToken = jwtService.generateRefreshToken(user.getId());
        String jti = jwtService.extractJti(refreshToken);
        refreshTokenService.store(user.getId(), jti);
        return TokenResponse.of(accessToken, refreshToken, accessTtl);
    }
}
