package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "families")
public class Family {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "family_name", nullable = false)
    private String familyName;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "total_carbon_reduction")
    private Double totalCarbonReduction = 0.0;
    
    // Constructors
    public Family() {}
    
    public Family(String familyName) {
        this.familyName = familyName;
        this.createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getFamilyName() {
        return familyName;
    }
    
    public void setFamilyName(String familyName) {
        this.familyName = familyName;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public Double getTotalCarbonReduction() {
        return totalCarbonReduction;
    }
    
    public void setTotalCarbonReduction(Double totalCarbonReduction) {
        this.totalCarbonReduction = totalCarbonReduction;
    }
}