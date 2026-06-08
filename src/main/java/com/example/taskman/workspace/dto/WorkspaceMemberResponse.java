package com.example.taskman.workspace.dto;

import com.example.taskman.workspace.WorkspaceRole;

import java.time.Instant;

public record WorkspaceMemberResponse(
        Long id,
        Long userId,
        String email,
        String fullName,
        String avatarUrl,
        WorkspaceRole role,
        Instant joinedAt
) {}
