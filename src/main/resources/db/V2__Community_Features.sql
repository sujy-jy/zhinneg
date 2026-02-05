-- V2__Community_Features.sql
-- 智慧社区功能扩展数据库脚本

-- 1. 修改 User 表
ALTER TABLE users ADD COLUMN status INT DEFAULT 1 COMMENT '状态：0-待审核, 1-激活, 2-禁用';
-- role 字段已存在，无需修改，但需注意代码中需支持 'COMMUNITY_ADMIN', 'SUPER_ADMIN'

-- 2. 修改 GarbageRecord 表
ALTER TABLE garbage_record ADD COLUMN status INT DEFAULT 0 COMMENT '审核状态：0-待审核, 1-已通过, 2-已拒绝';
ALTER TABLE garbage_record ADD COLUMN audit_time DATETIME COMMENT '审核时间';
ALTER TABLE garbage_record ADD COLUMN auditor_id BIGINT COMMENT '审核人ID';
ALTER TABLE garbage_record ADD COLUMN reject_reason VARCHAR(255) COMMENT '拒绝原因';
ALTER TABLE garbage_record ADD COLUMN image_url VARCHAR(500) COMMENT '投放凭证图';
ALTER TABLE garbage_record ADD COLUMN location VARCHAR(255) COMMENT '投放地点';

-- 3. 新增 Community Announcement 表
CREATE TABLE announcements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    community_id BIGINT NOT NULL COMMENT '所属社区',
    title VARCHAR(100) NOT NULL COMMENT '标题',
    content TEXT NOT NULL COMMENT '内容',
    is_top BOOLEAN DEFAULT FALSE COMMENT '是否置顶',
    publish_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_community_id (community_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社区公告表';

-- 4. 新增 Community Activity 表
CREATE TABLE activities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    community_id BIGINT NOT NULL COMMENT '所属社区',
    title VARCHAR(100) NOT NULL COMMENT '活动名称',
    description TEXT COMMENT '活动详情',
    location VARCHAR(255) COMMENT '活动地点',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    max_participants INT DEFAULT 0 COMMENT '最大人数(0不限)',
    status INT DEFAULT 0 COMMENT '状态：0-报名中, 1-进行中, 2-已结束',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_community_time (community_id, start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社区活动表';

-- 5. 新增 Activity Signup 表
CREATE TABLE activity_signups (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    signup_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
    status INT DEFAULT 0 COMMENT '状态：0-已报名, 1-已签到, 2-已取消',
    UNIQUE KEY uk_activity_user (activity_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动报名表';

-- 6. 初始化示例数据（可选）
-- 假设已有 community_id = 1 的社区
-- INSERT INTO announcements (community_id, title, content, is_top) VALUES (1, '社区垃圾分类新规通知', '各位居民请注意...', 1);
