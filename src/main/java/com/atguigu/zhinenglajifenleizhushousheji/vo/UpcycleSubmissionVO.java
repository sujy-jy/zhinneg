package com.atguigu.zhinenglajifenleizhushousheji.vo;

import java.time.LocalDateTime;

public class UpcycleSubmissionVO {
    private Long id;
    private Long projectId;
    private Long userId;
    private Double measuredCarbonSave;
    private String beforeImageUrl;
    private String afterImageUrl;
    private String note;
    private LocalDateTime completedAt;
    private String projectTitle;
    private String projectCategory;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Double getMeasuredCarbonSave() { return measuredCarbonSave; }
    public void setMeasuredCarbonSave(Double measuredCarbonSave) { this.measuredCarbonSave = measuredCarbonSave; }
    public String getBeforeImageUrl() { return beforeImageUrl; }
    public void setBeforeImageUrl(String beforeImageUrl) { this.beforeImageUrl = beforeImageUrl; }
    public String getAfterImageUrl() { return afterImageUrl; }
    public void setAfterImageUrl(String afterImageUrl) { this.afterImageUrl = afterImageUrl; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }
    public String getProjectCategory() { return projectCategory; }
    public void setProjectCategory(String projectCategory) { this.projectCategory = projectCategory; }
}