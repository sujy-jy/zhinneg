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
    private String userId; // 用户ID
    
    @Column(name = "disposal_point_id", nullable = false)
    private Long disposalPointId; // 投放点ID
    
    @Column(name = "appointment_time", nullable = false)
    private LocalDateTime appointmentTime; // 预约时间
    
    @Column(name = "garbage_type")
    private String garbageType; // 垃圾类型
    
    @Column(name = "status")
    private String status; // 状态：PENDING, CONFIRMED, COMPLETED, CANCELLED
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    // Constructors
    public Appointment() {}
    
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
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}