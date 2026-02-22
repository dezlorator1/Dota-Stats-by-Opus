package com.dotastats.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "heroes")
public class Hero {

    @Id
    private Integer id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "localized_name", nullable = false, length = 100)
    private String localizedName;

    @Column(name = "icon_url", length = 255)
    private String iconUrl;

    @Column(name = "primary_attr", length = 10)
    private String primaryAttr;

    @Column(name = "attack_type", length = 20)
    private String attackType;

    @Column(name = "roles")
    private String roles;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Hero() {
    }

    public Hero(Integer id, String name, String localizedName, String iconUrl,
                String primaryAttr, String attackType, String roles, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.localizedName = localizedName;
        this.iconUrl = iconUrl;
        this.primaryAttr = primaryAttr;
        this.attackType = attackType;
        this.roles = roles;
        this.updatedAt = updatedAt;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocalizedName() {
        return localizedName;
    }

    public void setLocalizedName(String localizedName) {
        this.localizedName = localizedName;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public void setIconUrl(String iconUrl) {
        this.iconUrl = iconUrl;
    }

    public String getPrimaryAttr() {
        return primaryAttr;
    }

    public void setPrimaryAttr(String primaryAttr) {
        this.primaryAttr = primaryAttr;
    }

    public String getAttackType() {
        return attackType;
    }

    public void setAttackType(String attackType) {
        this.attackType = attackType;
    }

    public String getRoles() {
        return roles;
    }

    public void setRoles(String roles) {
        this.roles = roles;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
