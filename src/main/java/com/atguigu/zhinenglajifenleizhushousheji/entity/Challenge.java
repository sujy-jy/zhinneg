package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 挑战赛实体类
 * 用于管理垃圾分类挑战赛的基本信息
 */
@Entity
@Table(name = "challenge")
public class Challenge {
    
    /**
     * 挑战赛ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 挑战赛名称
     */
    @Column(name = "challenge_name", nullable = false)
    private String challengeName;
    
    /**
     * 挑战赛描述
     */
    @Column(columnDefinition = "TEXT")
    private String description;
    
    /**
     * 开始时间
     */
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;
    
    /**
     * 挑战赛类型
     * 0-个人赛, 1-社区赛
     */
    @Column(name = "challenge_type", nullable = false)
    private Integer challengeType = 0;
    
    /**
     * 挑战赛状态
     * 0-未开始, 1-进行中, 2-已结束
     */
    @Column(name = "status")
    private Integer status = 0;
    
    /**
     * 总积分池
     */
    @Column(name = "total_points")
    private Integer totalPoints = 0;
    
    /**
     * 奖励配置（JSON格式）
     */
    @Column(name = "reward_config", columnDefinition = "JSON")
    private String rewardConfig;
    
    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    /**
     * 默认构造函数
     */
    public Challenge() {
        this.createdAt = LocalDateTime.now();
    }
    
    /**
     * 带参数的构造函数
     */
    public Challenge(String challengeName, String description, LocalDateTime startTime, 
                     LocalDateTime endTime, Integer challengeType, Integer totalPoints) {
        this();
        this.challengeName = challengeName;
        this.description = description;
        this.startTime = startTime;
        this.endTime = endTime;
        this.challengeType = challengeType;
        this.totalPoints = totalPoints;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getChallengeName() {
        return challengeName;
    }
    
    public void setChallengeName(String challengeName) {
        this.challengeName = challengeName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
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
    
    public Integer getChallengeType() {
        return challengeType;
    }
    
    public void setChallengeType(Integer challengeType) {
        this.challengeType = challengeType;
    }
    
    public Integer getStatus() {
        return status;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
    
    public Integer getTotalPoints() {
        return totalPoints;
    }
    
    public void setTotalPoints(Integer totalPoints) {
        this.totalPoints = totalPoints;
    }
    
    public String getRewardConfig() {
        return rewardConfig;
    }
    
    public void setRewardConfig(String rewardConfig) {
        this.rewardConfig = rewardConfig;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
