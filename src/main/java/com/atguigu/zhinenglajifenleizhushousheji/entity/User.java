package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

// 用户实体类，映射到 users 表
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // 主键，自增
    
    @Column(unique = true, nullable = false)
    private String username; // 用户名，唯一且非空
    
    @Column(nullable = false)
    private String password; // 密码，非空
    // TODO: 后续需要加密存储，现在是明文
    
    @Column(name = "created_at")
    private LocalDateTime createdAt; // 创建时间
    
    @Column(name = "family_id")
    private Long familyId; // 家庭ID，可为空
    
    @Column(name = "role")
    private String role; // 角色：RESIDENT（居民）、ADMIN（管理员）等
    
    @Column(name = "community_id")
    private Long communityId; // 社区ID，可为空

    @Column(name = "status")
    private Integer status; // 状态：0-待审核, 1-激活, 2-禁用

    @Column(name = "phone_number")
    private String phoneNumber; // 手机号，可为空

    @Column(name = "real_name")
    private String realName; // 真实姓名，可为空

    // 无参构造函数，JPA 要求
    public User() {}
    
    // 带用户名密码的构造函数
    // 创建用户时自动设置创建时间
    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public Long getFamilyId() {
        return familyId;
    }
    
    public void setFamilyId(Long familyId) {
        this.familyId = familyId;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }
}