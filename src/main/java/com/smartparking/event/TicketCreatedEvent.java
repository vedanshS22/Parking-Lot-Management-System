package com.smartparking.event;

import java.time.Instant;

public record TicketCreatedEvent(
        Long ticketId,
        String vehicleNumber,
        Long spotId,
        Instant entryTime,
        Instant occurredAt) {}
