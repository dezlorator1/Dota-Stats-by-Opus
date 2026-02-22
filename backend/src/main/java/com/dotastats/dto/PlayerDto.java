package com.dotastats.dto;

public class PlayerDto {

    private Long accountId;
    private String personaName;
    private String avatarUrl;
    private String avatarFullUrl;
    private Integer rankTier;
    private String profileUrl;
    private Integer viewCount;

    public PlayerDto() {
    }

    public PlayerDto(Long accountId, String personaName, String avatarUrl, String avatarFullUrl,
                     Integer rankTier, String profileUrl, Integer viewCount) {
        this.accountId = accountId;
        this.personaName = personaName;
        this.avatarUrl = avatarUrl;
        this.avatarFullUrl = avatarFullUrl;
        this.rankTier = rankTier;
        this.profileUrl = profileUrl;
        this.viewCount = viewCount;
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

    public String getAvatarFullUrl() {
        return avatarFullUrl;
    }

    public void setAvatarFullUrl(String avatarFullUrl) {
        this.avatarFullUrl = avatarFullUrl;
    }

    public Integer getRankTier() {
        return rankTier;
    }

    public void setRankTier(Integer rankTier) {
        this.rankTier = rankTier;
    }

    public String getProfileUrl() {
        return profileUrl;
    }

    public void setProfileUrl(String profileUrl) {
        this.profileUrl = profileUrl;
    }

    public Integer getViewCount() {
        return viewCount;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }
}
