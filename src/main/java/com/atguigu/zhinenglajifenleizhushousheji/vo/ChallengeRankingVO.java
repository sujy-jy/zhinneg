package com.atguigu.zhinenglajifenleizhushousheji.vo;

/**
 * 挑战赛排名VO
 * 用于展示挑战赛排名信息
 */
public class ChallengeRankingVO {
    
    private Long id;
    private String name;
    private String communityName;
    private Integer participantCount;
    private Integer totalScore;
    private Integer correctCount;
    private Integer wrongCount;
    private Integer rankPosition;
    private Double accuracyRate;
    
    /**
     * 默认构造函数
     */
    public ChallengeRankingVO() {
    }
    
    /**
     * 个人排名构造函数
     */
    public ChallengeRankingVO(Long id, String name, String communityName, Integer totalScore,
                             Integer correctCount, Integer wrongCount, Integer rankPosition) {
        this.id = id;
        this.name = name;
        this.communityName = communityName;
        this.totalScore = totalScore;
        this.correctCount = correctCount;
        this.wrongCount = wrongCount;
        this.rankPosition = rankPosition;
        calculateAccuracyRate();
    }
    
    /**
     * 社区排名构造函数
     */
    public ChallengeRankingVO(Long id, String name, Long participantCount, Long totalScore,
                             Long correctCount, Long wrongCount, Integer rankPosition) {
        this.id = id;
        this.name = name;
        this.participantCount = participantCount != null ? participantCount.intValue() : 0;
        this.totalScore = totalScore != null ? totalScore.intValue() : 0;
        this.correctCount = correctCount != null ? correctCount.intValue() : 0;
        this.wrongCount = wrongCount != null ? wrongCount.intValue() : 0;
        this.rankPosition = rankPosition;
        calculateAccuracyRate();
    }
    
    /**
     * 计算正确率
     */
    private void calculateAccuracyRate() {
        int total = (correctCount != null ? correctCount : 0) + (wrongCount != null ? wrongCount : 0);
        if (total > 0) {
            this.accuracyRate = (double) correctCount / total * 100;
        } else {
            this.accuracyRate = 0.0;
        }
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getCommunityName() {
        return communityName;
    }
    
    public void setCommunityName(String communityName) {
        this.communityName = communityName;
    }
    
    public Integer getParticipantCount() {
        return participantCount;
    }
    
    public void setParticipantCount(Integer participantCount) {
        this.participantCount = participantCount;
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
    
    public Double getAccuracyRate() {
        return accuracyRate;
    }
    
    public void setAccuracyRate(Double accuracyRate) {
        this.accuracyRate = accuracyRate;
    }
}
