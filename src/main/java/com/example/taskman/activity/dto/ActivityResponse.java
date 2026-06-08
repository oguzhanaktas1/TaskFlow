package com.example.taskman.activity.dto;

import java.time.Instant;

public record ActivityResponse(
        Long id,
        Long workspaceId,
        Long boardId,
        Long taskId,
        Long actorId,
        String action,
        Object metadata,
        Instant createdAt
) {}
