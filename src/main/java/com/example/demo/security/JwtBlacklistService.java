package com.example.demo.security;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class JwtBlacklistService {
    private final RedisTemplate<String, Object> redis;
    private static final String PREFIX = "jwt:blacklist:";

    public JwtBlacklistService(RedisTemplate<String, Object> redis) { this.redis = redis; }

    public void blacklist(String token, long expiryMs) {
        redis.opsForValue().set(PREFIX + token, true, Duration.ofMillis(expiryMs));
    }

    public boolean isBlacklisted(String token) {
        return Boolean.TRUE.equals(redis.opsForValue().get(PREFIX + token));
    }
}
