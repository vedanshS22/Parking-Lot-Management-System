package com.smartparking.validator;

import com.smartparking.domain.entity.ParkingSpot;
import com.smartparking.domain.enums.SpotType;
import com.smartparking.exception.ParkingSpotUnavailableException;
import org.springframework.stereotype.Component;

@Component
public class ParkingSpotValidator {

    public ParkingSpot requireAvailableSpot(ParkingSpot spot, SpotType spotType) {
        if (spot == null) {
            throw new ParkingSpotUnavailableException(spotType.name());
        }
        return spot;
    }
}
