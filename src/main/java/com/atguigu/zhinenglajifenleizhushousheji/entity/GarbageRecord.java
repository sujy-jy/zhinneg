package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "garbage_record")
public class GarbageRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id")
    private String userId;
    
    @Column(name = "garbage_name")
    private String garbageName;
    
    @Column(name = "category")
    private String category;
    
    @Column(name = "method")
    private String method; // 识别方式：image, text, voice, throw
    
    @Column(name = "create_time")
    private LocalDateTime createTime;
    
    @Column(name = "weight")
    private Double weight; // 垃圾重量(kg)
    
    @Column(name = "carbon_reduction")
    private Double carbonReduction; // 碳减排量(kg CO2)
    
    @Column(name = "community_id")
    private Long communityId;

    @Column(name = "status")
    private Integer status; // 0-待审核, 1-已通过, 2-已拒绝

    @Column(name = "audit_time")
    private LocalDateTime auditTime;

    @Column(name = "auditor_id")
    private Long auditorId;

    @Column(name = "reject_reason")
    private String rejectReason;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "location")
    private String location;
    
    // Constructors
    public GarbageRecord() {}
    
    public GarbageRecord(String userId, String garbageName, String category, 
                        String method, LocalDateTime createTime, Double weight, Double carbonReduction) {
        this.userId = userId;
        this.garbageName = garbageName;
        this.category = category;
        this.method = method;
        this.createTime = createTime;
        this.weight = weight;
        this.carbonReduction = carbonReduction;
    }
    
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
    
    public void setUserId(Long userId) {
        this.userId = userId != null ? userId.toString() : null;
    }
    
    public String getGarbageName() {
        return garbageName;
    }
    
    public void setGarbageName(String garbageName) {
        this.garbageName = garbageName;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public String getMethod() {
        return method;
    }
    
    public void setMethod(String method) {
        this.method = method;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    public Double getWeight() {
        return weight;
    }
    
    public void setWeight(Double weight) {
        this.weight = weight;
    }
    
    public Double getCarbonReduction() {
        return carbonReduction;
    }
    
    public void setCarbonReduction(Double carbonReduction) {
        this.carbonReduction = carbonReduction;
    }
    
    public Long getCommunityId() {
        return communityId;
    }
    
    public void setCommunityId(Long communityId) {
        this.communityId = communityId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getAuditTime() {
        return auditTime;
    }

    public void setAuditTime(LocalDateTime auditTime) {
        this.auditTime = auditTime;
    }

    public Long getAuditorId() {
        return auditorId;
    }

    public void setAuditorId(Long auditorId) {
        this.auditorId = auditorId;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    @Override
    public String toString() {
        return "GarbageRecord{" +
                "id=" + id +
                ", userId='" + userId + '\'' +
                ", garbageName='" + garbageName + '\'' +
                ", category='" + category + '\'' +
                ", method='" + method + '\'' +
                ", createTime=" + createTime +
                ", weight=" + weight +
                ", carbonReduction=" + carbonReduction +
                '}';
    }
}