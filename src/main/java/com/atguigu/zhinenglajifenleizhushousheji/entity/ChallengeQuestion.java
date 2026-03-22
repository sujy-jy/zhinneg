package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 挑战赛题目实体类
 * 用于管理挑战赛的题目信息
 */
@Entity
@Table(name = "challenge_question")
public class ChallengeQuestion {
    
    /**
     * 题目ID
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
     * 题目类型
     * 0-选择题, 1-图片识别, 2-判断题
     */
    @Column(name = "question_type", nullable = false)
    private Integer questionType = 0;
    
    /**
     * 题目内容
     */
    @Column(name = "question_text", columnDefinition = "TEXT")
    private String questionText;
    
    /**
     * 选项（JSON格式，选择题时使用）
     */
    @Column(name = "options", columnDefinition = "JSON")
    private String options;
    
    /**
     * 正确答案
     */
    @Column(name = "correct_answer", nullable = false)
    private String correctAnswer;
    
    /**
     * 题目图片URL（图片题时使用）
     */
    @Column(name = "image_url")
    private String imageUrl;
    
    /**
     * 分值
     */
    @Column(name = "points")
    private Integer points = 10;
    
    /**
     * 难度
     * 1-简单, 2-中等, 3-困难
     */
    @Column(name = "difficulty")
    private Integer difficulty = 1;
    
    /**
     * 题目顺序
     */
    @Column(name = "sort_order")
    private Integer sortOrder = 0;
    
    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    /**
     * 默认构造函数
     */
    public ChallengeQuestion() {
        this.createdAt = LocalDateTime.now();
    }
    
    /**
     * 带参数的构造函数
     */
    public ChallengeQuestion(Long challengeId, Integer questionType, String questionText,
                            String options, String correctAnswer, Integer points, 
                            Integer difficulty, Integer sortOrder) {
        this();
        this.challengeId = challengeId;
        this.questionType = questionType;
        this.questionText = questionText;
        this.options = options;
        this.correctAnswer = correctAnswer;
        this.points = points;
        this.difficulty = difficulty;
        this.sortOrder = sortOrder;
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
    
    public Integer getQuestionType() {
        return questionType;
    }
    
    public void setQuestionType(Integer questionType) {
        this.questionType = questionType;
    }
    
    public String getQuestionText() {
        return questionText;
    }
    
    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }
    
    public String getOptions() {
        return options;
    }
    
    public void setOptions(String options) {
        this.options = options;
    }
    
    public String getCorrectAnswer() {
        return correctAnswer;
    }
    
    public void setCorrectAnswer(String correctAnswer) {
        this.correctAnswer = correctAnswer;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    public Integer getPoints() {
        return points;
    }
    
    public void setPoints(Integer points) {
        this.points = points;
    }
    
    public Integer getDifficulty() {
        return difficulty;
    }
    
    public void setDifficulty(Integer difficulty) {
        this.difficulty = difficulty;
    }
    
    public Integer getSortOrder() {
        return sortOrder;
    }
    
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
