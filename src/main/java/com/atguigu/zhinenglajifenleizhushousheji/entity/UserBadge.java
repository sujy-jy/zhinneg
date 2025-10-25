package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_badge")
public class UserBadge {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private String userId;
    
    @Column(name = "badge_name", nullable = false)
    private String badgeName; // 徽章名称
    
    @Column(name = "badge_description")
    private String badgeDescription; // 徽章描述
    
    @Column(name = "acquire_time", nullable = false)
    private LocalDateTime acquireTime; // 获得时间
    
    @Column(name = "question_count", nullable = false)
    private Integer questionCount; // 解锁所需答题数
    
    // Constructors
    public UserBadge() {}
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getBadgeName() {
        return badgeName;
    }
    
    public void setBadgeName(String badgeName) {
        this.badgeName = badgeName;
    }
    
    public String getBadgeDescription() {
        return badgeDescription;
    }
    
    public void setBadgeDescription(String badgeDescription) {
        this.badgeDescription = badgeDescription;
    }
    
    public LocalDateTime getAcquireTime() {
        return acquireTime;
    }
    
    public void setAcquireTime(LocalDateTime acquireTime) {
        this.acquireTime = acquireTime;
    }
    
    public Integer getQuestionCount() {
        return questionCount;
    }
    
    public void setQuestionCount(Integer questionCount) {
        this.questionCount = questionCount;
    }
    
    @Override
    public String toString() {
        return "UserBadge{" +
                "id=" + id +
                ", userId='" + userId + '\'' +
                ", badgeName='" + badgeName + '\'' +
                ", badgeDescription='" + badgeDescription + '\'' +
                ", acquireTime=" + acquireTime +
                ", questionCount=" + questionCount +
                '}';
    }
}