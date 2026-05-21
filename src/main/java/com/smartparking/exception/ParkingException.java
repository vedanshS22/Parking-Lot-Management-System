package com.smartparking.exception;

public abstract class ParkingException extends RuntimeException {

    protected ParkingException(String message) {
        super(message);
    }
}
