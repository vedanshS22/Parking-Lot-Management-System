package com.smartparking.mapper;

import com.smartparking.domain.enums.SpotType;
import com.smartparking.domain.enums.VehicleType;
import org.springframework.stereotype.Component;

@Component
public class VehicleMapper {

    public String normalizePlate(String vehicleNumber) {
        return vehicleNumber.trim().toUpperCase();
    }

    public SpotType toSpotType(VehicleType vehicleType) {
        return switch (vehicleType) {
            case MOTORCYCLE -> SpotType.MOTORCYCLE;
            case CAR -> SpotType.CAR;
            case BUS -> SpotType.BUS;
        };
    }
}
