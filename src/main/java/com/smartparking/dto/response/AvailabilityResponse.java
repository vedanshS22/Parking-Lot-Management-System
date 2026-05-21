package com.smartparking.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Real-time parking spot availability")
public record AvailabilityResponse(
        @Schema(description = "Availability breakdown by spot type") List<SpotAvailabilityDto> bySpotType,
        @Schema(description = "Total free spots across all types", example = "124") long totalAvailable) {}
