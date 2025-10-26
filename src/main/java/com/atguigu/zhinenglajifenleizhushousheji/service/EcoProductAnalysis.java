package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.EcoProduct;

public class EcoProductAnalysis {
    private EcoProduct product; // 商品信息
    private Double additionalCarbonEmission; // 购买该商品新增碳排
    private String wasteCategory; // 垃圾分类属性
    private String disposalInstructions; // 包装垃圾处理建议
    private String recyclingInfo; // 回收信息
    private Double userTotalCarbonFootprint; // 用户历史总碳足迹
    
    // Constructors
    public EcoProductAnalysis() {}
    
    // Getters and Setters
    public EcoProduct getProduct() {
        return product;
    }
    
    public void setProduct(EcoProduct product) {
        this.product = product;
    }
    
    public Double getAdditionalCarbonEmission() {
        return additionalCarbonEmission;
    }
    
    public void setAdditionalCarbonEmission(Double additionalCarbonEmission) {
        this.additionalCarbonEmission = additionalCarbonEmission;
    }
    
    public String getWasteCategory() {
        return wasteCategory;
    }
    
    public void setWasteCategory(String wasteCategory) {
        this.wasteCategory = wasteCategory;
    }
    
    public String getDisposalInstructions() {
        return disposalInstructions;
    }
    
    public void setDisposalInstructions(String disposalInstructions) {
        this.disposalInstructions = disposalInstructions;
    }
    
    public String getRecyclingInfo() {
        return recyclingInfo;
    }
    
    public void setRecyclingInfo(String recyclingInfo) {
        this.recyclingInfo = recyclingInfo;
    }
    
    public Double getUserTotalCarbonFootprint() {
        return userTotalCarbonFootprint;
    }
    
    public void setUserTotalCarbonFootprint(Double userTotalCarbonFootprint) {
        this.userTotalCarbonFootprint = userTotalCarbonFootprint;
    }
    
    @Override
    public String toString() {
        return "EcoProductAnalysis{" +
                "product=" + product +
                ", additionalCarbonEmission=" + additionalCarbonEmission +
                ", wasteCategory='" + wasteCategory + '\'' +
                ", disposalInstructions='" + disposalInstructions + '\'' +
                ", recyclingInfo='" + recyclingInfo + '\'' +
                ", userTotalCarbonFootprint=" + userTotalCarbonFootprint +
                '}';
    }
}