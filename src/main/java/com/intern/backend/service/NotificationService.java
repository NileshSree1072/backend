package com.intern.backend.service;

import com.intern.backend.entity.User;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final StringRedisTemplate redisTemplate;
    private final UserService userService;
    private final RedisGuardrailService redisGuardrailService;

    public NotificationService(StringRedisTemplate redisTemplate,
                               UserService userService,
                               RedisGuardrailService redisGuardrailService) {
        this.redisTemplate = redisTemplate;
        this.userService = userService;
        this.redisGuardrailService = redisGuardrailService;
    }

    public void handleNotification(Long userId, String message) {
        User user = userService.getUser(userId);

        if (user.getIsPremium()) {
            System.out.println("PREMIUM PUSH: " + message);
            return;
        }

        if (redisGuardrailService.canSendNotification(userId)) {
            System.out.println("PUSH SENT: " + message);
            redisGuardrailService.setNotificationCooldown(userId);
        } else {
            redisTemplate.opsForList().rightPush("pending:user:" + userId, message);
            redisTemplate.opsForSet().add("pending_users", userId.toString());
        }
    }
}