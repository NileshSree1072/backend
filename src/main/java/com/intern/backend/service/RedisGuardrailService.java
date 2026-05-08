package com.intern.backend.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RedisGuardrailService {

    private final StringRedisTemplate redisTemplate;

    public RedisGuardrailService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public long incrementBotInteraction(Long postId) {
        String key = "post:" + postId + ":bot_count";
        return redisTemplate.opsForValue().increment(key);
    }

    public void decrementBotInteraction(Long postId) {
        String key = "post:" + postId + ":bot_count";
        redisTemplate.opsForValue().decrement(key);
    }

    public boolean canSendNotification(Long userId) {
        String key = "notif_cooldown:user:" + userId;
        return !Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    public void setNotificationCooldown(Long userId) {
        String key = "notif_cooldown:user:" + userId;
        redisTemplate.opsForValue().set(key, "1", Duration.ofMinutes(15));
    }

    public void incrementViralityScore(Long postId) {
        String key = "post:" + postId + ":virality_score";
        redisTemplate.opsForValue().increment(key);
    }

    public String getViralityScore(Long postId) {
        String key = "post:" + postId + ":virality_score";
        return redisTemplate.opsForValue().get(key);
    }

    public boolean tryAcquireBotSlot(Long postId) {
        String key = "post:" + postId + ":bot_count";

        Long count = redisTemplate.opsForValue().increment(key);

        if (count != null && count <= 100) {
            return true;
        }

        redisTemplate.opsForValue().decrement(key);
        return false;
    }
}