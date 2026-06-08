package com.example.taskman.board.dto;

import java.time.Instant;

public record BoardSummaryResponse(
        Long id,
        String name,
        String description,
        Long workspaceId,
        Instant createdAt
) {}
