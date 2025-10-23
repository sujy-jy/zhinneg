-- 垃圾分类记录表
CREATE TABLE garbage_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(50) NOT NULL COMMENT '用户ID',
    garbage_name VARCHAR(100) NOT NULL COMMENT '垃圾名称',
    category VARCHAR(50) NOT NULL COMMENT '垃圾分类',
    recognition_type VARCHAR(20) NOT NULL COMMENT '识别方式 (image/speech/text)',
    confidence DECIMAL(5,2) COMMENT '置信度',
    create_time DATETIME NOT NULL COMMENT '创建时间',
    remark VARCHAR(500) COMMENT '备注'
) COMMENT '垃圾分类记录表';

-- 垃圾信息表
CREATE TABLE garbage_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '垃圾名称',
    category VARCHAR(50) NOT NULL COMMENT '垃圾分类',
    description TEXT COMMENT '详细描述',
    processing_method TEXT COMMENT '处理方式',
    similar_items TEXT COMMENT '相似物品',
    INDEX idx_name (name),
    INDEX idx_category (category)
) COMMENT '垃圾信息表';

-- 科普信息表
CREATE TABLE science_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content TEXT NOT NULL COMMENT '内容',
    category VARCHAR(50) COMMENT '垃圾分类',
    region VARCHAR(50) COMMENT '地区',
    publish_time DATETIME NOT NULL COMMENT '发布时间',
    is_read TINYINT(1) DEFAULT 0 COMMENT '是否已读'
) COMMENT '科普信息表';

-- 系统配置表
CREATE TABLE system_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    config_value VARCHAR(500) NOT NULL COMMENT '配置值',
    description VARCHAR(200) COMMENT '描述'
) COMMENT '系统配置表';

-- 用户表
CREATE TABLE user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    email VARCHAR(100) COMMENT '邮箱',
    create_time DATETIME NOT NULL COMMENT '创建时间'
) COMMENT '用户表';