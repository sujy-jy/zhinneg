package com.atguigu.zhinenglajifenleizhushousheji.vo;

import java.util.List;
import java.util.Map;

public class CarbonFootprintVO {
    private Boolean success;
    private String errorMsg;
    private Double totalCarbonReduction; // 总碳减排量
    private Double todayCarbonReduction; // 今日碳减排量
    private Double weekCarbonReduction;  // 本周碳减排量
    private Double monthCarbonReduction; // 本月碳减排量
    private Double treesEquivalent;      // 相当于种树数量
    private List<CarbonRecord> recentRecords; // 最近记录
    private List<DailyCarbonData> dailyCarbonData; // 日碳减排数据
    private Map<String, Map<String, Integer>> garbageFrequencyStats; // 垃圾投放频次统计
    private Double comparison; // 与行业平均水平对比
    private String familyName; // 家庭名称
    private Double familyTotalCarbonReduction; // 家庭总碳减排量
    private Double familyTreesEquivalent; // 家庭相当于种树数量
    private List<Suggestion> suggestions; // 垃圾溯源建议
    
    // Constructors
    public CarbonFootprintVO() {}
    
    // Getters and Setters
    public Boolean getSuccess() {
        return success;
    }
    
    public void setSuccess(Boolean success) {
        this.success = success;
    }
    
    public String getErrorMsg() {
        return errorMsg;
    }
    
    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }
    
    public Double getTotalCarbonReduction() {
        return totalCarbonReduction;
    }
    
    public void setTotalCarbonReduction(Double totalCarbonReduction) {
        this.totalCarbonReduction = totalCarbonReduction;
    }
    
    public Double getTodayCarbonReduction() {
        return todayCarbonReduction;
    }
    
    public void setTodayCarbonReduction(Double todayCarbonReduction) {
        this.todayCarbonReduction = todayCarbonReduction;
    }
    
    public Double getWeekCarbonReduction() {
        return weekCarbonReduction;
    }
    
    public void setWeekCarbonReduction(Double weekCarbonReduction) {
        this.weekCarbonReduction = weekCarbonReduction;
    }
    
    public Double getMonthCarbonReduction() {
        return monthCarbonReduction;
    }
    
    public void setMonthCarbonReduction(Double monthCarbonReduction) {
        this.monthCarbonReduction = monthCarbonReduction;
    }
    
    public Double getTreesEquivalent() {
        return treesEquivalent;
    }
    
    public void setTreesEquivalent(Double treesEquivalent) {
        this.treesEquivalent = treesEquivalent;
    }
    
    public List<CarbonRecord> getRecentRecords() {
        return recentRecords;
    }
    
    public void setRecentRecords(List<CarbonRecord> recentRecords) {
        this.recentRecords = recentRecords;
    }
    
    public List<DailyCarbonData> getDailyCarbonData() {
        return dailyCarbonData;
    }
    
    public void setDailyCarbonData(List<DailyCarbonData> dailyCarbonData) {
        this.dailyCarbonData = dailyCarbonData;
    }
    
    public Map<String, Map<String, Integer>> getGarbageFrequencyStats() {
        return garbageFrequencyStats;
    }
    
    public void setGarbageFrequencyStats(Map<String, Map<String, Integer>> garbageFrequencyStats) {
        this.garbageFrequencyStats = garbageFrequencyStats;
    }
    
    public Double getComparison() {
        return comparison;
    }
    
    public void setComparison(Double comparison) {
        this.comparison = comparison;
    }
    
    public String getFamilyName() {
        return familyName;
    }
    
    public void setFamilyName(String familyName) {
        this.familyName = familyName;
    }
    
    public Double getFamilyTotalCarbonReduction() {
        return familyTotalCarbonReduction;
    }
    
    public void setFamilyTotalCarbonReduction(Double familyTotalCarbonReduction) {
        this.familyTotalCarbonReduction = familyTotalCarbonReduction;
    }
    
    public Double getFamilyTreesEquivalent() {
        return familyTreesEquivalent;
    }
    
    public void setFamilyTreesEquivalent(Double familyTreesEquivalent) {
        this.familyTreesEquivalent = familyTreesEquivalent;
    }
    
    public List<Suggestion> getSuggestions() {
        return suggestions;
    }
    
    public void setSuggestions(List<Suggestion> suggestions) {
        this.suggestions = suggestions;
    }
    
    @Override
    public String toString() {
        return "CarbonFootprintVO{" +
                "success=" + success +
                ", errorMsg='" + errorMsg + '\'' +
                ", totalCarbonReduction=" + totalCarbonReduction +
                ", todayCarbonReduction=" + todayCarbonReduction +
                ", weekCarbonReduction=" + weekCarbonReduction +
                ", monthCarbonReduction=" + monthCarbonReduction +
                ", treesEquivalent=" + treesEquivalent +
                ", recentRecords=" + recentRecords +
                ", dailyCarbonData=" + dailyCarbonData +
                ", garbageFrequencyStats=" + garbageFrequencyStats +
                ", comparison=" + comparison +
                ", familyName='" + familyName + '\'' +
                ", familyTotalCarbonReduction=" + familyTotalCarbonReduction +
                ", familyTreesEquivalent=" + familyTreesEquivalent +
                ", suggestions=" + suggestions +
                '}';
    }
    
    /**
     * 碳记录内部类
     */
    public static class CarbonRecord {
        private String garbageName;
        private String category;
        private Double weight;
        private Double carbonReduction;
        private String method;
        
        public CarbonRecord() {}
        
        public CarbonRecord(String garbageName, String category, Double weight, Double carbonReduction, String method) {
            this.garbageName = garbageName;
            this.category = category;
            this.weight = weight;
            this.carbonReduction = carbonReduction;
            this.method = method;
        }
        
        public String getGarbageName() {
            return garbageName;
        }
        
        public void setGarbageName(String garbageName) {
            this.garbageName = garbageName;
        }
        
        public String getCategory() {
            return category;
        }
        
        public void setCategory(String category) {
            this.category = category;
        }
        
        public Double getWeight() {
            return weight;
        }
        
        public void setWeight(Double weight) {
            this.weight = weight;
        }
        
        public Double getCarbonReduction() {
            return carbonReduction;
        }
        
        public void setCarbonReduction(Double carbonReduction) {
            this.carbonReduction = carbonReduction;
        }
        
        public String getMethod() {
            return method;
        }
        
        public void setMethod(String method) {
            this.method = method;
        }
        
        @Override
        public String toString() {
            return "CarbonRecord{" +
                    "garbageName='" + garbageName + '\'' +
                    ", category='" + category + '\'' +
                    ", weight=" + weight +
                    ", carbonReduction=" + carbonReduction +
                    ", method='" + method + '\'' +
                    '}';
        }
    }
    
    /**
     * 建议内部类
     */
    public static class Suggestion {
        private String garbageName; // 垃圾名称
        private int count; // 投放次数
        private double carbonReduction; // 碳减排量
        private String recommendation; // 推荐方案
        private double potentialReduction; // 潜在减排量
        
        public Suggestion() {}
        
        public Suggestion(String garbageName, int count, double carbonReduction, 
                         String recommendation, double potentialReduction) {
            this.garbageName = garbageName;
            this.count = count;
            this.carbonReduction = carbonReduction;
            this.recommendation = recommendation;
            this.potentialReduction = potentialReduction;
        }
        
        public String getGarbageName() {
            return garbageName;
        }
        
        public void setGarbageName(String garbageName) {
            this.garbageName = garbageName;
        }
        
        public int getCount() {
            return count;
        }
        
        public void setCount(int count) {
            this.count = count;
        }
        
        public double getCarbonReduction() {
            return carbonReduction;
        }
        
        public void setCarbonReduction(double carbonReduction) {
            this.carbonReduction = carbonReduction;
        }
        
        public String getRecommendation() {
            return recommendation;
        }
        
        public void setRecommendation(String recommendation) {
            this.recommendation = recommendation;
        }
        
        public double getPotentialReduction() {
            return potentialReduction;
        }
        
        public void setPotentialReduction(double potentialReduction) {
            this.potentialReduction = potentialReduction;
        }
        
        @Override
        public String toString() {
            return "Suggestion{" +
                    "garbageName='" + garbageName + '\'' +
                    ", count=" + count +
                    ", carbonReduction=" + carbonReduction +
                    ", recommendation='" + recommendation + '\'' +
                    ", potentialReduction=" + potentialReduction +
                    '}';
        }
    }
    
    /**
     * 日碳减排数据内部类
     */
    public static class DailyCarbonData {
        private String date;
        private Double carbonReduction;
        
        public DailyCarbonData() {}
        
        public DailyCarbonData(String date, Double carbonReduction) {
            this.date = date;
            this.carbonReduction = carbonReduction;
        }
        
        public String getDate() {
            return date;
        }
        
        public void setDate(String date) {
            this.date = date;
        }
        
        public Double getCarbonReduction() {
            return carbonReduction;
        }
        
        public void setCarbonReduction(Double carbonReduction) {
            this.carbonReduction = carbonReduction;
        }
        
        @Override
        public String toString() {
            return "DailyCarbonData{" +
                    "date='" + date + '\'' +
                    ", carbonReduction=" + carbonReduction +
                    '}';
        }
    }
}