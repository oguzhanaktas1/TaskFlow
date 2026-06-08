package com.example.taskman.task.event;

public record TaskAssignedEvent(
        Long taskId,
        String taskTitle,
        Long boardId,
        Long workspaceId,
        Long actorId,
        Long assigneeId
) {}
