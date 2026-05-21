package com.smartparking.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.smartparking.dto.request.ParkingEntryRequest;
import com.smartparking.dto.request.ParkingExitRequest;
import com.smartparking.exception.ActiveTicketNotFoundException;
import com.smartparking.exception.ParkingSpotUnavailableException;
import com.smartparking.exception.UnsupportedVehicleTypeException;
import com.smartparking.exception.VehicleAlreadyParkedException;
import com.smartparking.support.MockitoRedisTestConfig;
import com.smartparking.support.ParkingTestFixtures;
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
class ParkingServiceEdgeCaseTest {

    @Autowired
    private ParkingService parkingService;

    @Autowired
    private ParkingTestFixtures fixtures;

    @BeforeEach
    void setUp() {
        fixtures.seedStandardLot();
    }

    @Test
    void duplicateEntryThrowsConflict() {
        parkingService.processEntry(new ParkingEntryRequest("DUP-1", "CAR"));

        assertThatThrownBy(() -> parkingService.processEntry(new ParkingEntryRequest("dup-1", "CAR")))
                .isInstanceOf(VehicleAlreadyParkedException.class);
    }

    @Test
    void exitWithoutTicketThrowsNotFound() {
        assertThatThrownBy(() -> parkingService.processExit(new ParkingExitRequest("GHOST-1")))
                .isInstanceOf(ActiveTicketNotFoundException.class);
    }

    @Test
    void activeTicketNotFoundThrows() {
        assertThatThrownBy(() -> parkingService.getActiveTicket("NOBODY"))
                .isInstanceOf(ActiveTicketNotFoundException.class);
    }

    @Test
    void invalidVehicleTypeThrows() {
        assertThatThrownBy(() -> parkingService.processEntry(new ParkingEntryRequest("X-1", "TRUCK")))
                .isInstanceOf(UnsupportedVehicleTypeException.class);
    }

    @Test
    void lotFullThrowsUnavailable() {
        fixtures.seedSingleCarSpot();
        parkingService.processEntry(new ParkingEntryRequest("FULL-1", "CAR"));

        assertThatThrownBy(() -> parkingService.processEntry(new ParkingEntryRequest("FULL-2", "CAR")))
                .isInstanceOf(ParkingSpotUnavailableException.class);
    }

    @Test
    void reEntryAllowedAfterExit() {
        parkingService.processEntry(new ParkingEntryRequest("RE-1", "MOTORCYCLE"));
        parkingService.processExit(new ParkingExitRequest("RE-1"));

        var entry = parkingService.processEntry(new ParkingEntryRequest("RE-1", "MOTORCYCLE"));
        assertThat(entry.ticketId()).isNotNull();
    }
}
