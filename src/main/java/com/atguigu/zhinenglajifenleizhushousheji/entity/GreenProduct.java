package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "green_products")
public class GreenProduct {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "name", nullable = false)
    private String name;
    
    @Column(name = "description")
    private String description;
    
    @Column(name = "price", nullable = false)
    private Integer price; // 环保币价格
    
    @Column(name = "carbon_reduction")
    private Double carbonReduction; // 减碳量(kg)
    
    @Column(name = "points_ratio", nullable = false)
    private Integer pointsRatio = 3; // 积分倍率(1环保币=x积分)
    
    @Column(name = "image_url")
    private String imageUrl;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    // Constructors
    public GreenProduct() {}
    
    public GreenProduct(String name, String description, Integer price, Double carbonReduction) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.carbonReduction = carbonReduction;
        this.createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Integer getPrice() {
        return price;
    }
    
    public void setPrice(Integer price) {
        this.price = price;
    }
    
    public Double getCarbonReduction() {
        return carbonReduction;
    }
    
    public void setCarbonReduction(Double carbonReduction) {
        this.carbonReduction = carbonReduction;
    }
    
    public Integer getPointsRatio() {
        return pointsRatio;
    }
    
    public void setPointsRatio(Integer pointsRatio) {
        this.pointsRatio = pointsRatio;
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
    
    /**
     * 计算购买商品可获得的积分
     * @return 积分数量
     */
    public Integer calculatePoints() {
        return price * pointsRatio;
    }
    
    @Override
    public String toString() {
        return "GreenProduct{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", price=" + price +
                ", carbonReduction=" + carbonReduction +
                ", pointsRatio=" + pointsRatio +
                ", imageUrl='" + imageUrl + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}