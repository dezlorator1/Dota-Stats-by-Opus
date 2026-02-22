package com.dotastats.controller;

import com.dotastats.dto.DashboardDto;
import com.dotastats.dto.HeroStatsDto;
import com.dotastats.dto.PlayerDto;
import com.dotastats.service.DashboardService;
import com.dotastats.service.HeroService;
import com.dotastats.service.MatchService;
import com.dotastats.service.PlayerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/players")
public class PlayerController {

    @Autowired
    private PlayerService playerService;

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private MatchService matchService;

    @Autowired
    private HeroService heroService;

    @GetMapping("/{accountId}")
    public ResponseEntity<PlayerDto> getPlayer(@PathVariable Long accountId) {
        PlayerDto player = playerService.getPlayer(accountId);
        return ResponseEntity.ok(player);
    }

    @PostMapping("/{accountId}/refresh")
    public ResponseEntity<PlayerDto> refreshPlayer(@PathVariable Long accountId) {
        PlayerDto player = playerService.refreshPlayer(accountId);
        return ResponseEntity.ok(player);
    }

    @GetMapping("/{accountId}/dashboard")
    public ResponseEntity<DashboardDto> getDashboard(
            @PathVariable Long accountId,
            @RequestParam(defaultValue = "30") int days) {
        DashboardDto dashboard = dashboardService.getDashboard(accountId, days);
        return ResponseEntity.ok(dashboard);
    }

    @GetMapping("/{accountId}/matches")
    public ResponseEntity<Map<String, Object>> getPlayerMatches(
            @PathVariable Long accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size,
            @RequestParam(required = false) Integer mode,
            @RequestParam(required = false) String result,
            @RequestParam(required = false) String dateFrom,
            @RequestParam(required = false) String dateTo) {
        Map<String, Object> matches = matchService.getPlayerMatches(accountId, dateFrom, dateTo, mode, result, page, size);
        return ResponseEntity.ok(matches);
    }

    @GetMapping("/{accountId}/heroes")
    public ResponseEntity<List<HeroStatsDto>> getPlayerHeroes(@PathVariable Long accountId) {
        List<HeroStatsDto> heroes = heroService.getPlayerHeroes(accountId);
        return ResponseEntity.ok(heroes);
    }

    @GetMapping("/popular")
    public ResponseEntity<List<PlayerDto>> getPopularPlayers() {
        List<PlayerDto> players = playerService.getPopularPlayers();
        return ResponseEntity.ok(players);
    }
}
