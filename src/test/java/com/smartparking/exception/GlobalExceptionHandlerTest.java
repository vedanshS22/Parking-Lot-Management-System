package com.smartparking.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.smartparking.controller.ParkingController;
import com.smartparking.service.ParkingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;

@WebMvcTest(ParkingController.class)
@Import(GlobalExceptionHandler.class)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ParkingService parkingService;

    @Test
    void activeTicketNotFoundReturns404() throws Exception {
        when(parkingService.getActiveTicket("MISSING"))
                .thenThrow(new ActiveTicketNotFoundException("MISSING"));

        mockMvc.perform(get("/parking/ticket/active").param("vehicleNumber", "MISSING"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void alreadyParkedReturns409() throws Exception {
        when(parkingService.processEntry(org.mockito.ArgumentMatchers.any()))
                .thenThrow(new VehicleAlreadyParkedException("DUP"));

        mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/parking/entry")
                                .contentType("application/json")
                                .content("{\"vehicleNumber\":\"DUP\",\"vehicleType\":\"CAR\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}
