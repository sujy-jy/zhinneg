-- Active: 1771210468766@@127.0.0.1@3306@garbage_db
-- 等级权益系统数据库迁移脚本
-- 创建等级配置表
CREATE TABLE IF NOT EXISTS level_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    level INT NOT NULL UNIQUE COMMENT '等级编号',
    level_name VARCHAR(50) NOT NULL COMMENT '等级名称',
    min_points INT NOT NULL COMMENT '升级所需最小积分',
    max_points INT COMMENT '等级上限积分',
    points_bonus_rate DECIMAL(3,2) NOT NULL DEFAULT 1.00 COMMENT '积分加成比例',
    icon VARCHAR(50) COMMENT '等级图标标识',
    color VARCHAR(20) COMMENT '等级主题色',
    benefits TEXT COMMENT '等级权益，JSON格式',
    description TEXT COMMENT '等级描述',
    sort_order INT COMMENT '排序顺序',
    is_enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_level (level),
    INDEX idx_enabled (is_enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='等级配置表';

-- 创建积分记录表
CREATE TABLE IF NOT EXISTS points_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    points INT NOT NULL COMMENT '积分变动数量',
    type VARCHAR(20) NOT NULL COMMENT '类型：EARN-获得，CONSUME-消耗，BONUS-等级加成',
    source VARCHAR(50) NOT NULL COMMENT '来源：THROW-投掷垃圾，PURCHASE-兑换商品，TASK-任务等',
    source_id BIGINT COMMENT '来源记录ID',
    description VARCHAR(255) COMMENT '描述说明',
    before_points INT COMMENT '变动前积分',
    after_points INT COMMENT '变动后积分',
    bonus_rate DECIMAL(3,2) COMMENT '加成比例',
    bonus_points INT COMMENT '加成积分数量',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_type (type),
    INDEX idx_source (source),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分记录表';

-- 创建权益商品表
CREATE TABLE IF NOT EXISTS rewards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '商品名称',
    description TEXT COMMENT '商品描述',
    points INT NOT NULL COMMENT '所需积分',
    type VARCHAR(20) NOT NULL COMMENT '商品类型：PHYSICAL-实物，VIRTUAL-虚拟，CULTURAL-文化体验',
    category VARCHAR(50) COMMENT '商品分类',
    image_url VARCHAR(255) COMMENT '商品图片',
    stock INT COMMENT '库存数量，NULL表示无限',
    level_required INT NOT NULL DEFAULT 1 COMMENT '所需等级',
    is_limited BOOLEAN DEFAULT FALSE COMMENT '是否限量',
    limit_per_user INT COMMENT '每人限购数量',
    total_exchanged INT DEFAULT 0 COMMENT '总兑换次数',
    sort_order INT DEFAULT 0 COMMENT '排序顺序',
    is_enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    start_time DATETIME COMMENT '兑换开始时间',
    end_time DATETIME COMMENT '兑换结束时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_type (type),
    INDEX idx_level_required (level_required),
    INDEX idx_enabled (is_enabled),
    INDEX idx_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权益商品表';

-- 创建权益兑换记录表
CREATE TABLE IF NOT EXISTS reward_exchanges (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    reward_id BIGINT NOT NULL COMMENT '商品ID',
    reward_name VARCHAR(100) NOT NULL COMMENT '商品名称（快照）',
    points INT NOT NULL COMMENT '消耗积分',
    type VARCHAR(20) NOT NULL COMMENT '商品类型',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING-待处理，COMPLETED-已完成，CANCELLED-已取消，DELIVERED-已发货',
    exchange_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '兑换时间',
    complete_time DATETIME COMMENT '完成时间',
    delivery_info TEXT COMMENT '配送信息',
    remark VARCHAR(255) COMMENT '备注',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_reward_id (reward_id),
    INDEX idx_status (status),
    INDEX idx_exchange_time (exchange_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权益兑换记录表';

-- 修改虚拟钱包表，添加等级相关字段（使用存储过程判断列是否存在）
DELIMITER $$

DROP PROCEDURE IF EXISTS AddVirtualWalletColumns$$

CREATE PROCEDURE AddVirtualWalletColumns()
BEGIN
    IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS 
                   WHERE TABLE_NAME = 'virtual_wallet' 
                   AND COLUMN_NAME = 'points'
                   AND TABLE_SCHEMA = DATABASE()) THEN
        ALTER TABLE virtual_wallet ADD COLUMN points INT NOT NULL DEFAULT 0 COMMENT '环保积分（可用积分）';
    END IF;
    
    IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS 
                   WHERE TABLE_NAME = 'virtual_wallet' 
                   AND COLUMN_NAME = 'total_points'
                   AND TABLE_SCHEMA = DATABASE()) THEN
        ALTER TABLE virtual_wallet ADD COLUMN total_points INT NOT NULL DEFAULT 0 COMMENT '累计获得积分';
    END IF;
    
    IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS 
                   WHERE TABLE_NAME = 'virtual_wallet' 
                   AND COLUMN_NAME = 'consumed_points'
                   AND TABLE_SCHEMA = DATABASE()) THEN
        ALTER TABLE virtual_wallet ADD COLUMN consumed_points INT NOT NULL DEFAULT 0 COMMENT '累计使用积分';
    END IF;
    
    IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS 
                   WHERE TABLE_NAME = 'virtual_wallet' 
                   AND COLUMN_NAME = 'level'
                   AND TABLE_SCHEMA = DATABASE()) THEN
        ALTER TABLE virtual_wallet ADD COLUMN level INT NOT NULL DEFAULT 1 COMMENT '当前等级';
    END IF;
    
    IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS 
                   WHERE TABLE_NAME = 'virtual_wallet' 
                   AND COLUMN_NAME = 'level_name'
                   AND TABLE_SCHEMA = DATABASE()) THEN
        ALTER TABLE virtual_wallet ADD COLUMN level_name VARCHAR(50) DEFAULT '环保新手' COMMENT '等级名称';
    END IF;
END$$

DELIMITER ;

CALL AddVirtualWalletColumns();

DROP PROCEDURE IF EXISTS AddVirtualWalletColumns;

-- 创建索引（使用存储过程判断索引是否存在）
DELIMITER $$

DROP PROCEDURE IF EXISTS CreateVirtualWalletIndexes$$

CREATE PROCEDURE CreateVirtualWalletIndexes()
BEGIN
    IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS 
                   WHERE TABLE_NAME = 'virtual_wallet' 
                   AND INDEX_NAME = 'idx_virtual_wallet_level'
                   AND TABLE_SCHEMA = DATABASE()) THEN
        CREATE INDEX idx_virtual_wallet_level ON virtual_wallet(level);
    END IF;
    
    IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS 
                   WHERE TABLE_NAME = 'virtual_wallet' 
                   AND INDEX_NAME = 'idx_virtual_wallet_total_points'
                   AND TABLE_SCHEMA = DATABASE()) THEN
        CREATE INDEX idx_virtual_wallet_total_points ON virtual_wallet(total_points);
    END IF;
END$$

DELIMITER ;

CALL CreateVirtualWalletIndexes();

DROP PROCEDURE IF EXISTS CreateVirtualWalletIndexes;

-- 插入默认等级配置
INSERT INTO level_config (level, level_name, min_points, max_points, points_bonus_rate, icon, color, benefits, description, sort_order, is_enabled) VALUES
(1, '环保新手', 0, 499, 1.00, 'Leaf', '#909399', '["基础积分奖励", "参与环保活动"]', '刚开始环保之旅的新手', 1, TRUE),
(2, '环保学徒', 500, 1999, 1.05, 'Sprout', '#67C23A', '["5%积分加成", "专属环保任务", "优先客服支持"]', '正在学习环保知识的学徒', 2, TRUE),
(3, '环保达人', 2000, 4999, 1.10, 'Star', '#409EFF', '["10%积分加成", "专属兑换商品", "生日双倍积分", "优先体验新功能"]', '积极参与环保活动的达人', 3, TRUE),
(4, '环保先锋', 5000, 9999, 1.15, 'Trophy', '#E6A23C', '["15%积分加成", "专属兑换商品", "生日双倍积分", "每月免费盲盒", "线下活动优先报名"]', '引领环保潮流的先锋', 4, TRUE),
(5, '环保大师', 10000, 19999, 1.20, 'Medal', '#F56C6C', '["20%积分加成", "专属兑换商品", "生日双倍积分", "每周免费盲盒", "线下活动VIP席位", "专属客服通道"]', '环保领域的顶尖大师', 5, TRUE),
(6, '环保传奇', 20000, NULL, 1.30, 'Crown', '#9B59B6', '["30%积分加成", "所有商品兑换权限", "永久双倍积分", "每日免费盲盒", "线下活动VIP席位", "专属客服通道", "年度环保大使称号"]', '环保界的传奇人物', 6, TRUE);

-- 插入默认权益商品
INSERT INTO rewards (name, description, points, type, category, level_required, is_limited, limit_per_user, stock, sort_order, is_enabled) VALUES
-- 虚拟商品（等级1可兑换）
('环保勋章', '专属环保勋章，展示您的环保成就', 100, 'VIRTUAL', 'badge', 1, FALSE, NULL, NULL, 1, TRUE),
('环保头像框', '专属环保主题头像框（30天）', 200, 'VIRTUAL', 'decoration', 1, FALSE, NULL, NULL, 2, TRUE),
('碳中和证书', '个人碳中和电子证书', 500, 'VIRTUAL', 'certificate', 1, FALSE, NULL, NULL, 3, TRUE),

-- 实物商品（等级1-2可兑换）
('环保购物袋', '可重复使用的环保购物袋', 300, 'PHYSICAL', 'daily', 1, FALSE, NULL, 100, 4, TRUE),
('竹纤维毛巾', '天然竹纤维毛巾', 800, 'PHYSICAL', 'daily', 2, TRUE, 5, 50, 5, TRUE),
('可降解餐具套装', '玉米淀粉材质可降解餐具', 1200, 'PHYSICAL', 'daily', 2, TRUE, 3, 30, 6, TRUE),

-- 高等级专属商品
('环保T恤', '有机棉环保主题T恤', 1500, 'PHYSICAL', 'clothing', 3, TRUE, 2, 20, 7, TRUE),
('太阳能充电宝', '环保太阳能充电宝', 5000, 'PHYSICAL', 'electronics', 4, TRUE, 1, 10, 8, TRUE),
('环保大师专属徽章', '环保大师专属实体徽章', 3000, 'PHYSICAL', 'badge', 5, TRUE, 1, 5, 9, TRUE),

-- 文化体验
('环保讲座门票', '线下环保主题讲座门票', 600, 'CULTURAL', 'event', 2, TRUE, 2, 20, 10, TRUE),
('垃圾分类体验馆', '垃圾分类体验馆参观券', 400, 'CULTURAL', 'experience', 1, TRUE, 5, 50, 11, TRUE),
('环保工厂参观', '环保工厂实地参观', 1000, 'CULTURAL', 'tour', 3, TRUE, 2, 15, 12, TRUE),
('环保志愿者活动', '优先参与环保志愿者活动', 800, 'CULTURAL', 'volunteer', 3, FALSE, NULL, NULL, 13, TRUE);
