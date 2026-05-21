package com.smartparking.exception;

public class LockAcquisitionException extends ParkingException {

    public LockAcquisitionException(String resource) {
        super("Could not acquire distributed lock for: " + resource);
    }
}
