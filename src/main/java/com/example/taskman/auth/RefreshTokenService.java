package com.example.taskman.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final StringRedisTemplate redis;

    @Value("${app.jwt.refresh-ttl}")
    private long refreshTtl;

    public void store(Long userId, String jti) {
        redis.opsForValue().set(key(userId, jti), "1", Duration.ofSeconds(refreshTtl));
    }

    public boolean exists(Long userId, String jti) {
        return Boolean.TRUE.equals(redis.hasKey(key(userId, jti)));
    }

    public void revoke(Long userId, String jti) {
        redis.delete(key(userId, jti));
    }

    /** Tüm cihazlardan çıkış. KEYS komutu — tek sunucu kurulumu için kabul edilebilir. */
    public void revokeAll(Long userId) {
        Set<String> keys = redis.keys("refresh:" + userId + ":*");
        if (keys != null && !keys.isEmpty()) {
            redis.delete(keys);
        }
    }

    private static String key(Long userId, String jti) {
        return "refresh:" + userId + ":" + jti;
    }
}
