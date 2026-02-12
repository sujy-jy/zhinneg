-- 创建社区成员表
CREATE TABLE IF NOT EXISTS community_members (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '成员ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    community_id BIGINT NOT NULL COMMENT '社区ID',
    status INT DEFAULT 0 COMMENT '状态: 0-待审核, 1-已通过, 2-已拒绝',
    apply_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    audit_time DATETIME NULL COMMENT '审核时间',
    audit_remark VARCHAR(255) NULL COMMENT '审核备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_user_community (user_id, community_id),
    INDEX idx_community_status (community_id, status),
    INDEX idx_apply_time (apply_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='社区成员表';

-- 迁移现有用户数据到社区成员表
-- 将已有 community_id 的用户自动设为已通过状态
INSERT INTO community_members (user_id, community_id, status, apply_time, audit_time, created_at)
SELECT 
    u.id,
    u.community_id,
    1 AS status,
    u.created_at AS apply_time,
    u.created_at AS audit_time,
    u.created_at
FROM users u
WHERE u.community_id IS NOT NULL
AND u.role = 'USER'
AND NOT EXISTS (
    SELECT 1 FROM community_members cm 
    WHERE cm.user_id = u.id AND cm.community_id = u.community_id
);
