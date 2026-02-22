package com.dotastats.dto;

public class HeroSynergyDto {

    private Integer heroId;
    private String heroName;
    private String heroIcon;
    private Integer games;
    private Integer wins;
    private Double winrate;

    public HeroSynergyDto() {
    }

    public HeroSynergyDto(Integer heroId, String heroName, String heroIcon,
                           Integer games, Integer wins, Double winrate) {
        this.heroId = heroId;
        this.heroName = heroName;
        this.heroIcon = heroIcon;
        this.games = games;
        this.wins = wins;
        this.winrate = winrate;
    }

    public Integer getHeroId() {
        return heroId;
    }

    public void setHeroId(Integer heroId) {
        this.heroId = heroId;
    }

    public String getHeroName() {
        return heroName;
    }

    public void setHeroName(String heroName) {
        this.heroName = heroName;
    }

    public String getHeroIcon() {
        return heroIcon;
    }

    public void setHeroIcon(String heroIcon) {
        this.heroIcon = heroIcon;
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
