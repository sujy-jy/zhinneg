package com.atguigu.zhinenglajifenleizhushousheji.vo;

/**
 * 权益兑换结果VO
 * 用于返回兑换操作的结果
 */
public class RewardExchangeResultVO {

    private Boolean success; // 是否成功
    private String message; // 结果消息

    // 成功时的信息
    private Long exchangeId; // 兑换记录ID
    private String rewardName; // 商品名称
    private Integer consumedPoints; // 消耗的积分
    private Integer remainingPoints; // 剩余积分

    // 失败时的信息
    private Integer requiredLevel; // 所需等级
    private Integer currentLevel; // 当前等级
    private Integer requiredPoints; // 所需积分
    private Integer availablePoints; // 可用积分

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Long getExchangeId() {
        return exchangeId;
    }

    public void setExchangeId(Long exchangeId) {
        this.exchangeId = exchangeId;
    }

    public String getRewardName() {
        return rewardName;
    }

    public void setRewardName(String rewardName) {
        this.rewardName = rewardName;
    }

    public Integer getConsumedPoints() {
        return consumedPoints;
    }

    public void setConsumedPoints(Integer consumedPoints) {
        this.consumedPoints = consumedPoints;
    }

    public Integer getRemainingPoints() {
        return remainingPoints;
    }

    public void setRemainingPoints(Integer remainingPoints) {
        this.remainingPoints = remainingPoints;
    }

    public Integer getRequiredLevel() {
        return requiredLevel;
    }

    public void setRequiredLevel(Integer requiredLevel) {
        this.requiredLevel = requiredLevel;
    }

    public Integer getCurrentLevel() {
        return currentLevel;
    }

    public void setCurrentLevel(Integer currentLevel) {
        this.currentLevel = currentLevel;
    }

    public Integer getRequiredPoints() {
        return requiredPoints;
    }

    public void setRequiredPoints(Integer requiredPoints) {
        this.requiredPoints = requiredPoints;
    }

    public Integer getAvailablePoints() {
        return availablePoints;
    }

    public void setAvailablePoints(Integer availablePoints) {
        this.availablePoints = availablePoints;
    }
}
