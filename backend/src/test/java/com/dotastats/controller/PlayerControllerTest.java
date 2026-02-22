package com.dotastats.controller;

import com.dotastats.dto.DashboardDto;
import com.dotastats.dto.HeroStatsDto;
import com.dotastats.dto.KpiDto;
import com.dotastats.dto.PlayerDto;
import com.dotastats.exception.CooldownActiveException;
import com.dotastats.exception.GlobalExceptionHandler;
import com.dotastats.exception.PlayerNotFoundException;
import com.dotastats.service.DashboardService;
import com.dotastats.service.HeroService;
import com.dotastats.service.MatchService;
import com.dotastats.service.PlayerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PlayerController.class)
@Import(GlobalExceptionHandler.class)
class PlayerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PlayerService playerService;

    @MockBean
    private DashboardService dashboardService;

    @MockBean
    private MatchService matchService;

    @MockBean
    private HeroService heroService;

    @Test
    void getPlayer_returnsPlayerJson() throws Exception {
        PlayerDto player = new PlayerDto();
        player.setAccountId(123L);
        player.setPersonaName("TestPlayer");
        player.setAvatarUrl("http://avatar.url");
        player.setRankTier(55);
        player.setViewCount(10);

        when(playerService.getPlayer(123L)).thenReturn(player);

        mockMvc.perform(get("/api/players/123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(123))
                .andExpect(jsonPath("$.personaName").value("TestPlayer"))
                .andExpect(jsonPath("$.rankTier").value(55));
    }

    @Test
    void getPlayer_notFound_returns404() throws Exception {
        when(playerService.getPlayer(999L)).thenThrow(new PlayerNotFoundException("Player not found"));

        mockMvc.perform(get("/api/players/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void refreshPlayer_success_returnsPlayer() throws Exception {
        PlayerDto player = new PlayerDto();
        player.setAccountId(123L);
        player.setPersonaName("TestPlayer");

        when(playerService.refreshPlayer(123L)).thenReturn(player);

        mockMvc.perform(post("/api/players/123/refresh"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(123));
    }

    @Test
    void refreshPlayer_cooldown_returns429() throws Exception {
        when(playerService.refreshPlayer(123L))
                .thenThrow(new CooldownActiveException("Cooldown active"));

        mockMvc.perform(post("/api/players/123/refresh"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.error").value("TOO_MANY_REQUESTS"));
    }

    @Test
    void getDashboard_returnsDashboard() throws Exception {
        DashboardDto dashboard = new DashboardDto();
        KpiDto kpis = new KpiDto();
        kpis.setWinrate(58.3);
        kpis.setMatches(72);
        kpis.setWins(42);
        kpis.setLosses(30);
        kpis.setAvgKda(3.45);
        kpis.setFormWins(7);
        kpis.setFormLosses(3);
        dashboard.setKpis(kpis);
        dashboard.setWlTrend(new ArrayList<>());
        dashboard.setGpmXpmTrend(new ArrayList<>());
        dashboard.setTopHeroes(new ArrayList<>());
        dashboard.setBenchmarks(new ArrayList<>());
        dashboard.setRoleDistribution(new ArrayList<>());
        dashboard.setPeers(new ArrayList<>());
        dashboard.setBestAllies(new ArrayList<>());
        dashboard.setWorstAllies(new ArrayList<>());

        when(dashboardService.getDashboard(123L, 30)).thenReturn(dashboard);

        mockMvc.perform(get("/api/players/123/dashboard?days=30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kpis.winrate").value(58.3))
                .andExpect(jsonPath("$.kpis.matches").value(72));
    }

    @Test
    void getPlayerMatches_returnsPaginatedResult() throws Exception {
        Map<String, Object> result = new HashMap<>();
        result.put("content", Collections.emptyList());
        result.put("totalElements", 0L);

        when(matchService.getPlayerMatches(eq(123L), any(), any(), any(), any(), eq(0), eq(25)))
                .thenReturn(result);

        mockMvc.perform(get("/api/players/123/matches?page=0&size=25"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void getPlayerHeroes_returnsHeroList() throws Exception {
        HeroStatsDto hero = new HeroStatsDto();
        hero.setHeroId(1);
        hero.setHeroName("Anti-Mage");
        hero.setGames(50);
        hero.setWins(30);
        hero.setWinrate(60.0);

        when(heroService.getPlayerHeroes(123L)).thenReturn(Arrays.asList(hero));

        mockMvc.perform(get("/api/players/123/heroes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].heroId").value(1))
                .andExpect(jsonPath("$[0].heroName").value("Anti-Mage"));
    }

    @Test
    void getPopularPlayers_returnsPlayerList() throws Exception {
        PlayerDto player = new PlayerDto();
        player.setAccountId(123L);
        player.setPersonaName("PopularPlayer");
        player.setViewCount(100);

        when(playerService.getPopularPlayers()).thenReturn(Arrays.asList(player));

        mockMvc.perform(get("/api/players/popular"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].accountId").value(123))
                .andExpect(jsonPath("$[0].viewCount").value(100));
    }
}
