package com.dotastats.service;

import com.dotastats.dto.PlayerDto;
import com.dotastats.dto.PlayerSearchResultDto;
import com.dotastats.dto.opendota.OpenDotaPlayerResponse;
import com.dotastats.dto.opendota.OpenDotaSearchResponse;
import com.dotastats.entity.Player;
import com.dotastats.exception.CooldownActiveException;
import com.dotastats.exception.PlayerNotFoundException;
import com.dotastats.repository.PlayerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlayerServiceTest {

    @Mock
    private OpenDotaApiClient openDotaApiClient;

    @Mock
    private PlayerRepository playerRepository;

    @Mock
    private CacheService cacheService;

    @InjectMocks
    private PlayerService playerService;

    private Player testPlayer;
    private OpenDotaPlayerResponse testApiResponse;
    private OpenDotaSearchResponse testSearchResponse;

    @BeforeEach
    void setUp() {
        testPlayer = new Player();
        testPlayer.setAccountId(123L);
        testPlayer.setPersonaName("TestPlayer");
        testPlayer.setAvatarUrl("http://avatar.url");
        testPlayer.setAvatarFullUrl("http://avatar.full.url");
        testPlayer.setRankTier(55);
        testPlayer.setProfileUrl("http://profile.url");
        testPlayer.setViewCount(10);
        testPlayer.setCreatedAt(LocalDateTime.now());
        testPlayer.setUpdatedAt(LocalDateTime.now());

        OpenDotaPlayerResponse.Profile profile = new OpenDotaPlayerResponse.Profile();
        profile.setAccountId(123L);
        profile.setPersonaName("TestPlayer");
        profile.setAvatar("http://avatar.url");
        profile.setAvatarFull("http://avatar.full.url");
        profile.setProfileUrl("http://profile.url");

        testApiResponse = new OpenDotaPlayerResponse();
        testApiResponse.setAccountId(123L);
        testApiResponse.setProfile(profile);
        testApiResponse.setRankTier(55);

        testSearchResponse = new OpenDotaSearchResponse();
        testSearchResponse.setAccountId(123L);
        testSearchResponse.setPersonaName("TestPlayer");
        testSearchResponse.setAvatarFull("http://avatar.full.url");
        testSearchResponse.setLastMatchTime("2026-02-20T10:00:00.000Z");
        testSearchResponse.setSimilarity(1.0);
    }

    @Test
    void searchPlayers_callsOpenDotaClient() {
        when(openDotaApiClient.searchPlayers("test")).thenReturn(Arrays.asList(testSearchResponse));

        List<PlayerSearchResultDto> results = playerService.searchPlayers("test");

        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals(123L, results.get(0).getAccountId());
        assertEquals("TestPlayer", results.get(0).getPersonaName());
        verify(openDotaApiClient).searchPlayers("test");
    }

    @Test
    void searchPlayers_emptyQuery_returnsEmptyList() {
        when(openDotaApiClient.searchPlayers("")).thenReturn(Collections.emptyList());

        List<PlayerSearchResultDto> results = playerService.searchPlayers("");

        assertNotNull(results);
        assertEquals(0, results.size());
    }

    @Test
    void getPlayer_cacheHit_returnsCachedPlayer() {
        PlayerDto cachedDto = new PlayerDto();
        cachedDto.setAccountId(123L);
        cachedDto.setPersonaName("TestPlayer");

        when(cacheService.getFromRedis(eq("player:123"), eq(PlayerDto.class))).thenReturn(cachedDto);
        when(playerRepository.findById(123L)).thenReturn(Optional.of(testPlayer));

        PlayerDto result = playerService.getPlayer(123L);

        assertNotNull(result);
        assertEquals(123L, result.getAccountId());
        verify(openDotaApiClient, never()).getPlayer(anyLong());
    }

    @Test
    void getPlayer_cacheMiss_dbHit_returnsDbPlayer() {
        when(cacheService.getFromRedis(eq("player:123"), eq(PlayerDto.class))).thenReturn(null);
        when(playerRepository.findById(123L)).thenReturn(Optional.of(testPlayer));

        PlayerDto result = playerService.getPlayer(123L);

        assertNotNull(result);
        assertEquals(123L, result.getAccountId());
        assertEquals("TestPlayer", result.getPersonaName());
        verify(cacheService).saveToRedis(eq("player:123"), any(PlayerDto.class), any());
    }

    @Test
    void getPlayer_allMiss_fetchesFromApi() {
        when(cacheService.getFromRedis(eq("player:123"), eq(PlayerDto.class))).thenReturn(null);
        when(playerRepository.findById(123L)).thenReturn(Optional.empty());
        when(openDotaApiClient.getPlayer(123L)).thenReturn(testApiResponse);
        when(playerRepository.save(any(Player.class))).thenReturn(testPlayer);

        PlayerDto result = playerService.getPlayer(123L);

        assertNotNull(result);
        assertEquals(123L, result.getAccountId());
        verify(openDotaApiClient).getPlayer(123L);
        verify(playerRepository).save(any(Player.class));
    }

    @Test
    void getPlayer_notFoundInApi_throwsException() {
        when(cacheService.getFromRedis(eq("player:999"), eq(PlayerDto.class))).thenReturn(null);
        when(playerRepository.findById(999L)).thenReturn(Optional.empty());
        when(openDotaApiClient.getPlayer(999L)).thenReturn(null);

        assertThrows(PlayerNotFoundException.class, () -> playerService.getPlayer(999L));
    }

    @Test
    void refreshPlayer_cooldownActive_throwsException() {
        when(cacheService.isRefreshOnCooldown(123L)).thenReturn(true);

        assertThrows(CooldownActiveException.class, () -> playerService.refreshPlayer(123L));
        verify(openDotaApiClient, never()).getPlayer(anyLong());
    }

    @Test
    void refreshPlayer_noCooldown_fetchesAndUpdates() {
        when(cacheService.isRefreshOnCooldown(123L)).thenReturn(false);
        when(openDotaApiClient.getPlayer(123L)).thenReturn(testApiResponse);
        when(playerRepository.findById(123L)).thenReturn(Optional.of(testPlayer));
        when(playerRepository.save(any(Player.class))).thenReturn(testPlayer);

        PlayerDto result = playerService.refreshPlayer(123L);

        assertNotNull(result);
        verify(openDotaApiClient).getPlayer(123L);
        verify(cacheService).setRefreshCooldown(123L);
        verify(cacheService).saveToRedis(eq("player:123"), any(PlayerDto.class), any());
    }

    @Test
    void getPopularPlayers_returnsMappedList() {
        when(playerRepository.findTop5ByOrderByViewCountDesc()).thenReturn(Arrays.asList(testPlayer));

        List<PlayerDto> result = playerService.getPopularPlayers();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("TestPlayer", result.get(0).getPersonaName());
    }
}
