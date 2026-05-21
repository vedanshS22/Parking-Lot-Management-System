package com.smartparking.exception;

public class ActiveTicketNotFoundException extends ParkingException {

    public ActiveTicketNotFoundException(String vehicleNumber) {
        super("No active parking ticket for vehicle: " + vehicleNumber);
    }
}
