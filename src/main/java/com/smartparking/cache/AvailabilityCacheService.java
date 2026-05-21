package com.smartparking.cache;

import com.smartparking.domain.enums.SpotType;
import com.smartparking.repository.ParkingSpotRepository;
import java.time.Duration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class AvailabilityCacheService {

    private static final String KEY_PREFIX = "parking:availability:";
    private static final Duration TTL = Duration.ofMinutes(2);

    private final StringRedisTemplate redisTemplate;
    private final ParkingSpotRepository parkingSpotRepository;

    public AvailabilityCacheService(
            StringRedisTemplate redisTemplate, ParkingSpotRepository parkingSpotRepository) {
        this.redisTemplate = redisTemplate;
        this.parkingSpotRepository = parkingSpotRepository;
    }

    public long getAvailableCount(SpotType spotType) {
        String key = KEY_PREFIX + spotType.name();
        String cached = redisTemplate.opsForValue().get(key);
        if (cached != null) {
            return Long.parseLong(cached);
        }
        long count = parkingSpotRepository.countAvailableByType(spotType);
        redisTemplate.opsForValue().set(key, String.valueOf(count), TTL);
        return count;
    }

    public void invalidate(SpotType spotType) {
        redisTemplate.delete(KEY_PREFIX + spotType.name());
        redisTemplate.delete(KEY_PREFIX + "ALL");
    }

    public void invalidateAll() {
        for (SpotType type : SpotType.values()) {
            invalidate(type);
        }
    }
}
