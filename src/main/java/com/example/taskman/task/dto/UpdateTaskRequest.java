package com.example.taskman.task.dto;

import com.example.taskman.task.TaskPriority;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record UpdateTaskRequest(
        @Size(max = 500) String title,
        @Size(max = 10000) String description,
        TaskPriority priority,
        Instant dueDate
) {}
