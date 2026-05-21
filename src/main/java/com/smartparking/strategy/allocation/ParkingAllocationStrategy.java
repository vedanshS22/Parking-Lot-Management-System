package com.smartparking.strategy.allocation;

import com.smartparking.domain.entity.ParkingSpot;
import java.util.List;

public interface ParkingAllocationStrategy {

    ParkingSpot selectSpot(List<ParkingSpot> availableSpots);
}
