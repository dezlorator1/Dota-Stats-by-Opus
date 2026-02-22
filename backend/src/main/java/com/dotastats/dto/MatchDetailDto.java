package com.dotastats.dto;

import java.util.List;

public class MatchDetailDto {

    private Long matchId;
    private Integer durationSeconds;
    private Long startTime;
    private String gameMode;
    private Boolean radiantWin;
    private List<MatchPlayerDto> players;
    private List<Integer> radiantGoldAdv;
    private List<Integer> radiantXpAdv;

    public MatchDetailDto() {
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

    public String getGameMode() {
        return gameMode;
    }

    public void setGameMode(String gameMode) {
        this.gameMode = gameMode;
    }

    public Boolean getRadiantWin() {
        return radiantWin;
    }

    public void setRadiantWin(Boolean radiantWin) {
        this.radiantWin = radiantWin;
    }

    public List<MatchPlayerDto> getPlayers() {
        return players;
    }

    public void setPlayers(List<MatchPlayerDto> players) {
        this.players = players;
    }

    public List<Integer> getRadiantGoldAdv() {
        return radiantGoldAdv;
    }

    public void setRadiantGoldAdv(List<Integer> radiantGoldAdv) {
        this.radiantGoldAdv = radiantGoldAdv;
    }

    public List<Integer> getRadiantXpAdv() {
        return radiantXpAdv;
    }

    public void setRadiantXpAdv(List<Integer> radiantXpAdv) {
        this.radiantXpAdv = radiantXpAdv;
    }
}
