package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "system_setting", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"communityId", "configKey"})
})
public class SystemSetting {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long communityId; // 归属社区，0表示全局

    @Column(nullable = false)
    private String configKey; // 配置键

    @Column(columnDefinition = "TEXT")
    private String configValue; // 配置值

    private String description; // 描述

    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
