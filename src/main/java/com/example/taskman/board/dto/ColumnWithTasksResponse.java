package com.example.taskman.board.dto;

import com.example.taskman.task.dto.TaskSummaryResponse;

import java.time.Instant;
import java.util.List;

public record ColumnWithTasksResponse(
        Long id,
        String name,
        Integer position,
        Long boardId,
        Instant createdAt,
        List<TaskSummaryResponse> tasks
) {}
