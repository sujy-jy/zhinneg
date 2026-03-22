-- 更新投放点数据，关联到对应的社区
-- 阳光小区的投放点 (community_id = 1)
UPDATE disposal_points 
SET community_id = 1 
WHERE point_name IN ('阳光小区东门投放点', '阳光小区西门投放点');

-- 绿城小区的投放点 (community_id = 2)
UPDATE disposal_points 
SET community_id = 2 
WHERE point_name = '绿城小区南门投放点';

-- 添加更多投放点数据（如果需要）
-- 阳光小区额外投放点
INSERT INTO disposal_points (point_name, address, longitude, latitude, region_id, community_id, operating_hours, manager_name, manager_phone, capacity, status, created_at) VALUES
('阳光小区北门投放点', '上海市浦东新区阳光路150号', 121.125456, 31.125456, 1, 1, '{"可回收物":"周一至周日 07:00-21:00","有害垃圾":"周一至周日 07:00-21:00","湿垃圾":"周一至周日 07:00-21:00","干垃圾":"周一至周日 07:00-21:00"}', '张三', '13800138001', 500, 1, NOW()),
('阳光小区中心花园投放点', '上海市浦东新区阳光路123号小区内', 121.123556, 31.123556, 1, 1, '{"可回收物":"周一至周日 06:30-22:30","有害垃圾":"周一至周日 06:30-22:30","湿垃圾":"周一至周日 06:30-22:30","干垃圾":"周一至周日 06:30-22:30"}', '李四', '13800138002', 600, 1, NOW());

-- 绿城小区额外投放点
INSERT INTO disposal_points (point_name, address, longitude, latitude, region_id, community_id, operating_hours, manager_name, manager_phone, capacity, status, created_at) VALUES
('绿城小区北门投放点', '北京市朝阳区绿城路500号', 116.124456, 39.124456, 2, 2, '{"可回收物":"周一至周日 07:00-21:00","有害垃圾":"周一至周日 07:00-21:00","厨余垃圾":"周一至周日 07:00-21:00","其他垃圾":"周一至周日 07:00-21:00"}', '王五', '13900139001', 450, 1, NOW()),
('绿城小区东门投放点', '北京市朝阳区绿城路420号', 116.123556, 39.123556, 2, 2, '{"可回收物":"周一至周日 06:00-22:00","有害垃圾":"周一至周日 06:00-22:00","厨余垃圾":"周一至周日 06:00-22:00","其他垃圾":"周一至周日 06:00-22:00"}', '赵六', '13900139002', 550, 1, NOW()),
('绿城小区中心广场投放点', '北京市朝阳区绿城路456号小区内', 116.123656, 39.123656, 2, 2, '{"可回收物":"周一至周日 06:30-22:30","有害垃圾":"周一至周日 06:30-22:30","厨余垃圾":"周一至周日 06:30-22:30","其他垃圾":"周一至周日 06:30-22:30"}', '钱七', '13900139003', 700, 1, NOW());

-- 验证更新结果
SELECT dp.id, dp.point_name, dp.address, dp.community_id, c.community_name 
FROM disposal_points dp 
LEFT JOIN communities c ON dp.community_id = c.id;
