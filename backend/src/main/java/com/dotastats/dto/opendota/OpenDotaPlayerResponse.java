package com.dotastats.dto.opendota;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenDotaPlayerResponse {

    @JsonProperty("account_id")
    private Long accountId;

    @JsonProperty("profile")
    private Profile profile;

    @JsonProperty("rank_tier")
    private Integer rankTier;

    public OpenDotaPlayerResponse() {
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public Profile getProfile() {
        return profile;
    }

    public void setProfile(Profile profile) {
        this.profile = profile;
    }

    public Integer getRankTier() {
        return rankTier;
    }

    public void setRankTier(Integer rankTier) {
        this.rankTier = rankTier;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Profile {

        @JsonProperty("account_id")
        private Long accountId;

        @JsonProperty("personaname")
        private String personaName;

        @JsonProperty("avatarfull")
        private String avatarFull;

        @JsonProperty("avatar")
        private String avatar;

        @JsonProperty("profileurl")
        private String profileUrl;

        public Profile() {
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

        public String getAvatarFull() {
            return avatarFull;
        }

        public void setAvatarFull(String avatarFull) {
            this.avatarFull = avatarFull;
        }

        public String getAvatar() {
            return avatar;
        }

        public void setAvatar(String avatar) {
            this.avatar = avatar;
        }

        public String getProfileUrl() {
            return profileUrl;
        }

        public void setProfileUrl(String profileUrl) {
            this.profileUrl = profileUrl;
        }
    }
}
