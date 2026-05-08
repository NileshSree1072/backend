package com.intern.backend.scheduler;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class NotificationScheduler {

    private final StringRedisTemplate redisTemplate;

    public NotificationScheduler(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Scheduled(fixedRate = 300000)
    public void processPendingNotifications() {
        Set<String> users = redisTemplate.opsForSet().members("pending_users");

        if (users == null || users.isEmpty()) {
            return;
        }

        for (String userId : users) {
            String key = "pending:user:" + userId;

            String message;
            while ((message = redisTemplate.opsForList().leftPop(key)) != null) {
                System.out.println("SCHEDULED PUSH to user " + userId + ": " + message);
            }

            redisTemplate.opsForSet().remove("pending_users", userId);
        }
    }
}