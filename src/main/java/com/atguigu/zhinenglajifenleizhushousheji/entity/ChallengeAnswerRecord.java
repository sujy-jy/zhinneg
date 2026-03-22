package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 挑战赛答题记录实体类
 * 用于记录用户的答题情况
 */
@Entity
@Table(name = "challenge_answer_record")
public class ChallengeAnswerRecord {
    
    /**
     * 答题记录ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 挑战赛ID
     */
    @Column(name = "challenge_id", nullable = false)
    private Long challengeId;
    
    /**
     * 题目ID
     */
    @Column(name = "question_id", nullable = false)
    private Long questionId;
    
    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    /**
     * 用户答案
     */
    @Column(name = "user_answer")
    private String userAnswer;
    
    /**
     * 是否正确
     * 0-错误, 1-正确
     */
    @Column(name = "is_correct")
    private Integer isCorrect;
    
    /**
     * 获得积分
     */
    @Column(name = "earned_points")
    private Integer earnedPoints = 0;
    
    /**
     * 答题用时（秒）
     */
    @Column(name = "answer_time")
    private Integer answerTime;
    
    /**
     * 答题时间
     */
    @Column(name = "answered_at")
    private LocalDateTime answeredAt;
    
    /**
     * 默认构造函数
     */
    public ChallengeAnswerRecord() {
        this.answeredAt = LocalDateTime.now();
    }
    
    /**
     * 带参数的构造函数
     */
    public ChallengeAnswerRecord(Long challengeId, Long questionId, Long userId,
                                String userAnswer, Integer isCorrect, 
                                Integer earnedPoints, Integer answerTime) {
        this();
        this.challengeId = challengeId;
        this.questionId = questionId;
        this.userId = userId;
        this.userAnswer = userAnswer;
        this.isCorrect = isCorrect;
        this.earnedPoints = earnedPoints;
        this.answerTime = answerTime;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getChallengeId() {
        return challengeId;
    }
    
    public void setChallengeId(Long challengeId) {
        this.challengeId = challengeId;
    }
    
    public Long getQuestionId() {
        return questionId;
    }
    
    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getUserAnswer() {
        return userAnswer;
    }
    
    public void setUserAnswer(String userAnswer) {
        this.userAnswer = userAnswer;
    }
    
    public Integer getIsCorrect() {
        return isCorrect;
    }
    
    public void setIsCorrect(Integer isCorrect) {
        this.isCorrect = isCorrect;
    }
    
    public Integer getEarnedPoints() {
        return earnedPoints;
    }
    
    public void setEarnedPoints(Integer earnedPoints) {
        this.earnedPoints = earnedPoints;
    }
    
    public Integer getAnswerTime() {
        return answerTime;
    }
    
    public void setAnswerTime(Integer answerTime) {
        this.answerTime = answerTime;
    }
    
    public LocalDateTime getAnsweredAt() {
        return answeredAt;
    }
    
    public void setAnsweredAt(LocalDateTime answeredAt) {
        this.answeredAt = answeredAt;
    }
}
