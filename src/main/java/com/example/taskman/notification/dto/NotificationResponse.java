package com.example.taskman.notification.dto;

import com.example.taskman.notification.NotificationType;

import java.time.Instant;

public record NotificationResponse(
        Long id,
        NotificationType type,
        String message,
        boolean read,
        Long workspaceId,
        Long boardId,
        Long taskId,
        Instant createdAt
) {}
