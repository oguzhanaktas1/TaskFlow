package com.example.taskman.user.dto;

import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @Size(min = 2, max = 255) String fullName,
        @Size(max = 512) String avatarUrl
) {}
