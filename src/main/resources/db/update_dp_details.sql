-- 更新碧水湾投放点详细信息
UPDATE disposal_points SET 
    point_name = '碧水湾东门投放点',
    address = '广州市天河区碧水路700号碧水湾小区东门',
    longitude = 113.323456,
    latitude = 23.123456,
    operating_hours = '{"可回收物":"周一至周日 06:00-22:00","有害垃圾":"周一至周日 06:00-22:00","厨余垃圾":"周一至周日 06:00-22:00","其他垃圾":"周一至周日 06:00-22:00"}',
    manager_name = '陈明',
    manager_phone = '13700137001',
    capacity = 500,
    current_load = 120
WHERE id = 12;

UPDATE disposal_points SET 
    point_name = '碧水湾西门投放点',
    address = '广州市天河区碧水路800号碧水湾小区西门',
    longitude = 113.324456,
    latitude = 23.124456,
    operating_hours = '{"可回收物":"周一至周日 07:00-21:00","有害垃圾":"周一至周日 07:00-21:00","厨余垃圾":"周一至周日 07:00-21:00","其他垃圾":"周一至周日 07:00-21:00"}',
    manager_name = '周丽',
    manager_phone = '13700137002',
    capacity = 450,
    current_load = 80
WHERE id = 13;

-- 更新海景大厦投放点详细信息
UPDATE disposal_points SET 
    point_name = '海景大厦A座投放点',
    address = '深圳市南山区海景路100号海景大厦A座1楼',
    longitude = 114.023456,
    latitude = 22.523456,
    operating_hours = '{"可回收物":"周一至周日 06:30-21:30","有害垃圾":"周一至周日 06:30-21:30","厨余垃圾":"周一至周日 06:30-21:30","其他垃圾":"周一至周日 06:30-21:30"}',
    manager_name = '吴强',
    manager_phone = '13600136001',
    capacity = 400,
    current_load = 150
WHERE id = 14;

UPDATE disposal_points SET 
    point_name = '海景大厦B座投放点',
    address = '深圳市南山区海景路102号海景大厦B座地下车库',
    longitude = 114.024456,
    latitude = 22.524456,
    operating_hours = '{"可回收物":"周一至周日 07:00-22:00","有害垃圾":"周一至周日 07:00-22:00","厨余垃圾":"周一至周日 07:00-22:00","其他垃圾":"周一至周日 07:00-22:00"}',
    manager_name = '郑芳',
    manager_phone = '13600136002',
    capacity = 380,
    current_load = 90
WHERE id = 15;

-- 更新绿城小区投放点详细信息
UPDATE disposal_points SET 
    point_name = '绿城小区东门投放点',
    address = '北京市朝阳区绿城路430号绿城小区东门',
    longitude = 116.425456,
    latitude = 39.925456,
    operating_hours = '{"可回收物":"周一至周日 06:00-22:00","有害垃圾":"周一至周日 06:00-22:00","厨余垃圾":"周一至周日 06:00-22:00","其他垃圾":"周一至周日 06:00-22:00"}',
    manager_name = '孙伟',
    manager_phone = '13500135001',
    capacity = 550,
    current_load = 200
WHERE id = 16;

UPDATE disposal_points SET 
    point_name = '绿城小区北门投放点',
    address = '北京市朝阳区绿城路500号绿城小区北门',
    longitude = 116.426456,
    latitude = 39.926456,
    operating_hours = '{"可回收物":"周一至周日 07:00-21:00","有害垃圾":"周一至周日 07:00-21:00","厨余垃圾":"周一至周日 07:00-21:00","其他垃圾":"周一至周日 07:00-21:00"}',
    manager_name = '李娟',
    manager_phone = '13500135002',
    capacity = 480,
    current_load = 110
WHERE id = 17;

-- 查看更新结果
SELECT id, point_name, address, longitude, latitude, manager_name, manager_phone, capacity, current_load, status 
FROM disposal_points 
WHERE id >= 12 
ORDER BY id;
