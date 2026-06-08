package com.example.taskman.common.ratelimit;

import com.example.taskman.common.exception.ErrorResponse;
import com.example.taskman.common.response.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    /** Requests per minute for general API paths. */
    private static final int DEFAULT_LIMIT = 200;
    /** Stricter limit for auth endpoints — brute-force protection. */
    private static final int AUTH_LIMIT    = 60;
    private static final int WINDOW_SECONDS = 60;

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    public RateLimitInterceptor(StringRedisTemplate redis, ObjectMapper objectMapper) {
        this.redis = redis;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                              HttpServletResponse response,
                              Object handler) throws Exception {
        String ip    = resolveClientIp(request);
        String path  = request.getRequestURI();
        int limit    = path.startsWith("/api/v1/auth/") ? AUTH_LIMIT : DEFAULT_LIMIT;
        long window  = Instant.now().getEpochSecond() / WINDOW_SECONDS;
        String key   = "rate:" + ip + ":" + window;

        Long count = redis.opsForValue().increment(key);
        if (count == null) count = 1L;
        if (count == 1) {
            // Set TTL on first increment — 2× window so the key survives the full window
            redis.expire(key, Duration.ofSeconds(WINDOW_SECONDS * 2));
        }

        response.addHeader("X-RateLimit-Limit",     String.valueOf(limit));
        response.addHeader("X-RateLimit-Remaining", String.valueOf(Math.max(0, limit - count)));
        response.addHeader("X-RateLimit-Reset",     String.valueOf((window + 1) * WINDOW_SECONDS));

        if (count > limit) {
            write429(response, limit);
            return false;
        }
        return true;
    }

    private String resolveClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private void write429(HttpServletResponse response, int limit) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ApiResponse<Void> body = ApiResponse.error(
                ErrorResponse.of("RATE_LIMIT_EXCEEDED",
                        "Too many requests. Limit is " + limit + " req/min."));
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
