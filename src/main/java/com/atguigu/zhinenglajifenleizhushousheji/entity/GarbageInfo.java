package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "garbage_info")
public class GarbageInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "name", nullable = false)
    private String name;
    
    @Column(name = "category", nullable = false)
    private String category;
    
    @Column(name = "description")
    private String description;
    
    @Column(name = "processing_method")
    private String processingMethod;
    
    @Column(name = "carbon_reduction_coefficient")
    private Double carbonReductionCoefficient; // 碳减排系数 (kg CO2/单位)
    
    @Column(name = "unit")
    private String unit; // 单位（如"个"、"kg"等）
    
    // 新增字段：回收价值（元/单位）
    @Column(name = "recycling_value")
    private Double recyclingValue;
    
    // 新增字段：环保提示信息
    @Column(name = "environmental_tip")
    private String environmentalTip;
    
    // 新增字段：处理时间（年）
    @Column(name = "degradation_time")
    private Integer degradationTime;
    
    // Constructors
    public GarbageInfo() {}
    
    public GarbageInfo(String name, String category, String description, 
                      String processingMethod, Double carbonReductionCoefficient, String unit) {
        this.name = name;
        this.category = category;
        this.description = description;
        this.processingMethod = processingMethod;
        this.carbonReductionCoefficient = carbonReductionCoefficient;
        this.unit = unit;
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
    
    public String getProcessingMethod() {
        return processingMethod;
    }
    
    public void setProcessingMethod(String processingMethod) {
        this.processingMethod = processingMethod;
    }
    
    public Double getCarbonReductionCoefficient() {
        return carbonReductionCoefficient;
    }
    
    public void setCarbonReductionCoefficient(Double carbonReductionCoefficient) {
        this.carbonReductionCoefficient = carbonReductionCoefficient;
    }
    
    public String getUnit() {
        return unit;
    }
    
    public void setUnit(String unit) {
        this.unit = unit;
    }
    
    // 新增字段的Getters和Setters
    public Double getRecyclingValue() {
        return recyclingValue;
    }
    
    public void setRecyclingValue(Double recyclingValue) {
        this.recyclingValue = recyclingValue;
    }
    
    public String getEnvironmentalTip() {
        return environmentalTip;
    }
    
    public void setEnvironmentalTip(String environmentalTip) {
        this.environmentalTip = environmentalTip;
    }
    
    public Integer getDegradationTime() {
        return degradationTime;
    }
    
    public void setDegradationTime(Integer degradationTime) {
        this.degradationTime = degradationTime;
    }
    
    @Override
    public String toString() {
        return "GarbageInfo{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", category='" + category + '\'' +
                ", description='" + description + '\'' +
                ", processingMethod='" + processingMethod + '\'' +
                ", carbonReductionCoefficient=" + carbonReductionCoefficient +
                ", unit='" + unit + '\'' +
                ", recyclingValue=" + recyclingValue +
                ", environmentalTip='" + environmentalTip + '\'' +
                ", degradationTime=" + degradationTime +
                '}';
    }
}