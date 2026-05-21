package com.smartparking.service.ticket;

import com.smartparking.domain.entity.ParkingSpot;
import com.smartparking.domain.entity.ParkingTicket;
import com.smartparking.domain.entity.Vehicle;
import com.smartparking.domain.enums.TicketStatus;
import com.smartparking.repository.ParkingTicketRepository;
import com.smartparking.validator.TicketValidator;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TicketService {

    private final ParkingTicketRepository parkingTicketRepository;
    private final TicketValidator ticketValidator;

    public TicketService(ParkingTicketRepository parkingTicketRepository, TicketValidator ticketValidator) {
        this.parkingTicketRepository = parkingTicketRepository;
        this.ticketValidator = ticketValidator;
    }

    @Transactional
    public ParkingTicket createActiveTicket(Vehicle vehicle, ParkingSpot spot) {
        ParkingTicket ticket = new ParkingTicket();
        ticket.setVehicle(vehicle);
        ticket.setSpot(spot);
        ticket.setEntryTime(Instant.now());
        ticket.setStatus(TicketStatus.ACTIVE);
        return parkingTicketRepository.save(ticket);
    }

    @Transactional
    public ParkingTicket completeTicket(ParkingTicket ticket, Instant exitTime, BigDecimal fee) {
        ticketValidator.ensureActive(ticket);
        ticket.setExitTime(exitTime);
        ticket.setAmount(fee);
        ticket.setStatus(TicketStatus.COMPLETED);
        return parkingTicketRepository.save(ticket);
    }

    @Transactional(readOnly = true)
    public ParkingTicket findActiveTicket(String normalizedVehicleNumber) {
        return ticketValidator.requireActiveTicket(normalizedVehicleNumber);
    }
}
