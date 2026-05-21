package com.smartparking.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartparking.repository.ParkingSpotRepository;
import com.smartparking.repository.ParkingTicketRepository;
import com.smartparking.repository.VehicleRepository;
import com.smartparking.support.MockitoRedisTestConfig;
import com.smartparking.support.ParkingTestFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({MockitoRedisTestConfig.class, ParkingTestFixtures.class})
@Transactional
class ParkingApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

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
    void apiEntryExitPersistsToDatabase() throws Exception {
        mockMvc.perform(post("/parking/entry")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"vehicleNumber":"API-99","vehicleType":"CAR"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.vehicleNumber").value("API-99"))
                .andExpect(jsonPath("$.spotType").value("CAR"));

        assertThat(ticketRepository.findAll()).hasSize(1);
        assertThat(vehicleRepository.findByVehicleNumber("API-99")).isPresent();
        assertThat(spotRepository.findAll().stream().filter(s -> s.isOccupied()).count())
                .isEqualTo(1);

        mockMvc.perform(get("/parking/ticket/active").param("vehicleNumber", "API-99"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        mockMvc.perform(post("/parking/exit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vehicleNumber\":\"API-99\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.amount").isNumber());

        assertThat(spotRepository.findAll().stream().filter(s -> s.isOccupied()).count())
                .isZero();
    }

    @Test
    void availabilityReflectsOccupancy() throws Exception {
        String before =
                mockMvc.perform(get("/parking/availability"))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();

        JsonNode beforeJson = objectMapper.readTree(before);
        long totalBefore = beforeJson.get("totalAvailable").asLong();

        mockMvc.perform(post("/parking/entry")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"vehicleNumber":"OCC-1","vehicleType":"MOTORCYCLE"}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/parking/availability"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAvailable").value(totalBefore - 1));
    }

    @Test
    void duplicateEntryReturns409() throws Exception {
        String body = "{\"vehicleNumber\":\"DUP-API\",\"vehicleType\":\"CAR\"}";
        mockMvc.perform(post("/parking/entry").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/parking/entry").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void invalidVehicleTypeReturns400() throws Exception {
        mockMvc.perform(post("/parking/entry")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"vehicleNumber":"BAD-1","vehicleType":"TRUCK"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void exitWithoutActiveTicketReturns404() throws Exception {
        mockMvc.perform(post("/parking/exit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vehicleNumber\":\"GHOST-API\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void activeTicketNotFoundReturns404() throws Exception {
        mockMvc.perform(get("/parking/ticket/active").param("vehicleNumber", "MISSING-API"))
                .andExpect(status().isNotFound());
    }

    @Test
    void busEntryAllocatesBusSpotInDatabase() throws Exception {
        mockMvc.perform(post("/parking/entry")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"vehicleNumber":"BUS-API","vehicleType":"BUS"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.spotType").value("BUS"));

        assertThat(ticketRepository.findAll()).hasSize(1);
        assertThat(ticketRepository.findAll().getFirst().getSpot().getSpotType().name())
                .isEqualTo("BUS");
    }

    @Test
    void exitStoresFeeAndCompletesTicketInDatabase() throws Exception {
        mockMvc.perform(post("/parking/entry")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"vehicleNumber":"FEE-API","vehicleType":"CAR"}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/parking/exit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vehicleNumber\":\"FEE-API\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(3.5));

        var ticket = ticketRepository.findAll().getFirst();
        assertThat(ticket.getStatus().name()).isEqualTo("COMPLETED");
        assertThat(ticket.getAmount()).isNotNull();
        assertThat(ticket.getExitTime()).isNotNull();
    }
}
