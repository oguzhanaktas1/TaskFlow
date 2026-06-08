package com.example.taskman.websocket.dto;

import com.example.taskman.notification.NotificationType;

import java.time.Instant;

public record WsNotificationMessage(
        Long notificationId,
        NotificationType type,
        String message,
        Long workspaceId,
        Long boardId,
        Long taskId,
        Instant createdAt
) {}
