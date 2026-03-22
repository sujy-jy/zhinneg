-- 创建识别反馈表（历史识别学习机制）
CREATE TABLE IF NOT EXISTS recognition_feedback (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id VARCHAR(50) NOT NULL COMMENT '用户ID',
    record_id BIGINT COMMENT '关联的记录ID',
    garbage_name VARCHAR(100) NOT NULL COMMENT '垃圾名称',
    ai_category VARCHAR(50) NOT NULL COMMENT 'AI识别的分类',
    is_correct TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否正确识别',
    correct_category VARCHAR(50) COMMENT '用户纠正的正确分类',
    feedback_type VARCHAR(20) COMMENT '反馈类型',
    comment VARCHAR(500) COMMENT '用户评论/备注',
    image_hash VARCHAR(64) COMMENT '图片哈希值（用于关联）',
    confidence DOUBLE COMMENT 'AI识别置信度',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    processed TINYINT(1) DEFAULT 0 COMMENT '是否已处理',
    process_time DATETIME COMMENT '处理时间',
    INDEX idx_user_id (user_id),
    INDEX idx_garbage_name (garbage_name),
    INDEX idx_create_time (create_time),
    INDEX idx_is_correct (is_correct)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='识别反馈表';
