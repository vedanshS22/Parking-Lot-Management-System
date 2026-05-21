package com.smartparking.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Vehicle check-out request")
public record ParkingExitRequest(
        @Schema(description = "License plate of the parked vehicle", example = "ABC-1234")
                @NotBlank(message = "vehicleNumber is required")
                String vehicleNumber) {}
