package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "upcycle_submission")
public class UpcycleSubmission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "project_id", nullable = false)
    private Long projectId;
    @Column(name = "user_id", nullable = false)
    private Long userId;
    @Column(name = "before_image_url")
    private String beforeImageUrl;
    @Column(name = "after_image_url")
    private String afterImageUrl;
    @Column(name = "measured_carbon_save")
    private Double measuredCarbonSave;
    @Column(name = "note")
    private String note;
    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    public UpcycleSubmission() {}

    @PrePersist
    public void prePersist() {
        this.completedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getBeforeImageUrl() { return beforeImageUrl; }
    public void setBeforeImageUrl(String beforeImageUrl) { this.beforeImageUrl = beforeImageUrl; }
    public String getAfterImageUrl() { return afterImageUrl; }
    public void setAfterImageUrl(String afterImageUrl) { this.afterImageUrl = afterImageUrl; }
    public Double getMeasuredCarbonSave() { return measuredCarbonSave; }
    public void setMeasuredCarbonSave(Double measuredCarbonSave) { this.measuredCarbonSave = measuredCarbonSave; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
}