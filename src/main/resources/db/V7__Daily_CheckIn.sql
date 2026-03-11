-- Active: 1771210468766@@127.0.0.1@3306@garbage_db
-- 每日签到记录表
CREATE TABLE IF NOT EXISTS daily_check_in (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    check_date DATE NOT NULL COMMENT '签到日期',
    continuous_days INT NOT NULL DEFAULT 1 COMMENT '连续签到天数',
    points_earned INT NOT NULL COMMENT '获得的积分',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_date (user_id, check_date),
    KEY idx_user_id (user_id),
    KEY idx_check_date (check_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='每日签到记录表';
