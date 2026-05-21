package com.smartparking.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Vehicle check-in request")
public record ParkingEntryRequest(
        @Schema(description = "License plate or vehicle identifier", example = "ABC-1234")
                @NotBlank(message = "vehicleNumber is required")
                String vehicleNumber,
        @Schema(description = "Vehicle size category", example = "CAR", allowableValues = {"MOTORCYCLE", "CAR", "BUS"})
                @NotBlank(message = "vehicleType is required")
                @Pattern(
                        regexp = "MOTORCYCLE|CAR|BUS",
                        flags = Pattern.Flag.CASE_INSENSITIVE,
                        message = "vehicleType must be MOTORCYCLE, CAR, or BUS")
                String vehicleType) {}
