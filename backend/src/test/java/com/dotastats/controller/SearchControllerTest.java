package com.dotastats.controller;

import com.dotastats.dto.PlayerSearchResultDto;
import com.dotastats.exception.GlobalExceptionHandler;
import com.dotastats.service.PlayerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SearchController.class)
@Import(GlobalExceptionHandler.class)
class SearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PlayerService playerService;

    @Test
    void searchPlayers_returnsJsonArray() throws Exception {
        PlayerSearchResultDto result = new PlayerSearchResultDto();
        result.setAccountId(123L);
        result.setPersonaName("Dendi");
        result.setAvatarFullUrl("http://avatar.url");
        result.setLastMatchTime("2026-02-20T10:00:00.000Z");
        result.setSimilarity(1.0);

        when(playerService.searchPlayers("dendi")).thenReturn(Arrays.asList(result));

        mockMvc.perform(get("/api/search?q=dendi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].accountId").value(123))
                .andExpect(jsonPath("$[0].personaName").value("Dendi"))
                .andExpect(jsonPath("$[0].avatarFullUrl").value("http://avatar.url"));
    }

    @Test
    void searchPlayers_emptyResults_returnsEmptyArray() throws Exception {
        when(playerService.searchPlayers("nonexistent")).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/search?q=nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void searchPlayers_multipleResults_returnsAll() throws Exception {
        PlayerSearchResultDto result1 = new PlayerSearchResultDto();
        result1.setAccountId(100L);
        result1.setPersonaName("TestPlayer1");

        PlayerSearchResultDto result2 = new PlayerSearchResultDto();
        result2.setAccountId(200L);
        result2.setPersonaName("TestPlayer2");

        when(playerService.searchPlayers("test")).thenReturn(Arrays.asList(result1, result2));

        mockMvc.perform(get("/api/search?q=test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].accountId").value(100))
                .andExpect(jsonPath("$[1].accountId").value(200));
    }

    @Test
    void searchPlayers_missingQueryParam_returns400() throws Exception {
        mockMvc.perform(get("/api/search"))
                .andExpect(status().isBadRequest());
    }
}
