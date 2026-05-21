package com.smartparking.service.spot;

import com.smartparking.cache.AvailabilityCacheService;
import com.smartparking.domain.entity.ParkingSpot;
import com.smartparking.domain.enums.SpotType;
import com.smartparking.dto.response.AvailabilityResponse;
import com.smartparking.dto.response.SpotAvailabilityDto;
import com.smartparking.mapper.ParkingSpotMapper;
import com.smartparking.repository.ParkingSpotRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ParkingSpotService {

    private final ParkingSpotRepository parkingSpotRepository;
    private final AvailabilityCacheService availabilityCacheService;
    private final ParkingSpotMapper parkingSpotMapper;

    public ParkingSpotService(
            ParkingSpotRepository parkingSpotRepository,
            AvailabilityCacheService availabilityCacheService,
            ParkingSpotMapper parkingSpotMapper) {
        this.parkingSpotRepository = parkingSpotRepository;
        this.availabilityCacheService = availabilityCacheService;
        this.parkingSpotMapper = parkingSpotMapper;
    }

    @Transactional
    public void releaseSpot(ParkingSpot spot) {
        spot.setOccupied(false);
        parkingSpotRepository.save(spot);
        availabilityCacheService.invalidate(spot.getSpotType());
    }

    public void invalidateAvailabilityCache(SpotType spotType) {
        availabilityCacheService.invalidate(spotType);
    }

    @Transactional(readOnly = true)
    public AvailabilityResponse getAvailability() {
        List<SpotAvailabilityDto> byType = new ArrayList<>();
        long total = 0;
        for (SpotType type : SpotType.values()) {
            long count = availabilityCacheService.getAvailableCount(type);
            byType.add(parkingSpotMapper.toAvailabilityDto(type, count));
            total += count;
        }
        return new AvailabilityResponse(byType, total);
    }
}
