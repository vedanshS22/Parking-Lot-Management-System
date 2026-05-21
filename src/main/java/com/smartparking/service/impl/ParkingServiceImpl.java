package com.smartparking.service.impl;

import com.smartparking.domain.entity.ParkingTicket;
import com.smartparking.domain.enums.VehicleType;
import com.smartparking.dto.request.ParkingEntryRequest;
import com.smartparking.dto.request.ParkingExitRequest;
import com.smartparking.dto.response.ActiveTicketResponse;
import com.smartparking.dto.response.AvailabilityResponse;
import com.smartparking.dto.response.ParkingEntryResponse;
import com.smartparking.dto.response.ParkingExitResponse;
import com.smartparking.event.ParkingEventPublisher;
import com.smartparking.mapper.ParkingTicketMapper;
import com.smartparking.mapper.VehicleMapper;
import com.smartparking.service.ParkingService;
import com.smartparking.service.allocation.ParkingAllocationService;
import com.smartparking.service.fee.FeeCalculationService;
import com.smartparking.service.spot.ParkingSpotService;
import com.smartparking.service.ticket.TicketService;
import com.smartparking.service.vehicle.VehicleService;
import com.smartparking.validator.VehicleValidator;
import java.time.Duration;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application facade: orchestrates specialized services without embedding domain rules.
 * Single Responsibility — coordinates the parking use-case flow only.
 */
@Service
public class ParkingServiceImpl implements ParkingService {

    private static final Logger log = LoggerFactory.getLogger(ParkingServiceImpl.class);

    private final VehicleValidator vehicleValidator;
    private final VehicleMapper vehicleMapper;
    private final ParkingTicketMapper parkingTicketMapper;
    private final VehicleService vehicleService;
    private final ParkingAllocationService parkingAllocationService;
    private final TicketService ticketService;
    private final FeeCalculationService feeCalculationService;
    private final ParkingSpotService parkingSpotService;
    private final ParkingEventPublisher eventPublisher;

    public ParkingServiceImpl(
            VehicleValidator vehicleValidator,
            VehicleMapper vehicleMapper,
            ParkingTicketMapper parkingTicketMapper,
            VehicleService vehicleService,
            ParkingAllocationService parkingAllocationService,
            TicketService ticketService,
            FeeCalculationService feeCalculationService,
            ParkingSpotService parkingSpotService,
            ParkingEventPublisher eventPublisher) {
        this.vehicleValidator = vehicleValidator;
        this.vehicleMapper = vehicleMapper;
        this.parkingTicketMapper = parkingTicketMapper;
        this.vehicleService = vehicleService;
        this.parkingAllocationService = parkingAllocationService;
        this.ticketService = ticketService;
        this.feeCalculationService = feeCalculationService;
        this.parkingSpotService = parkingSpotService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public ParkingEntryResponse processEntry(ParkingEntryRequest request) {
        VehicleType vehicleType = vehicleValidator.parseVehicleType(request.vehicleType());
        String normalizedPlate = vehicleMapper.normalizePlate(request.vehicleNumber());
        var spotType = vehicleMapper.toSpotType(vehicleType);

        vehicleValidator.ensureNotAlreadyParked(normalizedPlate);

        var spot = parkingAllocationService.allocateAndOccupy(spotType);
        var vehicle = vehicleService.registerOrUpdate(normalizedPlate, vehicleType);
        ParkingTicket ticket = ticketService.createActiveTicket(vehicle, spot);

        parkingSpotService.invalidateAvailabilityCache(spotType);
        eventPublisher.publishTicketCreated(ticket);
        eventPublisher.publishVehicleEntered(ticket);

        log.info("Vehicle {} checked in — ticket {}", normalizedPlate, ticket.getId());
        return parkingTicketMapper.toEntryResponse(ticket);
    }

    @Override
    @Transactional
    public ParkingExitResponse processExit(ParkingExitRequest request) {
        String normalizedPlate = vehicleMapper.normalizePlate(request.vehicleNumber());
        ParkingTicket ticket = ticketService.findActiveTicket(normalizedPlate);

        Instant exitTime = Instant.now();
        Duration duration = Duration.between(ticket.getEntryTime(), exitTime);
        var fee = feeCalculationService.calculateFee(ticket.getVehicle().getVehicleType(), duration);

        ticket = ticketService.completeTicket(ticket, exitTime, fee);
        parkingSpotService.releaseSpot(ticket.getSpot());

        eventPublisher.publishVehicleExited(ticket, fee, duration);

        log.info("Vehicle {} checked out — fee {}", normalizedPlate, fee);
        return parkingTicketMapper.toExitResponse(ticket, exitTime, duration, fee);
    }

    @Override
    @Transactional(readOnly = true)
    public ActiveTicketResponse getActiveTicket(String vehicleNumber) {
        String normalizedPlate = vehicleMapper.normalizePlate(vehicleNumber);
        ParkingTicket ticket = ticketService.findActiveTicket(normalizedPlate);
        return parkingTicketMapper.toActiveTicketResponse(ticket);
    }

    @Override
    @Transactional(readOnly = true)
    public AvailabilityResponse getAvailability() {
        return parkingSpotService.getAvailability();
    }
}
