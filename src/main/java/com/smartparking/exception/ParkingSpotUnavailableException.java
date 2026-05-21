package com.smartparking.exception;

public class ParkingSpotUnavailableException extends ParkingException {

    public ParkingSpotUnavailableException(String spotType) {
        super("No available parking spot for type: " + spotType);
    }
}
