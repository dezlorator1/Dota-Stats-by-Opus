package com.dotastats.dto;

public class PeerDto {

    private Long accountId;
    private String personaName;
    private String avatarUrl;
    private Integer gamesTogether;
    private Integer winsTogether;
    private Double winrateTogether;
    private Double soloWinrate;
    private Double delta;

    public PeerDto() {
    }

    public PeerDto(Long accountId, String personaName, String avatarUrl,
                   Integer gamesTogether, Integer winsTogether, Double winrateTogether,
                   Double soloWinrate, Double delta) {
        this.accountId = accountId;
        this.personaName = personaName;
        this.avatarUrl = avatarUrl;
        this.gamesTogether = gamesTogether;
        this.winsTogether = winsTogether;
        this.winrateTogether = winrateTogether;
        this.soloWinrate = soloWinrate;
        this.delta = delta;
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

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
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

    public Double getWinrateTogether() {
        return winrateTogether;
    }

    public void setWinrateTogether(Double winrateTogether) {
        this.winrateTogether = winrateTogether;
    }

    public Double getSoloWinrate() {
        return soloWinrate;
    }

    public void setSoloWinrate(Double soloWinrate) {
        this.soloWinrate = soloWinrate;
    }

    public Double getDelta() {
        return delta;
    }

    public void setDelta(Double delta) {
        this.delta = delta;
    }
}
