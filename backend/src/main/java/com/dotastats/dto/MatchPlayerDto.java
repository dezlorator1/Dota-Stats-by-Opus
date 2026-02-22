package com.dotastats.dto;

import java.util.List;

public class MatchPlayerDto {

    private Long accountId;
    private String personaName;
    private Integer heroId;
    private String heroName;
    private String heroIcon;
    private Integer level;
    private Integer kills;
    private Integer deaths;
    private Integer assists;
    private Integer lastHits;
    private Integer gpm;
    private Integer xpm;
    private Integer heroDamage;
    private Integer towerDamage;
    private List<Integer> items;
    private Boolean isRadiant;
    private Boolean win;

    public MatchPlayerDto() {
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public String getPersonaName() {
        return personaName;
    }

    public void setPersonaName(String personaName) {
        this.personaName = personaName;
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

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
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

    public Integer getLastHits() {
        return lastHits;
    }

    public void setLastHits(Integer lastHits) {
        this.lastHits = lastHits;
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

    public List<Integer> getItems() {
        return items;
    }

    public void setItems(List<Integer> items) {
        this.items = items;
    }

    public Boolean getIsRadiant() {
        return isRadiant;
    }

    public void setIsRadiant(Boolean isRadiant) {
        this.isRadiant = isRadiant;
    }

    public Boolean getWin() {
        return win;
    }

    public void setWin(Boolean win) {
        this.win = win;
    }
}
