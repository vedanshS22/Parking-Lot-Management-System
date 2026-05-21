package com.smartparking.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartparking.dto.request.ParkingEntryRequest;
import com.smartparking.dto.request.ParkingExitRequest;
import com.smartparking.dto.response.ActiveTicketResponse;
import com.smartparking.dto.response.AvailabilityResponse;
import com.smartparking.dto.response.ParkingEntryResponse;
import com.smartparking.dto.response.ParkingExitResponse;
import com.smartparking.dto.response.SpotAvailabilityDto;
import com.smartparking.exception.GlobalExceptionHandler;
import com.smartparking.service.ParkingService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ParkingController.class)
@Import(GlobalExceptionHandler.class)
class ParkingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ParkingService parkingService;

    @Test
    void entryReturns201() throws Exception {
        when(parkingService.processEntry(any()))
                .thenReturn(new ParkingEntryResponse(
                        1L, "ABC-1", "CAR", 1, 5, "CAR", Instant.parse("2026-05-21T10:00:00Z")));

        mockMvc.perform(post("/parking/entry")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ParkingEntryRequest("ABC-1", "CAR"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ticketId").value(1))
                .andExpect(jsonPath("$.vehicleNumber").value("ABC-1"));
    }

    @Test
    void entryValidationFailsForBlankPlate() throws Exception {
        mockMvc.perform(post("/parking/entry")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vehicleNumber\":\"\",\"vehicleType\":\"CAR\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void exitReturns200() throws Exception {
        when(parkingService.processExit(any()))
                .thenReturn(new ParkingExitResponse(
                        1L,
                        "ABC-1",
                        Instant.parse("2026-05-21T10:00:00Z"),
                        Instant.parse("2026-05-21T12:00:00Z"),
                        120L,
                        new BigDecimal("7.00"),
                        "COMPLETED"));

        mockMvc.perform(post("/parking/exit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ParkingExitRequest("ABC-1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void availabilityReturns200() throws Exception {
        when(parkingService.getAvailability())
                .thenReturn(new AvailabilityResponse(
                        List.of(new SpotAvailabilityDto("CAR", 10L)), 10L));

        mockMvc.perform(get("/parking/availability"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAvailable").value(10));
    }

    @Test
    void activeTicketReturns200() throws Exception {
        when(parkingService.getActiveTicket(eq("ABC-1")))
                .thenReturn(new ActiveTicketResponse(
                        1L, "ABC-1", "CAR", "ACTIVE", 1, 5, "CAR", Instant.parse("2026-05-21T10:00:00Z")));

        mockMvc.perform(get("/parking/ticket/active").param("vehicleNumber", "ABC-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        verify(parkingService).getActiveTicket("ABC-1");
    }
}
