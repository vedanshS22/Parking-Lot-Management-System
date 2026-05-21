package com.smartparking.validator;

import com.smartparking.domain.entity.ParkingTicket;
import com.smartparking.domain.enums.TicketStatus;
import com.smartparking.exception.ActiveTicketNotFoundException;
import com.smartparking.repository.ParkingTicketRepository;
import org.springframework.stereotype.Component;

@Component
public class TicketValidator {

    private final ParkingTicketRepository parkingTicketRepository;

    public TicketValidator(ParkingTicketRepository parkingTicketRepository) {
        this.parkingTicketRepository = parkingTicketRepository;
    }

    public ParkingTicket requireActiveTicket(String normalizedVehicleNumber) {
        return parkingTicketRepository
                .findByVehicleNumberAndStatus(normalizedVehicleNumber, TicketStatus.ACTIVE)
                .orElseThrow(() -> new ActiveTicketNotFoundException(normalizedVehicleNumber));
    }

    public void ensureActive(ParkingTicket ticket) {
        if (ticket.getStatus() != TicketStatus.ACTIVE) {
            throw new ActiveTicketNotFoundException(ticket.getVehicle().getVehicleNumber());
        }
    }
}
