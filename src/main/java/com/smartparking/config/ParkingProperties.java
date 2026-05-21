package com.smartparking.config;

import com.smartparking.domain.enums.AllocationStrategyType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "parking")
@Getter
@Setter
public class ParkingProperties {

    private AllocationStrategyType allocationStrategy = AllocationStrategyType.FIRST_AVAILABLE;
    private boolean redisLockEnabled = false;
    private int lockTtlSeconds = 10;
}
