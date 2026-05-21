package com.smartparking.strategy.allocation;

import static org.assertj.core.api.Assertions.assertThat;

import com.smartparking.domain.entity.ParkingFloor;
import com.smartparking.domain.entity.ParkingSpot;
import com.smartparking.domain.enums.SpotType;
import java.util.List;
import org.junit.jupiter.api.Test;

class AllocationStrategyTest {

    @Test
    void firstAvailableReturnsFirstElement() {
        var strategy = new FirstAvailableStrategy();
        var spots = List.of(spot(2, 5), spot(1, 1));
        assertThat(strategy.selectSpot(spots).getSpotNumber()).isEqualTo(5);
    }

    @Test
    void nearestSpotPrefersLowerFloor() {
        var strategy = new NearestSpotStrategy();
        var spots = List.of(spot(3, 1), spot(1, 10));
        assertThat(strategy.selectSpot(spots).getFloor().getFloorNumber()).isEqualTo(1);
    }

    @Test
    void smartStrategyReturnsNullForEmptyList() {
        var strategy = new SmartAllocationStrategy();
        assertThat(strategy.selectSpot(List.of())).isNull();
    }

    @Test
    void firstAvailableReturnsNullWhenEmpty() {
        assertThat(new FirstAvailableStrategy().selectSpot(List.of())).isNull();
    }

    private static ParkingSpot spot(int floor, int number) {
        ParkingFloor f = new ParkingFloor();
        f.setFloorNumber(floor);
        ParkingSpot s = new ParkingSpot();
        s.setFloor(f);
        s.setSpotNumber(number);
        s.setSpotType(SpotType.CAR);
        return s;
    }
}
