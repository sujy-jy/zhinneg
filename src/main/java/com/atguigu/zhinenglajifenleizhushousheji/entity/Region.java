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
    private String regionName;
    
    @Column(name = "classification_rule")
    private String classificationRule;
    
    @Column(name = "policy_document", columnDefinition = "TEXT")
    private String policyDocument;
    
    @Column(name = "policy_version", length = 20)
    private String policyVersion;
    
    @Column(name = "policy_updated_at")
    private LocalDateTime policyUpdatedAt;
    
    @Column(name = "policy_updated_by")
    private Long policyUpdatedBy;
    
    @Column(name = "status")
    private Integer status = 1;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    public Region() {}
    
    public Region(String regionName, String classificationRule) {
        this.regionName = regionName;
        this.classificationRule = classificationRule;
        this.createdAt = LocalDateTime.now();
    }
    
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
    
    public String getPolicyDocument() {
        return policyDocument;
    }
    
    public void setPolicyDocument(String policyDocument) {
        this.policyDocument = policyDocument;
    }
    
    public String getPolicyVersion() {
        return policyVersion;
    }
    
    public void setPolicyVersion(String policyVersion) {
        this.policyVersion = policyVersion;
    }
    
    public LocalDateTime getPolicyUpdatedAt() {
        return policyUpdatedAt;
    }
    
    public void setPolicyUpdatedAt(LocalDateTime policyUpdatedAt) {
        this.policyUpdatedAt = policyUpdatedAt;
    }
    
    public Long getPolicyUpdatedBy() {
        return policyUpdatedBy;
    }
    
    public void setPolicyUpdatedBy(Long policyUpdatedBy) {
        this.policyUpdatedBy = policyUpdatedBy;
    }
    
    public Integer getStatus() {
        return status;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
