package com.dotastats.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "match_players", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"match_id", "player_slot"})
})
public class MatchPlayer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "match_id", nullable = false)
    private Long matchId;

    @Column(name = "account_id")
    private Long accountId;

    @Column(name = "hero_id")
    private Integer heroId;

    @Column(name = "player_slot")
    private Integer playerSlot;

    @Column(name = "kills")
    private Integer kills;

    @Column(name = "deaths")
    private Integer deaths;

    @Column(name = "assists")
    private Integer assists;

    @Column(name = "last_hits")
    private Integer lastHits;

    @Column(name = "gpm")
    private Integer gpm;

    @Column(name = "xpm")
    private Integer xpm;

    @Column(name = "hero_damage")
    private Integer heroDamage;

    @Column(name = "tower_damage")
    private Integer towerDamage;

    @Column(name = "hero_healing")
    private Integer heroHealing;

    @Column(name = "level")
    private Integer level;

    @Column(name = "items", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String items;

    @Column(name = "is_radiant")
    private Boolean isRadiant;

    @Column(name = "win")
    private Boolean win;

    @Column(name = "persona_name", length = 255)
    private String personaName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", insertable = false, updatable = false)
    private Match match;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hero_id", insertable = false, updatable = false)
    private Hero hero;

    public MatchPlayer() {
    }

    public MatchPlayer(Long id, Long matchId, Long accountId, Integer heroId, Integer playerSlot,
                       Integer kills, Integer deaths, Integer assists, Integer lastHits,
                       Integer gpm, Integer xpm, Integer heroDamage, Integer towerDamage,
                       Integer heroHealing, Integer level, String items, Boolean isRadiant,
                       Boolean win, String personaName) {
        this.id = id;
        this.matchId = matchId;
        this.accountId = accountId;
        this.heroId = heroId;
        this.playerSlot = playerSlot;
        this.kills = kills;
        this.deaths = deaths;
        this.assists = assists;
        this.lastHits = lastHits;
        this.gpm = gpm;
        this.xpm = xpm;
        this.heroDamage = heroDamage;
        this.towerDamage = towerDamage;
        this.heroHealing = heroHealing;
        this.level = level;
        this.items = items;
        this.isRadiant = isRadiant;
        this.win = win;
        this.personaName = personaName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getMatchId() {
        return matchId;
    }

    public void setMatchId(Long matchId) {
        this.matchId = matchId;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public Integer getHeroId() {
        return heroId;
    }

    public void setHeroId(Integer heroId) {
        this.heroId = heroId;
    }

    public Integer getPlayerSlot() {
        return playerSlot;
    }

    public void setPlayerSlot(Integer playerSlot) {
        this.playerSlot = playerSlot;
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

    public Integer getHeroHealing() {
        return heroHealing;
    }

    public void setHeroHealing(Integer heroHealing) {
        this.heroHealing = heroHealing;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public String getItems() {
        return items;
    }

    public void setItems(String items) {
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

    public String getPersonaName() {
        return personaName;
    }

    public void setPersonaName(String personaName) {
        this.personaName = personaName;
    }

    public Match getMatch() {
        return match;
    }

    public void setMatch(Match match) {
        this.match = match;
    }

    public Hero getHero() {
        return hero;
    }

    public void setHero(Hero hero) {
        this.hero = hero;
    }
}
