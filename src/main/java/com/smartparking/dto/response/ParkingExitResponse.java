package com.smartparking.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Successful vehicle check-out with fee details")
public record ParkingExitResponse(
        @Schema(description = "Parking ticket identifier", example = "42") Long ticketId,
        @Schema(description = "Vehicle number", example = "ABC-1234") String vehicleNumber,
        @Schema(description = "Entry timestamp (UTC)") Instant entryTime,
        @Schema(description = "Exit timestamp (UTC)") Instant exitTime,
        @Schema(description = "Total stay duration in minutes", example = "125") long durationMinutes,
        @Schema(description = "Calculated parking fee", example = "10.50") BigDecimal amount,
        @Schema(description = "Ticket status", example = "COMPLETED") String status) {}
