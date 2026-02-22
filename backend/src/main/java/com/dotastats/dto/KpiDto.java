package com.dotastats.dto;

public class KpiDto {

    private Double winrate;
    private Integer wins;
    private Integer losses;
    private Integer matches;
    private Double avgKda;
    private Integer formWins;
    private Integer formLosses;

    public KpiDto() {
    }

    public Double getWinrate() {
        return winrate;
    }

    public void setWinrate(Double winrate) {
        this.winrate = winrate;
    }

    public Integer getWins() {
        return wins;
    }

    public void setWins(Integer wins) {
        this.wins = wins;
    }

    public Integer getLosses() {
        return losses;
    }

    public void setLosses(Integer losses) {
        this.losses = losses;
    }

    public Integer getMatches() {
        return matches;
    }

    public void setMatches(Integer matches) {
        this.matches = matches;
    }

    public Double getAvgKda() {
        return avgKda;
    }

    public void setAvgKda(Double avgKda) {
        this.avgKda = avgKda;
    }

    public Integer getFormWins() {
        return formWins;
    }

    public void setFormWins(Integer formWins) {
        this.formWins = formWins;
    }

    public Integer getFormLosses() {
        return formLosses;
    }

    public void setFormLosses(Integer formLosses) {
        this.formLosses = formLosses;
    }
}
