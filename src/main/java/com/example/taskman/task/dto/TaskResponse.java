package com.example.taskman.task.dto;

import com.example.taskman.task.TaskPriority;

import java.time.Instant;
import java.util.List;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskPriority priority,
        Instant dueDate,
        Double position,
        Long columnId,
        Long boardId,
        Long createdById,
        List<TaskSummaryResponse.Assignee> assignees,
        Instant createdAt,
        Instant updatedAt,
        Long version
) {}
