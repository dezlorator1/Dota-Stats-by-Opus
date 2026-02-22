package com.dotastats.service;

import com.dotastats.dto.ServiceStatsDto;
import com.dotastats.entity.Player;
import com.dotastats.repository.MatchRepository;
import com.dotastats.repository.PlayerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

@Service
public class StatsService {

    private static final Logger logger = LoggerFactory.getLogger(StatsService.class);

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private MatchRepository matchRepository;

    public ServiceStatsDto getServiceStats() {
        logger.info("Getting service stats");

        long playersCount = playerRepository.count();
        long matchesCount = matchRepository.count();

        List<Player> allPlayers = playerRepository.findAll();
        String lastUpdated = allPlayers.stream()
                .map(Player::getLastFetchedAt)
                .filter(t -> t != null)
                .max(Comparator.naturalOrder())
                .map(t -> t.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .orElse("N/A");

        return new ServiceStatsDto(playersCount, matchesCount, lastUpdated);
    }
}
