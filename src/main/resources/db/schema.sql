-- 垃圾信息表
CREATE TABLE IF NOT EXISTS garbage_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    category VARCHAR(50) NOT NULL,
    description TEXT,
    processing_method TEXT,
    carbon_reduction_coefficient DOUBLE,  -- 碳减排系数 (kg CO2/单位)
    unit VARCHAR(20),                     -- 单位（如"个"、"kg"等）
    recycling_value DOUBLE,               -- 回收价值（元/单位）
    environmental_tip TEXT,               -- 环保提示信息
    degradation_time INT                  -- 降解时间（年）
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

-- 科普信息表
CREATE TABLE IF NOT EXISTS science_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    category VARCHAR(50),
    region VARCHAR(100),
    created_at DATETIME NOT NULL
);

-- 环保商品表
CREATE TABLE IF NOT EXISTS eco_products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_name VARCHAR(100) NOT NULL, -- 商品名称
    brand VARCHAR(100), -- 品牌
    category VARCHAR(100), -- 商品分类
    description TEXT, -- 商品描述
    ingredients TEXT, -- 成分，JSON格式存储
    packaging_info TEXT, -- 包装信息，JSON格式存储
    production_carbon_emission DOUBLE, -- 生产环节碳排放 (kg CO2)
    transport_carbon_emission DOUBLE, -- 运输环节碳排放 (kg CO2)
    total_carbon_emission DOUBLE, -- 总碳排放 (kg CO2)
    disposal_instructions TEXT, -- 处理建议
    recycling_info TEXT, -- 回收信息
    hazardous_materials TEXT, -- 有害物质信息
    created_at DATETIME NOT NULL
);

-- 绿色替代品表
CREATE TABLE IF NOT EXISTS green_alternatives (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    original_product VARCHAR(100) NOT NULL, -- 原始商品名称
    original_category VARCHAR(50) NOT NULL, -- 原始商品分类
    alternative_product VARCHAR(100) NOT NULL, -- 替代商品名称
    alternative_category VARCHAR(50), -- 替代商品分类
    brand VARCHAR(100), -- 品牌
    description TEXT, -- 商品描述
    original_carbon_emission DOUBLE, -- 原始商品碳排放 (kg CO2)
    alternative_carbon_emission DOUBLE, -- 替代商品碳排放 (kg CO2)
    carbon_saving DOUBLE, -- 碳减排量 (kg CO2)
    original_degradation_time VARCHAR(100), -- 原始商品降解时间
    alternative_degradation_time VARCHAR(100), -- 替代商品降解时间
    disposal_instructions TEXT, -- 处理建议
    purchase_link TEXT, -- 购买链接
    created_at DATETIME NOT NULL
);

-- 创建虚拟交易记录表
CREATE TABLE IF NOT EXISTS virtual_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    product_name VARCHAR(255) NOT NULL,
    amount INT NOT NULL,
    points_earned INT NOT NULL,
    carbon_reduction DOUBLE,
    transaction_time DATETIME NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'SUCCESS',
    INDEX idx_user_id (user_id),
    INDEX idx_transaction_time (transaction_time)
);

-- 创建虚拟钱包表
CREATE TABLE IF NOT EXISTS virtual_wallet (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    balance INT NOT NULL DEFAULT 1000,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    INDEX idx_user_id (user_id)
);

-- 操作日志表
CREATE TABLE IF NOT EXISTS operation_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    username VARCHAR(100),
    community_id BIGINT,
    module VARCHAR(50),
    operation VARCHAR(100),
    content TEXT,
    ip_address VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 创建绿色商品表
CREATE TABLE IF NOT EXISTS green_products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price INT NOT NULL,
    carbon_reduction DOUBLE,
    points_ratio INT NOT NULL DEFAULT 3,
    image_url VARCHAR(500),
    created_at DATETIME NOT NULL,
    INDEX idx_name (name)
);

-- 回收凭证表
CREATE TABLE IF NOT EXISTS recycling_receipts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    garbage_name VARCHAR(100) NOT NULL,
    weight DOUBLE, -- 重量(kg)
    recycling_type VARCHAR(50), -- 回收类型：回收站、捐赠等
    points_earned INT, -- 获得积分
    carbon_reduction DOUBLE, -- 碳减排量(kg CO2)
    receipt_image_url VARCHAR(500), -- 凭证图片URL
    status VARCHAR(20) NOT NULL DEFAULT '待审核', -- 状态：待审核、已通过、已拒绝
    create_time DATETIME NOT NULL,
    audit_time DATETIME, -- 审核时间
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
);
CREATE TABLE IF NOT EXISTS upcycle_project (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    category VARCHAR(64) NOT NULL,
    difficulty TINYINT NOT NULL DEFAULT 2,
    estimated_carbon_save DOUBLE DEFAULT 0,
    required_tools VARCHAR(255),
    tags VARCHAR(255),
    cover_image_url VARCHAR(255),
    status VARCHAR(32) NOT NULL DEFAULT 'DRAFT',
    like_count INT NOT NULL DEFAULT 0,
    collect_count INT NOT NULL DEFAULT 0,
    completed_count INT NOT NULL DEFAULT 0,
    created_at DATETIME DEFAULT NOW(),
    updated_at DATETIME DEFAULT NOW()
);
CREATE TABLE IF NOT EXISTS upcycle_step (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    step_order INT NOT NULL,
    description TEXT NOT NULL,
    image_url VARCHAR(255),
    FOREIGN KEY (project_id) REFERENCES upcycle_project(id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS upcycle_submission (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    before_image_url VARCHAR(255),
    after_image_url VARCHAR(255),
    measured_carbon_save DOUBLE,
    note TEXT,
    completed_at DATETIME DEFAULT NOW(),
    FOREIGN KEY (project_id) REFERENCES upcycle_project(id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS upcycle_like (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT NOW(),
    UNIQUE KEY uq_like (project_id, user_id),
    FOREIGN KEY (project_id) REFERENCES upcycle_project(id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS upcycle_comment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    created_at DATETIME DEFAULT NOW(),
    FOREIGN KEY (project_id) REFERENCES upcycle_project(id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS upcycle_collection (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT NOW(),
    UNIQUE KEY uq_collection (project_id, user_id),
    FOREIGN KEY (project_id) REFERENCES upcycle_project(id) ON DELETE CASCADE
);
