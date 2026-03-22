package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 挑战赛参与实体类
 * 用于管理用户参与挑战赛的信息和成绩
 */
@Entity
@Table(name = "challenge_participant")
public class ChallengeParticipant {
    
    /**
     * 参与记录ID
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
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    /**
     * 社区ID（社区赛时必填）
     */
    @Column(name = "community_id")
    private Long communityId;
    
    /**
     * 总得分
     */
    @Column(name = "total_score")
    private Integer totalScore = 0;
    
    /**
     * 正确识别数
     */
    @Column(name = "correct_count")
    private Integer correctCount = 0;
    
    /**
     * 错误识别数
     */
    @Column(name = "wrong_count")
    private Integer wrongCount = 0;
    
    /**
     * 当前排名
     */
    @Column(name = "rank_position")
    private Integer rankPosition;
    
    /**
     * 参与时间
     */
    @Column(name = "joined_at")
    private LocalDateTime joinedAt;
    
    /**
     * 最后更新时间
     */
    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;
    
    /**
     * 默认构造函数
     */
    public ChallengeParticipant() {
        this.joinedAt = LocalDateTime.now();
        this.lastUpdated = LocalDateTime.now();
    }
    
    /**
     * 带参数的构造函数
     */
    public ChallengeParticipant(Long challengeId, Long userId, Long communityId) {
        this();
        this.challengeId = challengeId;
        this.userId = userId;
        this.communityId = communityId;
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
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public Long getCommunityId() {
        return communityId;
    }
    
    public void setCommunityId(Long communityId) {
        this.communityId = communityId;
    }
    
    public Integer getTotalScore() {
        return totalScore;
    }
    
    public void setTotalScore(Integer totalScore) {
        this.totalScore = totalScore;
    }
    
    public Integer getCorrectCount() {
        return correctCount;
    }
    
    public void setCorrectCount(Integer correctCount) {
        this.correctCount = correctCount;
    }
    
    public Integer getWrongCount() {
        return wrongCount;
    }
    
    public void setWrongCount(Integer wrongCount) {
        this.wrongCount = wrongCount;
    }
    
    public Integer getRankPosition() {
        return rankPosition;
    }
    
    public void setRankPosition(Integer rankPosition) {
        this.rankPosition = rankPosition;
    }
    
    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }
    
    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
    
    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }
    
    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
