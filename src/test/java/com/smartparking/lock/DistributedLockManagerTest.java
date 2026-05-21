package com.smartparking.lock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.smartparking.config.ParkingProperties;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

class DistributedLockManagerTest {

    @Test
    void lockDisabledAlwaysSucceeds() {
        ParkingProperties props = new ParkingProperties();
        props.setRedisLockEnabled(false);

        DistributedLockManager manager = new DistributedLockManager(mock(StringRedisTemplate.class), props);
        assertThat(manager.tryLock("allocate:CAR")).isTrue();
    }

    @Test
    void lockEnabledUsesRedis() {
        ParkingProperties props = new ParkingProperties();
        props.setRedisLockEnabled(true);
        props.setLockTtlSeconds(5);

        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        @SuppressWarnings("unchecked")
        ValueOperations<String, String> ops = mock(ValueOperations.class);
        when(redis.opsForValue()).thenReturn(ops);
        when(ops.setIfAbsent(anyString(), anyString(), any(Duration.class))).thenReturn(true);

        DistributedLockManager manager = new DistributedLockManager(redis, props);
        assertThat(manager.tryLock("allocate:CAR")).isTrue();
    }
}
