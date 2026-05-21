package com.smartparking.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Standard API error payload")
public record ErrorResponse(
        @Schema(description = "Error timestamp (UTC)") Instant timestamp,
        @Schema(description = "Human-readable error message") String message,
        @Schema(description = "HTTP status code", example = "400") int status) {}
