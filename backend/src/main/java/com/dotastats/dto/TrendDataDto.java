package com.dotastats.dto;

public class TrendDataDto {

    private String startDate;
    private String endDate;
    private Integer wins;
    private Integer losses;
    private Double winrate;
    private Double avgGpm;
    private Double avgXpm;

    public TrendDataDto() {
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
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

    public Double getWinrate() {
        return winrate;
    }

    public void setWinrate(Double winrate) {
        this.winrate = winrate;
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
}
