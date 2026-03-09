package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 等级配置实体
 * 支持动态配置等级规则
 */
@Entity
@Table(name = "level_config")
public class LevelConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "level", nullable = false, unique = true)
    private Integer level; // 等级编号

    @Column(name = "level_name", nullable = false)
    private String levelName; // 等级名称

    @Column(name = "min_points", nullable = false)
    private Integer minPoints; // 升级所需最小积分

    @Column(name = "max_points")
    private Integer maxPoints; // 等级上限积分（可选，用于计算进度）

    @Column(name = "points_bonus_rate", nullable = false)
    private Double pointsBonusRate = 1.0; // 积分加成比例（如1.1表示10%加成）

    @Column(name = "icon")
    private String icon; // 等级图标标识

    @Column(name = "color")
    private String color; // 等级主题色

    @Column(name = "benefits", length = 1000)
    private String benefits; // 等级权益，JSON格式存储权益列表

    @Column(name = "description")
    private String description; // 等级描述

    @Column(name = "sort_order")
    private Integer sortOrder; // 排序顺序

    @Column(name = "is_enabled", nullable = false)
    private Boolean isEnabled = true; // 是否启用

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructors
    public LevelConfig() {}

    public LevelConfig(Integer level, String levelName, Integer minPoints, Double pointsBonusRate) {
        this.level = level;
        this.levelName = levelName;
        this.minPoints = minPoints;
        this.pointsBonusRate = pointsBonusRate;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public String getLevelName() {
        return levelName;
    }

    public void setLevelName(String levelName) {
        this.levelName = levelName;
    }

    public Integer getMinPoints() {
        return minPoints;
    }

    public void setMinPoints(Integer minPoints) {
        this.minPoints = minPoints;
    }

    public Integer getMaxPoints() {
        return maxPoints;
    }

    public void setMaxPoints(Integer maxPoints) {
        this.maxPoints = maxPoints;
    }

    public Double getPointsBonusRate() {
        return pointsBonusRate;
    }

    public void setPointsBonusRate(Double pointsBonusRate) {
        this.pointsBonusRate = pointsBonusRate;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getBenefits() {
        return benefits;
    }

    public void setBenefits(String benefits) {
        this.benefits = benefits;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Boolean getIsEnabled() {
        return isEnabled;
    }

    public void setIsEnabled(Boolean isEnabled) {
        this.isEnabled = isEnabled;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "LevelConfig{" +
                "id=" + id +
                ", level=" + level +
                ", levelName='" + levelName + '\'' +
                ", minPoints=" + minPoints +
                ", maxPoints=" + maxPoints +
                ", pointsBonusRate=" + pointsBonusRate +
                ", icon='" + icon + '\'' +
                ", color='" + color + '\'' +
                ", sortOrder=" + sortOrder +
                ", isEnabled=" + isEnabled +
                '}';
    }
}
