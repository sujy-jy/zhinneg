package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "recycling_receipts")
public class RecyclingReceipt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "garbage_name")
    private String garbageName;
    
    @Column(name = "weight")
    private Double weight; // 重量(kg)
    
    @Column(name = "recycling_type")
    private String recyclingType; // 回收类型：回收站、捐赠等
    
    @Column(name = "points_earned")
    private Integer pointsEarned; // 获得积分
    
    @Column(name = "carbon_reduction")
    private Double carbonReduction; // 碳减排量(kg CO2)
    
    @Column(name = "receipt_image_url")
    private String receiptImageUrl; // 凭证图片URL
    
    @Column(name = "status")
    private String status; // 状态：待审核、已通过、已拒绝
    
    @Column(name = "create_time")
    private LocalDateTime createTime;
    
    @Column(name = "audit_time")
    private LocalDateTime auditTime;
    
    // Constructors
    public RecyclingReceipt() {
        this.createTime = LocalDateTime.now();
        this.status = "待审核";
    }
    
    public RecyclingReceipt(Long userId, String garbageName, Double weight, String recyclingType) {
        this.userId = userId;
        this.garbageName = garbageName;
        this.weight = weight;
        this.recyclingType = recyclingType;
        this.createTime = LocalDateTime.now();
        this.status = "待审核";
    }
    
    // Getters and Setters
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
    
    public String getGarbageName() {
        return garbageName;
    }
    
    public void setGarbageName(String garbageName) {
        this.garbageName = garbageName;
    }
    
    public Double getWeight() {
        return weight;
    }
    
    public void setWeight(Double weight) {
        this.weight = weight;
    }
    
    public String getRecyclingType() {
        return recyclingType;
    }
    
    public void setRecyclingType(String recyclingType) {
        this.recyclingType = recyclingType;
    }
    
    public Integer getPointsEarned() {
        return pointsEarned;
    }
    
    public void setPointsEarned(Integer pointsEarned) {
        this.pointsEarned = pointsEarned;
    }
    
    public Double getCarbonReduction() {
        return carbonReduction;
    }
    
    public void setCarbonReduction(Double carbonReduction) {
        this.carbonReduction = carbonReduction;
    }
    
    public String getReceiptImageUrl() {
        return receiptImageUrl;
    }
    
    public void setReceiptImageUrl(String receiptImageUrl) {
        this.receiptImageUrl = receiptImageUrl;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    public LocalDateTime getAuditTime() {
        return auditTime;
    }
    
    public void setAuditTime(LocalDateTime auditTime) {
        this.auditTime = auditTime;
    }
    
    @Override
    public String toString() {
        return "RecyclingReceipt{" +
                "id=" + id +
                ", userId=" + userId +
                ", garbageName='" + garbageName + '\'' +
                ", weight=" + weight +
                ", recyclingType='" + recyclingType + '\'' +
                ", pointsEarned=" + pointsEarned +
                ", carbonReduction=" + carbonReduction +
                ", receiptImageUrl='" + receiptImageUrl + '\'' +
                ", status='" + status + '\'' +
                ", createTime=" + createTime +
                ", auditTime=" + auditTime +
                '}';
    }
}