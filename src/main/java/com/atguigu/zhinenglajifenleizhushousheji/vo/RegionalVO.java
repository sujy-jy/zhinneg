package com.atguigu.zhinenglajifenleizhushousheji.vo;

import com.atguigu.zhinenglajifenleizhushousheji.entity.DisposalPoint;

import java.util.List;

public class RegionalVO {
    private Boolean success;
    private String errorMsg;
    private String regionName;
    private String classificationRule;
    private List<DisposalPoint> disposalPoints;
    private List<AppointmentVO> appointments;
    
    // Constructors
    public RegionalVO() {}
    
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
    
    public String getRegionName() {
        return regionName;
    }
    
    public void setRegionName(String regionName) {
        this.regionName = regionName;
    }
    
    public String getClassificationRule() {
        return classificationRule;
    }
    
    public void setClassificationRule(String classificationRule) {
        this.classificationRule = classificationRule;
    }
    
    public List<DisposalPoint> getDisposalPoints() {
        return disposalPoints;
    }
    
    public void setDisposalPoints(List<DisposalPoint> disposalPoints) {
        this.disposalPoints = disposalPoints;
    }
    
    public List<AppointmentVO> getAppointments() {
        return appointments;
    }
    
    public void setAppointments(List<AppointmentVO> appointments) {
        this.appointments = appointments;
    }
}