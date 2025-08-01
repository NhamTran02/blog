package com.example.blog.service;

import com.example.blog.dto.auth.JwtAuthResponse;
import com.example.blog.dto.auth.LoginRequest;
import com.example.blog.dto.auth.RegisterRequest;

public interface AuthService {
    void register(RegisterRequest request);
    JwtAuthResponse login(LoginRequest request);
    JwtAuthResponse refreshToken(String refreshToken);
    void logout(String refreshToken);
}
