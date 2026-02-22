package com.dotastats.dto.opendota;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenDotaHeroStatsResponse {

    @JsonProperty("hero_id")
    private Integer heroId;

    @JsonProperty("last_played")
    private Long lastPlayed;

    @JsonProperty("games")
    private Integer games;

    @JsonProperty("win")
    private Integer win;

    @JsonProperty("with_games")
    private Integer withGames;

    @JsonProperty("with_win")
    private Integer withWin;

    @JsonProperty("against_games")
    private Integer againstGames;

    @JsonProperty("against_win")
    private Integer againstWin;

    public OpenDotaHeroStatsResponse() {
    }

    public Integer getHeroId() {
        return heroId;
    }

    public void setHeroId(Integer heroId) {
        this.heroId = heroId;
    }

    public Long getLastPlayed() {
        return lastPlayed;
    }

    public void setLastPlayed(Long lastPlayed) {
        this.lastPlayed = lastPlayed;
    }

    public Integer getGames() {
        return games;
    }

    public void setGames(Integer games) {
        this.games = games;
    }

    public Integer getWin() {
        return win;
    }

    public void setWin(Integer win) {
        this.win = win;
    }

    public Integer getWithGames() {
        return withGames;
    }

    public void setWithGames(Integer withGames) {
        this.withGames = withGames;
    }

    public Integer getWithWin() {
        return withWin;
    }

    public void setWithWin(Integer withWin) {
        this.withWin = withWin;
    }

    public Integer getAgainstGames() {
        return againstGames;
    }

    public void setAgainstGames(Integer againstGames) {
        this.againstGames = againstGames;
    }

    public Integer getAgainstWin() {
        return againstWin;
    }

    public void setAgainstWin(Integer againstWin) {
        this.againstWin = againstWin;
    }
}
