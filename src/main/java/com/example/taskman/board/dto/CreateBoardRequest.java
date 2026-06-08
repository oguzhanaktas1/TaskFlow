package com.example.taskman.board.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateBoardRequest(
        @NotBlank @Size(min = 2, max = 255) String name,
        @Size(max = 2000) String description
) {}
