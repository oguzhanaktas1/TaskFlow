package com.example.taskman.task.dto;

import com.example.taskman.task.TaskPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record CreateTaskRequest(
        @NotBlank @Size(max = 500) String title,
        @Size(max = 10000) String description,
        @NotNull Long columnId,
        TaskPriority priority,
        Instant dueDate
) {}
