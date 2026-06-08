package com.example.taskman.board.dto;

import java.time.Instant;

public record ColumnResponse(
        Long id,
        String name,
        Integer position,
        Long boardId,
        Instant createdAt
) {}
