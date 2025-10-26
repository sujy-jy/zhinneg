package com.atguigu.zhinenglajifenleizhushousheji.vo;

public class GreenConsumptionRankingVO {
    private Long userId;
    private Integer totalPoints;
    private Double totalCarbonReduction;
    
    // Constructors
    public GreenConsumptionRankingVO() {}
    
    public GreenConsumptionRankingVO(Long userId, Integer totalPoints, Double totalCarbonReduction) {
        this.userId = userId;
        this.totalPoints = totalPoints;
        this.totalCarbonReduction = totalCarbonReduction;
    }
    
    // Getters and Setters
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public Integer getTotalPoints() {
        return totalPoints;
    }
    
    public void setTotalPoints(Integer totalPoints) {
        this.totalPoints = totalPoints;
    }
    
    public Double getTotalCarbonReduction() {
        return totalCarbonReduction;
    }
    
    public void setTotalCarbonReduction(Double totalCarbonReduction) {
        this.totalCarbonReduction = totalCarbonReduction;
    }
    
    @Override
    public String toString() {
        return "GreenConsumptionRankingVO{" +
                "userId=" + userId +
                ", totalPoints=" + totalPoints +
                ", totalCarbonReduction=" + totalCarbonReduction +
                '}';
    }
}