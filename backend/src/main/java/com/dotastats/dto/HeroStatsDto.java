package com.dotastats.dto;

public class HeroStatsDto {

    private Integer heroId;
    private String heroName;
    private String heroIcon;
    private Integer games;
    private Integer wins;
    private Double winrate;
    private Double avgKda;
    private Double avgGpm;
    private Double avgXpm;
    private Double avgHeroDamage;
    private Double avgLastHits;

    public HeroStatsDto() {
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

    public Double getAvgKda() {
        return avgKda;
    }

    public void setAvgKda(Double avgKda) {
        this.avgKda = avgKda;
    }

    public Double getAvgGpm() {
        return avgGpm;
    }

    public void setAvgGpm(Double avgGpm) {
        this.avgGpm = avgGpm;
    }

    public Double getAvgXpm() {
        return avgXpm;
    }

    public void setAvgXpm(Double avgXpm) {
        this.avgXpm = avgXpm;
    }

    public Double getAvgHeroDamage() {
        return avgHeroDamage;
    }

    public void setAvgHeroDamage(Double avgHeroDamage) {
        this.avgHeroDamage = avgHeroDamage;
    }

    public Double getAvgLastHits() {
        return avgLastHits;
    }

    public void setAvgLastHits(Double avgLastHits) {
        this.avgLastHits = avgLastHits;
    }
}
