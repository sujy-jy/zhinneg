-- V3__Seed_Community_Data.sql
-- 社区化功能测试数据

-- 1. 确保有基础社区数据
INSERT INTO communities (id, community_name, address, region_id, contact_info, created_at) VALUES 
(1, '阳光生态小区', '朝阳区绿色路88号', 1, '010-12345678', NOW()),
(2, '未来科技苑', '海淀区创新街66号', 2, '010-87654321', NOW())
ON DUPLICATE KEY UPDATE community_name = VALUES(community_name);

-- 2. 创建社区管理员账号 (密码均为 123456)
-- 注意：实际项目中密码应加密存储，这里假设后端逻辑简单处理或仅供演示
INSERT INTO users (username, password, role, community_id, status, created_at) VALUES 
('admin_sunshine', '123456', 'COMMUNITY_ADMIN', 1, 1, NOW()),
('admin_future', '123456', 'COMMUNITY_ADMIN', 2, 1, NOW()),
('resident_01', '123456', 'RESIDENT', 1, 1, NOW()),
('resident_02', '123456', 'RESIDENT', 1, 1, NOW())
ON DUPLICATE KEY UPDATE role = VALUES(role);

-- 3. 插入待审核的投放记录
INSERT INTO garbage_record (user_id, garbage_name, category, method, create_time, weight, carbon_reduction, community_id, status, image_url) VALUES
('3', '塑料瓶', '可回收物', 'image', DATE_SUB(NOW(), INTERVAL 2 HOUR), 0.05, 0.1, 1, 0, 'https://example.com/bottle.jpg'),
('3', '旧报纸', '可回收物', 'image', DATE_SUB(NOW(), INTERVAL 1 DAY), 1.2, 2.5, 1, 0, 'https://example.com/paper.jpg'),
('4', '香蕉皮', '厨余垃圾', 'image', DATE_SUB(NOW(), INTERVAL 30 MINUTE), 0.2, 0.0, 1, 0, 'https://example.com/banana.jpg');

-- 4. 插入社区公告
INSERT INTO announcements (community_id, title, content, is_top, publish_time) VALUES
(1, '本周六大件垃圾免费清运', '各位居民请注意，本周六（10月28日）上午9:00-11:00，物业将在北门广场设点，免费清运废旧家具等大件垃圾，请有需要的居民提前联系管家登记。', 1, NOW()),
(1, '关于开展“绿色家庭”评选活动的通知', '为鼓励大家积极参与垃圾分类，社区决定开展月度“绿色家庭”评选...', 0, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(2, '未来科技苑垃圾分类积分兑换启动', '积分商城已上线，欢迎大家使用积分兑换生活用品！', 1, NOW());

-- 5. 插入社区活动
INSERT INTO activities (community_id, title, description, location, start_time, end_time, max_participants, status) VALUES
(1, '亲子环保手工课', '利用废旧物品制作手工艺品，培养孩子环保意识。', '社区活动中心201室', DATE_ADD(NOW(), INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 3 DAY), 20, 0),
(1, '垃圾分类知识竞赛', '现场答题，赢取精美礼品。', '中心广场', DATE_ADD(NOW(), INTERVAL 7 DAY), DATE_ADD(NOW(), INTERVAL 7 DAY), 50, 0);
