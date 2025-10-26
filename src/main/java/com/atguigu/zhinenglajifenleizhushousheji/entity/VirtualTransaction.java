package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "virtual_transactions")
public class VirtualTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "product_id", nullable = false)
    private Long productId;
    
    @Column(name = "product_name", nullable = false)
    private String productName;
    
    @Column(name = "amount", nullable = false)
    private Integer amount; // 消费金额(环保币)
    
    @Column(name = "points_earned", nullable = false)
    private Integer pointsEarned; // 获得积分
    
    @Column(name = "carbon_reduction")
    private Double carbonReduction; // 减碳量
    
    @Column(name = "transaction_time", nullable = false)
    private LocalDateTime transactionTime;
    
    @Column(name = "status", nullable = false)
    private String status = "SUCCESS"; // 交易状态: SUCCESS, FAILED
    
    // Constructors
    public VirtualTransaction() {}
    
    public VirtualTransaction(Long userId, Long productId, String productName, Integer amount, 
                             Integer pointsEarned, Double carbonReduction) {
        this.userId = userId;
        this.productId = productId;
        this.productName = productName;
        this.amount = amount;
        this.pointsEarned = pointsEarned;
        this.carbonReduction = carbonReduction;
        this.transactionTime = LocalDateTime.now();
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
    
    public Long getProductId() {
        return productId;
    }
    
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    
    public String getProductName() {
        return productName;
    }
    
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    public Integer getAmount() {
        return amount;
    }
    
    public void setAmount(Integer amount) {
        this.amount = amount;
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
    
    public LocalDateTime getTransactionTime() {
        return transactionTime;
    }
    
    public void setTransactionTime(LocalDateTime transactionTime) {
        this.transactionTime = transactionTime;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    @Override
    public String toString() {
        return "VirtualTransaction{" +
                "id=" + id +
                ", userId=" + userId +
                ", productId=" + productId +
                ", productName='" + productName + '\'' +
                ", amount=" + amount +
                ", pointsEarned=" + pointsEarned +
                ", carbonReduction=" + carbonReduction +
                ", transactionTime=" + transactionTime +
                ", status='" + status + '\'' +
                '}';
    }
}