-- 插入基础垃圾信息数据
INSERT INTO garbage_info (name, category, description, processing_method, similar_items) VALUES
('塑料瓶', '可回收物', '常见的可回收塑料制品', '清洗干净后投放至可回收物垃圾桶', '饮料瓶,洗发水瓶'),
('废纸箱', '可回收物', '纸质包装材料', '压扁后投放至可回收物垃圾桶', '快递盒,报纸'),
('剩菜剩饭', '厨余垃圾', '食物残渣', '沥干水分后投放至厨余垃圾桶', '果皮,菜叶'),
('废旧电池', '有害垃圾', '含有重金属的废弃电池', '投放至有害垃圾收集点', '纽扣电池,充电电池'),
('烟蒂', '其他垃圾', '烟草废弃物', '投放至其他垃圾桶', '烟灰,包装纸');

-- 插入科普信息数据
INSERT INTO science_info (title, content, category, region, publish_time) VALUES
('垃圾分类小知识', '可回收物主要包括废纸、塑料、玻璃、金属和布料五大类...', '可回收物', '全国', NOW()),
('厨余垃圾处理方式', '厨余垃圾可以用来堆肥或生产沼气...', '厨余垃圾', '全国', NOW()),
('有害垃圾的危害', '废旧电池、废灯管等有害垃圾如处理不当会污染土壤和水源...', '有害垃圾', '全国', NOW());

-- 插入系统配置数据
INSERT INTO system_config (config_key, config_value, description) VALUES
('image_max_size', '2097152', '图像最大尺寸（2MB）'),
('region_default', '全国', '默认地区分类标准'),
('daily_push_time', '08:30', '每日科普推送时间');
