package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

// 垃圾记录实体类，映射到 garbage_record 表
@Entity
@Table(name = "garbage_record")
public class GarbageRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // 主键，自增
    
    @Column(name = "user_id")
    private String userId; // 用户ID，字符串类型
    // 注意：这里用的是字符串类型，与其他地方的 Long 类型不一致，需要统一
    
    @Column(name = "garbage_name")
    private String garbageName; // 垃圾名称
    
    @Column(name = "category")
    private String category; // 垃圾类别
    
    @Column(name = "method")
    private String method; // 识别方式：image（图像）, text（文本）, voice（语音）, throw（丢弃）
    
    @Column(name = "create_time")
    private LocalDateTime createTime; // 创建时间
    
    @Column(name = "weight")
    private Double weight; // 垃圾重量(kg)
    
    @Column(name = "carbon_reduction")
    private Double carbonReduction; // 碳减排量(kg CO2)
    
    @Column(name = "community_id")
    private Long communityId; // 社区ID

    @Column(name = "status")
    private Integer status; // 状态：0-待审核, 1-已通过, 2-已拒绝

    @Column(name = "audit_time")
    private LocalDateTime auditTime; // 审核时间

    @Column(name = "auditor_id")
    private Long auditorId; // 审核人ID

    @Column(name = "reject_reason")
    private String rejectReason; // 拒绝原因

    @Column(name = "image_url")
    private String imageUrl; // 垃圾图片URL

    @Column(name = "location")
    private String location; // 垃圾位置
    
    // 无参构造函数，JPA 要求
    public GarbageRecord() {}
    
    // 带参构造函数
    // 用于快速创建垃圾记录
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
    
    // 重载 setUserId 方法，支持 Long 类型
    // 为了兼容不同调用方式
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

    // 重写 toString 方法，方便日志输出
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