package com.atguigu.zhinenglajifenleizhushousheji.vo;

import java.time.LocalDateTime;

public class AppointmentVO {
    private Long id;
    private Long disposalPointId;
    private String disposalPointName;
    private LocalDateTime appointmentTime;
    private String garbageType;
    private String status;
    private LocalDateTime createdAt;
    
    // Constructors
    public AppointmentVO() {}
    
    public AppointmentVO(Long id, Long disposalPointId, String disposalPointName, 
                        LocalDateTime appointmentTime, String garbageType, String status, LocalDateTime createdAt) {
        this.id = id;
        this.disposalPointId = disposalPointId;
        this.disposalPointName = disposalPointName;
        this.appointmentTime = appointmentTime;
        this.garbageType = garbageType;
        this.status = status;
        this.createdAt = createdAt;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getDisposalPointId() {
        return disposalPointId;
    }
    
    public void setDisposalPointId(Long disposalPointId) {
        this.disposalPointId = disposalPointId;
    }
    
    public String getDisposalPointName() {
        return disposalPointName;
    }
    
    public void setDisposalPointName(String disposalPointName) {
        this.disposalPointName = disposalPointName;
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