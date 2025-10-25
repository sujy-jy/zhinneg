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