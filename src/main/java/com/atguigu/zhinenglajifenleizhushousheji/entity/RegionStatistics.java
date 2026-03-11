package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "region_statistics")
public class RegionStatistics {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "region_id", nullable = false)
    private Long regionId;

    @Column(name = "community_id")
    private Long communityId;

    @Column(name = "stat_date", nullable = false)
    private LocalDate statDate;

    @Column(name = "total_appointments")
    private Integer totalAppointments = 0;

    @Column(name = "pending_appointments")
    private Integer pendingAppointments = 0;

    @Column(name = "completed_appointments")
    private Integer completedAppointments = 0;

    @Column(name = "cancelled_appointments")
    private Integer cancelledAppointments = 0;

    @Column(name = "total_weight")
    private Double totalWeight = 0.0;

    @Column(name = "recyclable_weight")
    private Double recyclableWeight = 0.0;

    @Column(name = "hazardous_weight")
    private Double hazardousWeight = 0.0;

    @Column(name = "other_weight")
    private Double otherWeight = 0.0;

    @Column(name = "participation_users")
    private Integer participationUsers = 0;

    @Column(name = "carbon_reduction")
    private Double carbonReduction = 0.0;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public RegionStatistics() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRegionId() {
        return regionId;
    }

    public void setRegionId(Long regionId) {
        this.regionId = regionId;
    }

    public Long getCommunityId() {
        return communityId;
    }

    public void setCommunityId(Long communityId) {
        this.communityId = communityId;
    }

    public LocalDate getStatDate() {
        return statDate;
    }

    public void setStatDate(LocalDate statDate) {
        this.statDate = statDate;
    }

    public Integer getTotalAppointments() {
        return totalAppointments;
    }

    public void setTotalAppointments(Integer totalAppointments) {
        this.totalAppointments = totalAppointments;
    }

    public Integer getPendingAppointments() {
        return pendingAppointments;
    }

    public void setPendingAppointments(Integer pendingAppointments) {
        this.pendingAppointments = pendingAppointments;
    }

    public Integer getCompletedAppointments() {
        return completedAppointments;
    }

    public void setCompletedAppointments(Integer completedAppointments) {
        this.completedAppointments = completedAppointments;
    }

    public Integer getCancelledAppointments() {
        return cancelledAppointments;
    }

    public void setCancelledAppointments(Integer cancelledAppointments) {
        this.cancelledAppointments = cancelledAppointments;
    }

    public Double getTotalWeight() {
        return totalWeight;
    }

    public void setTotalWeight(Double totalWeight) {
        this.totalWeight = totalWeight;
    }

    public Double getRecyclableWeight() {
        return recyclableWeight;
    }

    public void setRecyclableWeight(Double recyclableWeight) {
        this.recyclableWeight = recyclableWeight;
    }

    public Double getHazardousWeight() {
        return hazardousWeight;
    }

    public void setHazardousWeight(Double hazardousWeight) {
        this.hazardousWeight = hazardousWeight;
    }

    public Double getOtherWeight() {
        return otherWeight;
    }

    public void setOtherWeight(Double otherWeight) {
        this.otherWeight = otherWeight;
    }

    public Integer getParticipationUsers() {
        return participationUsers;
    }

    public void setParticipationUsers(Integer participationUsers) {
        this.participationUsers = participationUsers;
    }

    public Double getCarbonReduction() {
        return carbonReduction;
    }

    public void setCarbonReduction(Double carbonReduction) {
        this.carbonReduction = carbonReduction;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
