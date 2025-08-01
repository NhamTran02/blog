package com.example.blog.service;

import com.example.blog.dto.user.UserResponse;
import com.example.blog.dto.user.UserUpdateRequest;

import java.util.List;

public interface UserService {
    List<UserResponse> getAllUser();
    UserResponse getUserById(Long id);
    UserResponse updateUser(Long id, UserUpdateRequest userUpdateRequest);
    void deleteUserById(Long id);
}
