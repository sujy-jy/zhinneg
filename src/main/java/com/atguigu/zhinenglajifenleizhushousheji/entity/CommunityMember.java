package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 社区成员实体类
 * 用于管理用户与社区的关联关系及审核状态
 */
@Entity
@Table(name = "community_members")
public class CommunityMember {
    
    /**
     * 成员ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    /**
     * 社区ID
     */
    @Column(name = "community_id", nullable = false)
    private Long communityId;
    
    /**
     * 成员状态
     * 0-待审核, 1-已通过, 2-已拒绝
     */
    @Column(name = "status")
    private Integer status;
    
    /**
     * 申请时间
     */
    @Column(name = "apply_time")
    private LocalDateTime applyTime;
    
    /**
     * 申请备注
     */
    private String applyRemark;

    /**
     * 审核时间
     */
    @Column(name = "audit_time")
    private LocalDateTime auditTime;
    
    /**
     * 审核备注
     */
    @Column(name = "audit_remark")
    private String auditRemark;

    /**
     * 房间ID
     */
    private Long roomId;

    /**
     * 房间信息快照（楼栋-单元-房号）
     */
    private String roomInfo;

    /**
     * 紧急联系人
     */
    private String emergencyContact;

    /**
     * 紧急联系电话
     */
    private String emergencyPhone;

    /**
     * 入住时间
     */
    private LocalDateTime checkInDate;

    /**
     * 退房时间
     */
    private LocalDateTime checkOutDate;

    /**
     * 标签（逗号分隔）
     */
    private String tags;

    /**
     * 是否冻结
     */
    private Boolean isFrozen = false;
    
    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 状态常量
    public static final int STATUS_PENDING = 0;   // 待审核
    public static final int STATUS_APPROVED = 1;  // 已通过
    public static final int STATUS_REJECTED = 2;  // 已拒绝
    
    // 构造函数
    public CommunityMember() {
        this.status = STATUS_PENDING;
        this.applyTime = LocalDateTime.now();
        this.createdAt = LocalDateTime.now();
    }
    
    public CommunityMember(Long userId, Long communityId) {
        this();
        this.userId = userId;
        this.communityId = communityId;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public Long getCommunityId() {
        return communityId;
    }
    
    public void setCommunityId(Long communityId) {
        this.communityId = communityId;
    }
    
    public Integer getStatus() {
        return status;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
    
    public LocalDateTime getApplyTime() {
        return applyTime;
    }
    
    public void setApplyTime(LocalDateTime applyTime) {
        this.applyTime = applyTime;
    }

    public String getApplyRemark() {
        return applyRemark;
    }

    public void setApplyRemark(String applyRemark) {
        this.applyRemark = applyRemark;
    }

    public LocalDateTime getAuditTime() {
        return auditTime;
    }
    
    public void setAuditTime(LocalDateTime auditTime) {
        this.auditTime = auditTime;
    }
    
    public String getAuditRemark() {
        return auditRemark;
    }
    
    public void setAuditRemark(String auditRemark) {
        this.auditRemark = auditRemark;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public String getRoomInfo() {
        return roomInfo;
    }

    public void setRoomInfo(String roomInfo) {
        this.roomInfo = roomInfo;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public void setEmergencyContact(String emergencyContact) {
        this.emergencyContact = emergencyContact;
    }

    public String getEmergencyPhone() {
        return emergencyPhone;
    }

    public void setEmergencyPhone(String emergencyPhone) {
        this.emergencyPhone = emergencyPhone;
    }

    public LocalDateTime getCheckInDate() {
        return checkInDate;
    }

    public void setCheckInDate(LocalDateTime checkInDate) {
        this.checkInDate = checkInDate;
    }

    public LocalDateTime getCheckOutDate() {
        return checkOutDate;
    }

    public void setCheckOutDate(LocalDateTime checkOutDate) {
        this.checkOutDate = checkOutDate;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public Boolean getIsFrozen() {
        return isFrozen;
    }

    public void setIsFrozen(Boolean isFrozen) {
        this.isFrozen = isFrozen;
    }

    /**
     * 获取状态文本
     */
    public String getStatusText() {
        switch (status) {
            case STATUS_PENDING:
                return "待审核";
            case STATUS_APPROVED:
                return "已通过";
            case STATUS_REJECTED:
                return "已拒绝";
            default:
                return "未知";
        }
    }
    
    /**
     * 是否已通过审核
     */
    public boolean isApproved() {
        return status != null && status == STATUS_APPROVED;
    }
    
    /**
     * 是否待审核
     */
    public boolean isPending() {
        return status != null && status == STATUS_PENDING;
    }
    
    @Override
    public String toString() {
        return "CommunityMember{" +
                "id=" + id +
                ", userId=" + userId +
                ", communityId=" + communityId +
                ", status=" + status +
                ", applyTime=" + applyTime +
                ", auditTime=" + auditTime +
                ", auditRemark='" + auditRemark + '\'' +
                '}';
    }
}
