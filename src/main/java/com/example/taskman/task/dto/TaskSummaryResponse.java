package com.example.taskman.task.dto;

import com.example.taskman.task.TaskPriority;

import java.time.Instant;
import java.util.List;

public record TaskSummaryResponse(
        Long id,
        String title,
        TaskPriority priority,
        Instant dueDate,
        Double position,
        Long columnId,
        List<Assignee> assignees
) {
    public record Assignee(Long id, String fullName, String avatarUrl) {}
}
