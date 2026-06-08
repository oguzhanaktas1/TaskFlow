package com.example.taskman.attachment;

import com.example.taskman.attachment.dto.AttachmentResponse;
import com.example.taskman.attachment.storage.StorageService;
import com.example.taskman.common.exception.ApiException;
import com.example.taskman.task.Task;
import com.example.taskman.task.TaskRepository;
import com.example.taskman.user.User;
import com.example.taskman.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttachmentService {

    private static final long MAX_SIZE_BYTES = 10 * 1024 * 1024L; // 10 MB

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg", "image/png", "image/gif", "image/webp",
            "application/pdf",
            "text/plain", "text/csv",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "application/zip"
    );

    private final AttachmentRepository attachmentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final StorageService storageService;
    private final AttachmentMapper attachmentMapper;

    @Transactional
    public AttachmentResponse upload(Long taskId, MultipartFile file, Long actorId) {
        validateFile(file);

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> ApiException.notFound("Task not found"));
        User uploader = userRepository.findById(actorId)
                .orElseThrow(() -> ApiException.notFound("User not found"));

        String objectKey = buildObjectKey(taskId, file.getOriginalFilename());

        try {
            storageService.upload(objectKey, file.getInputStream(), file.getSize(), file.getContentType());
        } catch (IOException e) {
            throw ApiException.unprocessable("File upload failed: " + e.getMessage());
        }

        Attachment attachment = Attachment.builder()
                .task(task)
                .uploadedBy(uploader)
                .fileName(file.getOriginalFilename())
                .objectKey(objectKey)
                .contentType(file.getContentType())
                .sizeBytes(file.getSize())
                .build();

        return attachmentMapper.toResponse(attachmentRepository.save(attachment));
    }

    @Transactional(readOnly = true)
    public List<AttachmentResponse> findByTask(Long taskId) {
        return attachmentMapper.toResponseList(attachmentRepository.findByTaskIdWithUploader(taskId));
    }

    @Transactional(readOnly = true)
    public String generateDownloadUrl(Long attachmentId) {
        Attachment attachment = getOrThrow(attachmentId);
        return storageService.generatePresignedDownloadUrl(attachment.getObjectKey(), Duration.ofMinutes(5));
    }

    @Transactional
    public void delete(Long attachmentId, Long actorId) {
        Attachment attachment = getOrThrow(attachmentId);
        if (!attachment.getUploadedBy().getId().equals(actorId)) {
            throw ApiException.forbidden("You can only delete your own attachments");
        }
        storageService.delete(attachment.getObjectKey());
        attachmentRepository.delete(attachment);
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw ApiException.badRequest("File is empty");
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            throw ApiException.badRequest("File exceeds maximum size of 10MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw ApiException.badRequest("File type not allowed: " + contentType);
        }
    }

    private String buildObjectKey(Long taskId, String originalFilename) {
        String safeName = StringUtils.cleanPath(originalFilename != null ? originalFilename : "file");
        return "attachments/" + taskId + "/" + UUID.randomUUID() + "/" + safeName;
    }

    private Attachment getOrThrow(Long id) {
        return attachmentRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Attachment not found"));
    }
}
