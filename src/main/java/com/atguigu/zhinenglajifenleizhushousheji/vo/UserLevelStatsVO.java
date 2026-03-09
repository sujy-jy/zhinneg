package com.atguigu.zhinenglajifenleizhushousheji.vo;

/**
 * 用户等级统计VO
 * 用于返回用户的等级统计数据
 */
public class UserLevelStatsVO {

    private Long userId; // 用户ID
    private Integer currentLevel; // 当前等级
    private String levelName; // 等级名称
    private Integer totalPoints; // 累计积分
    private Integer availablePoints; // 可用积分
    private Integer consumedPoints; // 已消耗积分
    private Long rank; // 等级排名
    private Integer monthlyEarnedPoints; // 本月获得积分
    private Integer monthlyConsumedPoints; // 本月消耗积分

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getCurrentLevel() {
        return currentLevel;
    }

    public void setCurrentLevel(Integer currentLevel) {
        this.currentLevel = currentLevel;
    }

    public String getLevelName() {
        return levelName;
    }

    public void setLevelName(String levelName) {
        this.levelName = levelName;
    }

    public Integer getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(Integer totalPoints) {
        this.totalPoints = totalPoints;
    }

    public Integer getAvailablePoints() {
        return availablePoints;
    }

    public void setAvailablePoints(Integer availablePoints) {
        this.availablePoints = availablePoints;
    }

    public Integer getConsumedPoints() {
        return consumedPoints;
    }

    public void setConsumedPoints(Integer consumedPoints) {
        this.consumedPoints = consumedPoints;
    }

    public Long getRank() {
        return rank;
    }

    public void setRank(Long rank) {
        this.rank = rank;
    }

    public Integer getMonthlyEarnedPoints() {
        return monthlyEarnedPoints;
    }

    public void setMonthlyEarnedPoints(Integer monthlyEarnedPoints) {
        this.monthlyEarnedPoints = monthlyEarnedPoints;
    }

    public Integer getMonthlyConsumedPoints() {
        return monthlyConsumedPoints;
    }

    public void setMonthlyConsumedPoints(Integer monthlyConsumedPoints) {
        this.monthlyConsumedPoints = monthlyConsumedPoints;
    }
}
