package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private String userId;
    
    @Column(name = "disposal_point_id", nullable = false)
    private Long disposalPointId;
    
    @Column(name = "appointment_time", nullable = false)
    private LocalDateTime appointmentTime;
    
    @Column(name = "garbage_type")
    private String garbageType;
    
    @Column(name = "status")
    private String status;
    
    @Column(name = "confirmed_by")
    private Long confirmedBy;
    
    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    @Column(name = "remark", columnDefinition = "TEXT")
    private String remark;
    
    @Column(name = "estimated_weight")
    private Double estimatedWeight;
    
    @Column(name = "actual_weight")
    private Double actualWeight;
    
    @Column(name = "community_id")
    private Long communityId;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Transient
    private String disposalPointName;
    
    @Transient
    private String userName;
    
    public Appointment() {}
    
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
    
    public Long getDisposalPointId() {
        return disposalPointId;
    }
    
    public void setDisposalPointId(Long disposalPointId) {
        this.disposalPointId = disposalPointId;
    }
    
    public LocalDateTime getAppointmentTime() {
        return appointmentTime;
    }
    
    public void setAppointmentTime(LocalDateTime appointmentTime) {
        this.appointmentTime = appointmentTime;
    }
    
    public String getGarbageType() {
        return garbageType;
    }
    
    public void setGarbageType(String garbageType) {
        this.garbageType = garbageType;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Long getConfirmedBy() {
        return confirmedBy;
    }
    
    public void setConfirmedBy(Long confirmedBy) {
        this.confirmedBy = confirmedBy;
    }
    
    public LocalDateTime getConfirmedAt() {
        return confirmedAt;
    }
    
    public void setConfirmedAt(LocalDateTime confirmedAt) {
        this.confirmedAt = confirmedAt;
    }
    
    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
    
    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
    
    public String getRemark() {
        return remark;
    }
    
    public void setRemark(String remark) {
        this.remark = remark;
    }
    
    public Double getEstimatedWeight() {
        return estimatedWeight;
    }
    
    public void setEstimatedWeight(Double estimatedWeight) {
        this.estimatedWeight = estimatedWeight;
    }
    
    public Double getActualWeight() {
        return actualWeight;
    }
    
    public void setActualWeight(Double actualWeight) {
        this.actualWeight = actualWeight;
    }
    
    public Long getCommunityId() {
        return communityId;
    }
    
    public void setCommunityId(Long communityId) {
        this.communityId = communityId;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getDisposalPointName() {
        return disposalPointName;
    }
    
    public void setDisposalPointName(String disposalPointName) {
        this.disposalPointName = disposalPointName;
    }
    
    public String getUserName() {
        return userName;
    }
    
    public void setUserName(String userName) {
        this.userName = userName;
    }
}
