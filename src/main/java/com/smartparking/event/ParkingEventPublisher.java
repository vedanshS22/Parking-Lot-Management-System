package com.smartparking.event;

import com.smartparking.domain.entity.ParkingTicket;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Publishes domain events via Spring's event bus. Replace or supplement with Kafka
 * by adding {@code @EventListener} consumers or a dedicated outbound adapter.
 */
@Component
public class ParkingEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public ParkingEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    public void publishTicketCreated(ParkingTicket ticket) {
        applicationEventPublisher.publishEvent(new TicketCreatedEvent(
                ticket.getId(),
                ticket.getVehicle().getVehicleNumber(),
                ticket.getSpot().getId(),
                ticket.getEntryTime(),
                Instant.now()));
    }

    public void publishVehicleEntered(ParkingTicket ticket) {
        var spot = ticket.getSpot();
        var vehicle = ticket.getVehicle();
        applicationEventPublisher.publishEvent(new VehicleEnteredEvent(
                vehicle.getVehicleNumber(),
                vehicle.getVehicleType().name(),
                ticket.getId(),
                spot.getFloor().getFloorNumber(),
                spot.getSpotNumber(),
                spot.getSpotType().name(),
                Instant.now()));
    }

    public void publishVehicleExited(ParkingTicket ticket, BigDecimal fee, Duration duration) {
        applicationEventPublisher.publishEvent(new VehicleExitedEvent(
                ticket.getVehicle().getVehicleNumber(),
                ticket.getId(),
                fee,
                duration.toMinutes(),
                Instant.now()));
    }
}
