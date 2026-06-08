package com.example.taskman.task.event;

public record TaskCreatedEvent(
        Long taskId,
        String taskTitle,
        Long columnId,
        Long boardId,
        Long workspaceId,
        Long actorId
) {}
