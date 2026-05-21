package com.smartparking.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Active parking ticket for a vehicle")
public record ActiveTicketResponse(
        @Schema(example = "42") Long ticketId,
        @Schema(example = "ABC-1234") String vehicleNumber,
        @Schema(example = "CAR") String vehicleType,
        @Schema(example = "ACTIVE") String status,
        @Schema(example = "1") int floorNumber,
        @Schema(example = "15") int spotNumber,
        @Schema(example = "CAR") String spotType,
        @Schema(description = "Entry timestamp (UTC)") Instant entryTime) {}
