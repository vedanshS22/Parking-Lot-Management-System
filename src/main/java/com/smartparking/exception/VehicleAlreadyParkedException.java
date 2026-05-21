package com.smartparking.exception;

public class VehicleAlreadyParkedException extends ParkingException {

    public VehicleAlreadyParkedException(String vehicleNumber) {
        super("Vehicle already has an active parking ticket: " + vehicleNumber);
    }
}
