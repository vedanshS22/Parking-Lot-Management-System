package com.smartparking.strategy.allocation;

import com.smartparking.domain.entity.ParkingSpot;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class NearestSpotStrategy implements ParkingAllocationStrategy {

    @Override
    public ParkingSpot selectSpot(List<ParkingSpot> availableSpots) {
        if (availableSpots == null || availableSpots.isEmpty()) {
            return null;
        }
        return availableSpots.stream()
                .min(Comparator.comparingInt((ParkingSpot s) -> s.getFloor().getFloorNumber())
                        .thenComparingInt(ParkingSpot::getSpotNumber))
                .orElse(null);
    }
}
