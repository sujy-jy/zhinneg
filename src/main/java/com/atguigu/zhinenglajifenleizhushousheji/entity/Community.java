package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

// 社区实体类，映射到 communities 表
@Entity
@Table(name = "communities")
public class Community {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // 主键，自增
    
    @Column(name = "community_name", nullable = false)
    private String communityName; // 社区名称，非空
    // TODO: 后续需要添加唯一约束，避免重复社区名称
    
    @Column(name = "address")
    private String address; // 地址
    
    @Column(name = "region_id")
    private Long regionId; // 关联区域ID
    
    @Column(name = "contact_info")
    private String contactInfo; // 联系信息
    
    @Column(name = "manager_name")
    private String managerName; // 负责人姓名

    @Column(name = "manager_phone")
    private String managerPhone; // 负责人电话

    @Column(name = "max_households")
    private Integer maxHouseholds; // 最大户数

    @Column(name = "status")
    private String status; // 状态：已入住、建设中等
    
    @Column(name = "created_at")
    private LocalDateTime createdAt; // 创建时间
    
    @Transient
    private String adminUsername; // 社区管理员用户名
    // 注意：这是临时字段，不存储到数据库
    
    @Transient
    private String adminPassword; // 社区管理员初始密码（仅用于新建时展示）
    // 注意：这是临时字段，不存储到数据库，仅用于创建社区时返回给前端

    // 无参构造函数，JPA 要求
    public Community() {}
    
    // 带社区名称和地址的构造函数
    // 创建社区时自动设置创建时间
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

    public Integer getMaxHouseholds() {
        return maxHouseholds;
    }

    public void setMaxHouseholds(Integer maxHouseholds) {
        this.maxHouseholds = maxHouseholds;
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
    
    public String getAdminUsername() {
        return adminUsername;
    }
    
    public void setAdminUsername(String adminUsername) {
        this.adminUsername = adminUsername;
    }
    
    public String getAdminPassword() {
        return adminPassword;
    }
    
    public void setAdminPassword(String adminPassword) {
        this.adminPassword = adminPassword;
    }
}