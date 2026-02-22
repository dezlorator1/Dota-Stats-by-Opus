package com.dotastats.controller;

import com.dotastats.entity.Hero;
import com.dotastats.service.HeroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/heroes")
public class HeroController {

    @Autowired
    private HeroService heroService;

    @GetMapping
    public ResponseEntity<List<Hero>> getAllHeroes() {
        List<Hero> heroes = heroService.getAllHeroes();
        return ResponseEntity.ok(heroes);
    }
}
