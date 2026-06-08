package com.example.taskman.user.dto;

public record UserResponse(
        Long id,
        String email,
        String fullName,
        String avatarUrl
) {}
