package com.smartparking.exception;

import com.smartparking.domain.enums.VehicleType;

public class UnsupportedVehicleTypeException extends ParkingException {

    public UnsupportedVehicleTypeException(Object value) {
        super("Unsupported vehicle type: " + value);
    }

    public UnsupportedVehicleTypeException(VehicleType type) {
        super("No fee strategy for vehicle type: " + type);
    }
}
