package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "garbage_info")
public class GarbageInfo {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 垃圾名称
     */
    @Column(name = "name")
    private String name;
    
    /**
     * 垃圾分类
     */
    @Column(name = "category")
    private String category;
    
    /**
     * 详细描述
     */
    @Column(name = "description", length = 1000)
    private String description;
    
    /**
     * 处理方式
     */
    @Column(name = "processing_method", length = 1000)
    private String processingMethod;
    
    /**
     * 相似物品（用于模糊查询）
     */
    @Column(name = "similar_items", length = 1000)
    private String similarItems;
}