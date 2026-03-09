package com.atguigu.zhinenglajifenleizhushousheji.vo;

import java.util.List;

/**
 * 等级信息VO
 * 用于返回用户的等级详情
 */
public class LevelInfoVO {

    private Integer currentLevel; // 当前等级
    private String levelName; // 等级名称
    private String levelIcon; // 等级图标
    private String levelColor; // 等级颜色
    private Integer totalPoints; // 累计积分
    private Integer availablePoints; // 可用积分
    private Integer consumedPoints; // 已消耗积分
    private Double pointsBonusRate; // 积分加成比例
    private List<String> benefits; // 等级权益列表

    private Integer nextLevel; // 下一等级
    private String nextLevelName; // 下一等级名称
    private Integer pointsToNextLevel; // 距离下一等级所需积分
    private Integer progressPercentage; // 当前等级进度百分比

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

    public String getLevelIcon() {
        return levelIcon;
    }

    public void setLevelIcon(String levelIcon) {
        this.levelIcon = levelIcon;
    }

    public String getLevelColor() {
        return levelColor;
    }

    public void setLevelColor(String levelColor) {
        this.levelColor = levelColor;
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

    public Double getPointsBonusRate() {
        return pointsBonusRate;
    }

    public void setPointsBonusRate(Double pointsBonusRate) {
        this.pointsBonusRate = pointsBonusRate;
    }

    public List<String> getBenefits() {
        return benefits;
    }

    public void setBenefits(List<String> benefits) {
        this.benefits = benefits;
    }

    public Integer getNextLevel() {
        return nextLevel;
    }

    public void setNextLevel(Integer nextLevel) {
        this.nextLevel = nextLevel;
    }

    public String getNextLevelName() {
        return nextLevelName;
    }

    public void setNextLevelName(String nextLevelName) {
        this.nextLevelName = nextLevelName;
    }

    public Integer getPointsToNextLevel() {
        return pointsToNextLevel;
    }

    public void setPointsToNextLevel(Integer pointsToNextLevel) {
        this.pointsToNextLevel = pointsToNextLevel;
    }

    public Integer getProgressPercentage() {
        return progressPercentage;
    }

    public void setProgressPercentage(Integer progressPercentage) {
        this.progressPercentage = progressPercentage;
    }
}
