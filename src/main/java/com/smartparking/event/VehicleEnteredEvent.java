package com.smartparking.event;

import java.time.Instant;

public record VehicleEnteredEvent(
        String vehicleNumber,
        String vehicleType,
        Long ticketId,
        int floorNumber,
        int spotNumber,
        String spotType,
        Instant occurredAt) {}
