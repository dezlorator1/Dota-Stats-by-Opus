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
import java.time.LocalDateTime;

@Entity
@Table(name = "player_hero_stats", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"account_id", "hero_id"})
})
public class PlayerHeroStats {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(name = "hero_id", nullable = false)
    private Integer heroId;

    @Column(name = "games")
    private Integer games;

    @Column(name = "wins")
    private Integer wins;

    @Column(name = "kills_sum")
    private Integer killsSum;

    @Column(name = "deaths_sum")
    private Integer deathsSum;

    @Column(name = "assists_sum")
    private Integer assistsSum;

    @Column(name = "gpm_sum")
    private Integer gpmSum;

    @Column(name = "xpm_sum")
    private Integer xpmSum;

    @Column(name = "hero_damage_sum")
    private Long heroDamageSum;

    @Column(name = "last_hits_sum")
    private Integer lastHitsSum;

    @Column(name = "last_fetched_at")
    private LocalDateTime lastFetchedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", insertable = false, updatable = false)
    private Player player;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hero_id", insertable = false, updatable = false)
    private Hero hero;

    public PlayerHeroStats() {
    }

    public PlayerHeroStats(Long id, Long accountId, Integer heroId, Integer games, Integer wins,
                           Integer killsSum, Integer deathsSum, Integer assistsSum,
                           Integer gpmSum, Integer xpmSum, Long heroDamageSum,
                           Integer lastHitsSum, LocalDateTime lastFetchedAt) {
        this.id = id;
        this.accountId = accountId;
        this.heroId = heroId;
        this.games = games;
        this.wins = wins;
        this.killsSum = killsSum;
        this.deathsSum = deathsSum;
        this.assistsSum = assistsSum;
        this.gpmSum = gpmSum;
        this.xpmSum = xpmSum;
        this.heroDamageSum = heroDamageSum;
        this.lastHitsSum = lastHitsSum;
        this.lastFetchedAt = lastFetchedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Integer getKillsSum() {
        return killsSum;
    }

    public void setKillsSum(Integer killsSum) {
        this.killsSum = killsSum;
    }

    public Integer getDeathsSum() {
        return deathsSum;
    }

    public void setDeathsSum(Integer deathsSum) {
        this.deathsSum = deathsSum;
    }

    public Integer getAssistsSum() {
        return assistsSum;
    }

    public void setAssistsSum(Integer assistsSum) {
        this.assistsSum = assistsSum;
    }

    public Integer getGpmSum() {
        return gpmSum;
    }

    public void setGpmSum(Integer gpmSum) {
        this.gpmSum = gpmSum;
    }

    public Integer getXpmSum() {
        return xpmSum;
    }

    public void setXpmSum(Integer xpmSum) {
        this.xpmSum = xpmSum;
    }

    public Long getHeroDamageSum() {
        return heroDamageSum;
    }

    public void setHeroDamageSum(Long heroDamageSum) {
        this.heroDamageSum = heroDamageSum;
    }

    public Integer getLastHitsSum() {
        return lastHitsSum;
    }

    public void setLastHitsSum(Integer lastHitsSum) {
        this.lastHitsSum = lastHitsSum;
    }

    public LocalDateTime getLastFetchedAt() {
        return lastFetchedAt;
    }

    public void setLastFetchedAt(LocalDateTime lastFetchedAt) {
        this.lastFetchedAt = lastFetchedAt;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public Hero getHero() {
        return hero;
    }

    public void setHero(Hero hero) {
        this.hero = hero;
    }
}
