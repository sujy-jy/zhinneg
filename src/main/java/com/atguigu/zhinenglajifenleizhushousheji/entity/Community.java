package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "communities")
public class Community {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "community_name", nullable = false)
    private String communityName; // 社区名称
    
    @Column(name = "address")
    private String address; // 地址
    
    @Column(name = "region_id")
    private Long regionId; // 关联区域ID
    
    @Column(name = "contact_info")
    private String contactInfo; // 联系信息
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    // Constructors
    public Community() {}
    
    public Community(String communityName, String address) {
        this.communityName = communityName;
        this.address = address;
        this.createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getCommunityName() {
        return communityName;
    }
    
    public void setCommunityName(String communityName) {
        this.communityName = communityName;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public Long getRegionId() {
        return regionId;
    }
    
    public void setRegionId(Long regionId) {
        this.regionId = regionId;
    }
    
    public String getContactInfo() {
        return contactInfo;
    }
    
    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}