-- 1. 验证用户是否存在及其ID
SELECT id, username, real_name, community_id FROM users WHERE username = 'xiaoming';

-- 2. 验证用户是否在社区成员表中（替换 <user_id> 为上一步查询到的 ID）
-- 假设 xiaoming 的 ID 是 X
SELECT * FROM community_members WHERE user_id = (SELECT id FROM users WHERE username = 'xiaoming');

-- 3. 检查社区成员表中的状态
-- status: 0-待审核, 1-已通过, 2-已拒绝
-- 如果 status 为 1 (已通过) 但 users 表中 community_id 为 NULL，说明数据不一致。

-- 4. 修复脚本 (如果发现 status=1 但 community_id IS NULL)
UPDATE users 
SET community_id = (
    SELECT community_id 
    FROM community_members 
    WHERE user_id = users.id AND status = 1 
    ORDER BY apply_time DESC 
    LIMIT 1
)
WHERE username = 'xiaoming' AND community_id IS NULL;

-- 5. 验证公告数据 (确保有置顶公告)
SELECT * FROM announcements WHERE community_id IN (1, 2, 3, 4, 5) ORDER BY is_top DESC, publish_time DESC LIMIT 5;
