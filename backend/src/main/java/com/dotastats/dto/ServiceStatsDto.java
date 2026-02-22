package com.dotastats.dto;

public class ServiceStatsDto {

    private Long playersTracked;
    private Long matchesInDb;
    private String lastUpdated;

    public ServiceStatsDto() {
    }

    public ServiceStatsDto(Long playersTracked, Long matchesInDb, String lastUpdated) {
        this.playersTracked = playersTracked;
        this.matchesInDb = matchesInDb;
        this.lastUpdated = lastUpdated;
    }

    public Long getPlayersTracked() {
        return playersTracked;
    }

    public void setPlayersTracked(Long playersTracked) {
        this.playersTracked = playersTracked;
    }

    public Long getMatchesInDb() {
        return matchesInDb;
    }

    public void setMatchesInDb(Long matchesInDb) {
        this.matchesInDb = matchesInDb;
    }

    public String getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(String lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
