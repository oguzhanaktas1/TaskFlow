package com.example.taskman.attachment;

import com.example.taskman.attachment.dto.AttachmentResponse;
import com.example.taskman.attachment.dto.DownloadUrlResponse;
import com.example.taskman.common.response.ApiResponse;
import com.example.taskman.common.security.SecurityUtils;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Attachments")
public class AttachmentController {

    private final AttachmentService attachmentService;

    @PostMapping(value = "/api/v1/tasks/{taskId}/attachments",
                 consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("@accessGuard.canAccessTask(#taskId)")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AttachmentResponse> upload(@PathVariable Long taskId,
                                                   @RequestParam("file") MultipartFile file) {
        return ApiResponse.ok(attachmentService.upload(taskId, file, SecurityUtils.currentUserId()));
    }

    @GetMapping("/api/v1/tasks/{taskId}/attachments")
    @PreAuthorize("@accessGuard.canAccessTask(#taskId)")
    public ApiResponse<List<AttachmentResponse>> list(@PathVariable Long taskId) {
        return ApiResponse.ok(attachmentService.findByTask(taskId));
    }

    @GetMapping("/api/v1/attachments/{id}/download")
    @PreAuthorize("@accessGuard.canAccessAttachment(#id)")
    public ApiResponse<DownloadUrlResponse> downloadUrl(@PathVariable Long id) {
        String url = attachmentService.generateDownloadUrl(id);
        Instant expiresAt = Instant.now().plus(Duration.ofMinutes(5));
        return ApiResponse.ok(new DownloadUrlResponse(url, expiresAt));
    }

    @DeleteMapping("/api/v1/attachments/{id}")
    @PreAuthorize("@accessGuard.canAccessAttachment(#id)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        attachmentService.delete(id, SecurityUtils.currentUserId());
        return ResponseEntity.noContent().build();
    }
}
