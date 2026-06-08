package com.example.taskman.task.dto;

import jakarta.validation.constraints.NotNull;

public record AssigneeRequest(@NotNull Long userId) {}
