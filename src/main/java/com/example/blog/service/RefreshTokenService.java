package com.example.blog.service;

import com.example.blog.dto.auth.JwtAuthResponse;
import com.example.blog.model.RefreshToken;
import com.example.blog.model.User;

public interface RefreshTokenService {
    RefreshToken createRefreshToken(User user);
    JwtAuthResponse refreshAccessToken(String token);
    void deleteByToken(String token);
}
