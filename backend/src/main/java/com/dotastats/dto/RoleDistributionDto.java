package com.dotastats.dto;

public class RoleDistributionDto {

    private String role;
    private Integer games;
    private Integer wins;
    private Double winrate;

    public RoleDistributionDto() {
    }

    public RoleDistributionDto(String role, Integer games, Integer wins, Double winrate) {
        this.role = role;
        this.games = games;
        this.wins = wins;
        this.winrate = winrate;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Integer getGames() {
        return games;
    }

    public void setGames(Integer games) {
        this.games = games;
    }

    public Integer getWins() {
        return wins;
    }

    public void setWins(Integer wins) {
        this.wins = wins;
    }

    public Double getWinrate() {
        return winrate;
    }

    public void setWinrate(Double winrate) {
        this.winrate = winrate;
    }
}
