package com.example.taskman.task.event;

import java.util.List;

public record TaskMovedEvent(
        Long taskId,
        String taskTitle,
        Long boardId,
        Long workspaceId,
        Long actorId,
        Long fromColumnId,
        String fromColumnName,
        Long toColumnId,
        String toColumnName,
        List<Long> assigneeIds
) {}
