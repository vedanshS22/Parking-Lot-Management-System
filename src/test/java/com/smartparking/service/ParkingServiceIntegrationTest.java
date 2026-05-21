package com.smartparking.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.smartparking.dto.request.ParkingEntryRequest;
import com.smartparking.dto.request.ParkingExitRequest;
import com.smartparking.dto.response.ActiveTicketResponse;
import com.smartparking.dto.response.AvailabilityResponse;
import com.smartparking.dto.response.ParkingEntryResponse;
import com.smartparking.dto.response.ParkingExitResponse;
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
class ParkingServiceIntegrationTest {

    @Autowired
    private ParkingService parkingService;

    @Autowired
    private ParkingTestFixtures fixtures;

    @BeforeEach
    void setUp() {
        fixtures.seedStandardLot();
    }

    @Test
    void fullParkingLifecycle() {
        AvailabilityResponse before = parkingService.getAvailability();
        assertThat(before.totalAvailable()).isEqualTo(4);

        ParkingEntryResponse entry =
                parkingService.processEntry(new ParkingEntryRequest("INT-001", "CAR"));
        assertThat(entry.vehicleNumber()).isEqualTo("INT-001");
        assertThat(entry.spotType()).isEqualTo("CAR");

        ActiveTicketResponse active = parkingService.getActiveTicket("int-001");
        assertThat(active.ticketId()).isEqualTo(entry.ticketId());
        assertThat(active.status()).isEqualTo("ACTIVE");

        AvailabilityResponse during = parkingService.getAvailability();
        assertThat(during.totalAvailable()).isEqualTo(3);

        ParkingExitResponse exit = parkingService.processExit(new ParkingExitRequest("INT-001"));
        assertThat(exit.amount()).isNotNull();
        assertThat(exit.status()).isEqualTo("COMPLETED");

        AvailabilityResponse after = parkingService.getAvailability();
        assertThat(after.totalAvailable()).isEqualTo(4);
    }
}
