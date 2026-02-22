package com.dotastats.service;

import com.dotastats.dto.MatchDetailDto;
import com.dotastats.dto.MatchPlayerDto;
import com.dotastats.dto.MatchSummaryDto;
import com.dotastats.dto.opendota.OpenDotaMatchDetailResponse;
import com.dotastats.dto.opendota.OpenDotaMatchResponse;
import com.dotastats.entity.Hero;
import com.dotastats.entity.Match;
import com.dotastats.entity.MatchPlayer;
import com.dotastats.exception.PlayerNotFoundException;
import com.dotastats.repository.HeroRepository;
import com.dotastats.repository.MatchPlayerRepository;
import com.dotastats.repository.MatchRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class MatchService {

    private static final Logger logger = LoggerFactory.getLogger(MatchService.class);
    private static final String MATCH_CACHE_PREFIX = "match:";
    private static final Duration MATCH_CACHE_TTL = Duration.ofMinutes(30);

    private static final Map<Integer, String> GAME_MODES = new HashMap<>();
    static {
        GAME_MODES.put(0, "Unknown");
        GAME_MODES.put(1, "All Pick");
        GAME_MODES.put(2, "Captains Mode");
        GAME_MODES.put(3, "Random Draft");
        GAME_MODES.put(4, "Single Draft");
        GAME_MODES.put(5, "All Random");
        GAME_MODES.put(22, "All Pick Ranked");
        GAME_MODES.put(23, "Turbo");
    }

    @Autowired
    private OpenDotaApiClient openDotaApiClient;

    @Autowired
    private MatchRepository matchRepository;

    @Autowired
    private MatchPlayerRepository matchPlayerRepository;

    @Autowired
    private HeroRepository heroRepository;

    @Autowired
    private CacheService cacheService;

    public Map<String, Object> getPlayerMatches(long accountId, String dateFrom, String dateTo,
                                                 Integer gameMode, String result, int page, int size) {
        logger.info("Getting matches for player {} page={} size={}", accountId, page, size);

        Map<String, String> queryParams = new HashMap<>();
        if (dateFrom != null && !dateFrom.isEmpty()) {
            queryParams.put("date", calculateDaysFromDate(dateFrom));
        }
        if (gameMode != null) {
            queryParams.put("game_mode", String.valueOf(gameMode));
        }

        List<OpenDotaMatchResponse> apiMatches = openDotaApiClient.getPlayerMatches(accountId, queryParams);

        // Save matches to DB
        Map<Integer, Hero> heroMap = getHeroMap();
        for (OpenDotaMatchResponse m : apiMatches) {
            saveMatchSummaryToDb(m, accountId);
        }

        // Filter results
        List<OpenDotaMatchResponse> filtered = new ArrayList<>(apiMatches);

        if (dateTo != null && !dateTo.isEmpty()) {
            try {
                long dateToEpoch = java.time.LocalDate.parse(dateTo).atStartOfDay()
                        .toEpochSecond(java.time.ZoneOffset.UTC) + 86400;
                filtered = filtered.stream()
                        .filter(m -> m.getStartTime() != null && m.getStartTime() <= dateToEpoch)
                        .collect(Collectors.toList());
            } catch (Exception e) {
                logger.warn("Invalid dateTo format: {}", dateTo);
            }
        }

        if (dateFrom != null && !dateFrom.isEmpty()) {
            try {
                long dateFromEpoch = java.time.LocalDate.parse(dateFrom).atStartOfDay()
                        .toEpochSecond(java.time.ZoneOffset.UTC);
                filtered = filtered.stream()
                        .filter(m -> m.getStartTime() != null && m.getStartTime() >= dateFromEpoch)
                        .collect(Collectors.toList());
            } catch (Exception e) {
                logger.warn("Invalid dateFrom format: {}", dateFrom);
            }
        }

        if (result != null && !result.isEmpty()) {
            boolean wantWin = "win".equalsIgnoreCase(result);
            filtered = filtered.stream().filter(m -> {
                boolean isRadiant = m.getPlayerSlot() != null && m.getPlayerSlot() < 128;
                boolean won = (isRadiant && Boolean.TRUE.equals(m.getRadiantWin()))
                        || (!isRadiant && Boolean.FALSE.equals(m.getRadiantWin()));
                return wantWin == won;
            }).collect(Collectors.toList());
        }

        long totalElements = filtered.size();
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, filtered.size());
        List<OpenDotaMatchResponse> paged;
        if (fromIndex >= filtered.size()) {
            paged = Collections.emptyList();
        } else {
            paged = filtered.subList(fromIndex, toIndex);
        }

        List<MatchSummaryDto> summaries = new ArrayList<>();
        for (OpenDotaMatchResponse m : paged) {
            summaries.add(toMatchSummaryDto(m, heroMap));
        }

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("content", summaries);
        resultMap.put("totalElements", totalElements);
        return resultMap;
    }

    public MatchDetailDto getMatchDetail(long matchId) {
        logger.info("Getting match detail: {}", matchId);

        // Try Redis
        String cacheKey = MATCH_CACHE_PREFIX + matchId;
        MatchDetailDto cached = cacheService.getFromRedis(cacheKey, MatchDetailDto.class);
        if (cached != null) {
            return cached;
        }

        // Try DB
        Optional<Match> dbMatch = matchRepository.findById(matchId);
        if (dbMatch.isPresent() && dbMatch.get().getRadiantGoldAdv() != null) {
            logger.info("PostgreSQL HIT for match: {}", matchId);
            MatchDetailDto dto = toMatchDetailDto(dbMatch.get());
            cacheService.saveToRedis(cacheKey, dto, MATCH_CACHE_TTL);
            return dto;
        }

        // Fetch from OpenDota
        logger.info("Fetching match {} from OpenDota", matchId);
        OpenDotaMatchDetailResponse apiResponse = openDotaApiClient.getMatchDetails(matchId);
        if (apiResponse == null) {
            throw new PlayerNotFoundException("Match not found: " + matchId);
        }

        Match match = saveMatchDetailToDb(apiResponse);
        MatchDetailDto dto = toMatchDetailDtoFromApi(apiResponse);
        cacheService.saveToRedis(cacheKey, dto, MATCH_CACHE_TTL);
        return dto;
    }

    public String getGameModeName(Integer gameModeId) {
        if (gameModeId == null) {
            return "Unknown";
        }
        return GAME_MODES.getOrDefault(gameModeId, "Mode " + gameModeId);
    }

    private void saveMatchSummaryToDb(OpenDotaMatchResponse m, long accountId) {
        if (m.getMatchId() == null) {
            return;
        }
        try {
            if (!matchRepository.existsById(m.getMatchId())) {
                Match match = new Match();
                match.setMatchId(m.getMatchId());
                match.setDurationSeconds(m.getDuration());
                match.setStartTime(m.getStartTime());
                match.setGameMode(m.getGameMode());
                boolean isRadiant = m.getPlayerSlot() != null && m.getPlayerSlot() < 128;
                match.setRadiantWin(m.getRadiantWin());
                match.setLastFetchedAt(LocalDateTime.now());
                match.setCreatedAt(LocalDateTime.now());
                matchRepository.save(match);
            }

            // Check if match player entry already exists
            List<MatchPlayer> existingPlayers = matchPlayerRepository.findByMatchId(m.getMatchId());
            boolean playerExists = existingPlayers.stream()
                    .anyMatch(mp -> accountId == (mp.getAccountId() != null ? mp.getAccountId() : -1));
            if (!playerExists) {
                MatchPlayer mp = new MatchPlayer();
                mp.setMatchId(m.getMatchId());
                mp.setAccountId(accountId);
                mp.setHeroId(m.getHeroId());
                mp.setPlayerSlot(m.getPlayerSlot());
                mp.setKills(m.getKills());
                mp.setDeaths(m.getDeaths());
                mp.setAssists(m.getAssists());
                mp.setLastHits(m.getLastHits());
                mp.setGpm(m.getGpm());
                mp.setXpm(m.getXpm());
                mp.setHeroDamage(m.getHeroDamage());
                mp.setTowerDamage(m.getTowerDamage());
                mp.setHeroHealing(m.getHeroHealing());
                mp.setLevel(m.getLevel());
                boolean isRadiant = m.getPlayerSlot() != null && m.getPlayerSlot() < 128;
                mp.setIsRadiant(isRadiant);
                boolean won = (isRadiant && Boolean.TRUE.equals(m.getRadiantWin()))
                        || (!isRadiant && Boolean.FALSE.equals(m.getRadiantWin()));
                mp.setWin(won);
                matchPlayerRepository.save(mp);
            }
        } catch (Exception e) {
            logger.warn("Failed to save match summary {} to DB: {}", m.getMatchId(), e.getMessage());
        }
    }

    private Match saveMatchDetailToDb(OpenDotaMatchDetailResponse apiResponse) {
        Match match = matchRepository.findById(apiResponse.getMatchId()).orElse(new Match());
        match.setMatchId(apiResponse.getMatchId());
        match.setDurationSeconds(apiResponse.getDuration());
        match.setStartTime(apiResponse.getStartTime());
        match.setGameMode(apiResponse.getGameMode());
        match.setRadiantWin(apiResponse.getRadiantWin());

        if (apiResponse.getRadiantGoldAdv() != null) {
            match.setRadiantGoldAdv(apiResponse.getRadiantGoldAdv().toString());
        }
        if (apiResponse.getRadiantXpAdv() != null) {
            match.setRadiantXpAdv(apiResponse.getRadiantXpAdv().toString());
        }

        match.setLastFetchedAt(LocalDateTime.now());
        if (match.getCreatedAt() == null) {
            match.setCreatedAt(LocalDateTime.now());
        }
        matchRepository.save(match);

        // Save all 10 players
        if (apiResponse.getPlayers() != null) {
            for (OpenDotaMatchDetailResponse.PlayerDetail pd : apiResponse.getPlayers()) {
                try {
                    List<MatchPlayer> existingPlayers = matchPlayerRepository.findByMatchId(apiResponse.getMatchId());
                    boolean exists = existingPlayers.stream()
                            .anyMatch(mp -> pd.getPlayerSlot() != null
                                    && pd.getPlayerSlot().equals(mp.getPlayerSlot()));
                    if (!exists) {
                        MatchPlayer mp = new MatchPlayer();
                        mp.setMatchId(apiResponse.getMatchId());
                        mp.setAccountId(pd.getAccountId());
                        mp.setHeroId(pd.getHeroId());
                        mp.setPlayerSlot(pd.getPlayerSlot());
                        mp.setKills(pd.getKills());
                        mp.setDeaths(pd.getDeaths());
                        mp.setAssists(pd.getAssists());
                        mp.setLastHits(pd.getLastHits());
                        mp.setGpm(pd.getGpm());
                        mp.setXpm(pd.getXpm());
                        mp.setHeroDamage(pd.getHeroDamage());
                        mp.setTowerDamage(pd.getTowerDamage());
                        mp.setHeroHealing(pd.getHeroHealing());
                        mp.setLevel(pd.getLevel());
                        mp.setPersonaName(pd.getPersonaName());

                        boolean isRadiant = pd.getPlayerSlot() != null && pd.getPlayerSlot() < 128;
                        mp.setIsRadiant(isRadiant);

                        boolean won = (isRadiant && Boolean.TRUE.equals(apiResponse.getRadiantWin()))
                                || (!isRadiant && Boolean.FALSE.equals(apiResponse.getRadiantWin()));
                        mp.setWin(won);

                        // Build items JSON
                        List<Integer> items = Arrays.asList(
                                pd.getItem0(), pd.getItem1(), pd.getItem2(),
                                pd.getItem3(), pd.getItem4(), pd.getItem5()
                        );
                        mp.setItems(items.toString());

                        matchPlayerRepository.save(mp);
                    }
                } catch (Exception e) {
                    logger.warn("Failed to save match player for match {}: {}", apiResponse.getMatchId(), e.getMessage());
                }
            }
        }

        return match;
    }

    private MatchSummaryDto toMatchSummaryDto(OpenDotaMatchResponse m, Map<Integer, Hero> heroMap) {
        MatchSummaryDto dto = new MatchSummaryDto();
        dto.setMatchId(m.getMatchId());
        dto.setHeroId(m.getHeroId());

        Hero hero = heroMap.get(m.getHeroId());
        if (hero != null) {
            dto.setHeroName(hero.getLocalizedName());
            dto.setHeroIcon(getHeroIconUrl(hero.getName()));
        } else {
            dto.setHeroName("Unknown");
            dto.setHeroIcon("");
        }

        boolean isRadiant = m.getPlayerSlot() != null && m.getPlayerSlot() < 128;
        boolean won = (isRadiant && Boolean.TRUE.equals(m.getRadiantWin()))
                || (!isRadiant && Boolean.FALSE.equals(m.getRadiantWin()));
        dto.setWin(won);

        dto.setKills(m.getKills());
        dto.setDeaths(m.getDeaths());
        dto.setAssists(m.getAssists());
        dto.setGpm(m.getGpm());
        dto.setXpm(m.getXpm());
        dto.setDurationSeconds(m.getDuration());
        dto.setStartTime(m.getStartTime());
        dto.setGameMode(getGameModeName(m.getGameMode()));

        return dto;
    }

    private MatchDetailDto toMatchDetailDto(Match match) {
        MatchDetailDto dto = new MatchDetailDto();
        dto.setMatchId(match.getMatchId());
        dto.setDurationSeconds(match.getDurationSeconds());
        dto.setStartTime(match.getStartTime());
        dto.setGameMode(getGameModeName(match.getGameMode()));
        dto.setRadiantWin(match.getRadiantWin());

        // Parse gold/xp advantage arrays from stored text
        dto.setRadiantGoldAdv(parseIntArray(match.getRadiantGoldAdv()));
        dto.setRadiantXpAdv(parseIntArray(match.getRadiantXpAdv()));

        // Get players for this match
        Map<Integer, Hero> heroMap = getHeroMap();
        List<MatchPlayer> matchPlayers = matchPlayerRepository.findByMatchId(match.getMatchId());
        List<MatchPlayerDto> playerDtos = new ArrayList<>();
        for (MatchPlayer mp : matchPlayers) {
            playerDtos.add(toMatchPlayerDto(mp, heroMap));
        }
        dto.setPlayers(playerDtos);

        return dto;
    }

    private MatchDetailDto toMatchDetailDtoFromApi(OpenDotaMatchDetailResponse apiResponse) {
        MatchDetailDto dto = new MatchDetailDto();
        dto.setMatchId(apiResponse.getMatchId());
        dto.setDurationSeconds(apiResponse.getDuration());
        dto.setStartTime(apiResponse.getStartTime());
        dto.setGameMode(getGameModeName(apiResponse.getGameMode()));
        dto.setRadiantWin(apiResponse.getRadiantWin());
        dto.setRadiantGoldAdv(apiResponse.getRadiantGoldAdv());
        dto.setRadiantXpAdv(apiResponse.getRadiantXpAdv());

        Map<Integer, Hero> heroMap = getHeroMap();
        List<MatchPlayerDto> playerDtos = new ArrayList<>();
        if (apiResponse.getPlayers() != null) {
            for (OpenDotaMatchDetailResponse.PlayerDetail pd : apiResponse.getPlayers()) {
                MatchPlayerDto mpDto = new MatchPlayerDto();
                mpDto.setAccountId(pd.getAccountId());
                mpDto.setPersonaName(pd.getPersonaName());
                mpDto.setHeroId(pd.getHeroId());

                Hero hero = heroMap.get(pd.getHeroId());
                if (hero != null) {
                    mpDto.setHeroName(hero.getLocalizedName());
                    mpDto.setHeroIcon(getHeroIconUrl(hero.getName()));
                } else {
                    mpDto.setHeroName("Unknown");
                    mpDto.setHeroIcon("");
                }

                mpDto.setLevel(pd.getLevel());
                mpDto.setKills(pd.getKills());
                mpDto.setDeaths(pd.getDeaths());
                mpDto.setAssists(pd.getAssists());
                mpDto.setLastHits(pd.getLastHits());
                mpDto.setGpm(pd.getGpm());
                mpDto.setXpm(pd.getXpm());
                mpDto.setHeroDamage(pd.getHeroDamage());
                mpDto.setTowerDamage(pd.getTowerDamage());

                List<Integer> items = Arrays.asList(
                        pd.getItem0(), pd.getItem1(), pd.getItem2(),
                        pd.getItem3(), pd.getItem4(), pd.getItem5()
                );
                mpDto.setItems(items);

                boolean isRadiant = pd.getPlayerSlot() != null && pd.getPlayerSlot() < 128;
                mpDto.setIsRadiant(isRadiant);

                boolean won = (isRadiant && Boolean.TRUE.equals(apiResponse.getRadiantWin()))
                        || (!isRadiant && Boolean.FALSE.equals(apiResponse.getRadiantWin()));
                mpDto.setWin(won);

                playerDtos.add(mpDto);
            }
        }
        dto.setPlayers(playerDtos);

        return dto;
    }

    private MatchPlayerDto toMatchPlayerDto(MatchPlayer mp, Map<Integer, Hero> heroMap) {
        MatchPlayerDto dto = new MatchPlayerDto();
        dto.setAccountId(mp.getAccountId());
        dto.setPersonaName(mp.getPersonaName());
        dto.setHeroId(mp.getHeroId());

        Hero hero = heroMap.get(mp.getHeroId());
        if (hero != null) {
            dto.setHeroName(hero.getLocalizedName());
            dto.setHeroIcon(getHeroIconUrl(hero.getName()));
        } else {
            dto.setHeroName("Unknown");
            dto.setHeroIcon("");
        }

        dto.setLevel(mp.getLevel());
        dto.setKills(mp.getKills());
        dto.setDeaths(mp.getDeaths());
        dto.setAssists(mp.getAssists());
        dto.setLastHits(mp.getLastHits());
        dto.setGpm(mp.getGpm());
        dto.setXpm(mp.getXpm());
        dto.setHeroDamage(mp.getHeroDamage());
        dto.setTowerDamage(mp.getTowerDamage());
        dto.setIsRadiant(mp.getIsRadiant());
        dto.setWin(mp.getWin());

        // Parse items from stored JSON string
        dto.setItems(parseIntArray(mp.getItems()));

        return dto;
    }

    private Map<Integer, Hero> getHeroMap() {
        Map<Integer, Hero> heroMap = new HashMap<>();
        List<Hero> heroes = heroRepository.findAll();
        for (Hero h : heroes) {
            heroMap.put(h.getId(), h);
        }
        return heroMap;
    }

    private String getHeroIconUrl(String heroName) {
        if (heroName == null) {
            return "";
        }
        String shortName = heroName.replace("npc_dota_hero_", "");
        return "https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/heroes/" + shortName + ".png";
    }

    private List<Integer> parseIntArray(String text) {
        if (text == null || text.isEmpty()) {
            return Collections.emptyList();
        }
        try {
            String cleaned = text.replaceAll("[\\[\\]\\s]", "");
            if (cleaned.isEmpty()) {
                return Collections.emptyList();
            }
            String[] parts = cleaned.split(",");
            List<Integer> result = new ArrayList<>();
            for (String part : parts) {
                if (!part.isEmpty() && !"null".equals(part)) {
                    result.add(Integer.parseInt(part.trim()));
                } else {
                    result.add(0);
                }
            }
            return result;
        } catch (Exception e) {
            logger.warn("Failed to parse int array: {}", text);
            return Collections.emptyList();
        }
    }

    private String calculateDaysFromDate(String dateFrom) {
        try {
            java.time.LocalDate from = java.time.LocalDate.parse(dateFrom);
            long days = java.time.temporal.ChronoUnit.DAYS.between(from, java.time.LocalDate.now());
            return String.valueOf(Math.max(days, 1));
        } catch (Exception e) {
            return "30";
        }
    }
}
