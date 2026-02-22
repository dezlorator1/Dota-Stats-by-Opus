package com.dotastats.controller;

import com.dotastats.dto.PlayerSearchResultDto;
import com.dotastats.service.PlayerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SearchController {

    @Autowired
    private PlayerService playerService;

    @GetMapping("/search")
    public ResponseEntity<List<PlayerSearchResultDto>> searchPlayers(@RequestParam("q") String query) {
        List<PlayerSearchResultDto> results = playerService.searchPlayers(query);
        return ResponseEntity.ok(results);
    }
}
