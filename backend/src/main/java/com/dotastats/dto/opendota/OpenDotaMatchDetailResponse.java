package com.dotastats.dto.opendota;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenDotaMatchDetailResponse {

    @JsonProperty("match_id")
    private Long matchId;

    @JsonProperty("duration")
    private Integer duration;

    @JsonProperty("start_time")
    private Long startTime;

    @JsonProperty("game_mode")
    private Integer gameMode;

    @JsonProperty("radiant_win")
    private Boolean radiantWin;

    @JsonProperty("radiant_gold_adv")
    private List<Integer> radiantGoldAdv;

    @JsonProperty("radiant_xp_adv")
    private List<Integer> radiantXpAdv;

    @JsonProperty("players")
    private List<PlayerDetail> players;

    public OpenDotaMatchDetailResponse() {
    }

    public Long getMatchId() {
        return matchId;
    }

    public void setMatchId(Long matchId) {
        this.matchId = matchId;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public Long getStartTime() {
        return startTime;
    }

    public void setStartTime(Long startTime) {
        this.startTime = startTime;
    }

    public Integer getGameMode() {
        return gameMode;
    }

    public void setGameMode(Integer gameMode) {
        this.gameMode = gameMode;
    }

    public Boolean getRadiantWin() {
        return radiantWin;
    }

    public void setRadiantWin(Boolean radiantWin) {
        this.radiantWin = radiantWin;
    }

    public List<Integer> getRadiantGoldAdv() {
        return radiantGoldAdv;
    }

    public void setRadiantGoldAdv(List<Integer> radiantGoldAdv) {
        this.radiantGoldAdv = radiantGoldAdv;
    }

    public List<Integer> getRadiantXpAdv() {
        return radiantXpAdv;
    }

    public void setRadiantXpAdv(List<Integer> radiantXpAdv) {
        this.radiantXpAdv = radiantXpAdv;
    }

    public List<PlayerDetail> getPlayers() {
        return players;
    }

    public void setPlayers(List<PlayerDetail> players) {
        this.players = players;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PlayerDetail {

        @JsonProperty("account_id")
        private Long accountId;

        @JsonProperty("player_slot")
        private Integer playerSlot;

        @JsonProperty("hero_id")
        private Integer heroId;

        @JsonProperty("kills")
        private Integer kills;

        @JsonProperty("deaths")
        private Integer deaths;

        @JsonProperty("assists")
        private Integer assists;

        @JsonProperty("last_hits")
        private Integer lastHits;

        @JsonProperty("gold_per_min")
        private Integer gpm;

        @JsonProperty("xp_per_min")
        private Integer xpm;

        @JsonProperty("hero_damage")
        private Integer heroDamage;

        @JsonProperty("tower_damage")
        private Integer towerDamage;

        @JsonProperty("hero_healing")
        private Integer heroHealing;

        @JsonProperty("level")
        private Integer level;

        @JsonProperty("item_0")
        private Integer item0;

        @JsonProperty("item_1")
        private Integer item1;

        @JsonProperty("item_2")
        private Integer item2;

        @JsonProperty("item_3")
        private Integer item3;

        @JsonProperty("item_4")
        private Integer item4;

        @JsonProperty("item_5")
        private Integer item5;

        @JsonProperty("personaname")
        private String personaName;

        @JsonProperty("isRadiant")
        private Boolean isRadiant;

        @JsonProperty("win")
        private Integer win;

        @JsonProperty("radiant_win")
        private Boolean radiantWin;

        public PlayerDetail() {
        }

        public Long getAccountId() {
            return accountId;
        }

        public void setAccountId(Long accountId) {
            this.accountId = accountId;
        }

        public Integer getPlayerSlot() {
            return playerSlot;
        }

        public void setPlayerSlot(Integer playerSlot) {
            this.playerSlot = playerSlot;
        }

        public Integer getHeroId() {
            return heroId;
        }

        public void setHeroId(Integer heroId) {
            this.heroId = heroId;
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

        public Integer getItem0() {
            return item0;
        }

        public void setItem0(Integer item0) {
            this.item0 = item0;
        }

        public Integer getItem1() {
            return item1;
        }

        public void setItem1(Integer item1) {
            this.item1 = item1;
        }

        public Integer getItem2() {
            return item2;
        }

        public void setItem2(Integer item2) {
            this.item2 = item2;
        }

        public Integer getItem3() {
            return item3;
        }

        public void setItem3(Integer item3) {
            this.item3 = item3;
        }

        public Integer getItem4() {
            return item4;
        }

        public void setItem4(Integer item4) {
            this.item4 = item4;
        }

        public Integer getItem5() {
            return item5;
        }

        public void setItem5(Integer item5) {
            this.item5 = item5;
        }

        public String getPersonaName() {
            return personaName;
        }

        public void setPersonaName(String personaName) {
            this.personaName = personaName;
        }

        public Boolean getIsRadiant() {
            return isRadiant;
        }

        public void setIsRadiant(Boolean isRadiant) {
            this.isRadiant = isRadiant;
        }

        public Integer getWin() {
            return win;
        }

        public void setWin(Integer win) {
            this.win = win;
        }

        public Boolean getRadiantWin() {
            return radiantWin;
        }

        public void setRadiantWin(Boolean radiantWin) {
            this.radiantWin = radiantWin;
        }
    }
}
