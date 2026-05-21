package com.smartparking.service;

import com.smartparking.dto.request.ParkingEntryRequest;
import com.smartparking.dto.request.ParkingExitRequest;
import com.smartparking.dto.response.ActiveTicketResponse;
import com.smartparking.dto.response.AvailabilityResponse;
import com.smartparking.dto.response.ParkingEntryResponse;
import com.smartparking.dto.response.ParkingExitResponse;

public interface ParkingService {

    ParkingEntryResponse processEntry(ParkingEntryRequest request);

    ParkingExitResponse processExit(ParkingExitRequest request);

    ActiveTicketResponse getActiveTicket(String vehicleNumber);

    AvailabilityResponse getAvailability();
}
