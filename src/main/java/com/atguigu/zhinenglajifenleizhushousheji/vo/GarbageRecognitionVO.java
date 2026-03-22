package com.atguigu.zhinenglajifenleizhushousheji.vo;

import java.util.List;

public class GarbageRecognitionVO {
    private Boolean success;
    private String errorMsg;
    private String garbageName;
    private String category;
    private String description;
    private String processingMethod;
    private Double confidence;
    private Double carbonReductionCoefficient;
    private String unit;
    private Double recyclingValue;
    private String environmentalTip;
    private Integer degradationTime;
    private List<RecognitionResult> results;
    private Boolean fromCache = false;
    private Boolean categoryCorrected = false; // 分类是否被纠正
    private String originalCategory; // 原始分类（如果被纠正）
    
    // Constructors
    public GarbageRecognitionVO() {}
    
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
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getProcessingMethod() {
        return processingMethod;
    }
    
    public void setProcessingMethod(String processingMethod) {
        this.processingMethod = processingMethod;
    }
    
    public Double getConfidence() {
        return confidence;
    }
    
    public void setConfidence(Double confidence) {
        this.confidence = confidence;
    }
    
    public Double getCarbonReductionCoefficient() {
        return carbonReductionCoefficient;
    }
    
    public void setCarbonReductionCoefficient(Double carbonReductionCoefficient) {
        this.carbonReductionCoefficient = carbonReductionCoefficient;
    }
    
    public String getUnit() {
        return unit;
    }
    
    public void setUnit(String unit) {
        this.unit = unit;
    }
    
    public Double getRecyclingValue() {
        return recyclingValue;
    }
    
    public void setRecyclingValue(Double recyclingValue) {
        this.recyclingValue = recyclingValue;
    }
    
    public String getEnvironmentalTip() {
        return environmentalTip;
    }
    
    public void setEnvironmentalTip(String environmentalTip) {
        this.environmentalTip = environmentalTip;
    }
    
    public Integer getDegradationTime() {
        return degradationTime;
    }
    
    public void setDegradationTime(Integer degradationTime) {
        this.degradationTime = degradationTime;
    }
    
    public List<RecognitionResult> getResults() {
        return results;
    }
    
    public void setResults(List<RecognitionResult> results) {
        this.results = results;
    }
    
    public Boolean getFromCache() {
        return fromCache;
    }
    
    public void setFromCache(Boolean fromCache) {
        this.fromCache = fromCache;
    }
    
    public Boolean getCategoryCorrected() {
        return categoryCorrected;
    }
    
    public void setCategoryCorrected(Boolean categoryCorrected) {
        this.categoryCorrected = categoryCorrected;
    }
    
    public String getOriginalCategory() {
        return originalCategory;
    }
    
    public void setOriginalCategory(String originalCategory) {
        this.originalCategory = originalCategory;
    }
    
    @Override
    public String toString() {
        return "GarbageRecognitionVO{" +
                "success=" + success +
                ", errorMsg='" + errorMsg + '\'' +
                ", garbageName='" + garbageName + '\'' +
                ", category='" + category + '\'' +
                ", description='" + description + '\'' +
                ", processingMethod='" + processingMethod + '\'' +
                ", confidence=" + confidence +
                ", carbonReductionCoefficient=" + carbonReductionCoefficient +
                ", unit='" + unit + '\'' +
                ", recyclingValue=" + recyclingValue +
                ", environmentalTip='" + environmentalTip + '\'' +
                ", degradationTime=" + degradationTime +
                ", results=" + results +
                '}';
    }
    
    /**
     * 识别结果内部类
     */
    public static class RecognitionResult {
        private String name;         // 物品名称
        private String category;     // 分类
        private Double confidence;   // 置信度
        private String suggestion;   // 处理建议
        private String description;  // 描述（数据库补充）
        private String processingMethod; // 处理方式（数据库补充）
        private List<String> complexProcessingSteps; // 复杂垃圾处理步骤
        private String specialHandling; // 特殊垃圾处理规范
        private Double carbonReductionCoefficient; // 碳减排系数
        private String unit; // 单位
        private Double recyclingValue; // 回收价值
        private String environmentalTip; // 环保提示
        private Integer degradationTime;
        private Boolean categoryCorrected = false; // 分类是否被纠正
        private String originalCategory; // 原始分类（如果被纠正） // 降解时间
        
        // Constructors
        public RecognitionResult() {}
        
        public RecognitionResult(String name, String category, Double confidence, String suggestion) {
            this.name = name;
            this.category = category;
            this.confidence = confidence;
            this.suggestion = suggestion;
        }
        
        // Getters and Setters
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        public String getCategory() {
            return category;
        }
        
        public void setCategory(String category) {
            this.category = category;
        }
        
        public Double getConfidence() {
            return confidence;
        }
        
        public void setConfidence(Double confidence) {
            this.confidence = confidence;
        }
        
        public String getSuggestion() {
            return suggestion;
        }
        
        public void setSuggestion(String suggestion) {
            this.suggestion = suggestion;
        }
        
        public String getDescription() {
            return description;
        }
        
        public void setDescription(String description) {
            this.description = description;
        }
        
        public String getProcessingMethod() {
            return processingMethod;
        }
        
        public void setProcessingMethod(String processingMethod) {
            this.processingMethod = processingMethod;
        }
        
        public List<String> getComplexProcessingSteps() {
            return complexProcessingSteps;
        }
        
        public void setComplexProcessingSteps(List<String> complexProcessingSteps) {
            this.complexProcessingSteps = complexProcessingSteps;
        }
        
        public String getSpecialHandling() {
            return specialHandling;
        }
        
        public void setSpecialHandling(String specialHandling) {
            this.specialHandling = specialHandling;
        }
        
        public Double getCarbonReductionCoefficient() {
            return carbonReductionCoefficient;
        }
        
        public void setCarbonReductionCoefficient(Double carbonReductionCoefficient) {
            this.carbonReductionCoefficient = carbonReductionCoefficient;
        }
        
        public String getUnit() {
            return unit;
        }
        
        public void setUnit(String unit) {
            this.unit = unit;
        }
        
        public Double getRecyclingValue() {
            return recyclingValue;
        }
        
        public void setRecyclingValue(Double recyclingValue) {
            this.recyclingValue = recyclingValue;
        }
        
        public String getEnvironmentalTip() {
            return environmentalTip;
        }
        
        public void setEnvironmentalTip(String environmentalTip) {
            this.environmentalTip = environmentalTip;
        }
        
        public Integer getDegradationTime() {
            return degradationTime;
        }
        
        public void setDegradationTime(Integer degradationTime) {
            this.degradationTime = degradationTime;
        }
        
        public Boolean getCategoryCorrected() {
            return categoryCorrected;
        }
        
        public void setCategoryCorrected(Boolean categoryCorrected) {
            this.categoryCorrected = categoryCorrected;
        }
        
        public String getOriginalCategory() {
            return originalCategory;
        }
        
        public void setOriginalCategory(String originalCategory) {
            this.originalCategory = originalCategory;
        }
        
        @Override
        public String toString() {
            return "RecognitionResult{" +
                    "name='" + name + '\'' +
                    ", category='" + category + '\'' +
                    ", confidence=" + confidence +
                    ", suggestion='" + suggestion + '\'' +
                    ", description='" + description + '\'' +
                    ", processingMethod='" + processingMethod + '\'' +
                    ", complexProcessingSteps=" + complexProcessingSteps +
                    ", specialHandling='" + specialHandling + '\'' +
                    ", carbonReductionCoefficient=" + carbonReductionCoefficient +
                    ", unit='" + unit + '\'' +
                    ", recyclingValue=" + recyclingValue +
                    ", environmentalTip='" + environmentalTip + '\'' +
                    ", degradationTime=" + degradationTime +
                    '}';
        }
    }
}