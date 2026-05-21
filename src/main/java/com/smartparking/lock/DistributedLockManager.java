package com.smartparking.lock;

import com.smartparking.config.ParkingProperties;
import java.time.Duration;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class DistributedLockManager {

    private static final Logger log = LoggerFactory.getLogger(DistributedLockManager.class);
    private static final String LOCK_PREFIX = "parking:lock:";

    private final StringRedisTemplate redisTemplate;
    private final ParkingProperties parkingProperties;

    public DistributedLockManager(StringRedisTemplate redisTemplate, ParkingProperties parkingProperties) {
        this.redisTemplate = redisTemplate;
        this.parkingProperties = parkingProperties;
    }

    public boolean tryLock(String resourceKey) {
        if (!parkingProperties.isRedisLockEnabled()) {
            return true;
        }
        String token = UUID.randomUUID().toString();
        Boolean acquired = redisTemplate
                .opsForValue()
                .setIfAbsent(
                        LOCK_PREFIX + resourceKey,
                        token,
                        Duration.ofSeconds(parkingProperties.getLockTtlSeconds()));
        if (Boolean.FALSE.equals(acquired)) {
            log.warn("Failed to acquire Redis lock for {}", resourceKey);
        }
        return Boolean.TRUE.equals(acquired);
    }

    public void unlock(String resourceKey) {
        if (!parkingProperties.isRedisLockEnabled()) {
            return;
        }
        redisTemplate.delete(LOCK_PREFIX + resourceKey);
    }
}
