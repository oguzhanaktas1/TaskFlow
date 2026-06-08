package com.example.taskman.attachment.dto;

import java.time.Instant;

public record DownloadUrlResponse(String url, Instant expiresAt) {}
