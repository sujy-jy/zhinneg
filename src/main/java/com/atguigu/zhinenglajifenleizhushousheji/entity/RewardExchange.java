package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 权益兑换记录实体
 * 记录用户的商品兑换历史
 */
@Entity
@Table(name = "reward_exchanges")
public class RewardExchange {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId; // 用户ID

    @Column(name = "reward_id", nullable = false)
    private Long rewardId; // 商品ID

    @Column(name = "reward_name", nullable = false)
    private String rewardName; // 商品名称（快照）

    @Column(name = "points", nullable = false)
    private Integer points; // 消耗积分

    @Column(name = "type", nullable = false)
    private String type; // 商品类型

    @Column(name = "status", nullable = false)
    private String status; // 状态：PENDING-待处理，COMPLETED-已完成，CANCELLED-已取消，DELIVERED-已发货

    @Column(name = "exchange_time")
    private LocalDateTime exchangeTime; // 兑换时间

    @Column(name = "complete_time")
    private LocalDateTime completeTime; // 完成时间

    @Column(name = "delivery_info")
    private String deliveryInfo; // 配送信息（实物商品）

    @Column(name = "remark")
    private String remark; // 备注

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructors
    public RewardExchange() {}

    public RewardExchange(Long userId, Long rewardId, String rewardName, Integer points, String type) {
        this.userId = userId;
        this.rewardId = rewardId;
        this.rewardName = rewardName;
        this.points = points;
        this.type = type;
        this.status = "PENDING";
        this.exchangeTime = LocalDateTime.now();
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

    public Long getRewardId() {
        return rewardId;
    }

    public void setRewardId(Long rewardId) {
        this.rewardId = rewardId;
    }

    public String getRewardName() {
        return rewardName;
    }

    public void setRewardName(String rewardName) {
        this.rewardName = rewardName;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getExchangeTime() {
        return exchangeTime;
    }

    public void setExchangeTime(LocalDateTime exchangeTime) {
        this.exchangeTime = exchangeTime;
    }

    public LocalDateTime getCompleteTime() {
        return completeTime;
    }

    public void setCompleteTime(LocalDateTime completeTime) {
        this.completeTime = completeTime;
    }

    public String getDeliveryInfo() {
        return deliveryInfo;
    }

    public void setDeliveryInfo(String deliveryInfo) {
        this.deliveryInfo = deliveryInfo;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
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
     * 标记兑换完成
     */
    public void markAsCompleted() {
        this.status = "COMPLETED";
        this.completeTime = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 标记已发货
     */
    public void markAsDelivered() {
        this.status = "DELIVERED";
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 标记已取消
     */
    public void markAsCancelled() {
        this.status = "CANCELLED";
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "RewardExchange{" +
                "id=" + id +
                ", userId=" + userId +
                ", rewardId=" + rewardId +
                ", rewardName='" + rewardName + '\'' +
                ", points=" + points +
                ", type='" + type + '\'' +
                ", status='" + status + '\'' +
                ", exchangeTime=" + exchangeTime +
                '}';
    }
}
