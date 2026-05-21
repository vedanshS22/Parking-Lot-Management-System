package com.smartparking.event;

import java.math.BigDecimal;
import java.time.Instant;

public record VehicleExitedEvent(
        String vehicleNumber,
        Long ticketId,
        BigDecimal amount,
        long durationMinutes,
        Instant occurredAt) {}
