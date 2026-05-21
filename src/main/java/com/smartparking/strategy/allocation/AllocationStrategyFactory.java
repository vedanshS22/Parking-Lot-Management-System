package com.smartparking.strategy.allocation;

import com.smartparking.config.ParkingProperties;
import com.smartparking.domain.enums.AllocationStrategyType;
import org.springframework.stereotype.Component;

@Component
public class AllocationStrategyFactory {

    private final FirstAvailableStrategy firstAvailableStrategy;
    private final NearestSpotStrategy nearestSpotStrategy;
    private final SmartAllocationStrategy smartAllocationStrategy;
    private final ParkingProperties parkingProperties;

    public AllocationStrategyFactory(
            FirstAvailableStrategy firstAvailableStrategy,
            NearestSpotStrategy nearestSpotStrategy,
            SmartAllocationStrategy smartAllocationStrategy,
            ParkingProperties parkingProperties) {
        this.firstAvailableStrategy = firstAvailableStrategy;
        this.nearestSpotStrategy = nearestSpotStrategy;
        this.smartAllocationStrategy = smartAllocationStrategy;
        this.parkingProperties = parkingProperties;
    }

    public ParkingAllocationStrategy resolve() {
        AllocationStrategyType type = parkingProperties.getAllocationStrategy();
        return switch (type) {
            case NEAREST_SPOT -> nearestSpotStrategy;
            case SMART -> smartAllocationStrategy;
            case FIRST_AVAILABLE -> firstAvailableStrategy;
        };
    }
}
