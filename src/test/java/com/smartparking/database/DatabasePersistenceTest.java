package com.smartparking.database;

import static org.assertj.core.api.Assertions.assertThat;

import com.smartparking.domain.enums.SpotType;
import com.smartparking.domain.enums.TicketStatus;
import com.smartparking.dto.request.ParkingEntryRequest;
import com.smartparking.dto.request.ParkingExitRequest;
import com.smartparking.repository.ParkingSpotRepository;
import com.smartparking.repository.ParkingTicketRepository;
import com.smartparking.repository.VehicleRepository;
import com.smartparking.service.ParkingService;
import com.smartparking.support.MockitoRedisTestConfig;
import com.smartparking.support.ParkingTestFixtures;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Import({MockitoRedisTestConfig.class, ParkingTestFixtures.class})
@Transactional
class DatabasePersistenceTest {

    @Autowired
    private ParkingService parkingService;

    @Autowired
    private ParkingTestFixtures fixtures;

    @Autowired
    private ParkingTicketRepository ticketRepository;

    @Autowired
    private ParkingSpotRepository spotRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @BeforeEach
    void setUp() {
        fixtures.seedStandardLot();
    }

    @Test
    void entryStoresVehicleSpotAndActiveTicket() {
        parkingService.processEntry(new ParkingEntryRequest(" db-001 ", "CAR"));

        var vehicle = vehicleRepository.findByVehicleNumber("DB-001").orElseThrow();
        assertThat(vehicle.getVehicleType().name()).isEqualTo("CAR");

        var tickets = ticketRepository.findAll();
        assertThat(tickets).hasSize(1);
        var ticket = tickets.getFirst();
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.ACTIVE);
        assertThat(ticket.getExitTime()).isNull();
        assertThat(ticket.getAmount()).isNull();
        assertThat(ticket.getSpot().isOccupied()).isTrue();
        assertThat(ticket.getSpot().getSpotType()).isEqualTo(SpotType.CAR);
    }

    @Test
    void exitPersistsCompletedTicketWithFeeAndFreesSpot() {
        parkingService.processEntry(new ParkingEntryRequest("DB-002", "BUS"));
        parkingService.processExit(new ParkingExitRequest("DB-002"));

        var ticket = ticketRepository.findAll().getFirst();
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.COMPLETED);
        assertThat(ticket.getExitTime()).isNotNull();
        assertThat(ticket.getAmount()).isNotNull();
        assertThat(ticket.getAmount()).isGreaterThanOrEqualTo(new BigDecimal("8.00"));
        assertThat(ticket.getSpot().isOccupied()).isFalse();
    }

    @Test
    void onlyOneSpotOccupiedPerEntry() {
        long freeBefore = spotRepository.findAll().stream().filter(s -> !s.isOccupied()).count();

        parkingService.processEntry(new ParkingEntryRequest("DB-003", "MOTORCYCLE"));

        long freeAfter = spotRepository.findAll().stream().filter(s -> !s.isOccupied()).count();
        assertThat(freeAfter).isEqualTo(freeBefore - 1);
    }

    @Test
    void availabilityCountMatchesDatabaseGroundTruth() {
        long dbFree = spotRepository.findAll().stream().filter(s -> !s.isOccupied()).count();
        var api = parkingService.getAvailability();
        assertThat(api.totalAvailable()).isEqualTo(dbFree);
    }
}
