-- 垃圾分类挑战赛数据库表设计
-- 创建时间: 2026-03-22
-- 作者: 智能垃圾分类助手开发团队

-- 1. 挑战赛表
CREATE TABLE IF NOT EXISTS challenge (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '挑战赛ID',
    challenge_name VARCHAR(100) NOT NULL COMMENT '挑战赛名称',
    description TEXT COMMENT '挑战赛描述',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    challenge_type TINYINT NOT NULL DEFAULT 0 COMMENT '类型: 0-个人赛, 1-社区赛',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-未开始, 1-进行中, 2-已结束',
    total_points INT DEFAULT 0 COMMENT '总积分池',
    reward_config JSON COMMENT '奖励配置JSON',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_status (status),
    INDEX idx_time_range (start_time, end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='挑战赛表';

-- 2. 挑战赛参与表
CREATE TABLE IF NOT EXISTS challenge_participant (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '参与记录ID',
    challenge_id BIGINT NOT NULL COMMENT '挑战赛ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    community_id BIGINT COMMENT '社区ID（社区赛时必填）',
    total_score INT DEFAULT 0 COMMENT '总得分',
    correct_count INT DEFAULT 0 COMMENT '正确识别数',
    wrong_count INT DEFAULT 0 COMMENT '错误识别数',
    rank_position INT COMMENT '当前排名',
    joined_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '参与时间',
    last_updated DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    UNIQUE KEY uk_challenge_user (challenge_id, user_id),
    INDEX idx_community (community_id),
    INDEX idx_score (total_score DESC),
    FOREIGN KEY (challenge_id) REFERENCES challenge(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='挑战赛参与表';

-- 3. 挑战赛题目表
CREATE TABLE IF NOT EXISTS challenge_question (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '题目ID',
    challenge_id BIGINT NOT NULL COMMENT '挑战赛ID',
    question_type TINYINT NOT NULL DEFAULT 0 COMMENT '题目类型: 0-选择题, 1-图片识别, 2-判断题',
    question_text TEXT COMMENT '题目内容',
    options JSON COMMENT '选项（选择题时使用）',
    correct_answer VARCHAR(50) NOT NULL COMMENT '正确答案',
    image_url VARCHAR(255) COMMENT '题目图片URL（图片题时使用）',
    points INT DEFAULT 10 COMMENT '分值',
    difficulty TINYINT DEFAULT 1 COMMENT '难度: 1-简单, 2-中等, 3-困难',
    sort_order INT DEFAULT 0 COMMENT '题目顺序',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_challenge (challenge_id),
    INDEX idx_sort_order (sort_order),
    FOREIGN KEY (challenge_id) REFERENCES challenge(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='挑战赛题目表';

-- 4. 挑战赛答题记录表
CREATE TABLE IF NOT EXISTS challenge_answer_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '答题记录ID',
    challenge_id BIGINT NOT NULL COMMENT '挑战赛ID',
    question_id BIGINT NOT NULL COMMENT '题目ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    user_answer VARCHAR(50) COMMENT '用户答案',
    is_correct TINYINT COMMENT '是否正确: 0-错误, 1-正确',
    earned_points INT DEFAULT 0 COMMENT '获得积分',
    answer_time INT COMMENT '答题用时（秒）',
    answered_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '答题时间',
    INDEX idx_challenge_user (challenge_id, user_id),
    INDEX idx_question (question_id),
    FOREIGN KEY (challenge_id) REFERENCES challenge(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES challenge_question(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='挑战赛答题记录表';

-- 5. 插入示例挑战赛数据
INSERT INTO challenge (challenge_name, description, start_time, end_time, challenge_type, status, total_points, reward_config) VALUES
('春季垃圾分类知识大赛', '参与垃圾分类知识问答，赢取丰厚积分奖励！', '2026-03-20 00:00:00', '2026-03-30 23:59:59', 0, 1, 10000, '{"first": 3000, "second": 2000, "third": 1000, "top10": 500}'),
('社区环保PK赛', '社区之间的垃圾分类大比拼，看哪个社区更环保！', '2026-04-01 00:00:00', '2026-04-15 23:59:59', 1, 0, 50000, '{"first": 15000, "second": 10000, "third": 5000, "participation": 100}');

-- 6. 插入示例题目数据（为第一个挑战赛）
INSERT INTO challenge_question (challenge_id, question_type, question_text, options, correct_answer, points, difficulty, sort_order) VALUES
(1, 0, '以下哪种垃圾属于可回收物？', '["剩饭剩菜", "塑料瓶", "用过的纸巾", "破碎的陶瓷"]', '塑料瓶', 10, 1, 1),
(1, 0, '废电池应该投放到哪个垃圾桶？', '["可回收物", "厨余垃圾", "有害垃圾", "其他垃圾"]', '有害垃圾', 10, 1, 2),
(1, 0, '以下哪种垃圾属于厨余垃圾？', '["过期药品", "香蕉皮", "旧衣服", "废纸箱"]', '香蕉皮', 10, 1, 3),
(1, 2, '干净的纸张属于可回收物。', NULL, 'true', 5, 1, 4),
(1, 0, '过期化妆品属于什么垃圾？', '["可回收物", "厨余垃圾", "有害垃圾", "其他垃圾"]', '有害垃圾', 15, 2, 5),
(1, 0, '以下哪种垃圾不属于有害垃圾？', '["节能灯", "水银温度计", "玻璃瓶", "过期药品"]', '玻璃瓶', 15, 2, 6),
(1, 0, '大棒骨属于什么垃圾？', '["厨余垃圾", "可回收物", "有害垃圾", "其他垃圾"]', '其他垃圾', 20, 3, 7),
(1, 2, '宠物粪便应该冲入马桶，不属于垃圾分类范畴。', NULL, 'true', 10, 2, 8),
(1, 0, '以下哪种垃圾应该投放到其他垃圾桶？', '["剩饭剩菜", "破旧陶瓷碗", "废报纸", "易拉罐"]', '破旧陶瓷碗', 10, 1, 9),
(1, 0, '茶叶渣属于什么垃圾？', '["可回收物", "厨余垃圾", "有害垃圾", "其他垃圾"]', '厨余垃圾', 10, 1, 10);

-- 7. 创建视图：挑战赛排行榜
CREATE OR REPLACE VIEW v_challenge_ranking AS
SELECT 
    cp.challenge_id,
    cp.user_id,
    u.username,
    c.community_name,
    cp.total_score,
    cp.correct_count,
    cp.wrong_count,
    ROUND(cp.correct_count / (cp.correct_count + cp.wrong_count) * 100, 2) AS accuracy_rate,
    cp.rank_position,
    RANK() OVER (PARTITION BY cp.challenge_id ORDER BY cp.total_score DESC) AS real_rank
FROM challenge_participant cp
LEFT JOIN users u ON cp.user_id = u.id
LEFT JOIN communities c ON cp.community_id = c.id;

-- 8. 创建视图：社区挑战赛排名
CREATE OR REPLACE VIEW v_community_challenge_ranking AS
SELECT 
    cp.challenge_id,
    cp.community_id,
    c.community_name,
    COUNT(DISTINCT cp.user_id) AS participant_count,
    SUM(cp.total_score) AS total_score,
    SUM(cp.correct_count) AS total_correct,
    SUM(cp.wrong_count) AS total_wrong,
    ROUND(SUM(cp.correct_count) / (SUM(cp.correct_count) + SUM(cp.wrong_count)) * 100, 2) AS accuracy_rate,
    RANK() OVER (PARTITION BY cp.challenge_id ORDER BY SUM(cp.total_score) DESC) AS community_rank
FROM challenge_participant cp
LEFT JOIN communities c ON cp.community_id = c.id
WHERE cp.community_id IS NOT NULL
GROUP BY cp.challenge_id, cp.community_id, c.community_name;
