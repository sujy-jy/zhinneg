-- 插入垃圾信息数据
INSERT INTO garbage_info (name, category, description, processing_method, carbon_reduction_coefficient, unit) VALUES
('塑料瓶', '可回收垃圾', '常见的饮料包装容器', '清洗干净后投放至可回收垃圾桶', 0.1, '个'),
('废电池', '有害垃圾', '含有重金属的废弃电池', '投放至有害垃圾桶，避免污染环境', -0.05, '个'),
('苹果皮', '厨余垃圾', '水果皮屑', '投放至厨余垃圾桶，可用于堆肥', 0.02, 'kg'),
('废纸巾', '其他垃圾', '使用过的纸巾', '投放至其他垃圾桶', -0.01, '张'),
('易拉罐', '可回收垃圾', '金属饮料罐', '清洗干净后投放至可回收垃圾桶', 0.08, '个'),
('温度计', '有害垃圾', '含有水银的废弃温度计', '投放至有害垃圾桶，避免污染环境', -0.1, '个'),
('鱼骨', '厨余垃圾', '食物残渣', '投放至厨余垃圾桶，可用于堆肥', 0.01, 'kg'),
('烟蒂', '其他垃圾', '废弃烟头', '投放至其他垃圾桶', -0.02, '个'),
('旧衣服', '可回收垃圾', '不再穿着的衣物', '清洗干净后投放至可回收垃圾桶或捐赠', 0.5, '件'),
('过期药品', '有害垃圾', '超过有效期的药品', '投放至有害垃圾桶，避免污染环境', -0.03, '盒'),
('剩菜剩饭', '厨余垃圾', '未食用完的食物', '投放至厨余垃圾桶，可用于堆肥', 0.1, 'kg'),
('陶瓷碎片', '其他垃圾', '破损的陶瓷制品', '投放至其他垃圾桶', -0.05, 'kg'),
('塑料袋', '其他垃圾', '常见的塑料包装袋', '投放至其他垃圾桶', -0.05, '个');

-- 插入垃圾盲盒题目数据
INSERT INTO blind_box_question (question, category, tip, difficulty) VALUES
('以下哪种垃圾属于可回收垃圾？', '可回收垃圾', '可回收垃圾是指适宜回收利用和资源化利用的生活废弃物', 1),
('以下哪种垃圾属于有害垃圾？', '有害垃圾', '有害垃圾是指对人体健康或者自然环境造成直接或者潜在危害的生活废弃物', 1),
('以下哪种垃圾属于厨余垃圾？', '厨余垃圾', '厨余垃圾是指居民日常生活及食品加工、饮食服务等活动中产生的垃圾', 1),
('以下哪种垃圾属于其他垃圾？', '其他垃圾', '其他垃圾是指除可回收物、有害垃圾、厨余垃圾以外的其他生活废弃物', 1),
('废纸箱属于哪类垃圾？', '可回收垃圾', '废纸箱属于可回收垃圾，应投放到可回收垃圾桶中', 1),
('废灯管属于哪类垃圾？', '有害垃圾', '废灯管含有汞等有害物质，属于有害垃圾', 1),
('瓜果皮属于哪类垃圾？', '厨余垃圾', '瓜果皮属于厨余垃圾，可以进行堆肥处理', 1),
('烟蒂属于哪类垃圾？', '其他垃圾', '烟蒂属于其他垃圾，应投放到其他垃圾桶中', 1),
('易拉罐属于哪类垃圾？', '可回收垃圾', '易拉罐属于可回收垃圾，应投放到可回收垃圾桶中', 2),
('过期药品属于哪类垃圾？', '有害垃圾', '过期药品属于有害垃圾，应投放到有害垃圾桶中', 2),
('茶叶渣属于哪类垃圾？', '厨余垃圾', '茶叶渣属于厨余垃圾，可以进行堆肥处理', 2),
('尘土属于哪类垃圾？', '其他垃圾', '尘土属于其他垃圾，应投放到其他垃圾桶中', 2),
('废旧家电属于哪类垃圾？', '可回收垃圾', '废旧家电含有大量可回收金属和塑料，属于可回收垃圾', 3),
('废油漆属于哪类垃圾？', '有害垃圾', '废油漆含有有害化学物质，属于有害垃圾', 3),
('大骨头属于哪类垃圾？', '其他垃圾', '大骨头难以降解，属于其他垃圾', 3),
('污染纸张属于哪类垃圾？', '其他垃圾', '被污染的纸张无法回收，属于其他垃圾', 3);

-- 插入区域数据
INSERT INTO regions (region_name, classification_rule, created_at) VALUES
('上海', '上海垃圾分类标准：可回收物、有害垃圾、湿垃圾、干垃圾', NOW()),
('北京', '北京垃圾分类标准：可回收物、有害垃圾、厨余垃圾、其他垃圾', NOW());

-- 插入社区数据
INSERT INTO communities (community_name, address, region_id, contact_info, created_at) VALUES
('阳光小区', '上海市浦东新区阳光路123号', 1, '物业电话：021-12345678', NOW()),
('绿城小区', '北京市朝阳区绿城路456号', 2, '物业电话：010-87654321', NOW());

-- 插入投放点数据
INSERT INTO disposal_points (point_name, address, longitude, latitude, region_id, operating_hours, created_at) VALUES
('阳光小区东门投放点', '上海市浦东新区阳光路100号', 121.123456, 31.123456, 1, '{"可回收物":"周一至周日 06:00-22:00","有害垃圾":"周一至周日 06:00-22:00","湿垃圾":"周一至周日 06:00-22:00","干垃圾":"周一至周日 06:00-22:00"}', NOW()),
('阳光小区西门投放点', '上海市浦东新区阳光路200号', 121.124456, 31.124456, 1, '{"可回收物":"周一至周日 06:00-22:00","有害垃圾":"周一至周日 06:00-22:00","湿垃圾":"周一至周日 06:00-22:00","干垃圾":"周一至周日 06:00-22:00"}', NOW()),
('绿城小区南门投放点', '北京市朝阳区绿城路400号', 116.123456, 39.123456, 2, '{"可回收物":"周一至周日 06:00-22:00","有害垃圾":"周一至周日 06:00-22:00","厨余垃圾":"周一至周日 06:00-22:00","其他垃圾":"周一至周日 06:00-22:00"}', NOW());

-- 插入科普信息数据
INSERT INTO science_info (title, content, category, region, created_at) VALUES
('垃圾分类的意义', '垃圾分类可以减少环境污染、提高资源利用率、降低处理成本。通过分类投放、分类收集、分类运输、分类处理，实现垃圾减量化、资源化、无害化。', '意义', '全国', NOW()),
('可回收物的处理方式', '可回收物经过分拣、清洗、破碎、熔炼等工艺处理后，可以重新制成新的产品，实现资源循环利用。', '处理方式', '全国', NOW()),
('有害垃圾的危害', '有害垃圾如果处理不当，会污染土壤、水源和空气，对人体健康造成危害。因此必须进行专门的无害化处理。', '危害', '全国', NOW()),
('厨余垃圾的资源化利用', '厨余垃圾可以通过厌氧发酵产生沼气，用于发电或供热；发酵后的残渣可以制成有机肥料，用于农业生产。', '资源化利用', '全国', NOW());

-- 插入环保商品示例数据
INSERT INTO eco_products (product_name, brand, category, description, ingredients, packaging_info, production_carbon_emission, transport_carbon_emission, total_carbon_emission, disposal_instructions, recycling_info, hazardous_materials, created_at) VALUES
('某品牌洗发水', '某品牌', '个人护理用品', '天然植物精华洗发水，温和清洁不伤发', '水、月桂醇聚醚硫酸酯钠、椰油酰胺丙基甜菜碱、氯化钠', '瓶身：PET塑料（可回收） 瓶盖：PP塑料（可回收）', 0.2, 0.1, 0.3, '包装为PET塑料，属于可回收垃圾，建议清洁后投放至可回收垃圾桶', 'PET塑料瓶可回收制成新的塑料制品', '无有害物质', NOW()),
('环保牙膏', '绿色品牌', '个人护理用品', '竹炭去渍牙膏，天然薄荷清香', '碳酸钙、山梨醇、水、甘油、月桂醇硫酸酯钠', '包装：铝塑复合管（较难回收）', 0.15, 0.05, 0.2, '铝塑复合管较难分离回收，建议投放至其他垃圾桶', '目前铝塑复合材料回收技术尚不成熟，建议关注新型环保包装', '无有害物质', NOW());

-- 插入绿色替代品示例数据
INSERT INTO green_alternatives (original_product, original_category, alternative_product, alternative_category, brand, description, original_carbon_emission, alternative_carbon_emission, carbon_saving, original_degradation_time, alternative_degradation_time, disposal_instructions, purchase_link, created_at) VALUES
('塑料袋', '其他垃圾', '可降解环保袋', '其他垃圾', '环保品牌', '由可降解材料制成的环保购物袋', 0.1, 0.05, 0.05, '超200年', '3个月', '属于其他垃圾，但可自然降解，对环境友好', 'https://example.com/biodegradable-bag', NOW()),
('塑料袋', '其他垃圾', '竹纤维袋', '其他垃圾', '天然品牌', '由竹纤维制成的环保购物袋', 0.1, 0.03, 0.07, '超200年', '1-2个月', '属于其他垃圾，但可自然降解，对环境友好', 'https://example.com/bamboo-bag', NOW()),
('一次性餐具', '其他垃圾', '竹制餐具', '其他垃圾', '天然品牌', '由天然竹子制成的一次性餐具', 0.05, 0.02, 0.03, '超100年', '6个月', '属于其他垃圾，但可自然降解，对环境友好', 'https://example.com/bamboo-utensils', NOW()),
('普通塑料瓶', '可回收垃圾', '可降解水瓶', '其他垃圾', '环保品牌', '由可降解材料制成的便携水瓶', 0.08, 0.04, 0.04, '超200年', '6个月', '属于其他垃圾，但可自然降解，对环境友好', 'https://example.com/biodegradable-bottle', NOW()),
('泡沫塑料', '其他垃圾', '纸质包装材料', '可回收垃圾', '绿色包装', '由再生纸制成的缓冲包装材料', 0.15, 0.06, 0.09, '超100年', '2-3个月', '属于可回收垃圾，易于回收再利用', 'https://example.com/paper-packaging', NOW());

-- 插入更多环保替代品数据，以增强分类推荐能力
INSERT INTO green_alternatives (original_product, original_category, alternative_product, alternative_category, brand, description, original_carbon_emission, alternative_carbon_emission, carbon_saving, original_degradation_time, alternative_degradation_time, disposal_instructions, purchase_link, created_at) VALUES
('废纸巾', '其他垃圾', '竹纤维纸巾', '其他垃圾', '天然品牌', '由竹纤维制成的环保纸巾', 0.02, 0.01, 0.01, '1-2个月', '1个月', '属于其他垃圾，但可自然降解，对环境友好', 'https://example.com/bamboo-tissue', NOW()),
('废纸巾', '其他垃圾', '有机棉手帕', '其他垃圾', '手工品牌', '由有机棉制成的可重复使用手帕', 0.02, 0.001, 0.019, '1-2个月', '可重复使用', '属于其他垃圾，但可重复使用，减少浪费', 'https://example.com/cotton-handkerchief', NOW()),
('烟蒂', '其他垃圾', '电子烟', '其他垃圾', '科技品牌', '可充电电子烟，减少一次性烟蒂', 0.1, 0.02, 0.08, '不可降解', '可重复使用', '属于其他垃圾，但可重复使用，减少浪费', 'https://example.com/e-cigarette', NOW());

-- 插入虚拟绿色商品数据
INSERT INTO green_products (name, description, price, carbon_reduction, points_ratio, image_url, created_at) VALUES
('可降解垃圾袋', '由可降解材料制成的环保垃圾袋，30个装', 200, 0.5, 3, '/images/degradable_bag.jpg', NOW()),
('竹制餐具套装', '由天然竹子制成的一次性餐具套装，包含碗、盘、筷子、勺子', 350, 0.8, 3, '/images/bamboo_ware_set.jpg', NOW()),
('无塑包装零食礼盒', '采用无塑料包装的有机坚果零食礼盒', 500, 0.3, 3, '/images/plastic_free_packaged.jpg', NOW()),
('环保购物袋', '由可回收材料制成的时尚购物袋，5个装', 150, 0.2, 3, '/images/eco_friendly_shopping_bag.jpg', NOW()),
('竹纤维毛巾', '由天然竹纤维制成的抗菌毛巾', 280, 0.4, 3, '/images/bamboo_fiber_towel.jpg', NOW()),
('太阳能充电宝', '内置太阳能板的便携式充电宝', 800, 1.2, 3, '/images/solar_power_bank.jpg', NOW()),
('可降解牙刷', '由玉米淀粉等可降解材料制成的环保牙刷，3支装', 120, 0.1, 3, '/images/biodegradable_toothbrush.jpg', NOW()),
('竹制砧板', '由天然竹子制成的抗菌砧板', 300, 0.6, 3, '/images/bamboo_chopping_board.jpg', NOW()),
('环保保温杯', '由不锈钢制成的双层保温杯，无塑料部件', 450, 0.7, 3, '/images/eco_water_bottle.jpg', NOW()),
('有机棉T恤', '由100%有机棉制成的舒适T恤', 380, 0.9, 3, '/images/organic_cotton_tshirt.jpg', NOW()),
('可重复使用硅胶食品袋', '食品级硅胶制成，可重复使用的食品储存袋，5件套', 250, 0.3, 3, '/images/biodegradable_toothbrush.jpg', NOW()),
('椰子纤维床垫', '由天然椰子纤维制成的环保床垫', 1200, 2.0, 3, '/images/coconut_mattress.jpg', NOW()),
('竹纤维床单', '由天然竹纤维制成的透气抗菌床单', 550, 0.8, 3, '/images/bamboo_bed_sheet.jpg', NOW()),
('可降解花盆', '由可降解材料制成的植物花盆，可直接种植', 80, 0.15, 3, '/images/biodegradable_plant_pot.jpg', NOW()),
('再生玻璃水杯', '由回收玻璃制成的透明水杯', 200, 0.4, 3, '/images/recycled_glass_cup.jpg', NOW()),
('环保笔记本', '由再生纸和天然装订材料制成的笔记本', 60, 0.25, 3, '/images/eco_notebook.jpg', NOW()),
('竹制办公用品套装', '包含竹制笔筒、尺子、文件夹等的办公用品套装', 280, 0.5, 3, '/images/bamboo_office_supply_set.jpg', NOW()),
('太阳能庭院灯', '利用太阳能充电的LED庭院灯', 350, 0.9, 3, '/images/solar_garden_lamp.jpg', NOW());

-- 插入虚拟交易记录示例数据（可选）
-- INSERT INTO virtual_transactions (user_id, product_id, product_name, amount, points_earned, carbon_reduction, transaction_time, status) VALUES
-- (1, 1, '可降解垃圾袋', 200, 600, 0.5, NOW(), 'SUCCESS');
