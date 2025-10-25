-- 垃圾信息表
CREATE TABLE IF NOT EXISTS garbage_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    category VARCHAR(50) NOT NULL,
    description TEXT,
    processing_method TEXT,
    carbon_reduction_coefficient DOUBLE,  -- 碳减排系数 (kg CO2/单位)
    unit VARCHAR(20)                      -- 单位（如"个"、"kg"等）
);

-- 垃圾记录表
CREATE TABLE IF NOT EXISTS garbage_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(100) NOT NULL,
    garbage_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    method VARCHAR(20) NOT NULL,          -- 识别方式：image, text, voice, throw, manual
    create_time DATETIME NOT NULL,
    weight DOUBLE,                        -- 垃圾重量(kg)
    carbon_reduction DOUBLE               -- 碳减排量(kg CO2)
);

-- 垃圾盲盒题目表
CREATE TABLE IF NOT EXISTS blind_box_question (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question VARCHAR(200) NOT NULL,       -- 问题描述
    category VARCHAR(50) NOT NULL,        -- 正确分类
    tip TEXT,                             -- 分类小贴士
    difficulty INT NOT NULL               -- 难度等级：1-初级，2-中级，3-高级
);

-- 用户徽章表
CREATE TABLE IF NOT EXISTS user_badge (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(100) NOT NULL,
    badge_name VARCHAR(100) NOT NULL,     -- 徽章名称
    badge_description TEXT,               -- 徽章描述
    acquire_time DATETIME NOT NULL,       -- 获得时间
    question_count INT NOT NULL           -- 解锁所需答题数
);

-- 用户错题表
CREATE TABLE IF NOT EXISTS user_wrong_answer (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(100) NOT NULL,
    question_id BIGINT NOT NULL,          -- 错题ID
    user_answer VARCHAR(50),              -- 用户答案
    wrong_time DATETIME NOT NULL,         -- 答错时间
    wrong_count INT NOT NULL              -- 答错次数
);

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    created_at DATETIME NOT NULL,
    family_id BIGINT                      -- 家庭ID
);

-- 家庭表
CREATE TABLE IF NOT EXISTS families (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    family_name VARCHAR(100) NOT NULL,
    created_at DATETIME NOT NULL,
    total_carbon_reduction DOUBLE DEFAULT 0.0
);

-- 区域表
CREATE TABLE IF NOT EXISTS regions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    region_name VARCHAR(100) NOT NULL,
    classification_rule TEXT, -- 分类规则描述
    created_at DATETIME NOT NULL
);

-- 社区表
CREATE TABLE IF NOT EXISTS communities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    community_name VARCHAR(100) NOT NULL,
    address TEXT,
    region_id BIGINT,
    contact_info TEXT,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (region_id) REFERENCES regions(id)
);

-- 投放点表
CREATE TABLE IF NOT EXISTS disposal_points (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    point_name VARCHAR(100) NOT NULL,
    address TEXT,
    longitude DOUBLE,
    latitude DOUBLE,
    region_id BIGINT,
    operating_hours TEXT, -- 营运时间，JSON格式存储不同类型垃圾的时间
    created_at DATETIME NOT NULL,
    FOREIGN KEY (region_id) REFERENCES regions(id)
);

-- 预约表
CREATE TABLE IF NOT EXISTS appointments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(100) NOT NULL,
    disposal_point_id BIGINT NOT NULL,
    appointment_time DATETIME NOT NULL,
    garbage_type VARCHAR(50),
    status VARCHAR(20), -- PENDING, CONFIRMED, COMPLETED, CANCELLED
    created_at DATETIME NOT NULL,
    FOREIGN KEY (disposal_point_id) REFERENCES disposal_points(id)
);

-- 社区统计表
CREATE TABLE IF NOT EXISTS community_stats (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    community_id BIGINT NOT NULL,
    month VARCHAR(10), -- 统计月份，格式：YYYY-MM
    classification_accuracy DOUBLE, -- 分类正确率
    waste_reduction DOUBLE, -- 垃圾减量（kg）
    carbon_reduction DOUBLE, -- 碳减排量（kg）
    participation_rate DOUBLE, -- 参与率
    ranking INT, -- 排名
    created_at DATETIME NOT NULL,
    FOREIGN KEY (community_id) REFERENCES communities(id)
);