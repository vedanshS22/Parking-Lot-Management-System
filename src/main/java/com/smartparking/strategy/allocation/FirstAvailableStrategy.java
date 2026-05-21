package com.smartparking.strategy.allocation;

import com.smartparking.domain.entity.ParkingSpot;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class FirstAvailableStrategy implements ParkingAllocationStrategy {

    @Override
    public ParkingSpot selectSpot(List<ParkingSpot> availableSpots) {
        if (availableSpots == null || availableSpots.isEmpty()) {
            return null;
        }
        return availableSpots.getFirst();
    }
}
