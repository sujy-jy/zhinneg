package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "green_alternatives")
public class GreenAlternative {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "original_product", nullable = false)
    private String originalProduct; // 原始商品名称
    
    @Column(name = "original_category", nullable = false)
    private String originalCategory; // 原始商品分类
    
    @Column(name = "alternative_product", nullable = false)
    private String alternativeProduct; // 替代商品名称
    
    @Column(name = "alternative_category")
    private String alternativeCategory; // 替代商品分类
    
    @Column(name = "brand")
    private String brand; // 品牌
    
    @Column(name = "description")
    private String description; // 商品描述
    
    @Column(name = "original_carbon_emission")
    private Double originalCarbonEmission; // 原始商品碳排放 (kg CO2)
    
    @Column(name = "alternative_carbon_emission")
    private Double alternativeCarbonEmission; // 替代商品碳排放 (kg CO2)
    
    @Column(name = "carbon_saving")
    private Double carbonSaving; // 碳减排量 (kg CO2)
    
    @Column(name = "original_degradation_time")
    private String originalDegradationTime; // 原始商品降解时间
    
    @Column(name = "alternative_degradation_time")
    private String alternativeDegradationTime; // 替代商品降解时间
    
    @Column(name = "disposal_instructions")
    private String disposalInstructions; // 处理建议
    
    @Column(name = "purchase_link")
    private String purchaseLink; // 购买链接
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    // Constructors
    public GreenAlternative() {}
    
    public GreenAlternative(String originalProduct, String originalCategory, String alternativeProduct) {
        this.originalProduct = originalProduct;
        this.originalCategory = originalCategory;
        this.alternativeProduct = alternativeProduct;
        this.createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getOriginalProduct() {
        return originalProduct;
    }
    
    public void setOriginalProduct(String originalProduct) {
        this.originalProduct = originalProduct;
    }
    
    public String getOriginalCategory() {
        return originalCategory;
    }
    
    public void setOriginalCategory(String originalCategory) {
        this.originalCategory = originalCategory;
    }
    
    public String getAlternativeProduct() {
        return alternativeProduct;
    }
    
    public void setAlternativeProduct(String alternativeProduct) {
        this.alternativeProduct = alternativeProduct;
    }
    
    public String getAlternativeCategory() {
        return alternativeCategory;
    }
    
    public void setAlternativeCategory(String alternativeCategory) {
        this.alternativeCategory = alternativeCategory;
    }
    
    public String getBrand() {
        return brand;
    }
    
    public void setBrand(String brand) {
        this.brand = brand;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Double getOriginalCarbonEmission() {
        return originalCarbonEmission;
    }
    
    public void setOriginalCarbonEmission(Double originalCarbonEmission) {
        this.originalCarbonEmission = originalCarbonEmission;
    }
    
    public Double getAlternativeCarbonEmission() {
        return alternativeCarbonEmission;
    }
    
    public void setAlternativeCarbonEmission(Double alternativeCarbonEmission) {
        this.alternativeCarbonEmission = alternativeCarbonEmission;
    }
    
    public Double getCarbonSaving() {
        return carbonSaving;
    }
    
    public void setCarbonSaving(Double carbonSaving) {
        this.carbonSaving = carbonSaving;
    }
    
    public String getOriginalDegradationTime() {
        return originalDegradationTime;
    }
    
    public void setOriginalDegradationTime(String originalDegradationTime) {
        this.originalDegradationTime = originalDegradationTime;
    }
    
    public String getAlternativeDegradationTime() {
        return alternativeDegradationTime;
    }
    
    public void setAlternativeDegradationTime(String alternativeDegradationTime) {
        this.alternativeDegradationTime = alternativeDegradationTime;
    }
    
    public String getDisposalInstructions() {
        return disposalInstructions;
    }
    
    public void setDisposalInstructions(String disposalInstructions) {
        this.disposalInstructions = disposalInstructions;
    }
    
    public String getPurchaseLink() {
        return purchaseLink;
    }
    
    public void setPurchaseLink(String purchaseLink) {
        this.purchaseLink = purchaseLink;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    @Override
    public String toString() {
        return "GreenAlternative{" +
                "id=" + id +
                ", originalProduct='" + originalProduct + '\'' +
                ", originalCategory='" + originalCategory + '\'' +
                ", alternativeProduct='" + alternativeProduct + '\'' +
                ", alternativeCategory='" + alternativeCategory + '\'' +
                ", brand='" + brand + '\'' +
                ", description='" + description + '\'' +
                ", originalCarbonEmission=" + originalCarbonEmission +
                ", alternativeCarbonEmission=" + alternativeCarbonEmission +
                ", carbonSaving=" + carbonSaving +
                ", originalDegradationTime='" + originalDegradationTime + '\'' +
                ", alternativeDegradationTime='" + alternativeDegradationTime + '\'' +
                ", disposalInstructions='" + disposalInstructions + '\'' +
                ", purchaseLink='" + purchaseLink + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}