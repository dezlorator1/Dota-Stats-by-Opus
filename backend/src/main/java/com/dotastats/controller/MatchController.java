package com.dotastats.controller;

import com.dotastats.dto.MatchDetailDto;
import com.dotastats.service.MatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    @Autowired
    private MatchService matchService;

    @GetMapping("/{matchId}")
    public ResponseEntity<MatchDetailDto> getMatchDetail(@PathVariable Long matchId) {
        MatchDetailDto matchDetail = matchService.getMatchDetail(matchId);
        return ResponseEntity.ok(matchDetail);
    }
}
