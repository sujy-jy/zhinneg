package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_wrong_answer")
public class UserWrongAnswer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private String userId;
    
    @Column(name = "question_id", nullable = false)
    private Long questionId; // 错题ID
    
    @Column(name = "user_answer")
    private String userAnswer; // 用户答案
    
    @Column(name = "wrong_time")
    private LocalDateTime wrongTime; // 答错时间
    
    @Column(name = "wrong_count")
    private Integer wrongCount; // 答错次数
    
    // Constructors
    public UserWrongAnswer() {}
    
    public UserWrongAnswer(String userId, Long questionId, String userAnswer, 
                          LocalDateTime wrongTime, Integer wrongCount) {
        this.userId = userId;
        this.questionId = questionId;
        this.userAnswer = userAnswer;
        this.wrongTime = wrongTime;
        this.wrongCount = wrongCount;
    }
    
    // Getters and Setters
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
    
    public Long getQuestionId() {
        return questionId;
    }
    
    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }
    
    public String getUserAnswer() {
        return userAnswer;
    }
    
    public void setUserAnswer(String userAnswer) {
        this.userAnswer = userAnswer;
    }
    
    public LocalDateTime getWrongTime() {
        return wrongTime;
    }
    
    public void setWrongTime(LocalDateTime wrongTime) {
        this.wrongTime = wrongTime;
    }
    
    public Integer getWrongCount() {
        return wrongCount;
    }
    
    public void setWrongCount(Integer wrongCount) {
        this.wrongCount = wrongCount;
    }
    
    @Override
    public String toString() {
        return "UserWrongAnswer{" +
                "id=" + id +
                ", userId='" + userId + '\'' +
                ", questionId=" + questionId +
                ", userAnswer='" + userAnswer + '\'' +
                ", wrongTime=" + wrongTime +
                ", wrongCount=" + wrongCount +
                '}';
    }
}