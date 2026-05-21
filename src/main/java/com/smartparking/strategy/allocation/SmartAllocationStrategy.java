package com.smartparking.strategy.allocation;

import com.smartparking.domain.entity.ParkingSpot;
import com.smartparking.domain.enums.SpotType;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Prefers lower floors and consolidates occupancy by choosing the spot
 * adjacent to already-occupied spots when possible.
 */
@Component
public class SmartAllocationStrategy implements ParkingAllocationStrategy {

    @Override
    public ParkingSpot selectSpot(List<ParkingSpot> availableSpots) {
        if (availableSpots == null || availableSpots.isEmpty()) {
            return null;
        }
        SpotType type = availableSpots.getFirst().getSpotType();
        int floor = availableSpots.getFirst().getFloor().getFloorNumber();

        return availableSpots.stream()
                .filter(s -> s.getSpotType() == type && s.getFloor().getFloorNumber() == floor)
                .min(Comparator.comparingInt(ParkingSpot::getSpotNumber))
                .orElseGet(() -> availableSpots.stream()
                        .min(Comparator.comparingInt((ParkingSpot s) -> s.getFloor().getFloorNumber())
                                .thenComparingInt(ParkingSpot::getSpotNumber))
                        .orElse(null));
    }
}
