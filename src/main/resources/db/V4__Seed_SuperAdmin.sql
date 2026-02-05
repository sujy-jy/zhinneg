-- 插入超级管理员账号
INSERT INTO users (username, password, role, community_id, status, created_at) VALUES 
('super_admin', '123456', 'SUPER_ADMIN', 1, 1, NOW())
ON DUPLICATE KEY UPDATE role = VALUES(role);
