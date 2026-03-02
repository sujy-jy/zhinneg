package com.atguigu.zhinenglajifenleizhushousheji.vo;

import com.atguigu.zhinenglajifenleizhushousheji.entity.CommunityStats;

import java.util.List;

public class CommunityVO {
    private Boolean success;
    private String errorMsg;
    private Long id;
    private String communityName;
    private String address;
    private String contactInfo;
    private String managerName;
    private String managerPhone;
    private Integer maxHouseholds;
    private String status;
    private List<CommunityStats> communityStats;
    private CommunityStats currentMonthStats;
    
    // Constructors
    public CommunityVO() {}
    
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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
    
    public String getCommunityName() {
        return communityName;
    }
    
    public void setCommunityName(String communityName) {
        this.communityName = communityName;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getContactInfo() {
        return contactInfo;
    }
    
    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }
    
    public String getManagerName() {
        return managerName;
    }

    public void setManagerName(String managerName) {
        this.managerName = managerName;
    }

    public String getManagerPhone() {
        return managerPhone;
    }

    public void setManagerPhone(String managerPhone) {
        this.managerPhone = managerPhone;
    }

    public Integer getMaxHouseholds() {
        return maxHouseholds;
    }

    public void setMaxHouseholds(Integer maxHouseholds) {
        this.maxHouseholds = maxHouseholds;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<CommunityStats> getCommunityStats() {
        return communityStats;
    }
    
    public void setCommunityStats(List<CommunityStats> communityStats) {
        this.communityStats = communityStats;
    }
    
    public CommunityStats getCurrentMonthStats() {
        return currentMonthStats;
    }
    
    public void setCurrentMonthStats(CommunityStats currentMonthStats) {
        this.currentMonthStats = currentMonthStats;
    }
}