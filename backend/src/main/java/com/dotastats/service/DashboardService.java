package com.dotastats.service;

import com.dotastats.dto.BenchmarkDto;
import com.dotastats.dto.DashboardDto;
import com.dotastats.dto.HeroStatsDto;
import com.dotastats.dto.HeroSynergyDto;
import com.dotastats.dto.KpiDto;
import com.dotastats.dto.PeerDto;
import com.dotastats.dto.RoleDistributionDto;
import com.dotastats.dto.TrendDataDto;
import com.dotastats.dto.opendota.OpenDotaMatchResponse;
import com.dotastats.dto.opendota.OpenDotaPeerResponse;
import com.dotastats.dto.opendota.OpenDotaTotalsResponse;
import com.dotastats.dto.opendota.OpenDotaWinLossResponse;
import com.dotastats.entity.Hero;
import com.dotastats.entity.MatchPlayer;
import com.dotastats.repository.MatchPlayerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private static final Logger logger = LoggerFactory.getLogger(DashboardService.class);

    private static final Map<Integer, String> ROLE_NAMES = new HashMap<>();
    static {
        ROLE_NAMES.put(0, "Safe Lane");
        ROLE_NAMES.put(1, "Mid");
        ROLE_NAMES.put(2, "Off Lane");
        ROLE_NAMES.put(3, "Soft Support");
        ROLE_NAMES.put(4, "Hard Support");
        ROLE_NAMES.put(128, "Safe Lane");
        ROLE_NAMES.put(129, "Mid");
        ROLE_NAMES.put(130, "Off Lane");
        ROLE_NAMES.put(131, "Soft Support");
        ROLE_NAMES.put(132, "Hard Support");
    }

    // Typical values for percentile estimation (based on average pub stats)
    private static final double TYPICAL_GPM = 450.0;
    private static final double TYPICAL_XPM = 550.0;
    private static final double TYPICAL_HERO_DAMAGE_PER_MIN = 500.0;
    private static final double TYPICAL_HEALING_PER_MIN = 50.0;
    private static final double TYPICAL_TOWER_DAMAGE_PER_MIN = 100.0;
    private static final double TYPICAL_LAST_HITS_PER_MIN = 5.0;

    @Autowired
    private OpenDotaApiClient openDotaApiClient;

    @Autowired
    private MatchPlayerRepository matchPlayerRepository;

    @Autowired
    private HeroService heroService;

    public DashboardDto getDashboard(long accountId, int days) {
        logger.info("Building dashboard for account {} with {} days", accountId, days);

        DashboardDto dashboard = new DashboardDto();

        // Fetch matches for the period
        Map<String, String> queryParams = new HashMap<>();
        queryParams.put("date", String.valueOf(days));
        List<OpenDotaMatchResponse> matches = openDotaApiClient.getPlayerMatches(accountId, queryParams);

        // Calculate KPIs
        dashboard.setKpis(calculateKpis(matches));

        // Build W-L trend (3-day buckets)
        dashboard.setWlTrend(buildWlTrend(matches, days));

        // Build GPM/XPM trend (same buckets)
        dashboard.setGpmXpmTrend(buildGpmXpmTrend(matches, days));

        // Top 10 heroes
        dashboard.setTopHeroes(buildTopHeroes(matches));

        // Benchmarks (use totals API for accurate data)
        Map<String, String> totalsParams = new HashMap<>();
        totalsParams.put("date", String.valueOf(days));
        List<OpenDotaTotalsResponse> totals = openDotaApiClient.getPlayerTotals(accountId, totalsParams);
        dashboard.setBenchmarks(calculateBenchmarks(totals));

        // Role distribution
        dashboard.setRoleDistribution(buildRoleDistribution(matches));

        // Peers
        dashboard.setPeers(buildPeers(accountId));

        // Hero synergies
        long startTimeEpoch = Instant.now().minus(java.time.Duration.ofDays(days)).getEpochSecond();
        List<MatchPlayer> dbMatchPlayers = matchPlayerRepository.findByAccountIdAndMatchStartTimeBetween(
                accountId, startTimeEpoch, Instant.now().getEpochSecond());
        buildHeroSynergies(dashboard, accountId, dbMatchPlayers);

        return dashboard;
    }

    private KpiDto calculateKpis(List<OpenDotaMatchResponse> matches) {
        KpiDto kpi = new KpiDto();

        int totalMatches = matches.size();
        int wins = 0;
        double totalKda = 0;

        for (OpenDotaMatchResponse m : matches) {
            boolean isRadiant = m.getPlayerSlot() != null && m.getPlayerSlot() < 128;
            boolean won = (isRadiant && Boolean.TRUE.equals(m.getRadiantWin()))
                    || (!isRadiant && Boolean.FALSE.equals(m.getRadiantWin()));
            if (won) {
                wins++;
            }

            int kills = m.getKills() != null ? m.getKills() : 0;
            int deaths = m.getDeaths() != null ? m.getDeaths() : 0;
            int assists = m.getAssists() != null ? m.getAssists() : 0;
            double kda = deaths > 0 ? (double) (kills + assists) / deaths : (double) (kills + assists);
            totalKda += kda;
        }

        int losses = totalMatches - wins;
        kpi.setMatches(totalMatches);
        kpi.setWins(wins);
        kpi.setLosses(losses);
        kpi.setWinrate(totalMatches > 0 ? (double) wins / totalMatches * 100.0 : 0.0);
        kpi.setAvgKda(totalMatches > 0 ? totalKda / totalMatches : 0.0);

        // Form: last 10 matches
        int formWins = 0;
        int formLosses = 0;
        int formCount = Math.min(10, matches.size());
        for (int i = 0; i < formCount; i++) {
            OpenDotaMatchResponse m = matches.get(i);
            boolean isRadiant = m.getPlayerSlot() != null && m.getPlayerSlot() < 128;
            boolean won = (isRadiant && Boolean.TRUE.equals(m.getRadiantWin()))
                    || (!isRadiant && Boolean.FALSE.equals(m.getRadiantWin()));
            if (won) {
                formWins++;
            } else {
                formLosses++;
            }
        }
        kpi.setFormWins(formWins);
        kpi.setFormLosses(formLosses);

        return kpi;
    }

    private List<TrendDataDto> buildWlTrend(List<OpenDotaMatchResponse> matches, int days) {
        if (matches.isEmpty()) {
            return Collections.emptyList();
        }

        LocalDate now = LocalDate.now();
        LocalDate startDate = now.minusDays(days);
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;

        // Group into 3-day buckets
        List<TrendDataDto> trend = new ArrayList<>();
        LocalDate bucketStart = startDate;
        while (!bucketStart.isAfter(now)) {
            LocalDate bucketEnd = bucketStart.plusDays(2);
            if (bucketEnd.isAfter(now)) {
                bucketEnd = now;
            }

            long bucketStartEpoch = bucketStart.atStartOfDay().toEpochSecond(ZoneOffset.UTC);
            long bucketEndEpoch = bucketEnd.plusDays(1).atStartOfDay().toEpochSecond(ZoneOffset.UTC);

            int bucketWins = 0;
            int bucketLosses = 0;

            for (OpenDotaMatchResponse m : matches) {
                if (m.getStartTime() == null) continue;
                if (m.getStartTime() >= bucketStartEpoch && m.getStartTime() < bucketEndEpoch) {
                    boolean isRadiant = m.getPlayerSlot() != null && m.getPlayerSlot() < 128;
                    boolean won = (isRadiant && Boolean.TRUE.equals(m.getRadiantWin()))
                            || (!isRadiant && Boolean.FALSE.equals(m.getRadiantWin()));
                    if (won) {
                        bucketWins++;
                    } else {
                        bucketLosses++;
                    }
                }
            }

            TrendDataDto bucket = new TrendDataDto();
            bucket.setStartDate(bucketStart.format(formatter));
            bucket.setEndDate(bucketEnd.format(formatter));
            bucket.setWins(bucketWins);
            bucket.setLosses(bucketLosses);
            int total = bucketWins + bucketLosses;
            bucket.setWinrate(total > 0 ? (double) bucketWins / total * 100.0 : 0.0);

            trend.add(bucket);
            bucketStart = bucketStart.plusDays(3);
        }

        return trend;
    }

    private List<TrendDataDto> buildGpmXpmTrend(List<OpenDotaMatchResponse> matches, int days) {
        if (matches.isEmpty()) {
            return Collections.emptyList();
        }

        LocalDate now = LocalDate.now();
        LocalDate startDate = now.minusDays(days);
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;

        List<TrendDataDto> trend = new ArrayList<>();
        LocalDate bucketStart = startDate;
        while (!bucketStart.isAfter(now)) {
            LocalDate bucketEnd = bucketStart.plusDays(2);
            if (bucketEnd.isAfter(now)) {
                bucketEnd = now;
            }

            long bucketStartEpoch = bucketStart.atStartOfDay().toEpochSecond(ZoneOffset.UTC);
            long bucketEndEpoch = bucketEnd.plusDays(1).atStartOfDay().toEpochSecond(ZoneOffset.UTC);

            int gpmSum = 0;
            int xpmSum = 0;
            int count = 0;

            for (OpenDotaMatchResponse m : matches) {
                if (m.getStartTime() == null) continue;
                if (m.getStartTime() >= bucketStartEpoch && m.getStartTime() < bucketEndEpoch) {
                    gpmSum += m.getGpm() != null ? m.getGpm() : 0;
                    xpmSum += m.getXpm() != null ? m.getXpm() : 0;
                    count++;
                }
            }

            TrendDataDto bucket = new TrendDataDto();
            bucket.setStartDate(bucketStart.format(formatter));
            bucket.setEndDate(bucketEnd.format(formatter));
            bucket.setAvgGpm(count > 0 ? (double) gpmSum / count : 0.0);
            bucket.setAvgXpm(count > 0 ? (double) xpmSum / count : 0.0);
            bucket.setWins(0);
            bucket.setLosses(0);
            bucket.setWinrate(0.0);

            trend.add(bucket);
            bucketStart = bucketStart.plusDays(3);
        }

        return trend;
    }

    private List<HeroStatsDto> buildTopHeroes(List<OpenDotaMatchResponse> matches) {
        // Group matches by hero
        Map<Integer, List<OpenDotaMatchResponse>> heroMatches = new HashMap<>();
        for (OpenDotaMatchResponse m : matches) {
            if (m.getHeroId() != null && m.getHeroId() > 0) {
                heroMatches.computeIfAbsent(m.getHeroId(), k -> new ArrayList<>()).add(m);
            }
        }

        Map<Integer, Hero> heroMap = heroService.getHeroMap();
        List<HeroStatsDto> heroStats = new ArrayList<>();

        for (Map.Entry<Integer, List<OpenDotaMatchResponse>> entry : heroMatches.entrySet()) {
            int heroId = entry.getKey();
            List<OpenDotaMatchResponse> heroMatchList = entry.getValue();

            HeroStatsDto dto = new HeroStatsDto();
            dto.setHeroId(heroId);

            Hero hero = heroMap.get(heroId);
            if (hero != null) {
                dto.setHeroName(hero.getLocalizedName());
                dto.setHeroIcon(heroService.getHeroIconUrl(hero.getName()));
            } else {
                dto.setHeroName("Hero " + heroId);
                dto.setHeroIcon("");
            }

            int games = heroMatchList.size();
            int wins = 0;
            double totalKda = 0;
            int gpmSum = 0;
            int xpmSum = 0;
            int heroDamageSum = 0;
            int lastHitsSum = 0;

            for (OpenDotaMatchResponse m : heroMatchList) {
                boolean isRadiant = m.getPlayerSlot() != null && m.getPlayerSlot() < 128;
                boolean won = (isRadiant && Boolean.TRUE.equals(m.getRadiantWin()))
                        || (!isRadiant && Boolean.FALSE.equals(m.getRadiantWin()));
                if (won) wins++;

                int kills = m.getKills() != null ? m.getKills() : 0;
                int deaths = m.getDeaths() != null ? m.getDeaths() : 0;
                int assists = m.getAssists() != null ? m.getAssists() : 0;
                totalKda += deaths > 0 ? (double) (kills + assists) / deaths : (double) (kills + assists);

                gpmSum += m.getGpm() != null ? m.getGpm() : 0;
                xpmSum += m.getXpm() != null ? m.getXpm() : 0;
                heroDamageSum += m.getHeroDamage() != null ? m.getHeroDamage() : 0;
                lastHitsSum += m.getLastHits() != null ? m.getLastHits() : 0;
            }

            dto.setGames(games);
            dto.setWins(wins);
            dto.setWinrate(games > 0 ? (double) wins / games * 100.0 : 0.0);
            dto.setAvgKda(games > 0 ? totalKda / games : 0.0);
            dto.setAvgGpm(games > 0 ? (double) gpmSum / games : 0.0);
            dto.setAvgXpm(games > 0 ? (double) xpmSum / games : 0.0);
            dto.setAvgHeroDamage(games > 0 ? (double) heroDamageSum / games : 0.0);
            dto.setAvgLastHits(games > 0 ? (double) lastHitsSum / games : 0.0);

            heroStats.add(dto);
        }

        // Sort by games played descending, take top 10
        heroStats.sort(Comparator.comparingInt((HeroStatsDto h) -> h.getGames() != null ? h.getGames() : 0).reversed());
        if (heroStats.size() > 10) {
            heroStats = heroStats.subList(0, 10);
        }

        return heroStats;
    }

    private List<BenchmarkDto> calculateBenchmarks(List<OpenDotaTotalsResponse> totals) {
        if (totals == null || totals.isEmpty()) {
            return getEmptyBenchmarks();
        }

        // Build a map field -> average
        Map<String, Double> avgMap = new HashMap<>();
        for (OpenDotaTotalsResponse t : totals) {
            if (t.getField() != null && t.getN() != null && t.getN() > 0 && t.getSum() != null) {
                avgMap.put(t.getField(), t.getSum() / t.getN());
            }
        }

        double avgGpm = avgMap.getOrDefault("gold_per_min", 0.0);
        double avgXpm = avgMap.getOrDefault("xp_per_min", 0.0);
        double avgHeroDamage = avgMap.getOrDefault("hero_damage", 0.0);
        double avgHealing = avgMap.getOrDefault("hero_healing", 0.0);
        double avgTowerDamage = avgMap.getOrDefault("tower_damage", 0.0);
        double avgLastHits = avgMap.getOrDefault("last_hits", 0.0);
        double avgDuration = avgMap.getOrDefault("duration", 1800.0);

        // Normalize damage/healing/LH to per-minute values
        double durationMin = Math.max(avgDuration / 60.0, 1.0);
        double heroDmgPerMin = avgHeroDamage / durationMin;
        double healingPerMin = avgHealing / durationMin;
        double towerDmgPerMin = avgTowerDamage / durationMin;
        double lastHitsPerMin = avgLastHits / durationMin;

        List<BenchmarkDto> benchmarks = new ArrayList<>();
        benchmarks.add(new BenchmarkDto("GPM", round(avgGpm), estimatePercentile(avgGpm, TYPICAL_GPM)));
        benchmarks.add(new BenchmarkDto("XPM", round(avgXpm), estimatePercentile(avgXpm, TYPICAL_XPM)));
        benchmarks.add(new BenchmarkDto("Hero Damage/min", round(heroDmgPerMin), estimatePercentile(heroDmgPerMin, TYPICAL_HERO_DAMAGE_PER_MIN)));
        benchmarks.add(new BenchmarkDto("Healing/min", round(healingPerMin), estimatePercentile(healingPerMin, TYPICAL_HEALING_PER_MIN)));
        benchmarks.add(new BenchmarkDto("Tower Damage/min", round(towerDmgPerMin), estimatePercentile(towerDmgPerMin, TYPICAL_TOWER_DAMAGE_PER_MIN)));
        benchmarks.add(new BenchmarkDto("Last Hits/min", round(lastHitsPerMin), estimatePercentile(lastHitsPerMin, TYPICAL_LAST_HITS_PER_MIN)));

        return benchmarks;
    }

    private double estimatePercentile(double value, double typical) {
        if (typical <= 0) return 50.0;
        // Use a sigmoid-like function centered at the typical value
        // Ratio of 1.0 = 50th percentile, 1.5 = ~85th, 2.0 = ~95th, 0.5 = ~15th
        double ratio = value / typical;
        double percentile = 100.0 / (1.0 + Math.exp(-2.5 * (ratio - 1.0)));
        return Math.min(99.0, Math.max(1.0, round(percentile)));
    }

    private List<BenchmarkDto> getEmptyBenchmarks() {
        List<BenchmarkDto> benchmarks = new ArrayList<>();
        benchmarks.add(new BenchmarkDto("GPM", 0.0, 0.0));
        benchmarks.add(new BenchmarkDto("XPM", 0.0, 0.0));
        benchmarks.add(new BenchmarkDto("Hero Damage/min", 0.0, 0.0));
        benchmarks.add(new BenchmarkDto("Healing/min", 0.0, 0.0));
        benchmarks.add(new BenchmarkDto("Tower Damage/min", 0.0, 0.0));
        benchmarks.add(new BenchmarkDto("Last Hits/min", 0.0, 0.0));
        return benchmarks;
    }

    private List<RoleDistributionDto> buildRoleDistribution(List<OpenDotaMatchResponse> matches) {
        Map<String, int[]> roleData = new HashMap<>();
        roleData.put("Safe Lane", new int[]{0, 0});
        roleData.put("Mid", new int[]{0, 0});
        roleData.put("Off Lane", new int[]{0, 0});
        roleData.put("Soft Support", new int[]{0, 0});
        roleData.put("Hard Support", new int[]{0, 0});

        for (OpenDotaMatchResponse m : matches) {
            if (m.getPlayerSlot() == null) continue;
            String roleName = ROLE_NAMES.get(m.getPlayerSlot());
            if (roleName == null) continue;

            int[] data = roleData.get(roleName);
            data[0]++; // games

            boolean isRadiant = m.getPlayerSlot() < 128;
            boolean won = (isRadiant && Boolean.TRUE.equals(m.getRadiantWin()))
                    || (!isRadiant && Boolean.FALSE.equals(m.getRadiantWin()));
            if (won) {
                data[1]++; // wins
            }
        }

        List<RoleDistributionDto> result = new ArrayList<>();
        for (Map.Entry<String, int[]> entry : roleData.entrySet()) {
            int games = entry.getValue()[0];
            int wins = entry.getValue()[1];
            if (games > 0) {
                result.add(new RoleDistributionDto(
                        entry.getKey(), games, wins,
                        (double) wins / games * 100.0
                ));
            }
        }

        result.sort(Comparator.comparingInt(RoleDistributionDto::getGames).reversed());
        return result;
    }

    private List<PeerDto> buildPeers(long accountId) {
        try {
            List<OpenDotaPeerResponse> apiPeers = openDotaApiClient.getPlayerPeers(accountId);

            // Sort by games together descending, take top 7
            apiPeers.sort(Comparator.comparingInt((OpenDotaPeerResponse p) ->
                    p.getWithGames() != null ? p.getWithGames() : 0).reversed());
            List<OpenDotaPeerResponse> top7 = apiPeers.size() > 7 ? apiPeers.subList(0, 7) : apiPeers;

            // Get overall winrate for delta calculation
            OpenDotaWinLossResponse wl = openDotaApiClient.getPlayerWinLoss(accountId, null);
            double soloWinrate = 50.0;
            if (wl != null && wl.getWin() != null && wl.getLose() != null) {
                int totalGames = wl.getWin() + wl.getLose();
                if (totalGames > 0) {
                    soloWinrate = (double) wl.getWin() / totalGames * 100.0;
                }
            }

            List<PeerDto> peers = new ArrayList<>();
            for (OpenDotaPeerResponse p : top7) {
                if (p.getWithGames() == null || p.getWithGames() == 0) continue;

                PeerDto dto = new PeerDto();
                dto.setAccountId(p.getAccountId());
                dto.setPersonaName(p.getPersonaName());
                dto.setAvatarUrl(p.getAvatarFull());
                dto.setGamesTogether(p.getWithGames());
                int withWins = p.getWithWin() != null ? p.getWithWin() : 0;
                dto.setWinsTogether(withWins);
                double winrateTogether = (double) withWins / p.getWithGames() * 100.0;
                dto.setWinrateTogether(round(winrateTogether));
                dto.setSoloWinrate(round(soloWinrate));
                dto.setDelta(round(winrateTogether - soloWinrate));
                peers.add(dto);
            }

            return peers;
        } catch (Exception e) {
            logger.warn("Failed to build peers for account {}: {}", accountId, e.getMessage());
            return Collections.emptyList();
        }
    }

    private void buildHeroSynergies(DashboardDto dashboard, long accountId, List<MatchPlayer> playerMatches) {
        // For each match the player played in, find ally heroes and track win/loss
        Map<Integer, int[]> allyHeroStats = new HashMap<>(); // heroId -> [games, wins]

        for (MatchPlayer mp : playerMatches) {
            if (mp.getMatchId() == null) continue;

            // Get all players in this match
            List<MatchPlayer> allPlayersInMatch = matchPlayerRepository.findByMatchId(mp.getMatchId());

            // Find allies (same team, not self)
            for (MatchPlayer teammate : allPlayersInMatch) {
                if (teammate.getAccountId() != null && teammate.getAccountId().equals(accountId)) continue;
                if (teammate.getHeroId() == null) continue;

                // Same team check
                boolean playerIsRadiant = Boolean.TRUE.equals(mp.getIsRadiant());
                boolean teammateIsRadiant = Boolean.TRUE.equals(teammate.getIsRadiant());
                if (playerIsRadiant != teammateIsRadiant) continue;

                int[] stats = allyHeroStats.computeIfAbsent(teammate.getHeroId(), k -> new int[]{0, 0});
                stats[0]++;
                if (Boolean.TRUE.equals(mp.getWin())) {
                    stats[1]++;
                }
            }
        }

        Map<Integer, Hero> heroMap = heroService.getHeroMap();
        List<HeroSynergyDto> allSynergies = new ArrayList<>();

        for (Map.Entry<Integer, int[]> entry : allyHeroStats.entrySet()) {
            int games = entry.getValue()[0];
            int wins = entry.getValue()[1];
            if (games < 2) continue;

            HeroSynergyDto dto = new HeroSynergyDto();
            dto.setHeroId(entry.getKey());

            Hero hero = heroMap.get(entry.getKey());
            if (hero != null) {
                dto.setHeroName(hero.getLocalizedName());
                dto.setHeroIcon(heroService.getHeroIconUrl(hero.getName()));
            } else {
                dto.setHeroName("Hero " + entry.getKey());
                dto.setHeroIcon("");
            }

            dto.setGames(games);
            dto.setWins(wins);
            dto.setWinrate(round((double) wins / games * 100.0));
            allSynergies.add(dto);
        }

        // Best allies: highest winrate, top 5
        List<HeroSynergyDto> bestAllies = allSynergies.stream()
                .sorted(Comparator.comparingDouble(HeroSynergyDto::getWinrate).reversed())
                .limit(5)
                .collect(Collectors.toList());

        // Worst allies: lowest winrate, top 5
        List<HeroSynergyDto> worstAllies = allSynergies.stream()
                .sorted(Comparator.comparingDouble(HeroSynergyDto::getWinrate))
                .limit(5)
                .collect(Collectors.toList());

        dashboard.setBestAllies(bestAllies);
        dashboard.setWorstAllies(worstAllies);
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
