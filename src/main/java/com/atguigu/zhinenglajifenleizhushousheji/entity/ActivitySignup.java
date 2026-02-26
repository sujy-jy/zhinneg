package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "activity_signups")
public class ActivitySignup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "activity_id", nullable = false)
    private Long activityId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "signup_time")
    private LocalDateTime signupTime;

    @Column(name = "check_in_time")
    private LocalDateTime checkInTime;

    @Column(name = "check_in_proof", columnDefinition = "TEXT")
    private String checkInProof;

    @Column
    private Integer status; // 0-已报名, 1-已签到(待审核), 2-已通过(发放奖励), 3-已拒绝, 4-已取消

    // Constructors
    public ActivitySignup() {
        this.signupTime = LocalDateTime.now();
    }

    public ActivitySignup(Long activityId, Long userId) {
        this.activityId = activityId;
        this.userId = userId;
        this.signupTime = LocalDateTime.now();
        this.status = 0;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getActivityId() {
        return activityId;
    }

    public void setActivityId(Long activityId) {
        this.activityId = activityId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDateTime getSignupTime() {
        return signupTime;
    }

    public void setSignupTime(LocalDateTime signupTime) {
        this.signupTime = signupTime;
    }

    public LocalDateTime getCheckInTime() {
        return checkInTime;
    }

    public void setCheckInTime(LocalDateTime checkInTime) {
        this.checkInTime = checkInTime;
    }

    public String getCheckInProof() {
        return checkInProof;
    }

    public void setCheckInProof(String checkInProof) {
        this.checkInProof = checkInProof;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
