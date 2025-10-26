package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "eco_products")
public class EcoProduct {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "product_name", nullable = false)
    private String productName; // 商品名称
    
    @Column(name = "brand")
    private String brand; // 品牌
    
    @Column(name = "category")
    private String category; // 商品分类
    
    @Column(name = "description")
    private String description; // 商品描述
    
    @Column(name = "ingredients")
    private String ingredients; // 成分，JSON格式存储
    
    @Column(name = "packaging_info")
    private String packagingInfo; // 包装信息，JSON格式存储
    
    @Column(name = "production_carbon_emission")
    private Double productionCarbonEmission; // 生产环节碳排放 (kg CO2)
    
    @Column(name = "transport_carbon_emission")
    private Double transportCarbonEmission; // 运输环节碳排放 (kg CO2)
    
    @Column(name = "total_carbon_emission")
    private Double totalCarbonEmission; // 总碳排放 (kg CO2)
    
    @Column(name = "disposal_instructions")
    private String disposalInstructions; // 处理建议
    
    @Column(name = "recycling_info")
    private String recyclingInfo; // 回收信息
    
    @Column(name = "hazardous_materials")
    private String hazardousMaterials; // 有害物质信息
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    // Constructors
    public EcoProduct() {}
    
    public EcoProduct(String productName, String brand, String category) {
        this.productName = productName;
        this.brand = brand;
        this.category = category;
        this.createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getProductName() {
        return productName;
    }
    
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    public String getBrand() {
        return brand;
    }
    
    public void setBrand(String brand) {
        this.brand = brand;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getIngredients() {
        return ingredients;
    }
    
    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }
    
    public String getPackagingInfo() {
        return packagingInfo;
    }
    
    public void setPackagingInfo(String packagingInfo) {
        this.packagingInfo = packagingInfo;
    }
    
    public Double getProductionCarbonEmission() {
        return productionCarbonEmission;
    }
    
    public void setProductionCarbonEmission(Double productionCarbonEmission) {
        this.productionCarbonEmission = productionCarbonEmission;
    }
    
    public Double getTransportCarbonEmission() {
        return transportCarbonEmission;
    }
    
    public void setTransportCarbonEmission(Double transportCarbonEmission) {
        this.transportCarbonEmission = transportCarbonEmission;
    }
    
    public Double getTotalCarbonEmission() {
        return totalCarbonEmission;
    }
    
    public void setTotalCarbonEmission(Double totalCarbonEmission) {
        this.totalCarbonEmission = totalCarbonEmission;
    }
    
    public String getDisposalInstructions() {
        return disposalInstructions;
    }
    
    public void setDisposalInstructions(String disposalInstructions) {
        this.disposalInstructions = disposalInstructions;
    }
    
    public String getRecyclingInfo() {
        return recyclingInfo;
    }
    
    public void setRecyclingInfo(String recyclingInfo) {
        this.recyclingInfo = recyclingInfo;
    }
    
    public String getHazardousMaterials() {
        return hazardousMaterials;
    }
    
    public void setHazardousMaterials(String hazardousMaterials) {
        this.hazardousMaterials = hazardousMaterials;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    @Override
    public String toString() {
        return "EcoProduct{" +
                "id=" + id +
                ", productName='" + productName + '\'' +
                ", brand='" + brand + '\'' +
                ", category='" + category + '\'' +
                ", description='" + description + '\'' +
                ", ingredients='" + ingredients + '\'' +
                ", packagingInfo='" + packagingInfo + '\'' +
                ", productionCarbonEmission=" + productionCarbonEmission +
                ", transportCarbonEmission=" + transportCarbonEmission +
                ", totalCarbonEmission=" + totalCarbonEmission +
                ", disposalInstructions='" + disposalInstructions + '\'' +
                ", recyclingInfo='" + recyclingInfo + '\'' +
                ", hazardousMaterials='" + hazardousMaterials + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}