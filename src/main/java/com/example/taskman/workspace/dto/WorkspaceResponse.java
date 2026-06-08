package com.example.taskman.workspace.dto;

import java.time.Instant;

public record WorkspaceResponse(
        Long id,
        String name,
        String slug,
        Long ownerId,
        Instant createdAt
) {}
