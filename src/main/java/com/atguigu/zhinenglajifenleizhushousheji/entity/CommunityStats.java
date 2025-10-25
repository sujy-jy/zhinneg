package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "community_stats")
public class CommunityStats {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "community_id", nullable = false)
    private Long communityId; // 社区ID
    
    @Column(name = "month")
    private String month; // 统计月份，格式：YYYY-MM
    
    @Column(name = "classification_accuracy")
    private Double classificationAccuracy; // 分类正确率
    
    @Column(name = "waste_reduction")
    private Double wasteReduction; // 垃圾减量（kg）
    
    @Column(name = "carbon_reduction")
    private Double carbonReduction; // 碳减排量（kg）
    
    @Column(name = "participation_rate")
    private Double participationRate; // 参与率
    
    @Column(name = "ranking")
    private Integer ranking; // 排名
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    // Constructors
    public CommunityStats() {}
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getCommunityId() {
        return communityId;
    }
    
    public void setCommunityId(Long communityId) {
        this.communityId = communityId;
    }
    
    public String getMonth() {
        return month;
    }
    
    public void setMonth(String month) {
        this.month = month;
    }
    
    public Double getClassificationAccuracy() {
        return classificationAccuracy;
    }
    
    public void setClassificationAccuracy(Double classificationAccuracy) {
        this.classificationAccuracy = classificationAccuracy;
    }
    
    public Double getWasteReduction() {
        return wasteReduction;
    }
    
    public void setWasteReduction(Double wasteReduction) {
        this.wasteReduction = wasteReduction;
    }
    
    public Double getCarbonReduction() {
        return carbonReduction;
    }
    
    public void setCarbonReduction(Double carbonReduction) {
        this.carbonReduction = carbonReduction;
    }
    
    public Double getParticipationRate() {
        return participationRate;
    }
    
    public void setParticipationRate(Double participationRate) {
        this.participationRate = participationRate;
    }
    
    public Integer getRanking() {
        return ranking;
    }
    
    public void setRanking(Integer ranking) {
        this.ranking = ranking;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}