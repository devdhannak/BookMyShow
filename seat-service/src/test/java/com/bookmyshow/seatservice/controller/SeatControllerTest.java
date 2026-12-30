package com.bookmyshow.seatservice.controller;

import com.bookmyshow.seatservice.dto.SeatRequest;
import com.bookmyshow.seatservice.service.SeatService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SeatControllerTest {

    private final SeatService seatService = mock(SeatService.class);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new SeatController(seatService)).build();

    @ParameterizedTest
    @ValueSource(strings = {"seatNumbers", "seatNumber"})
    void holdsSeatsWithCurrentAndLegacyRequestFields(String fieldName) throws Exception {
        mvc.perform(post("/api/v1/seats/internal/hold")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"showId":1,"%s":["A1","A2"],"userId":2}
                                """.formatted(fieldName)))
                .andExpect(status().isOk());

        verify(seatService).holdSeats(new SeatRequest(1L, List.of("A1", "A2"), 2L));
    }

    @Test
    void rejectsAnEmptySeatList() throws Exception {
        mvc.perform(post("/api/v1/seats/internal/hold")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"showId":1,"seatNumbers":[],"userId":2}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(seatService);
    }
}
