package com.dotastats.dto.opendota;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenDotaPeerResponse {

    @JsonProperty("account_id")
    private Long accountId;

    @JsonProperty("last_played")
    private Long lastPlayed;

    @JsonProperty("win")
    private Integer win;

    @JsonProperty("games")
    private Integer games;

    @JsonProperty("with_win")
    private Integer withWin;

    @JsonProperty("with_games")
    private Integer withGames;

    @JsonProperty("against_win")
    private Integer againstWin;

    @JsonProperty("against_games")
    private Integer againstGames;

    @JsonProperty("with_gpm_sum")
    private Long withGpmSum;

    @JsonProperty("with_xpm_sum")
    private Long withXpmSum;

    @JsonProperty("personaname")
    private String personaName;

    @JsonProperty("avatarfull")
    private String avatarFull;

    public OpenDotaPeerResponse() {
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public Long getLastPlayed() {
        return lastPlayed;
    }

    public void setLastPlayed(Long lastPlayed) {
        this.lastPlayed = lastPlayed;
    }

    public Integer getWin() {
        return win;
    }

    public void setWin(Integer win) {
        this.win = win;
    }

    public Integer getGames() {
        return games;
    }

    public void setGames(Integer games) {
        this.games = games;
    }

    public Integer getWithWin() {
        return withWin;
    }

    public void setWithWin(Integer withWin) {
        this.withWin = withWin;
    }

    public Integer getWithGames() {
        return withGames;
    }

    public void setWithGames(Integer withGames) {
        this.withGames = withGames;
    }

    public Integer getAgainstWin() {
        return againstWin;
    }

    public void setAgainstWin(Integer againstWin) {
        this.againstWin = againstWin;
    }

    public Integer getAgainstGames() {
        return againstGames;
    }

    public void setAgainstGames(Integer againstGames) {
        this.againstGames = againstGames;
    }

    public Long getWithGpmSum() {
        return withGpmSum;
    }

    public void setWithGpmSum(Long withGpmSum) {
        this.withGpmSum = withGpmSum;
    }

    public Long getWithXpmSum() {
        return withXpmSum;
    }

    public void setWithXpmSum(Long withXpmSum) {
        this.withXpmSum = withXpmSum;
    }

    public String getPersonaName() {
        return personaName;
    }

    public void setPersonaName(String personaName) {
        this.personaName = personaName;
    }

    public String getAvatarFull() {
        return avatarFull;
    }

    public void setAvatarFull(String avatarFull) {
        this.avatarFull = avatarFull;
    }
}
