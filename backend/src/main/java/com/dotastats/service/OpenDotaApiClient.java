package com.dotastats.service;

import com.dotastats.dto.opendota.OpenDotaHeroResponse;
import com.dotastats.dto.opendota.OpenDotaHeroStatsResponse;
import com.dotastats.dto.opendota.OpenDotaMatchDetailResponse;
import com.dotastats.dto.opendota.OpenDotaMatchResponse;
import com.dotastats.dto.opendota.OpenDotaPeerResponse;
import com.dotastats.dto.opendota.OpenDotaPlayerResponse;
import com.dotastats.dto.opendota.OpenDotaSearchResponse;
import com.dotastats.dto.opendota.OpenDotaTotalsResponse;
import com.dotastats.dto.opendota.OpenDotaWinLossResponse;
import com.dotastats.exception.OpenDotaApiException;
import com.dotastats.exception.RateLimitException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class OpenDotaApiClient {

    private static final Logger logger = LoggerFactory.getLogger(OpenDotaApiClient.class);

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private RateLimiter rateLimiter;

    @Value("${opendota.base-url}")
    private String baseUrl;

    public List<OpenDotaSearchResponse> searchPlayers(String query) {
        rateLimiter.acquire();
        String url = baseUrl + "/search?q=" + query;
        logger.info("OpenDota API call: GET /search?q={}", query);
        try {
            long start = System.currentTimeMillis();
            ResponseEntity<OpenDotaSearchResponse[]> response = restTemplate.getForEntity(url, OpenDotaSearchResponse[].class);
            logger.info("OpenDota API response: status={}, elapsed={}ms", response.getStatusCode(), System.currentTimeMillis() - start);
            if (response.getBody() != null) {
                return Arrays.asList(response.getBody());
            }
            return Collections.emptyList();
        } catch (HttpClientErrorException e) {
            handleHttpError(e);
            return Collections.emptyList();
        }
    }

    public OpenDotaPlayerResponse getPlayer(long accountId) {
        rateLimiter.acquire();
        String url = baseUrl + "/players/" + accountId;
        logger.info("OpenDota API call: GET /players/{}", accountId);
        try {
            long start = System.currentTimeMillis();
            ResponseEntity<OpenDotaPlayerResponse> response = restTemplate.getForEntity(url, OpenDotaPlayerResponse.class);
            logger.info("OpenDota API response: status={}, elapsed={}ms", response.getStatusCode(), System.currentTimeMillis() - start);
            return response.getBody();
        } catch (HttpClientErrorException e) {
            handleHttpError(e);
            return null;
        }
    }

    public List<OpenDotaMatchResponse> getPlayerMatches(long accountId, Map<String, String> queryParams) {
        rateLimiter.acquire();
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(baseUrl + "/players/" + accountId + "/matches");
        if (queryParams != null) {
            queryParams.forEach(builder::queryParam);
        }
        String url = builder.toUriString();
        logger.info("OpenDota API call: GET /players/{}/matches", accountId);
        try {
            long start = System.currentTimeMillis();
            ResponseEntity<OpenDotaMatchResponse[]> response = restTemplate.getForEntity(url, OpenDotaMatchResponse[].class);
            logger.info("OpenDota API response: status={}, elapsed={}ms", response.getStatusCode(), System.currentTimeMillis() - start);
            if (response.getBody() != null) {
                return Arrays.asList(response.getBody());
            }
            return Collections.emptyList();
        } catch (HttpClientErrorException e) {
            handleHttpError(e);
            return Collections.emptyList();
        }
    }

    public OpenDotaMatchDetailResponse getMatchDetails(long matchId) {
        rateLimiter.acquire();
        String url = baseUrl + "/matches/" + matchId;
        logger.info("OpenDota API call: GET /matches/{}", matchId);
        try {
            long start = System.currentTimeMillis();
            ResponseEntity<OpenDotaMatchDetailResponse> response = restTemplate.getForEntity(url, OpenDotaMatchDetailResponse.class);
            logger.info("OpenDota API response: status={}, elapsed={}ms", response.getStatusCode(), System.currentTimeMillis() - start);
            return response.getBody();
        } catch (HttpClientErrorException e) {
            handleHttpError(e);
            return null;
        }
    }

    public List<OpenDotaHeroStatsResponse> getPlayerHeroes(long accountId) {
        rateLimiter.acquire();
        String url = baseUrl + "/players/" + accountId + "/heroes";
        logger.info("OpenDota API call: GET /players/{}/heroes", accountId);
        try {
            long start = System.currentTimeMillis();
            ResponseEntity<OpenDotaHeroStatsResponse[]> response = restTemplate.getForEntity(url, OpenDotaHeroStatsResponse[].class);
            logger.info("OpenDota API response: status={}, elapsed={}ms", response.getStatusCode(), System.currentTimeMillis() - start);
            if (response.getBody() != null) {
                return Arrays.asList(response.getBody());
            }
            return Collections.emptyList();
        } catch (HttpClientErrorException e) {
            handleHttpError(e);
            return Collections.emptyList();
        }
    }

    public List<OpenDotaPeerResponse> getPlayerPeers(long accountId) {
        rateLimiter.acquire();
        String url = baseUrl + "/players/" + accountId + "/peers";
        logger.info("OpenDota API call: GET /players/{}/peers", accountId);
        try {
            long start = System.currentTimeMillis();
            ResponseEntity<OpenDotaPeerResponse[]> response = restTemplate.getForEntity(url, OpenDotaPeerResponse[].class);
            logger.info("OpenDota API response: status={}, elapsed={}ms", response.getStatusCode(), System.currentTimeMillis() - start);
            if (response.getBody() != null) {
                return Arrays.asList(response.getBody());
            }
            return Collections.emptyList();
        } catch (HttpClientErrorException e) {
            handleHttpError(e);
            return Collections.emptyList();
        }
    }

    public OpenDotaWinLossResponse getPlayerWinLoss(long accountId, Map<String, String> queryParams) {
        rateLimiter.acquire();
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(baseUrl + "/players/" + accountId + "/wl");
        if (queryParams != null) {
            queryParams.forEach(builder::queryParam);
        }
        String url = builder.toUriString();
        logger.info("OpenDota API call: GET /players/{}/wl", accountId);
        try {
            long start = System.currentTimeMillis();
            ResponseEntity<OpenDotaWinLossResponse> response = restTemplate.getForEntity(url, OpenDotaWinLossResponse.class);
            logger.info("OpenDota API response: status={}, elapsed={}ms", response.getStatusCode(), System.currentTimeMillis() - start);
            return response.getBody();
        } catch (HttpClientErrorException e) {
            handleHttpError(e);
            return null;
        }
    }

    public List<OpenDotaTotalsResponse> getPlayerTotals(long accountId, Map<String, String> queryParams) {
        rateLimiter.acquire();
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(baseUrl + "/players/" + accountId + "/totals");
        if (queryParams != null) {
            queryParams.forEach(builder::queryParam);
        }
        String url = builder.toUriString();
        logger.info("OpenDota API call: GET /players/{}/totals", accountId);
        try {
            long start = System.currentTimeMillis();
            ResponseEntity<OpenDotaTotalsResponse[]> response = restTemplate.getForEntity(url, OpenDotaTotalsResponse[].class);
            logger.info("OpenDota API response: status={}, elapsed={}ms", response.getStatusCode(), System.currentTimeMillis() - start);
            if (response.getBody() != null) {
                return Arrays.asList(response.getBody());
            }
            return Collections.emptyList();
        } catch (HttpClientErrorException e) {
            handleHttpError(e);
            return Collections.emptyList();
        }
    }

    public List<OpenDotaHeroResponse> getHeroes() {
        rateLimiter.acquire();
        String url = baseUrl + "/heroes";
        logger.info("OpenDota API call: GET /heroes");
        try {
            long start = System.currentTimeMillis();
            ResponseEntity<OpenDotaHeroResponse[]> response = restTemplate.getForEntity(url, OpenDotaHeroResponse[].class);
            logger.info("OpenDota API response: status={}, elapsed={}ms", response.getStatusCode(), System.currentTimeMillis() - start);
            if (response.getBody() != null) {
                return Arrays.asList(response.getBody());
            }
            return Collections.emptyList();
        } catch (HttpClientErrorException e) {
            handleHttpError(e);
            return Collections.emptyList();
        }
    }

    private void handleHttpError(HttpClientErrorException e) {
        if (e.getStatusCode().value() == 429) {
            throw new RateLimitException("OpenDota API rate limit exceeded");
        }
        throw new OpenDotaApiException("OpenDota API error: " + e.getStatusCode() + " " + e.getResponseBodyAsString(), e);
    }
}
