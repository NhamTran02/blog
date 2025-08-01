package com.example.blog.service.impl;

import com.example.blog.dto.user.UserResponse;
import com.example.blog.dto.user.UserUpdateRequest;
import com.example.blog.exception.ResourceNotFoundException;
import com.example.blog.model.User;
import com.example.blog.repository.UserRepository;
import com.example.blog.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public List<UserResponse> getAllUser() {
        return userRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }


    public UserResponse getUserById(Long id) {
        User user = getUser(id);
        return mapToDto(user);
    }



    @Override
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        User user = getUser(id);
        validateOwnerOrAdmin(user);
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        return mapToDto(userRepository.save(user));
    }

    @Override
    public void deleteUserById(Long id) {
        User user = getUser(id);
        validateOwnerOrAdmin(user);
        userRepository.delete(user);
    }

    private User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }

    private UserResponse mapToDto(User user) {
        UserResponse dto = new UserResponse();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole().name());
        return dto;
    }

    private void validateOwnerOrAdmin(User user) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!user.getUsername().equals(currentUsername) &&
                !user.getRole().name().equals("ADMIN")) {
            throw new RuntimeException("Not allowed to modify/delete this user");
        }
    }
}
