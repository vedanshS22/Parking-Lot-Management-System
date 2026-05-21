package com.smartparking.validator;

import com.smartparking.domain.enums.TicketStatus;
import com.smartparking.domain.enums.VehicleType;
import com.smartparking.exception.UnsupportedVehicleTypeException;
import com.smartparking.exception.VehicleAlreadyParkedException;
import com.smartparking.repository.ParkingTicketRepository;
import org.springframework.stereotype.Component;

@Component
public class VehicleValidator {

    private final ParkingTicketRepository parkingTicketRepository;

    public VehicleValidator(ParkingTicketRepository parkingTicketRepository) {
        this.parkingTicketRepository = parkingTicketRepository;
    }

    public VehicleType parseVehicleType(String rawType) {
        try {
            return VehicleType.valueOf(rawType.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new UnsupportedVehicleTypeException(rawType);
        }
    }

    public void ensureNotAlreadyParked(String normalizedVehicleNumber) {
        parkingTicketRepository
                .findByVehicleNumberAndStatus(normalizedVehicleNumber, TicketStatus.ACTIVE)
                .ifPresent(t -> {
                    throw new VehicleAlreadyParkedException(normalizedVehicleNumber);
                });
    }
}
