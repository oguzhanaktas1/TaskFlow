package com.example.taskman.board.dto;

import jakarta.validation.constraints.Size;

public record UpdateColumnRequest(
        @Size(min = 1, max = 100) String name,
        Integer position
) {}
