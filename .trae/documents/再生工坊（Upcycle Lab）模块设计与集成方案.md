## 模块概念
一个面向社区的可回收物再利用创意平台，用户可发布并学习将常见垃圾改造成实用/美观物品的方案（Upcycle），完成后获得生态币与碳减排积分；管理员负责审核与推荐，形成绿色生活实践的沉淀与传播。

## 价值与主题契合
- 直击“垃圾减量与再利用”，从“分类”延伸到“源头减量”，与现有识别、科普、碳足迹、虚拟钱包模块形成闭环。
- 社区参与与创意驱动，提升环保参与度与持续性，具备实际意义与趣味性。

## 核心功能
- 浏览与搜索：分类、难度、关键字、预估碳减排筛选；趋势榜（点赞+完成量加权）。
- 方案详情：材料清单、步骤图文、难度、工具、预估碳减排、标签、评论互动、收藏。
- 创作与提交流程：草稿→提交审核→通过后公开；支持步骤构建器与图片上传。
- 完成打卡：用户上传前后对比图与心得，系统计算奖励并存入虚拟钱包与碳足迹。
- 互动机制：点赞、评论、收藏；社区管理员推荐，进入趋势榜与首页展位。

## 数据模型（SQL 脚本）
```sql
-- Upcycle 方案
CREATE TABLE IF NOT EXISTS upcycle_project (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  title VARCHAR(200) NOT NULL,
  category VARCHAR(64) NOT NULL, -- paper/plastic/metal/glass/textile/other
  difficulty TINYINT NOT NULL DEFAULT 2, -- 1~5
  estimated_carbon_save DECIMAL(10,2) DEFAULT 0, -- kg CO2e
  required_tools VARCHAR(255),
  tags VARCHAR(255),
  cover_image_url VARCHAR(255),
  status VARCHAR(32) NOT NULL DEFAULT 'DRAFT', -- DRAFT/PENDING/APPROVED/REJECTED
  like_count INT NOT NULL DEFAULT 0,
  collect_count INT NOT NULL DEFAULT 0,
  completed_count INT NOT NULL DEFAULT 0,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 方案步骤
CREATE TABLE IF NOT EXISTS upcycle_step (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  project_id BIGINT NOT NULL,
  step_order INT NOT NULL,
  description TEXT NOT NULL,
  image_url VARCHAR(255),
  FOREIGN KEY (project_id) REFERENCES upcycle_project(id) ON DELETE CASCADE
);

-- 用户完成记录（打卡）
CREATE TABLE IF NOT EXISTS upcycle_submission (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  project_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  before_image_url VARCHAR(255),
  after_image_url VARCHAR(255),
  measured_carbon_save DECIMAL(10,2),
  note TEXT,
  completed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (project_id) REFERENCES upcycle_project(id) ON DELETE CASCADE
);

-- 点赞
CREATE TABLE IF NOT EXISTS upcycle_like (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  project_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_like (project_id, user_id),
  FOREIGN KEY (project_id) REFERENCES upcycle_project(id) ON DELETE CASCADE
);

-- 评论
CREATE TABLE IF NOT EXISTS upcycle_comment (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  project_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  content TEXT NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (project_id) REFERENCES upcycle_project(id) ON DELETE CASCADE
);

-- 收藏
CREATE TABLE IF NOT EXISTS upcycle_collection (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  project_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_collection (project_id, user_id),
  FOREIGN KEY (project_id) REFERENCES upcycle_project(id) ON DELETE CASCADE
);

-- 示例数据
INSERT INTO upcycle_project (user_id, title, category, difficulty, estimated_carbon_save, required_tools, tags, cover_image_url, status, like_count)
VALUES
(1, '废纸卷笔筒', 'paper', 1, 0.35, '剪刀/胶水', '居家,办公,美化', '/images/upcycle/paper_pencil_holder.jpg', 'APPROVED', 12),
(1, '塑料瓶自滴灌花盆', 'plastic', 2, 0.80, '剪刀/锥子/棉线', '园艺,省水,阳台', '/images/upcycle/auto_irrigation_planter.jpg', 'APPROVED', 20);

INSERT INTO upcycle_step (project_id, step_order, description, image_url) VALUES
(1, 1, '将废纸卷裁剪为等高段', NULL),
(1, 2, '按圆形粘合固定，形成筒身', NULL),
(1, 3, '装饰表面并晾干', NULL),
(2, 1, '塑料瓶一分为二，上半部分为储水器', NULL),
(2, 2, '棉线穿孔形成毛细引水', NULL),
(2, 3, '填充土壤与花苗，完成种植', NULL);
```

## 后端设计
- 新增包结构：`entity/upcycle/*`、`repository/upcycle/*`、`service/upcycle/*`、`controller/UpcycleController.java`。
- 流程：
  - 用户创建草稿 → 提交审核 → 管理员审核通过后公开；通过后允许点赞/评论/收藏。
  - 完成打卡：生成 `upcycle_submission` 记录，累加 `completed_count`；根据 `estimated_carbon_save` 或用户自行填写 `measured_carbon_save` 触发奖励。
- 与现有模块集成：
  - 虚拟钱包：调用现有 `VirtualWalletService` 或 `VirtualWalletController` 的余额/交易接口，为完成打卡发放生态币（公式示例：`coins = round(5 + carbon_save * 2)`）。
  - 碳足迹：写入 `CarbonFootprintController` 的新增接口或在 UpcycleService 内部新增集成点，记录碳减排。
- Redis 缓存：热点列表与趋势榜缓存 5 分钟；点赞数变更使用 `INCR` 累加并定时回刷。
- 审核权限：限定管理员角色可调用 `approve/reject`；如未启用 Spring Security，先在控制器层检查 `User.role` 或基于会话标识。

## REST API 合同
- `GET /api/upcycle/projects`：分页/筛选（`category`、`difficulty`、`q`、`minCarbon`、`sort=trending|latest`）。
- `GET /api/upcycle/projects/{id}`：详情（含步骤、评论、点赞状态）。
- `POST /api/upcycle/projects`：创建草稿。
- `PUT /api/upcycle/projects/{id}`：更新草稿。
- `POST /api/upcycle/projects/{id}/submit`：提交审核。
- `POST /api/upcycle/projects/{id}/approve` / `POST /api/upcycle/projects/{id}/reject`：管理员审核。
- `POST /api/upcycle/projects/{id}/like` / `DELETE /api/upcycle/projects/{id}/like`：点赞/取消。
- `POST /api/upcycle/projects/{id}/collect` / `DELETE /api/upcycle/projects/{id}/collect`：收藏/取消。
- `GET /api/upcycle/projects/{id}/comments` / `POST /api/upcycle/projects/{id}/comments`：评论读取/新增。
- `GET /api/upcycle/trending`：趋势榜。
- `POST /api/upcycle/submissions`：完成打卡，入参含 `projectId`、`beforeImageUrl`、`afterImageUrl`、`measuredCarbonSave`、`note`；返回奖励发放明细。

## 前端设计
- 路由：`/upcycle`（主列表）、`/upcycle/:id`（详情）、`/upcycle/editor`（创作）、`/admin/upcycle`（审核）。
- 组件与页面（使用 Element Plus + 可选 Bootstrap 辅助栅格）：
  - `UpcycleLab.vue`：筛选栏（`el-select`/`el-slider`/`el-input`），列表卡片（`el-card`/`el-image`），分页（`el-pagination`）。
  - `UpcycleDetail.vue`：头图/要点（`el-descriptions`），步骤（`el-steps`/`el-timeline`），互动区（点赞 `el-button`，评论 `el-comment` 实现），收藏（`el-button`）。
  - `UpcycleEditor.vue`：表单（`el-form`），步骤构建器（动态 `el-card` 列表），图片上传（`el-upload`）。
  - `UpcycleAdmin.vue`：审核表（`el-table`），查看详情抽屉（`el-drawer`），通过/驳回（`el-popconfirm`+`el-button`）。
  - 完成打卡弹窗：`el-dialog`（上传前后对比图与心得、碳减排数值）。
- API 封装：新增 `src/api/upcycle.js`，统一 `baseURL: /api`，方法与 REST 合同对应。
- 与现有页面集成：在 `GreenLifeCenter.vue` 增加入口卡片；在 `VirtualWallet.vue` 展示来自 Upcycle 的最新奖励；在 `CarbonFootprint.vue` 增加 Upcycle 渠道过滤。

## 奖励与碳减排集成
- 奖励公式：`coins = round(5 + min(estimated, measured) * 2)`，上限保护（如 100）。
- 碳足迹：向 `POST /api/carbon/add` 写入来源 `UPCYCLING` 与数值，支持统计与排名。

## 缓存与性能
- 趋势榜/热门列表使用 Redis 缓存 5 分钟。
- 点赞与收藏数写缓存在交互高峰期；定时任务回刷数据库（避免写放大）。

## 安全与权限
- 审核接口仅管理员可用；通用接口要求登录。
- 上传文件限制类型与大小（图片 `jpg/png/webp`，≤5MB）。
- 接口限流（如点赞/评论），防刷与重复点赞收藏唯一约束已在 SQL 体现。

## 迁移与落地步骤
1) 执行 SQL 脚本创建新表与示例数据。
2) 后端新增实体/仓库/服务/控制器；集成虚拟钱包与碳足迹服务。
3) 前端新增路由与页面组件；在 `GreenLifeCenter.vue` 增加入口卡片。
4) 接口联调与上传功能校验；完善缓存策略与定时回刷。
5) 管理端审核流程打通，上线试运行。

## 验证方案
- 接口联调：列表/详情/创作/审核/打卡/奖励发放/碳足迹写入全链路自测。
- 前端 UI：筛选交互、步骤构建器、上传、评论/点赞/收藏、分页与趋势榜。
- 性能：高并发点赞/收藏压测，观察 Redis 缓存与回刷任务。
- 数据一致性：点赞/收藏唯一约束与计数回刷核对。

## 变更范围与兼容性
- 新增表与后端/前端模块，不修改现有接口；仅在钱包与碳足迹处新增调用，保持向后兼容。

## 需要您的确认
- 是否采用该创意模块并将入口放置在绿色生活中心？
- 是否接受奖励公式与审核流程设计？
- 如确认，我将据此在后端与前端分别实现并提交。