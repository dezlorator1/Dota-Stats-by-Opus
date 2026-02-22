package com.dotastats.controller;

import com.dotastats.dto.ServiceStatsDto;
import com.dotastats.exception.GlobalExceptionHandler;
import com.dotastats.service.StatsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StatsController.class)
@Import(GlobalExceptionHandler.class)
class StatsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StatsService statsService;

    @Test
    void getServiceStats_returnsStatsJson() throws Exception {
        ServiceStatsDto stats = new ServiceStatsDto(150L, 5000L, "2026-02-22T10:30:00");

        when(statsService.getServiceStats()).thenReturn(stats);

        mockMvc.perform(get("/api/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.playersTracked").value(150))
                .andExpect(jsonPath("$.matchesInDb").value(5000))
                .andExpect(jsonPath("$.lastUpdated").value("2026-02-22T10:30:00"));
    }

    @Test
    void getServiceStats_emptyDb_returnsZeros() throws Exception {
        ServiceStatsDto stats = new ServiceStatsDto(0L, 0L, "N/A");

        when(statsService.getServiceStats()).thenReturn(stats);

        mockMvc.perform(get("/api/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.playersTracked").value(0))
                .andExpect(jsonPath("$.matchesInDb").value(0))
                .andExpect(jsonPath("$.lastUpdated").value("N/A"));
    }
}
