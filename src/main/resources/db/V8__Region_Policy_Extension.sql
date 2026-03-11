-- =============================================
-- V8: 区域政策功能扩展
-- 包含：区域政策详情表、投放点类型表、区域统计表
-- 以及对现有表的扩展字段
-- =============================================

-- 创建存储过程来安全地添加列
DELIMITER //
CREATE PROCEDURE add_column_if_not_exists(
    IN table_name VARCHAR(64),
    IN column_name VARCHAR(64),
    IN column_definition VARCHAR(255)
)
BEGIN
    DECLARE column_count INT;
    SET column_count = (SELECT COUNT(*) FROM information_schema.columns 
                       WHERE table_schema = DATABASE() 
                       AND table_name = table_name 
                       AND column_name = column_name);
    
    IF column_count = 0 THEN
        SET @alter_sql = CONCAT('ALTER TABLE ', table_name, ' ADD COLUMN ', column_name, ' ', column_definition);
        PREPARE stmt FROM @alter_sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END //
DELIMITER ;

-- 1. 扩展区域表 regions
CALL add_column_if_not_exists('regions', 'policy_document', 'TEXT COMMENT ''政策文档(JSON格式)''');
CALL add_column_if_not_exists('regions', 'policy_version', 'VARCHAR(20) COMMENT ''政策版本号''');
CALL add_column_if_not_exists('regions', 'policy_updated_at', 'DATETIME COMMENT ''政策更新时间''');
CALL add_column_if_not_exists('regions', 'policy_updated_by', 'BIGINT COMMENT ''政策更新人ID''');
CALL add_column_if_not_exists('regions', 'status', 'INT DEFAULT 1 COMMENT ''状态: 0-禁用, 1-启用''');

-- 2. 创建区域政策详情表
CREATE TABLE IF NOT EXISTS region_policies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    region_id BIGINT NOT NULL COMMENT '区域ID',
    category_name VARCHAR(50) NOT NULL COMMENT '分类名称',
    category_color VARCHAR(20) COMMENT '分类颜色',
    category_icon VARCHAR(50) COMMENT '分类图标',
    description TEXT COMMENT '分类描述',
    items TEXT COMMENT '包含物品(JSON数组)',
    disposal_tips TEXT COMMENT '投放提示',
    prohibited_items TEXT COMMENT '禁止投放物品(JSON数组)',
    sort_order INT DEFAULT 0 COMMENT '排序',
    is_active INT DEFAULT 1 COMMENT '是否启用: 0-否, 1-是',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_region_id (region_id),
    INDEX idx_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='区域分类政策详情表';

-- 3. 扩展投放点表 disposal_points
CALL add_column_if_not_exists('disposal_points', 'community_id', 'BIGINT COMMENT ''所属社区ID''');
CALL add_column_if_not_exists('disposal_points', 'manager_id', 'BIGINT COMMENT ''负责人ID''');
CALL add_column_if_not_exists('disposal_points', 'manager_name', 'VARCHAR(50) COMMENT ''负责人姓名''');
CALL add_column_if_not_exists('disposal_points', 'manager_phone', 'VARCHAR(20) COMMENT ''负责人电话''');
CALL add_column_if_not_exists('disposal_points', 'status', 'INT DEFAULT 1 COMMENT ''状态: 0-关闭, 1-开放''');
CALL add_column_if_not_exists('disposal_points', 'capacity', 'DOUBLE COMMENT ''容量(吨/天)''');
CALL add_column_if_not_exists('disposal_points', 'current_load', 'DOUBLE DEFAULT 0 COMMENT ''当前负载(吨)''');
CALL add_column_if_not_exists('disposal_points', 'image_url', 'VARCHAR(255) COMMENT ''投放点图片''');

-- 4. 创建投放点垃圾类型表
CREATE TABLE IF NOT EXISTS disposal_point_types (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    point_id BIGINT NOT NULL COMMENT '投放点ID',
    garbage_type VARCHAR(50) NOT NULL COMMENT '垃圾类型',
    capacity DOUBLE DEFAULT 0 COMMENT '该类型容量(吨)',
    current_load DOUBLE DEFAULT 0 COMMENT '当前负载(吨)',
    operating_hours TEXT COMMENT '营运时间(JSON)',
    is_active INT DEFAULT 1 COMMENT '是否启用: 0-否, 1-是',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_point_id (point_id),
    INDEX idx_garbage_type (garbage_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='投放点垃圾类型表';

-- 5. 扩展预约表 appointments
CALL add_column_if_not_exists('appointments', 'confirmed_by', 'BIGINT COMMENT ''确认人ID''');
CALL add_column_if_not_exists('appointments', 'confirmed_at', 'DATETIME COMMENT ''确认时间''');
CALL add_column_if_not_exists('appointments', 'completed_at', 'DATETIME COMMENT ''完成时间''');
CALL add_column_if_not_exists('appointments', 'remark', 'TEXT COMMENT ''备注''');
CALL add_column_if_not_exists('appointments', 'estimated_weight', 'DOUBLE COMMENT ''预估重量''');
CALL add_column_if_not_exists('appointments', 'actual_weight', 'DOUBLE COMMENT ''实际重量''');
CALL add_column_if_not_exists('appointments', 'community_id', 'BIGINT COMMENT ''所属社区ID''');

-- 6. 创建区域统计表
CREATE TABLE IF NOT EXISTS region_statistics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    region_id BIGINT NOT NULL COMMENT '区域ID',
    community_id BIGINT COMMENT '社区ID(可选,为空表示区域整体统计)',
    stat_date DATE NOT NULL COMMENT '统计日期',
    total_appointments INT DEFAULT 0 COMMENT '总预约数',
    pending_appointments INT DEFAULT 0 COMMENT '待处理预约数',
    completed_appointments INT DEFAULT 0 COMMENT '完成预约数',
    cancelled_appointments INT DEFAULT 0 COMMENT '取消预约数',
    total_weight DOUBLE DEFAULT 0 COMMENT '总投放重量',
    recyclable_weight DOUBLE DEFAULT 0 COMMENT '可回收重量',
    hazardous_weight DOUBLE DEFAULT 0 COMMENT '有害垃圾重量',
    other_weight DOUBLE DEFAULT 0 COMMENT '其他垃圾重量',
    participation_users INT DEFAULT 0 COMMENT '参与用户数',
    carbon_reduction DOUBLE DEFAULT 0 COMMENT '碳减排量',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_region_community_date (region_id, community_id, stat_date),
    INDEX idx_stat_date (stat_date),
    INDEX idx_region_id (region_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='区域统计表';

-- 7. 创建投放点操作日志表
CREATE TABLE IF NOT EXISTS disposal_point_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    point_id BIGINT NOT NULL COMMENT '投放点ID',
    operator_id BIGINT NOT NULL COMMENT '操作人ID',
    operator_name VARCHAR(50) COMMENT '操作人姓名',
    action VARCHAR(50) NOT NULL COMMENT '操作类型: CREATE, UPDATE, STATUS_CHANGE, CAPACITY_UPDATE',
    old_value TEXT COMMENT '旧值(JSON)',
    new_value TEXT COMMENT '新值(JSON)',
    remark TEXT COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_point_id (point_id),
    INDEX idx_operator_id (operator_id),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='投放点操作日志表';

-- 8. 插入默认区域政策数据
INSERT INTO region_policies (region_id, category_name, category_color, category_icon, description, items, disposal_tips, sort_order) VALUES
(1, '可回收物', '#3B82F6', 'Recycle', '适宜回收利用和资源化利用的生活废弃物', 
 '["废纸类", "塑料类", "玻璃类", "金属类", "织物类", "电器电子产品"]', 
 '请保持物品清洁干燥，压扁纸箱，清空塑料瓶', 1),
(1, '有害垃圾', '#EF4444', 'Warning', '对人体健康或自然环境造成直接或潜在危害的废弃物',
 '["废电池", "废灯管", "废药品", "废油漆", "废杀虫剂", "废温度计"]',
 '请轻放，防止破损，不要混入其他垃圾', 2),
(1, '湿垃圾', '#22C55E', 'Leaf', '日常生活产生的容易腐烂的生物质废弃物',
 '["食物残渣", "过期食品", "瓜皮果核", "花卉绿植", "中药药渣"]',
 '请沥干水分，去除包装袋后投放', 3),
(1, '干垃圾', '#6B7280', 'Delete', '除可回收物、有害垃圾、湿垃圾以外的其他生活废弃物',
 '["餐巾纸", "卫生间用纸", "尿不湿", "一次性餐具", "烟蒂", "灰土"]',
 '尽量沥干水分，难以辨识的垃圾投入此类', 4);

-- 删除存储过程
DROP PROCEDURE IF EXISTS add_column_if_not_exists;
