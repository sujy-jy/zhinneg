package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 积分记录实体
 * 记录用户的积分获取和消耗明细
 */
@Entity
@Table(name = "points_record")
public class PointsRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId; // 用户ID

    @Column(name = "points", nullable = false)
    private Integer points; // 积分变动数量（正数为获得，负数为消耗）

    @Column(name = "type", nullable = false)
    private String type; // 类型：EARN-获得，CONSUME-消耗，BONUS-等级加成

    @Column(name = "source", nullable = false)
    private String source; // 来源：THROW-投掷垃圾，PURCHASE-兑换商品，TASK-任务，BONUS-等级加成等

    @Column(name = "source_id")
    private Long sourceId; // 来源记录ID（如交易ID、任务ID等）

    @Column(name = "description")
    private String description; // 描述说明

    @Column(name = "before_points")
    private Integer beforePoints; // 变动前积分

    @Column(name = "after_points")
    private Integer afterPoints; // 变动后积分

    @Column(name = "bonus_rate")
    private Double bonusRate; // 加成比例（如果有）

    @Column(name = "bonus_points")
    private Integer bonusPoints; // 加成积分数量

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Constructors
    public PointsRecord() {}

    public PointsRecord(Long userId, Integer points, String type, String source, String description) {
        this.userId = userId;
        this.points = points;
        this.type = type;
        this.source = source;
        this.description = description;
        this.createdAt = LocalDateTime.now();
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

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Long getSourceId() {
        return sourceId;
    }

    public void setSourceId(Long sourceId) {
        this.sourceId = sourceId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getBeforePoints() {
        return beforePoints;
    }

    public void setBeforePoints(Integer beforePoints) {
        this.beforePoints = beforePoints;
    }

    public Integer getAfterPoints() {
        return afterPoints;
    }

    public void setAfterPoints(Integer afterPoints) {
        this.afterPoints = afterPoints;
    }

    public Double getBonusRate() {
        return bonusRate;
    }

    public void setBonusRate(Double bonusRate) {
        this.bonusRate = bonusRate;
    }

    public Integer getBonusPoints() {
        return bonusPoints;
    }

    public void setBonusPoints(Integer bonusPoints) {
        this.bonusPoints = bonusPoints;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "PointsRecord{" +
                "id=" + id +
                ", userId=" + userId +
                ", points=" + points +
                ", type='" + type + '\'' +
                ", source='" + source + '\'' +
                ", description='" + description + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
