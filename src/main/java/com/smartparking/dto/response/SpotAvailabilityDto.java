package com.smartparking.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Available spot count for a single spot type")
public record SpotAvailabilityDto(
        @Schema(description = "Spot type", example = "CAR") String spotType,
        @Schema(description = "Number of free spots", example = "38") long availableCount) {}
