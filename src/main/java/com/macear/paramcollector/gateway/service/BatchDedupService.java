package com.macear.paramcollector.gateway.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
public class BatchDedupService {

    private final StringRedisTemplate redisTemplate;

    public BatchDedupService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean tryMarkProcessing(UUID batchId) {
        String key = key(batchId);

        Boolean success = redisTemplate.opsForValue()
                .setIfAbsent(key, "processing", Duration.ofDays(1));

        return Boolean.TRUE.equals(success);
    }

    public boolean isAccepted(UUID batchId) {
        String key = key(batchId);
        return redisTemplate.hasKey(key);
    }

    public void markAccepted(UUID batchId) {
        String key = key(batchId);
        redisTemplate.opsForValue().set(key, "accepted", Duration.ofDays(1));
    }

    public void clear(UUID batchId) {
        redisTemplate.delete(key(batchId));
    }

    private String key(UUID batchId) {
        return "batch:accepted:" + batchId;
    }
}
