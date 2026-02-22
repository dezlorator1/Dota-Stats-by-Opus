package com.dotastats.dto.opendota;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenDotaMatchResponse {

    @JsonProperty("match_id")
    private Long matchId;

    @JsonProperty("player_slot")
    private Integer playerSlot;

    @JsonProperty("radiant_win")
    private Boolean radiantWin;

    @JsonProperty("duration")
    private Integer duration;

    @JsonProperty("game_mode")
    private Integer gameMode;

    @JsonProperty("hero_id")
    private Integer heroId;

    @JsonProperty("kills")
    private Integer kills;

    @JsonProperty("deaths")
    private Integer deaths;

    @JsonProperty("assists")
    private Integer assists;

    @JsonProperty("start_time")
    private Long startTime;

    @JsonProperty("gold_per_min")
    private Integer gpm;

    @JsonProperty("xp_per_min")
    private Integer xpm;

    @JsonProperty("last_hits")
    private Integer lastHits;

    @JsonProperty("hero_damage")
    private Integer heroDamage;

    @JsonProperty("tower_damage")
    private Integer towerDamage;

    @JsonProperty("hero_healing")
    private Integer heroHealing;

    @JsonProperty("level")
    private Integer level;

    public OpenDotaMatchResponse() {
    }

    public Long getMatchId() {
        return matchId;
    }

    public void setMatchId(Long matchId) {
        this.matchId = matchId;
    }

    public Integer getPlayerSlot() {
        return playerSlot;
    }

    public void setPlayerSlot(Integer playerSlot) {
        this.playerSlot = playerSlot;
    }

    public Boolean getRadiantWin() {
        return radiantWin;
    }

    public void setRadiantWin(Boolean radiantWin) {
        this.radiantWin = radiantWin;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public Integer getGameMode() {
        return gameMode;
    }

    public void setGameMode(Integer gameMode) {
        this.gameMode = gameMode;
    }

    public Integer getHeroId() {
        return heroId;
    }

    public void setHeroId(Integer heroId) {
        this.heroId = heroId;
    }

    public Integer getKills() {
        return kills;
    }

    public void setKills(Integer kills) {
        this.kills = kills;
    }

    public Integer getDeaths() {
        return deaths;
    }

    public void setDeaths(Integer deaths) {
        this.deaths = deaths;
    }

    public Integer getAssists() {
        return assists;
    }

    public void setAssists(Integer assists) {
        this.assists = assists;
    }

    public Long getStartTime() {
        return startTime;
    }

    public void setStartTime(Long startTime) {
        this.startTime = startTime;
    }

    public Integer getGpm() {
        return gpm;
    }

    public void setGpm(Integer gpm) {
        this.gpm = gpm;
    }

    public Integer getXpm() {
        return xpm;
    }

    public void setXpm(Integer xpm) {
        this.xpm = xpm;
    }

    public Integer getLastHits() {
        return lastHits;
    }

    public void setLastHits(Integer lastHits) {
        this.lastHits = lastHits;
    }

    public Integer getHeroDamage() {
        return heroDamage;
    }

    public void setHeroDamage(Integer heroDamage) {
        this.heroDamage = heroDamage;
    }

    public Integer getTowerDamage() {
        return towerDamage;
    }

    public void setTowerDamage(Integer towerDamage) {
        this.towerDamage = towerDamage;
    }

    public Integer getHeroHealing() {
        return heroHealing;
    }

    public void setHeroHealing(Integer heroHealing) {
        this.heroHealing = heroHealing;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }
}
