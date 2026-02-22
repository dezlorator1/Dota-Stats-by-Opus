package com.dotastats.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "matches")
public class Match {

    @Id
    @Column(name = "match_id")
    private Long matchId;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "start_time")
    private Long startTime;

    @Column(name = "game_mode")
    private Integer gameMode;

    @Column(name = "radiant_win")
    private Boolean radiantWin;

    @Column(name = "radiant_gold_adv", columnDefinition = "TEXT")
    private String radiantGoldAdv;

    @Column(name = "radiant_xp_adv", columnDefinition = "TEXT")
    private String radiantXpAdv;

    @Column(name = "last_fetched_at")
    private LocalDateTime lastFetchedAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public Match() {
    }

    public Match(Long matchId, Integer durationSeconds, Long startTime, Integer gameMode,
                 Boolean radiantWin, String radiantGoldAdv, String radiantXpAdv,
                 LocalDateTime lastFetchedAt, LocalDateTime createdAt) {
        this.matchId = matchId;
        this.durationSeconds = durationSeconds;
        this.startTime = startTime;
        this.gameMode = gameMode;
        this.radiantWin = radiantWin;
        this.radiantGoldAdv = radiantGoldAdv;
        this.radiantXpAdv = radiantXpAdv;
        this.lastFetchedAt = lastFetchedAt;
        this.createdAt = createdAt;
    }

    public Long getMatchId() {
        return matchId;
    }

    public void setMatchId(Long matchId) {
        this.matchId = matchId;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public Long getStartTime() {
        return startTime;
    }

    public void setStartTime(Long startTime) {
        this.startTime = startTime;
    }

    public Integer getGameMode() {
        return gameMode;
    }

    public void setGameMode(Integer gameMode) {
        this.gameMode = gameMode;
    }

    public Boolean getRadiantWin() {
        return radiantWin;
    }

    public void setRadiantWin(Boolean radiantWin) {
        this.radiantWin = radiantWin;
    }

    public String getRadiantGoldAdv() {
        return radiantGoldAdv;
    }

    public void setRadiantGoldAdv(String radiantGoldAdv) {
        this.radiantGoldAdv = radiantGoldAdv;
    }

    public String getRadiantXpAdv() {
        return radiantXpAdv;
    }

    public void setRadiantXpAdv(String radiantXpAdv) {
        this.radiantXpAdv = radiantXpAdv;
    }

    public LocalDateTime getLastFetchedAt() {
        return lastFetchedAt;
    }

    public void setLastFetchedAt(LocalDateTime lastFetchedAt) {
        this.lastFetchedAt = lastFetchedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
