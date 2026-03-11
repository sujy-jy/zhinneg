package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "disposal_points")
public class DisposalPoint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "point_name", nullable = false)
    private String pointName;
    
    @Column(name = "address")
    private String address;
    
    @Column(name = "longitude")
    private Double longitude;
    
    @Column(name = "latitude")
    private Double latitude;
    
    @Column(name = "region_id")
    private Long regionId;
    
    @Column(name = "community_id")
    private Long communityId;
    
    @Column(name = "operating_hours", columnDefinition = "TEXT")
    private String operatingHours;
    
    @Column(name = "manager_id")
    private Long managerId;
    
    @Column(name = "manager_name", length = 50)
    private String managerName;
    
    @Column(name = "manager_phone", length = 20)
    private String managerPhone;
    
    @Column(name = "status")
    private Integer status = 1;
    
    @Column(name = "capacity")
    private Double capacity;
    
    @Column(name = "current_load")
    private Double currentLoad = 0.0;
    
    @Column(name = "image_url")
    private String imageUrl;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Transient
    private String disposalPointName;
    
    @Transient
    private java.util.List<DisposalPointType> garbageTypes;
    
    public DisposalPoint() {}
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getPointName() {
        return pointName;
    }
    
    public void setPointName(String pointName) {
        this.pointName = pointName;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public Double getLongitude() {
        return longitude;
    }
    
    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
    
    public Double getLatitude() {
        return latitude;
    }
    
    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }
    
    public Long getRegionId() {
        return regionId;
    }
    
    public void setRegionId(Long regionId) {
        this.regionId = regionId;
    }
    
    public Long getCommunityId() {
        return communityId;
    }
    
    public void setCommunityId(Long communityId) {
        this.communityId = communityId;
    }
    
    public String getOperatingHours() {
        return operatingHours;
    }
    
    public void setOperatingHours(String operatingHours) {
        this.operatingHours = operatingHours;
    }
    
    public Long getManagerId() {
        return managerId;
    }
    
    public void setManagerId(Long managerId) {
        this.managerId = managerId;
    }
    
    public String getManagerName() {
        return managerName;
    }
    
    public void setManagerName(String managerName) {
        this.managerName = managerName;
    }
    
    public String getManagerPhone() {
        return managerPhone;
    }
    
    public void setManagerPhone(String managerPhone) {
        this.managerPhone = managerPhone;
    }
    
    public Integer getStatus() {
        return status;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
    
    public Double getCapacity() {
        return capacity;
    }
    
    public void setCapacity(Double capacity) {
        this.capacity = capacity;
    }
    
    public Double getCurrentLoad() {
        return currentLoad;
    }
    
    public void setCurrentLoad(Double currentLoad) {
        this.currentLoad = currentLoad;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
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
    
    public java.util.List<DisposalPointType> getGarbageTypes() {
        return garbageTypes;
    }
    
    public void setGarbageTypes(java.util.List<DisposalPointType> garbageTypes) {
        this.garbageTypes = garbageTypes;
    }
}
