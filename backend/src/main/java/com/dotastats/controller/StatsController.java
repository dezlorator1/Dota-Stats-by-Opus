package com.dotastats.controller;

import com.dotastats.dto.ServiceStatsDto;
import com.dotastats.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    @Autowired
    private StatsService statsService;

    @GetMapping
    public ResponseEntity<ServiceStatsDto> getServiceStats() {
        ServiceStatsDto stats = statsService.getServiceStats();
        return ResponseEntity.ok(stats);
    }
}
