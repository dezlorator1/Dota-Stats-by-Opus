package com.dotastats.service;

import com.dotastats.dto.HeroStatsDto;
import com.dotastats.dto.opendota.OpenDotaHeroResponse;
import com.dotastats.dto.opendota.OpenDotaHeroStatsResponse;
import com.dotastats.entity.Hero;
import com.dotastats.entity.PlayerHeroStats;
import com.dotastats.repository.HeroRepository;
import com.dotastats.repository.PlayerHeroStatsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class HeroService {

    private static final Logger logger = LoggerFactory.getLogger(HeroService.class);
    private static final String HEROES_CACHE_KEY = "heroes:all";
    private static final Duration HEROES_CACHE_TTL = Duration.ofHours(24);

    @Autowired
    private OpenDotaApiClient openDotaApiClient;

    @Autowired
    private HeroRepository heroRepository;

    @Autowired
    private PlayerHeroStatsRepository playerHeroStatsRepository;

    @Autowired
    private CacheService cacheService;

    public List<HeroStatsDto> getPlayerHeroes(long accountId) {
        logger.info("Getting hero stats for player: {}", accountId);

        List<OpenDotaHeroStatsResponse> apiHeroes = openDotaApiClient.getPlayerHeroes(accountId);
        Map<Integer, Hero> heroMap = getHeroMap();

        // Save to player_hero_stats
        for (OpenDotaHeroStatsResponse apiHero : apiHeroes) {
            if (apiHero.getHeroId() != null && apiHero.getHeroId() > 0 && apiHero.getGames() != null && apiHero.getGames() > 0) {
                savePlayerHeroStats(accountId, apiHero);
            }
        }

        // Build DTOs
        List<HeroStatsDto> result = new ArrayList<>();
        for (OpenDotaHeroStatsResponse apiHero : apiHeroes) {
            if (apiHero.getHeroId() == null || apiHero.getHeroId() <= 0) {
                continue;
            }
            if (apiHero.getGames() == null || apiHero.getGames() == 0) {
                continue;
            }

            HeroStatsDto dto = new HeroStatsDto();
            dto.setHeroId(apiHero.getHeroId());

            Hero hero = heroMap.get(apiHero.getHeroId());
            if (hero != null) {
                dto.setHeroName(hero.getLocalizedName());
                dto.setHeroIcon(getHeroIconUrl(hero.getName()));
            } else {
                dto.setHeroName("Hero " + apiHero.getHeroId());
                dto.setHeroIcon("");
            }

            dto.setGames(apiHero.getGames());
            int wins = apiHero.getWin() != null ? apiHero.getWin() : 0;
            dto.setWins(wins);
            dto.setWinrate(apiHero.getGames() > 0 ? (double) wins / apiHero.getGames() * 100.0 : 0.0);

            // For heroes endpoint, we don't have per-match KDA/GPM/XPM from this endpoint
            // Use data from player_hero_stats if available
            List<PlayerHeroStats> savedStats = playerHeroStatsRepository.findByAccountId(accountId);
            Optional<PlayerHeroStats> heroStat = savedStats.stream()
                    .filter(s -> s.getHeroId().equals(apiHero.getHeroId()))
                    .findFirst();
            if (heroStat.isPresent()) {
                PlayerHeroStats phs = heroStat.get();
                int games = phs.getGames() != null ? phs.getGames() : 1;
                int deaths = phs.getDeathsSum() != null ? phs.getDeathsSum() : 0;
                int kills = phs.getKillsSum() != null ? phs.getKillsSum() : 0;
                int assists = phs.getAssistsSum() != null ? phs.getAssistsSum() : 0;
                dto.setAvgKda(deaths > 0 ? (double) (kills + assists) / deaths : (double) (kills + assists));
                dto.setAvgGpm(phs.getGpmSum() != null ? (double) phs.getGpmSum() / games : 0.0);
                dto.setAvgXpm(phs.getXpmSum() != null ? (double) phs.getXpmSum() / games : 0.0);
                dto.setAvgHeroDamage(phs.getHeroDamageSum() != null ? (double) phs.getHeroDamageSum() / games : 0.0);
                dto.setAvgLastHits(phs.getLastHitsSum() != null ? (double) phs.getLastHitsSum() / games : 0.0);
            } else {
                dto.setAvgKda(0.0);
                dto.setAvgGpm(0.0);
                dto.setAvgXpm(0.0);
                dto.setAvgHeroDamage(0.0);
                dto.setAvgLastHits(0.0);
            }

            result.add(dto);
        }

        return result;
    }

    public List<Hero> getAllHeroes() {
        logger.info("Getting all heroes");

        // Check if we have heroes in DB
        List<Hero> dbHeroes = heroRepository.findAll();
        if (!dbHeroes.isEmpty()) {
            // Check if they are fresh (less than 24h)
            boolean isFresh = dbHeroes.stream()
                    .anyMatch(h -> h.getUpdatedAt() != null
                            && h.getUpdatedAt().isAfter(LocalDateTime.now().minusHours(24)));
            if (isFresh) {
                logger.info("Returning heroes from DB (fresh)");
                return dbHeroes;
            }
        }

        // Fetch from OpenDota
        List<OpenDotaHeroResponse> apiHeroes = openDotaApiClient.getHeroes();
        List<Hero> heroes = new ArrayList<>();
        for (OpenDotaHeroResponse apiHero : apiHeroes) {
            Hero hero = heroRepository.findById(apiHero.getId()).orElse(new Hero());
            hero.setId(apiHero.getId());
            hero.setName(apiHero.getName());
            hero.setLocalizedName(apiHero.getLocalizedName());
            hero.setIconUrl(getHeroIconUrl(apiHero.getName()));
            hero.setPrimaryAttr(apiHero.getPrimaryAttr());
            hero.setAttackType(apiHero.getAttackType());
            if (apiHero.getRoles() != null) {
                hero.setRoles(String.join(",", apiHero.getRoles()));
            }
            hero.setUpdatedAt(LocalDateTime.now());
            heroes.add(heroRepository.save(hero));
        }

        return heroes;
    }

    public Map<Integer, Hero> getHeroMap() {
        List<Hero> heroes = heroRepository.findAll();
        if (heroes.isEmpty()) {
            // Try to fetch from API
            heroes = getAllHeroes();
        }
        Map<Integer, Hero> map = new HashMap<>();
        for (Hero h : heroes) {
            map.put(h.getId(), h);
        }
        return map;
    }

    public String getHeroIconUrl(String heroName) {
        if (heroName == null) {
            return "";
        }
        String shortName = heroName.replace("npc_dota_hero_", "");
        return "https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/heroes/" + shortName + ".png";
    }

    private void savePlayerHeroStats(long accountId, OpenDotaHeroStatsResponse apiHero) {
        try {
            List<PlayerHeroStats> existing = playerHeroStatsRepository.findByAccountId(accountId);
            Optional<PlayerHeroStats> found = existing.stream()
                    .filter(s -> s.getHeroId().equals(apiHero.getHeroId()))
                    .findFirst();

            PlayerHeroStats stats;
            if (found.isPresent()) {
                stats = found.get();
            } else {
                stats = new PlayerHeroStats();
                stats.setAccountId(accountId);
                stats.setHeroId(apiHero.getHeroId());
            }

            stats.setGames(apiHero.getGames());
            stats.setWins(apiHero.getWin());
            stats.setLastFetchedAt(LocalDateTime.now());
            playerHeroStatsRepository.save(stats);
        } catch (Exception e) {
            logger.warn("Failed to save player hero stats for account {} hero {}: {}",
                    accountId, apiHero.getHeroId(), e.getMessage());
        }
    }
}
