package com.smartparking.mapper;

import com.smartparking.domain.enums.SpotType;
import com.smartparking.dto.response.SpotAvailabilityDto;
import org.springframework.stereotype.Component;

@Component
public class ParkingSpotMapper {

    public SpotAvailabilityDto toAvailabilityDto(SpotType spotType, long availableCount) {
        return new SpotAvailabilityDto(spotType.name(), availableCount);
    }
}
