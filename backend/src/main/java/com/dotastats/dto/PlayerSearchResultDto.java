package com.dotastats.dto;

public class PlayerSearchResultDto {

    private Long accountId;
    private String personaName;
    private String avatarFullUrl;
    private String lastMatchTime;
    private Double similarity;

    public PlayerSearchResultDto() {
    }

    public PlayerSearchResultDto(Long accountId, String personaName, String avatarFullUrl,
                                  String lastMatchTime, Double similarity) {
        this.accountId = accountId;
        this.personaName = personaName;
        this.avatarFullUrl = avatarFullUrl;
        this.lastMatchTime = lastMatchTime;
        this.similarity = similarity;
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

    public String getAvatarFullUrl() {
        return avatarFullUrl;
    }

    public void setAvatarFullUrl(String avatarFullUrl) {
        this.avatarFullUrl = avatarFullUrl;
    }

    public String getLastMatchTime() {
        return lastMatchTime;
    }

    public void setLastMatchTime(String lastMatchTime) {
        this.lastMatchTime = lastMatchTime;
    }

    public Double getSimilarity() {
        return similarity;
    }

    public void setSimilarity(Double similarity) {
        this.similarity = similarity;
    }
}
