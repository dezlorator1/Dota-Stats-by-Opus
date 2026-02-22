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
@Table(name = "peers", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"account_id", "peer_account_id"})
})
public class Peer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(name = "peer_account_id", nullable = false)
    private Long peerAccountId;

    @Column(name = "peer_persona_name", length = 255)
    private String peerPersonaName;

    @Column(name = "peer_avatar_url", length = 512)
    private String peerAvatarUrl;

    @Column(name = "games_together")
    private Integer gamesTogether;

    @Column(name = "wins_together")
    private Integer winsTogether;

    @Column(name = "last_fetched_at")
    private LocalDateTime lastFetchedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", insertable = false, updatable = false)
    private Player player;

    public Peer() {
    }

    public Peer(Long id, Long accountId, Long peerAccountId, String peerPersonaName,
                String peerAvatarUrl, Integer gamesTogether, Integer winsTogether,
                LocalDateTime lastFetchedAt) {
        this.id = id;
        this.accountId = accountId;
        this.peerAccountId = peerAccountId;
        this.peerPersonaName = peerPersonaName;
        this.peerAvatarUrl = peerAvatarUrl;
        this.gamesTogether = gamesTogether;
        this.winsTogether = winsTogether;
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

    public Long getPeerAccountId() {
        return peerAccountId;
    }

    public void setPeerAccountId(Long peerAccountId) {
        this.peerAccountId = peerAccountId;
    }

    public String getPeerPersonaName() {
        return peerPersonaName;
    }

    public void setPeerPersonaName(String peerPersonaName) {
        this.peerPersonaName = peerPersonaName;
    }

    public String getPeerAvatarUrl() {
        return peerAvatarUrl;
    }

    public void setPeerAvatarUrl(String peerAvatarUrl) {
        this.peerAvatarUrl = peerAvatarUrl;
    }

    public Integer getGamesTogether() {
        return gamesTogether;
    }

    public void setGamesTogether(Integer gamesTogether) {
        this.gamesTogether = gamesTogether;
    }

    public Integer getWinsTogether() {
        return winsTogether;
    }

    public void setWinsTogether(Integer winsTogether) {
        this.winsTogether = winsTogether;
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
}
