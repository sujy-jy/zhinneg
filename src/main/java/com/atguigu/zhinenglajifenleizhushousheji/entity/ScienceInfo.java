package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "science_info")
public class ScienceInfo {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 标题
     */
    @Column(name = "title")
    private String title;
    
    /**
     * 内容
     */
    @Column(name = "content", length = 5000)
    private String content;
    
    /**
     * 垃圾分类
     */
    @Column(name = "category")
    private String category;
    
    /**
     * 地区
     */
    @Column(name = "region")
    private String region;
    
    /**
     * 发布时间
     */
    @Column(name = "publish_time")
    private LocalDateTime publishTime;
    
    /**
     * 是否已读
     */
    @Column(name = "is_read")
    private Boolean isRead = false;
    
    @Column(name = "cover_image_url")
    private String coverImageUrl;
    
    @Column(name = "source")
    private String source;
    
    @Column(name = "tags")
    private String tags;
    
    @Column(name = "views")
    private Integer views = 0;
    
    @Column(name = "likes")
    private Integer likes = 0;
}