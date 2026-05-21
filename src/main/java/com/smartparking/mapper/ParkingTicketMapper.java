package com.smartparking.mapper;

import com.smartparking.domain.entity.ParkingTicket;
import com.smartparking.dto.response.ActiveTicketResponse;
import com.smartparking.dto.response.ParkingEntryResponse;
import com.smartparking.dto.response.ParkingExitResponse;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class ParkingTicketMapper {

    public ParkingEntryResponse toEntryResponse(ParkingTicket ticket) {
        var vehicle = ticket.getVehicle();
        var spot = ticket.getSpot();
        return new ParkingEntryResponse(
                ticket.getId(),
                vehicle.getVehicleNumber(),
                vehicle.getVehicleType().name(),
                spot.getFloor().getFloorNumber(),
                spot.getSpotNumber(),
                spot.getSpotType().name(),
                ticket.getEntryTime());
    }

    public ParkingExitResponse toExitResponse(
            ParkingTicket ticket, Instant exitTime, Duration duration, BigDecimal fee) {
        return new ParkingExitResponse(
                ticket.getId(),
                ticket.getVehicle().getVehicleNumber(),
                ticket.getEntryTime(),
                exitTime,
                duration.toMinutes(),
                fee,
                ticket.getStatus().name());
    }

    public ActiveTicketResponse toActiveTicketResponse(ParkingTicket ticket) {
        var spot = ticket.getSpot();
        var vehicle = ticket.getVehicle();
        return new ActiveTicketResponse(
                ticket.getId(),
                vehicle.getVehicleNumber(),
                vehicle.getVehicleType().name(),
                ticket.getStatus().name(),
                spot.getFloor().getFloorNumber(),
                spot.getSpotNumber(),
                spot.getSpotType().name(),
                ticket.getEntryTime());
    }
}
