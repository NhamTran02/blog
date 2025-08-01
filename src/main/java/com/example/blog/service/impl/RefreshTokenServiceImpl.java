package com.example.blog.service.impl;

import com.example.blog.dto.auth.JwtAuthResponse;
import com.example.blog.exception.BlogApiException;
import com.example.blog.model.RefreshToken;
import com.example.blog.model.User;
import com.example.blog.repository.RefreshTokenRepository;
import com.example.blog.security.CustomUserDetails;
import com.example.blog.security.JwtService;
import com.example.blog.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;

    @Value("${app.jwt.expiration.refresh}")
    private Long refreshTokenDurationMs;

    @Transactional
    public RefreshToken createRefreshToken(User user) {
        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plusMillis(refreshTokenDurationMs))
                .build();

        // Delete any existing refresh tokens for this user
        refreshTokenRepository.deleteByUser(user);

        return refreshTokenRepository.save(refreshToken);
    }

    @Transactional
    public JwtAuthResponse refreshAccessToken(String token) {
        RefreshToken refreshToken = verifyExpiration(token);
        User user = refreshToken.getUser();

        String accessToken = jwtService.generateAccessToken(new CustomUserDetails(user));

        return JwtAuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .tokenType("Bearer")
                .expiresIn(3600L)
                .username(user.getUsername())
                .role(user.getRole().name())
                .build();
    }

    @Transactional
    public void deleteByToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new BlogApiException(HttpStatus.NOT_FOUND, "Refresh token not found"));
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
    }

    private RefreshToken verifyExpiration(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new BlogApiException(HttpStatus.NOT_FOUND, "Refresh token not found"));

        if (refreshToken.getExpiryDate().isBefore(Instant.now()) || refreshToken.isRevoked()) {
            refreshTokenRepository.delete(refreshToken);
            throw new BlogApiException(HttpStatus.UNAUTHORIZED, "Refresh token was expired or revoked");
        }

        return refreshToken;
    }

    @Scheduled(cron = "0 0 * * * *") // Run every hour
    @Transactional
    public void cleanupExpiredTokens() {
        refreshTokenRepository.deleteAllRevoked();
    }
}