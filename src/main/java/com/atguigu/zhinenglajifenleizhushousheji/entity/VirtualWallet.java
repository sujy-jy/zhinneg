package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "virtual_wallet")
public class VirtualWallet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "balance", nullable = false)
    private Integer balance = 1000; // 默认1000环保币

    @Column(name = "points", nullable = false)
    private Integer points = 0; // 环保积分（可用积分）

    @Column(name = "total_points", nullable = false)
    private Integer totalPoints = 0; // 累计获得积分

    @Column(name = "consumed_points", nullable = false)
    private Integer consumedPoints = 0; // 累计使用积分

    @Column(name = "level", nullable = false)
    private Integer level = 1; // 当前等级，默认1级

    @Column(name = "level_name")
    private String levelName = "环保新手"; // 等级名称

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructors
    public VirtualWallet() {}

    public VirtualWallet(Long userId) {
        this.userId = userId;
        this.balance = 1000; // 默认1000环保币
        this.points = 0;
        this.totalPoints = 0;
        this.consumedPoints = 0;
        this.level = 1;
        this.levelName = "环保新手";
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
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public Integer getBalance() {
        return balance;
    }
    
    public void setBalance(Integer balance) {
        this.balance = balance;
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

    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
    }

    public Integer getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(Integer totalPoints) {
        this.totalPoints = totalPoints;
    }

    public Integer getConsumedPoints() {
        return consumedPoints;
    }

    public void setConsumedPoints(Integer consumedPoints) {
        this.consumedPoints = consumedPoints;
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

    @Override
    public String toString() {
        return "VirtualWallet{" +
                "id=" + id +
                ", userId=" + userId +
                ", balance=" + balance +
                ", points=" + points +
                ", totalPoints=" + totalPoints +
                ", consumedPoints=" + consumedPoints +
                ", level=" + level +
                ", levelName='" + levelName + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}