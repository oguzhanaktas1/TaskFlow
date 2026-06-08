package com.example.taskman.attachment.dto;

import java.time.Instant;

public record AttachmentResponse(
        Long id,
        Long taskId,
        Long uploadedById,
        String uploadedByName,
        String fileName,
        String contentType,
        Long sizeBytes,
        Instant createdAt
) {}
