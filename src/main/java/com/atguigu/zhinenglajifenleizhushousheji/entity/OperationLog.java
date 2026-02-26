package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "operation_log")
public class OperationLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId; // 操作人ID
    private String username; // 操作人姓名
    
    private Long communityId; // 所属社区

    private String module; // 模块
    private String operation; // 操作类型
    
    @Column(columnDefinition = "TEXT")
    private String content; // 操作详情（旧值->新值）

    private String ipAddress;
    
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }
}
