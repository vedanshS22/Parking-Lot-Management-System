package com.smartparking.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Successful vehicle check-in with allocated spot")
public record ParkingEntryResponse(
        @Schema(description = "Parking ticket identifier", example = "42") Long ticketId,
        @Schema(description = "Vehicle number", example = "ABC-1234") String vehicleNumber,
        @Schema(description = "Vehicle type", example = "CAR") String vehicleType,
        @Schema(description = "Allocated floor", example = "1") int floorNumber,
        @Schema(description = "Allocated spot number on floor", example = "15") int spotNumber,
        @Schema(description = "Spot type", example = "CAR") String spotType,
        @Schema(description = "Entry timestamp (UTC)") Instant entryTime) {}
