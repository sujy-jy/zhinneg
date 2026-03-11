package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 每日签到记录实体
 * 记录用户的签到信息
 */
@Entity
@Table(name = "daily_check_in", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "check_date"})
})
public class DailyCheckIn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "check_date", nullable = false)
    private LocalDate checkDate;

    @Column(name = "continuous_days", nullable = false)
    private Integer continuousDays;

    @Column(name = "points_earned", nullable = false)
    private Integer pointsEarned;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public DailyCheckIn() {}

    public DailyCheckIn(Long userId, LocalDate checkDate, Integer continuousDays, Integer pointsEarned) {
        this.userId = userId;
        this.checkDate = checkDate;
        this.continuousDays = continuousDays;
        this.pointsEarned = pointsEarned;
        this.createdAt = LocalDateTime.now();
    }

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

    public LocalDate getCheckDate() {
        return checkDate;
    }

    public void setCheckDate(LocalDate checkDate) {
        this.checkDate = checkDate;
    }

    public Integer getContinuousDays() {
        return continuousDays;
    }

    public void setContinuousDays(Integer continuousDays) {
        this.continuousDays = continuousDays;
    }

    public Integer getPointsEarned() {
        return pointsEarned;
    }

    public void setPointsEarned(Integer pointsEarned) {
        this.pointsEarned = pointsEarned;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "DailyCheckIn{" +
                "id=" + id +
                ", userId=" + userId +
                ", checkDate=" + checkDate +
                ", continuousDays=" + continuousDays +
                ", pointsEarned=" + pointsEarned +
                ", createdAt=" + createdAt +
                '}';
    }
}
