package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 权益商品实体
 * 用于积分商城的商品兑换
 */
@Entity
@Table(name = "rewards")
public class Reward {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name; // 商品名称

    @Column(name = "description")
    private String description; // 商品描述

    @Column(name = "points", nullable = false)
    private Integer points; // 所需积分

    @Column(name = "type", nullable = false)
    private String type; // 商品类型：PHYSICAL-实物，VIRTUAL-虚拟，CULTURAL-文化体验

    @Column(name = "category")
    private String category; // 商品分类

    @Column(name = "image_url")
    private String imageUrl; // 商品图片

    @Column(name = "stock")
    private Integer stock; // 库存数量，null表示无限

    @Column(name = "level_required", nullable = false)
    private Integer levelRequired = 1; // 所需等级，默认1级

    @Column(name = "is_limited")
    private Boolean isLimited = false; // 是否限量

    @Column(name = "limit_per_user")
    private Integer limitPerUser; // 每人限购数量

    @Column(name = "total_exchanged")
    private Integer totalExchanged = 0; // 总兑换次数

    @Column(name = "sort_order")
    private Integer sortOrder = 0; // 排序顺序

    @Column(name = "is_enabled", nullable = false)
    private Boolean isEnabled = true; // 是否启用

    @Column(name = "start_time")
    private LocalDateTime startTime; // 兑换开始时间

    @Column(name = "end_time")
    private LocalDateTime endTime; // 兑换结束时间

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructors
    public Reward() {}

    public Reward(String name, String description, Integer points, String type) {
        this.name = name;
        this.description = description;
        this.points = points;
        this.type = type;
        this.levelRequired = 1;
        this.isEnabled = true;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Integer getLevelRequired() {
        return levelRequired;
    }

    public void setLevelRequired(Integer levelRequired) {
        this.levelRequired = levelRequired;
    }

    public Boolean getIsLimited() {
        return isLimited;
    }

    public void setIsLimited(Boolean isLimited) {
        this.isLimited = isLimited;
    }

    public Integer getLimitPerUser() {
        return limitPerUser;
    }

    public void setLimitPerUser(Integer limitPerUser) {
        this.limitPerUser = limitPerUser;
    }

    public Integer getTotalExchanged() {
        return totalExchanged;
    }

    public void setTotalExchanged(Integer totalExchanged) {
        this.totalExchanged = totalExchanged;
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

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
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

    /**
     * 检查商品是否有库存
     * @return 是否有库存
     */
    public boolean hasStock() {
        return stock == null || stock > 0;
    }

    /**
     * 减少库存
     * @return 是否成功
     */
    public boolean decreaseStock() {
        if (stock == null) {
            totalExchanged++;
            return true;
        }
        if (stock > 0) {
            stock--;
            totalExchanged++;
            return true;
        }
        return false;
    }

    /**
     * 检查是否在兑换时间范围内
     * @return 是否可以兑换
     */
    public boolean isInExchangePeriod() {
        LocalDateTime now = LocalDateTime.now();
        if (startTime != null && now.isBefore(startTime)) {
            return false;
        }
        if (endTime != null && now.isAfter(endTime)) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "Reward{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", points=" + points +
                ", type='" + type + '\'' +
                ", levelRequired=" + levelRequired +
                ", stock=" + stock +
                ", isEnabled=" + isEnabled +
                '}';
    }
}
