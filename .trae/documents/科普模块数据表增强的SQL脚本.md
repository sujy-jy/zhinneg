## DDL：science_info 表增强
```sql
ALTER TABLE science_info 
  ADD COLUMN cover_image_url VARCHAR(500) NULL,
  ADD COLUMN source VARCHAR(255) NULL,
  ADD COLUMN tags VARCHAR(255) NULL,
  ADD COLUMN views INT NOT NULL DEFAULT 0,
  ADD COLUMN likes INT NOT NULL DEFAULT 0;

-- 可选：索引提升搜索效率
CREATE INDEX idx_science_title ON science_info (title);
CREATE INDEX idx_science_tags ON science_info (tags);
```

## DML：示例数据（带封面/来源/标签）
```sql
INSERT INTO science_info (title, content, category, region, publish_time, is_read, cover_image_url, source, tags, views, likes)
VALUES 
('塑料瓶如何回收？', '清洗后压扁，投入可回收垃圾桶；瓶盖与标签分离更利于再生。', '可回收垃圾', '全国', NOW(), 0, '/images/recycled_glass_cup.jpg', '国家资源回收指南', '回收,塑料,PET', 12, 3),
('废旧电池的危害与处理', '含重金属，必须投放有害垃圾专用收集箱或回收点。', '有害垃圾', '全国', NOW(), 0, '/images/used_batteries.png', '环保部科普', '有害,电池,重金属', 20, 8),
('厨余垃圾堆肥入门', '厨余垃圾可厌氧发酵产沼气或做堆肥，减少填埋。', '厨余垃圾', '上海', NOW(), 0, '/images/apple_peel.png', '绿色生活指南', '厨余,堆肥,沼气', 8, 2),
('污染纸张为何不可回收', '被油污或水浸的纸张纤维结构受损，难以再生。', '其他垃圾', '北京', NOW(), 0, '/images/eco_notebook.jpg', '再生纸协会', '纸张,回收,不可回收', 5, 1);
```

## 说明
- 已与后端实体字段对齐（cover_image_url/source/tags/views/likes）并支持检索/热门统计
- 若生产环境存在数据量较大场景，建议后续将 tags 拆分至关联表 `science_tags` 与 `science_article_tags` 做多值查询优化