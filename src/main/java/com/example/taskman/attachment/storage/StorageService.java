package com.example.taskman.attachment.storage;

import java.io.InputStream;
import java.time.Duration;

public interface StorageService {

    /**
     * Dosyayı depolar ve objectKey'i döner.
     */
    void upload(String objectKey, InputStream data, long sizeBytes, String contentType);

    /**
     * İndirme için geçici URL üretir (örn. 5 dakika).
     */
    String generatePresignedDownloadUrl(String objectKey, Duration expiry);

    /**
     * Dosyayı depodan siler.
     */
    void delete(String objectKey);
}
