package com.smartparking.strategy.allocation;

import static org.assertj.core.api.Assertions.assertThat;

import com.smartparking.config.ParkingProperties;
import com.smartparking.domain.enums.AllocationStrategyType;
import org.junit.jupiter.api.Test;

class AllocationStrategyFactoryTest {

    @Test
    void resolvesFirstAvailableStrategy() {
        var factory = factoryWith(AllocationStrategyType.FIRST_AVAILABLE);
        assertThat(factory.resolve()).isInstanceOf(FirstAvailableStrategy.class);
    }

    @Test
    void resolvesNearestSpotStrategy() {
        var factory = factoryWith(AllocationStrategyType.NEAREST_SPOT);
        assertThat(factory.resolve()).isInstanceOf(NearestSpotStrategy.class);
    }

    @Test
    void resolvesSmartStrategy() {
        var factory = factoryWith(AllocationStrategyType.SMART);
        assertThat(factory.resolve()).isInstanceOf(SmartAllocationStrategy.class);
    }

    private static AllocationStrategyFactory factoryWith(AllocationStrategyType type) {
        ParkingProperties props = new ParkingProperties();
        props.setAllocationStrategy(type);
        return new AllocationStrategyFactory(
                new FirstAvailableStrategy(), new NearestSpotStrategy(), new SmartAllocationStrategy(), props);
    }
}
