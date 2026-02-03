package com.ep.service;

import com.ep.dto.ApiResponse;
import com.ep.dto.AuthDto.*;
import com.ep.entity.User;
import com.ep.repository.UserMapper;
import com.ep.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public ApiResponse<AuthResponse> register(RegisterRequest request) {
        // Check if email already exists
        if (userMapper.findByEmail(request.getEmail()) != null) {
            return ApiResponse.error("AUTH_001", "Email already registered");
        }

        // Check if username already exists
        if (userMapper.findByUsername(request.getUsername()) != null) {
            return ApiResponse.error("AUTH_002", "Username already taken");
        }

        // Create new user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(1); // Regular user
        user.setStatus(1); // Active
        user.setEmailVerified(0);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userMapper.insert(user);

        return createAuthResponse(user);
    }

    public ApiResponse<AuthResponse> login(LoginRequest request) {
        User user = userMapper.findByEmail(request.getEmail());

        if (user == null) {
            return ApiResponse.error("AUTH_003", "Invalid credentials");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ApiResponse.error("AUTH_003", "Invalid credentials");
        }

        // Update last login
        user.setLastLoginAt(LocalDateTime.now());
        userMapper.updateById(user);

        return createAuthResponse(user);
    }

    public ApiResponse<AuthResponse> refresh(RefreshRequest request) {
        String refreshToken = request.getRefreshToken();

        if (!tokenProvider.validateToken(refreshToken)) {
            return ApiResponse.error("AUTH_004", "Invalid refresh token");
        }

        String tokenType = tokenProvider.getTokenType(refreshToken);
        if (!"refresh".equals(tokenType)) {
            return ApiResponse.error("AUTH_004", "Invalid refresh token");
        }

        Long userId = tokenProvider.getUserId(refreshToken);
        User user = userMapper.selectById(userId);

        if (user == null || user.getStatus() != 1) {
            return ApiResponse.error("AUTH_005", "User not found or inactive");
        }

        return createAuthResponse(user);
    }

    public UserResponse getCurrentUser(User user) {
        return toUserResponse(user);
    }

    private ApiResponse<AuthResponse> createAuthResponse(User user) {
        String accessToken = tokenProvider.generateAccessToken(user.getId(), user.getEmail());
        String refreshToken = tokenProvider.generateRefreshToken(user.getId(), user.getEmail());

        AuthResponse response = new AuthResponse();
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setUser(toUserResponse(user));

        return ApiResponse.success(response);
    }

    private UserResponse toUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setNickname(user.getNickname());
        response.setAvatarUrl(user.getAvatarUrl());
        response.setBio(user.getBio());
        response.setRole(user.getRole());
        return response;
    }
}
