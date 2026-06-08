package com.example.taskman.board.dto;

import java.time.Instant;
import java.util.List;

public record BoardDetailResponse(
        Long id,
        String name,
        String description,
        Long workspaceId,
        Instant createdAt,
        List<ColumnWithTasksResponse> columns
) {}
