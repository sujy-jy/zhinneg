package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "regions")
public class Region {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "region_name", nullable = false)
    private String regionName; // 区域名称，如"上海"、"北京"
    
    @Column(name = "classification_rule")
    private String classificationRule; // 分类规则描述
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    // Constructors
    public Region() {}
    
    public Region(String regionName, String classificationRule) {
        this.regionName = regionName;
        this.classificationRule = classificationRule;
        this.createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getRegionName() {
        return regionName;
    }
    
    public void setRegionName(String regionName) {
        this.regionName = regionName;
    }
    
    public String getClassificationRule() {
        return classificationRule;
    }
    
    public void setClassificationRule(String classificationRule) {
        this.classificationRule = classificationRule;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}