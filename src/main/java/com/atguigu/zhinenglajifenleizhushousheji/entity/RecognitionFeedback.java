package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 识别反馈实体类
 * 用于存储用户对AI识别结果的反馈，实现历史学习机制
 */
@Entity
@Table(name = "recognition_feedback", indexes = {
    @Index(name = "idx_user_id", columnList = "userId"),
    @Index(name = "idx_garbage_name", columnList = "garbageName"),
    @Index(name = "idx_create_time", columnList = "createTime"),
    @Index(name = "idx_is_correct", columnList = "isCorrect")
})
public class RecognitionFeedback {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private String userId;
    
    @Column(name = "record_id")
    private Long recordId;
    
    @Column(name = "garbage_name", nullable = false, length = 100)
    private String garbageName;
    
    @Column(name = "ai_category", nullable = false, length = 50)
    private String aiCategory;
    
    @Column(name = "is_correct", nullable = false)
    private Boolean isCorrect;
    
    @Column(name = "correct_category", length = 50)
    private String correctCategory;
    
    @Column(name = "feedback_type", length = 20)
    private String feedbackType;
    
    @Column(name = "comment", length = 500)
    private String comment;
    
    @Column(name = "image_hash", length = 64)
    private String imageHash;
    
    @Column(name = "confidence")
    private Double confidence;
    
    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime;
    
    @Column(name = "processed")
    private Boolean processed;
    
    @Column(name = "process_time")
    private LocalDateTime processTime;
    
    // 构造方法
    public RecognitionFeedback() {
        this.createTime = LocalDateTime.now();
        this.processed = false;
    }
    
    public RecognitionFeedback(String userId, String garbageName, String aiCategory, Boolean isCorrect) {
        this();
        this.userId = userId;
        this.garbageName = garbageName;
        this.aiCategory = aiCategory;
        this.isCorrect = isCorrect;
    }
    
    // Getter和Setter方法
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public Long getRecordId() {
        return recordId;
    }
    
    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }
    
    public String getGarbageName() {
        return garbageName;
    }
    
    public void setGarbageName(String garbageName) {
        this.garbageName = garbageName;
    }
    
    public String getAiCategory() {
        return aiCategory;
    }
    
    public void setAiCategory(String aiCategory) {
        this.aiCategory = aiCategory;
    }
    
    public Boolean getIsCorrect() {
        return isCorrect;
    }
    
    public void setIsCorrect(Boolean isCorrect) {
        this.isCorrect = isCorrect;
    }
    
    public String getCorrectCategory() {
        return correctCategory;
    }
    
    public void setCorrectCategory(String correctCategory) {
        this.correctCategory = correctCategory;
    }
    
    public String getFeedbackType() {
        return feedbackType;
    }
    
    public void setFeedbackType(String feedbackType) {
        this.feedbackType = feedbackType;
    }
    
    public String getComment() {
        return comment;
    }
    
    public void setComment(String comment) {
        this.comment = comment;
    }
    
    public String getImageHash() {
        return imageHash;
    }
    
    public void setImageHash(String imageHash) {
        this.imageHash = imageHash;
    }
    
    public Double getConfidence() {
        return confidence;
    }
    
    public void setConfidence(Double confidence) {
        this.confidence = confidence;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    public Boolean getProcessed() {
        return processed;
    }
    
    public void setProcessed(Boolean processed) {
        this.processed = processed;
    }
    
    public LocalDateTime getProcessTime() {
        return processTime;
    }
    
    public void setProcessTime(LocalDateTime processTime) {
        this.processTime = processTime;
    }
    
    @Override
    public String toString() {
        return "RecognitionFeedback{" +
                "id=" + id +
                ", userId='" + userId + '\'' +
                ", garbageName='" + garbageName + '\'' +
                ", aiCategory='" + aiCategory + '\'' +
                ", isCorrect=" + isCorrect +
                ", correctCategory='" + correctCategory + '\'' +
                ", createTime=" + createTime +
                ", processed=" + processed +
                '}';
    }
}
