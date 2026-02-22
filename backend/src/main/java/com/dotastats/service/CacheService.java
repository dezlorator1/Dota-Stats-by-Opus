package com.dotastats.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class CacheService {

    private static final Logger logger = LoggerFactory.getLogger(CacheService.class);
    private static final String COOLDOWN_PREFIX = "cooldown:";

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    public <T> T getFromRedis(String key, Class<T> type) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value != null) {
                logger.info("Redis HIT for key: {}", key);
                if (type.isInstance(value)) {
                    return type.cast(value);
                }
                // Value might be a LinkedHashMap from JSON serialization, convert it
                return objectMapper.convertValue(value, type);
            }
            logger.info("Redis MISS for key: {}", key);
            return null;
        } catch (Exception e) {
            logger.warn("Redis error for key {}: {}", key, e.getMessage());
            return null;
        }
    }

    public void saveToRedis(String key, Object value, Duration ttl) {
        try {
            redisTemplate.opsForValue().set(key, value, ttl);
            logger.info("Saved to Redis: key={}, ttl={}", key, ttl);
        } catch (Exception e) {
            logger.warn("Failed to save to Redis for key {}: {}", key, e.getMessage());
        }
    }

    public boolean isRefreshOnCooldown(long accountId) {
        try {
            Boolean exists = redisTemplate.hasKey(COOLDOWN_PREFIX + accountId);
            return Boolean.TRUE.equals(exists);
        } catch (Exception e) {
            logger.warn("Redis error checking cooldown for account {}: {}", accountId, e.getMessage());
            return false;
        }
    }

    public void setRefreshCooldown(long accountId) {
        try {
            redisTemplate.opsForValue().set(COOLDOWN_PREFIX + accountId, "active", Duration.ofSeconds(120));
            logger.info("Set refresh cooldown for account {}", accountId);
        } catch (Exception e) {
            logger.warn("Failed to set cooldown for account {}: {}", accountId, e.getMessage());
        }
    }
}
