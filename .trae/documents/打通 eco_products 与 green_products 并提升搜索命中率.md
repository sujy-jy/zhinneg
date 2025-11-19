## 痛点
- eco_products 未与 green_products 关联，导致搜索不到绿色替代商品
- 数据量偏少，命中率低

## 数据层设计
- 新增映射表：`eco_green_map(eco_product_id, green_product_id, match_score)`，支持多对多与评分
- 可选：在 `eco_products` 增加外键 `primary_green_product_id`（快速直连最佳匹配）
- 建立唯一键与索引：`eco_products(product_name, brand)`、`green_products(name, brand)`，并加全文/前缀索引提升搜索

## 搜索服务改造
- 新增统一搜索接口（后端）：按名称/品牌搜索两表，并融合结果
  - 第一步：查询 `eco_products`，返回结构化信息
  - 补全：通过 `eco_green_map` 找到对应 `green_products`；若无映射，按名称/品牌相似度（规范化与分词、Levenshtein/前缀）在 `green_products` 回退匹配
  - 返回 DTO：`EcoProductSearchResultDTO{ ecoProduct, greenProductCandidates[], score }`
- 前端 `ecoProductAPI.searchEcoProducts` 保持不变，但后端返回包含绿色商品候选

## 数据补充与种子
- 批量导入：基础绿色商品（可降解垃圾袋、环保购物袋、可重复水杯、无磷洗衣粉、竹牙刷等）
- 建立初始映射规则：
  - 关键词映射：如“塑料袋→可降解垃圾袋”“洗发水→无硫硅环保洗发水”
  - 品牌映射：同品牌绿色系列优先
- 提供导入脚本（CSV/SQL）与简单管理接口（Admin：新增绿色商品与映射）

## 前端联动
- EcoProductSearch：展示绿色商品候选（存在则“去绿色商城购买”，不存在则提示创建映射）
- VirtualWallet（绿色商城）：接收 `recommend` 参数自动搜索；当 Eco 搜索无结果时显示绿色候选
- 保持余额校验与交易记录，用户可直接购买绿色商品

## 实施步骤
1) 数据库：创建 `eco_green_map` 表及索引；可选新增外键列
2) 后端：实现 `EcoProductSearchService` 融合搜索（两库查询与映射/相似度回退）
3) 后端：扩展 `/eco-products/search` 返回 DTO，包含 `greenProductCandidates`
4) 数据：导入基础绿色商品与初始映射
5) 前端：EcoProductSearch 展示绿色候选并跳转商城；VirtualWallet 接收 `recommend` 并搜索

## 验收标准
- 搜索“塑料袋/洗发水”等常见词至少返回一个绿色候选
- 无映射时仍能通过相似度回退在绿色商品库命中
- 从搜索页可直达商城完成购买并记录交易

## 风险与回退
- 映射缺失可被相似度回退兜底；评分门槛可调
- 数据量增长时加索引与分页；必要时引入简易全文检索