package com.dotastats.service;

import com.dotastats.dto.PlayerDto;
import com.dotastats.dto.PlayerSearchResultDto;
import com.dotastats.dto.opendota.OpenDotaPlayerResponse;
import com.dotastats.dto.opendota.OpenDotaSearchResponse;
import com.dotastats.entity.Player;
import com.dotastats.exception.CooldownActiveException;
import com.dotastats.exception.PlayerNotFoundException;
import com.dotastats.repository.PlayerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PlayerService {

    private static final Logger logger = LoggerFactory.getLogger(PlayerService.class);
    private static final String PLAYER_CACHE_PREFIX = "player:";
    private static final Duration PLAYER_CACHE_TTL = Duration.ofMinutes(10);

    @Autowired
    private OpenDotaApiClient openDotaApiClient;

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private CacheService cacheService;

    public List<PlayerSearchResultDto> searchPlayers(String query) {
        logger.info("Searching players with query: {}", query);
        List<OpenDotaSearchResponse> results = openDotaApiClient.searchPlayers(query);
        List<PlayerSearchResultDto> dtos = new ArrayList<>();
        for (OpenDotaSearchResponse r : results) {
            PlayerSearchResultDto dto = new PlayerSearchResultDto();
            dto.setAccountId(r.getAccountId());
            dto.setPersonaName(r.getPersonaName());
            dto.setAvatarFullUrl(r.getAvatarFull());
            dto.setLastMatchTime(r.getLastMatchTime());
            dto.setSimilarity(r.getSimilarity());
            dtos.add(dto);
        }
        return dtos;
    }

    public PlayerDto getPlayer(long accountId) {
        logger.info("Getting player: {}", accountId);

        // Try Redis cache first
        String cacheKey = PLAYER_CACHE_PREFIX + accountId;
        PlayerDto cached = cacheService.getFromRedis(cacheKey, PlayerDto.class);
        if (cached != null) {
            incrementViewCount(accountId);
            return cached;
        }

        // Try database
        Optional<Player> dbPlayer = playerRepository.findById(accountId);
        if (dbPlayer.isPresent()) {
            logger.info("PostgreSQL HIT for player: {}", accountId);
            PlayerDto dto = toPlayerDto(dbPlayer.get());
            cacheService.saveToRedis(cacheKey, dto, PLAYER_CACHE_TTL);
            incrementViewCount(accountId);
            return dto;
        }

        logger.info("PostgreSQL MISS for player: {}, fetching from OpenDota", accountId);
        // Fetch from OpenDota API
        OpenDotaPlayerResponse apiResponse = openDotaApiClient.getPlayer(accountId);
        if (apiResponse == null || apiResponse.getProfile() == null) {
            throw new PlayerNotFoundException("Player not found with account ID: " + accountId);
        }

        Player player = savePlayerFromApi(apiResponse);
        PlayerDto dto = toPlayerDto(player);
        cacheService.saveToRedis(cacheKey, dto, PLAYER_CACHE_TTL);
        return dto;
    }

    public PlayerDto refreshPlayer(long accountId) {
        logger.info("Refreshing player: {}", accountId);

        if (cacheService.isRefreshOnCooldown(accountId)) {
            throw new CooldownActiveException("Refresh is on cooldown for account " + accountId);
        }

        OpenDotaPlayerResponse apiResponse = openDotaApiClient.getPlayer(accountId);
        if (apiResponse == null || apiResponse.getProfile() == null) {
            throw new PlayerNotFoundException("Player not found with account ID: " + accountId);
        }

        Player player = savePlayerFromApi(apiResponse);
        PlayerDto dto = toPlayerDto(player);

        String cacheKey = PLAYER_CACHE_PREFIX + accountId;
        cacheService.saveToRedis(cacheKey, dto, PLAYER_CACHE_TTL);
        cacheService.setRefreshCooldown(accountId);

        return dto;
    }

    public List<PlayerDto> getPopularPlayers() {
        logger.info("Getting popular players");
        List<Player> players = playerRepository.findTop5ByOrderByViewCountDesc();
        List<PlayerDto> dtos = new ArrayList<>();
        for (Player p : players) {
            dtos.add(toPlayerDto(p));
        }
        return dtos;
    }

    private void incrementViewCount(long accountId) {
        playerRepository.findById(accountId).ifPresent(player -> {
            Integer currentCount = player.getViewCount();
            player.setViewCount(currentCount != null ? currentCount + 1 : 1);
            player.setUpdatedAt(LocalDateTime.now());
            playerRepository.save(player);
        });
    }

    private Player savePlayerFromApi(OpenDotaPlayerResponse apiResponse) {
        OpenDotaPlayerResponse.Profile profile = apiResponse.getProfile();
        long accountId = profile.getAccountId() != null ? profile.getAccountId() : apiResponse.getAccountId();

        Optional<Player> existing = playerRepository.findById(accountId);
        Player player;
        if (existing.isPresent()) {
            player = existing.get();
        } else {
            player = new Player();
            player.setAccountId(accountId);
            player.setViewCount(1);
            player.setCreatedAt(LocalDateTime.now());
        }

        player.setPersonaName(profile.getPersonaName());
        player.setAvatarUrl(profile.getAvatar());
        player.setAvatarFullUrl(profile.getAvatarFull());
        player.setRankTier(apiResponse.getRankTier());
        player.setProfileUrl(profile.getProfileUrl());
        player.setLastFetchedAt(LocalDateTime.now());
        player.setUpdatedAt(LocalDateTime.now());

        return playerRepository.save(player);
    }

    private PlayerDto toPlayerDto(Player player) {
        PlayerDto dto = new PlayerDto();
        dto.setAccountId(player.getAccountId());
        dto.setPersonaName(player.getPersonaName());
        dto.setAvatarUrl(player.getAvatarUrl());
        dto.setAvatarFullUrl(player.getAvatarFullUrl());
        dto.setRankTier(player.getRankTier());
        dto.setProfileUrl(player.getProfileUrl());
        dto.setViewCount(player.getViewCount());
        return dto;
    }
}
