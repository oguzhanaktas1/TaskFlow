package com.example.taskman.attachment.storage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

/**
 * Testler ve MinIO olmayan ortamlar için yerel disk depolama.
 * Presigned URL yerine dahili indirme endpoint'i URL'si döner.
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "app.storage.type", havingValue = "local", matchIfMissing = true)
public class LocalStorageService implements StorageService {

    @Value("${app.storage.local.path:./uploads}")
    private String uploadPath;

    @Override
    public void upload(String objectKey, InputStream data, long sizeBytes, String contentType) {
        try {
            Path target = Paths.get(uploadPath, objectKey);
            Files.createDirectories(target.getParent());
            Files.copy(data, target, StandardCopyOption.REPLACE_EXISTING);
            log.debug("Local upload: {}", target);
        } catch (IOException e) {
            throw new RuntimeException("Local file upload failed: " + e.getMessage(), e);
        }
    }

    @Override
    public String generatePresignedDownloadUrl(String objectKey, Duration expiry) {
        return "/api/v1/attachments/stream/" + objectKey;
    }

    @Override
    public void delete(String objectKey) {
        try {
            Files.deleteIfExists(Paths.get(uploadPath, objectKey));
        } catch (IOException e) {
            log.warn("Local delete failed for key={}", objectKey, e);
        }
    }
}
