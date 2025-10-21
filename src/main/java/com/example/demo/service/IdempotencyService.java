package com.example.demo.service;

import com.example.demo.entity.UniqueEvent;
import com.example.demo.repository.UniqueEventRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class IdempotencyService {
    private final UniqueEventRepository repo;
    private final RedisTemplate<String, Object> redis;
    private static final String IDEM_CACHE_PREFIX = "idempotency:";


    public IdempotencyService(UniqueEventRepository repo, RedisTemplate<String, Object> redis) {
        this.repo = repo; this.redis = redis;
    }

    @Transactional
    public boolean tryConsume(String eventId) {
        String key = IDEM_CACHE_PREFIX + eventId;
        Boolean exists = (Boolean) redis.opsForValue().get(key);
        if (Boolean.TRUE.equals(exists)) return false;


        if (repo.findByEventId(eventId).isPresent()) {
            redis.opsForValue().set(key, true, Duration.ofMinutes(30));
            return false;
        }

        repo.save(new UniqueEvent(eventId));
        redis.opsForValue().set(key, true, Duration.ofMinutes(30));
        return true;
    }
}
