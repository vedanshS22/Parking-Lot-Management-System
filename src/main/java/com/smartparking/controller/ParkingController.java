package com.smartparking.controller;

import com.smartparking.dto.request.ParkingEntryRequest;
import com.smartparking.dto.request.ParkingExitRequest;
import com.smartparking.dto.response.ActiveTicketResponse;
import com.smartparking.dto.response.AvailabilityResponse;
import com.smartparking.dto.response.ParkingEntryResponse;
import com.smartparking.dto.response.ParkingExitResponse;
import com.smartparking.service.ParkingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/parking", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Parking", description = "Vehicle entry, exit, and spot availability")
public class ParkingController {

    private final ParkingService parkingService;

    @PostMapping(value = "/entry", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Vehicle entry", description = "Allocates a compatible spot and creates a parking ticket")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Spot allocated"),
        @ApiResponse(responseCode = "400", description = "Invalid request or no spot available", content = @Content),
        @ApiResponse(responseCode = "409", description = "Vehicle already parked", content = @Content)
    })
    public ResponseEntity<ParkingEntryResponse> entry(@Valid @RequestBody ParkingEntryRequest request) {
        ParkingEntryResponse response = parkingService.processEntry(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping(value = "/exit", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Vehicle exit", description = "Frees the spot, closes the ticket, and calculates the parking fee")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Exit processed"),
        @ApiResponse(responseCode = "409", description = "No active ticket for vehicle", content = @Content)
    })
    public ResponseEntity<ParkingExitResponse> exit(@Valid @RequestBody ParkingExitRequest request) {
        return ResponseEntity.ok(parkingService.processExit(request));
    }

    @GetMapping("/availability")
    @Operation(summary = "Spot availability", description = "Returns available spot counts grouped by spot type")
    @ApiResponse(responseCode = "200", description = "Availability snapshot",
            content = @Content(schema = @Schema(implementation = AvailabilityResponse.class)))
    public ResponseEntity<AvailabilityResponse> availability() {
        return ResponseEntity.ok(parkingService.getAvailability());
    }

    @GetMapping("/ticket/active")
    @Operation(summary = "Active ticket lookup", description = "Returns the current open ticket for a vehicle")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Active ticket found"),
        @ApiResponse(responseCode = "404", description = "No active ticket", content = @Content)
    })
    public ResponseEntity<ActiveTicketResponse> activeTicket(
            @RequestParam @Schema(example = "ABC-1234") String vehicleNumber) {
        return ResponseEntity.ok(parkingService.getActiveTicket(vehicleNumber));
    }
}
