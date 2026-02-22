package com.dotastats.service;

import com.dotastats.dto.BenchmarkDto;
import com.dotastats.dto.DashboardDto;
import com.dotastats.dto.KpiDto;
import com.dotastats.dto.TrendDataDto;
import com.dotastats.dto.opendota.OpenDotaMatchResponse;
import com.dotastats.dto.opendota.OpenDotaPeerResponse;
import com.dotastats.dto.opendota.OpenDotaWinLossResponse;
import com.dotastats.entity.Hero;
import com.dotastats.repository.MatchPlayerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private OpenDotaApiClient openDotaApiClient;

    @Mock
    private MatchPlayerRepository matchPlayerRepository;

    @Mock
    private HeroService heroService;

    @InjectMocks
    private DashboardService dashboardService;

    private List<OpenDotaMatchResponse> sampleMatches;

    @BeforeEach
    void setUp() {
        sampleMatches = new ArrayList<>();
        long now = Instant.now().getEpochSecond();

        // Create 12 sample matches with varied results
        for (int i = 0; i < 12; i++) {
            OpenDotaMatchResponse match = new OpenDotaMatchResponse();
            match.setMatchId((long) (1000 + i));
            match.setPlayerSlot(i % 2 == 0 ? 0 : 128); // alternate radiant/dire
            match.setRadiantWin(i % 3 != 0); // wins 2/3 of the time for radiant
            match.setDuration(2400 + i * 60); // 40-51 minutes
            match.setGameMode(22); // ranked
            match.setHeroId(1 + (i % 5)); // cycle through 5 heroes
            match.setKills(8 + i);
            match.setDeaths(3 + (i % 4));
            match.setAssists(10 + i);
            match.setGpm(400 + i * 20);
            match.setXpm(500 + i * 15);
            match.setLastHits(150 + i * 10);
            match.setHeroDamage(15000 + i * 1000);
            match.setTowerDamage(2000 + i * 200);
            match.setHeroHealing(1000 + i * 100);
            match.setStartTime(now - (i * 86400)); // one match per day going back
            sampleMatches.add(match);
        }
    }

    @Test
    void getDashboard_returnsCompleteDashboard() {
        Map<String, String> queryParams = new HashMap<>();
        queryParams.put("date", "30");
        when(openDotaApiClient.getPlayerMatches(eq(123L), any())).thenReturn(sampleMatches);
        when(heroService.getHeroMap()).thenReturn(createTestHeroMap());
        when(openDotaApiClient.getPlayerPeers(123L)).thenReturn(Collections.emptyList());
        when(openDotaApiClient.getPlayerWinLoss(eq(123L), any())).thenReturn(createWinLoss());
        when(matchPlayerRepository.findByAccountIdAndMatchStartTimeBetween(anyLong(), anyLong(), anyLong()))
                .thenReturn(Collections.emptyList());

        DashboardDto dashboard = dashboardService.getDashboard(123L, 30);

        assertNotNull(dashboard);
        assertNotNull(dashboard.getKpis());
        assertNotNull(dashboard.getWlTrend());
        assertNotNull(dashboard.getGpmXpmTrend());
        assertNotNull(dashboard.getTopHeroes());
        assertNotNull(dashboard.getBenchmarks());
        assertNotNull(dashboard.getRoleDistribution());
        assertNotNull(dashboard.getPeers());
        assertNotNull(dashboard.getBestAllies());
        assertNotNull(dashboard.getWorstAllies());
    }

    @Test
    void kpiCalculation_correctWinrate() {
        when(openDotaApiClient.getPlayerMatches(eq(123L), any())).thenReturn(sampleMatches);
        when(heroService.getHeroMap()).thenReturn(createTestHeroMap());
        when(openDotaApiClient.getPlayerPeers(123L)).thenReturn(Collections.emptyList());
        when(openDotaApiClient.getPlayerWinLoss(eq(123L), any())).thenReturn(createWinLoss());
        when(matchPlayerRepository.findByAccountIdAndMatchStartTimeBetween(anyLong(), anyLong(), anyLong()))
                .thenReturn(Collections.emptyList());

        DashboardDto dashboard = dashboardService.getDashboard(123L, 30);

        KpiDto kpis = dashboard.getKpis();
        assertEquals(12, kpis.getMatches());
        assertEquals(12, kpis.getWins() + kpis.getLosses());
        assertTrue(kpis.getWinrate() >= 0 && kpis.getWinrate() <= 100);
        assertTrue(kpis.getAvgKda() > 0);
    }

    @Test
    void kpiCalculation_formFromLast10() {
        when(openDotaApiClient.getPlayerMatches(eq(123L), any())).thenReturn(sampleMatches);
        when(heroService.getHeroMap()).thenReturn(createTestHeroMap());
        when(openDotaApiClient.getPlayerPeers(123L)).thenReturn(Collections.emptyList());
        when(openDotaApiClient.getPlayerWinLoss(eq(123L), any())).thenReturn(createWinLoss());
        when(matchPlayerRepository.findByAccountIdAndMatchStartTimeBetween(anyLong(), anyLong(), anyLong()))
                .thenReturn(Collections.emptyList());

        DashboardDto dashboard = dashboardService.getDashboard(123L, 30);

        KpiDto kpis = dashboard.getKpis();
        int formTotal = kpis.getFormWins() + kpis.getFormLosses();
        assertEquals(10, formTotal);
    }

    @Test
    void trendBucketing_produces3DayBuckets() {
        when(openDotaApiClient.getPlayerMatches(eq(123L), any())).thenReturn(sampleMatches);
        when(heroService.getHeroMap()).thenReturn(createTestHeroMap());
        when(openDotaApiClient.getPlayerPeers(123L)).thenReturn(Collections.emptyList());
        when(openDotaApiClient.getPlayerWinLoss(eq(123L), any())).thenReturn(createWinLoss());
        when(matchPlayerRepository.findByAccountIdAndMatchStartTimeBetween(anyLong(), anyLong(), anyLong()))
                .thenReturn(Collections.emptyList());

        DashboardDto dashboard = dashboardService.getDashboard(123L, 30);

        List<TrendDataDto> wlTrend = dashboard.getWlTrend();
        assertFalse(wlTrend.isEmpty());
        // Each bucket should have start and end dates
        for (TrendDataDto bucket : wlTrend) {
            assertNotNull(bucket.getStartDate());
            assertNotNull(bucket.getEndDate());
            assertTrue(bucket.getWins() >= 0);
            assertTrue(bucket.getLosses() >= 0);
        }
    }

    @Test
    void benchmarks_allSixMetrics() {
        when(openDotaApiClient.getPlayerMatches(eq(123L), any())).thenReturn(sampleMatches);
        when(heroService.getHeroMap()).thenReturn(createTestHeroMap());
        when(openDotaApiClient.getPlayerPeers(123L)).thenReturn(Collections.emptyList());
        when(openDotaApiClient.getPlayerWinLoss(eq(123L), any())).thenReturn(createWinLoss());
        when(matchPlayerRepository.findByAccountIdAndMatchStartTimeBetween(anyLong(), anyLong(), anyLong()))
                .thenReturn(Collections.emptyList());

        DashboardDto dashboard = dashboardService.getDashboard(123L, 30);

        List<BenchmarkDto> benchmarks = dashboard.getBenchmarks();
        assertEquals(6, benchmarks.size());
        assertEquals("GPM", benchmarks.get(0).getMetric());
        assertEquals("XPM", benchmarks.get(1).getMetric());
        for (BenchmarkDto b : benchmarks) {
            assertTrue(b.getPercentile() >= 0 && b.getPercentile() <= 100);
        }
    }

    @Test
    void topHeroes_limitedTo10() {
        // Create matches with more than 10 different heroes
        List<OpenDotaMatchResponse> manyHeroMatches = new ArrayList<>();
        long now = Instant.now().getEpochSecond();
        for (int i = 0; i < 20; i++) {
            OpenDotaMatchResponse match = new OpenDotaMatchResponse();
            match.setMatchId((long) (2000 + i));
            match.setPlayerSlot(0);
            match.setRadiantWin(true);
            match.setDuration(2400);
            match.setGameMode(22);
            match.setHeroId(i + 1); // 20 different heroes
            match.setKills(10);
            match.setDeaths(5);
            match.setAssists(15);
            match.setGpm(500);
            match.setXpm(600);
            match.setStartTime(now - (i * 86400));
            manyHeroMatches.add(match);
        }

        when(openDotaApiClient.getPlayerMatches(eq(123L), any())).thenReturn(manyHeroMatches);
        when(heroService.getHeroMap()).thenReturn(createTestHeroMap());
        when(openDotaApiClient.getPlayerPeers(123L)).thenReturn(Collections.emptyList());
        when(openDotaApiClient.getPlayerWinLoss(eq(123L), any())).thenReturn(createWinLoss());
        when(matchPlayerRepository.findByAccountIdAndMatchStartTimeBetween(anyLong(), anyLong(), anyLong()))
                .thenReturn(Collections.emptyList());

        DashboardDto dashboard = dashboardService.getDashboard(123L, 30);

        assertTrue(dashboard.getTopHeroes().size() <= 10);
    }

    @Test
    void emptyMatches_returnsEmptyDashboard() {
        when(openDotaApiClient.getPlayerMatches(eq(123L), any())).thenReturn(Collections.emptyList());
        when(heroService.getHeroMap()).thenReturn(createTestHeroMap());
        when(openDotaApiClient.getPlayerPeers(123L)).thenReturn(Collections.emptyList());
        when(openDotaApiClient.getPlayerWinLoss(eq(123L), any())).thenReturn(createWinLoss());
        when(matchPlayerRepository.findByAccountIdAndMatchStartTimeBetween(anyLong(), anyLong(), anyLong()))
                .thenReturn(Collections.emptyList());

        DashboardDto dashboard = dashboardService.getDashboard(123L, 30);

        assertNotNull(dashboard);
        assertEquals(0, dashboard.getKpis().getMatches());
        assertEquals(0.0, dashboard.getKpis().getWinrate());
    }

    @Test
    void formArrowLogic_highWins() {
        // Create 10 matches, all wins
        List<OpenDotaMatchResponse> allWins = new ArrayList<>();
        long now = Instant.now().getEpochSecond();
        for (int i = 0; i < 10; i++) {
            OpenDotaMatchResponse match = new OpenDotaMatchResponse();
            match.setMatchId((long) (3000 + i));
            match.setPlayerSlot(0); // radiant
            match.setRadiantWin(true); // win
            match.setDuration(2400);
            match.setGameMode(22);
            match.setHeroId(1);
            match.setKills(10);
            match.setDeaths(2);
            match.setAssists(15);
            match.setGpm(500);
            match.setXpm(600);
            match.setStartTime(now - (i * 86400));
            allWins.add(match);
        }

        when(openDotaApiClient.getPlayerMatches(eq(123L), any())).thenReturn(allWins);
        when(heroService.getHeroMap()).thenReturn(createTestHeroMap());
        when(openDotaApiClient.getPlayerPeers(123L)).thenReturn(Collections.emptyList());
        when(openDotaApiClient.getPlayerWinLoss(eq(123L), any())).thenReturn(createWinLoss());
        when(matchPlayerRepository.findByAccountIdAndMatchStartTimeBetween(anyLong(), anyLong(), anyLong()))
                .thenReturn(Collections.emptyList());

        DashboardDto dashboard = dashboardService.getDashboard(123L, 30);

        // All 10 are wins, form should be 10W 0L
        assertEquals(10, dashboard.getKpis().getFormWins());
        assertEquals(0, dashboard.getKpis().getFormLosses());
    }

    private Map<Integer, Hero> createTestHeroMap() {
        Map<Integer, Hero> heroMap = new HashMap<>();
        for (int i = 1; i <= 20; i++) {
            Hero hero = new Hero();
            hero.setId(i);
            hero.setName("npc_dota_hero_test_" + i);
            hero.setLocalizedName("Test Hero " + i);
            heroMap.put(i, hero);
        }
        return heroMap;
    }

    private OpenDotaWinLossResponse createWinLoss() {
        OpenDotaWinLossResponse wl = new OpenDotaWinLossResponse();
        wl.setWin(100);
        wl.setLose(80);
        return wl;
    }
}
