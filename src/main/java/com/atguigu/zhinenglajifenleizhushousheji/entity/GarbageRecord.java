package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "garbage_record")
public class GarbageRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 用户ID
     */
    @Column(name = "user_id")
    private String userId;
    
    /**
     * 垃圾名称
     */
    @Column(name = "garbage_name")
    private String garbageName;
    
    /**
     * 垃圾分类
     */
    @Column(name = "category")
    private String category;
    
    /**
     * 识别方式 (image/speech/text)
     */
    @Column(name = "recognition_type")
    private String recognitionType;
    
    /**
     * 置信度
     */
    @Column(name = "confidence")
    private Double confidence;
    
    /**
     * 创建时间
     */
    @Column(name = "create_time")
    private LocalDateTime createTime;
    
    /**
     * 备注
     */
    @Column(name = "remark")
    private String remark;
}