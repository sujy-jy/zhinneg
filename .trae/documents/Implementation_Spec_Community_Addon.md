# 智慧社区垃圾分类管理平台 - 接口实现文档 (补充版)

## 1. 接口概览

### 1.1 社区管理 (Community Admin)
*   `GET /api/community/admin/records` - 获取待审核投放记录（分页、筛选）
*   `POST /api/community/admin/audit` - 审核投放记录（通过/拒绝）
*   `GET /api/community/admin/stats` - 获取社区统计数据
*   `POST /api/announcement` - 发布公告
*   `POST /api/activity` - 发布活动

### 1.2 用户端 (Resident)
*   `GET /api/community/announcements` - 获取社区公告
*   `GET /api/community/activities` - 获取社区活动列表
*   `POST /api/activity/signup` - 报名活动
*   `GET /api/user/community-status` - 获取用户社区状态（积分、排名）

## 2. 核心业务逻辑

### 2.1 审核投放记录
1.  **输入**：`recordId`, `status` (1-PASS, 2-REJECT), `reason` (可选)
2.  **校验**：
    *   当前用户是否为该社区的管理员。
    *   记录状态是否为 `0-PENDING`。
3.  **处理**：
    *   更新 `garbage_record` 表状态。
    *   **若通过**：
        *   调用 `VirtualWalletService.addPoints` 发放积分。
        *   更新用户累计减碳量。
    *   **若拒绝**：
        *   记录拒绝原因，通知用户（可选）。

### 2.2 发布活动
1.  **输入**：`title`, `description`, `startTime`, `endTime`, `location`
2.  **处理**：
    *   获取当前管理员所属 `community_id`。
    *   保存至 `activities` 表。

### 2.3 用户注册与绑定
1.  **输入**：`username`, `password`, `communityId`
2.  **处理**：
    *   创建用户，设置 `status = 1` (默认自动激活，或 0 需审核)。
    *   关联 `community_id`。
    *   初始化虚拟钱包。

## 3. 安全与权限
*   **Interceptor/Filter**：
    *   `/api/community/admin/**` 路径需校验用户角色是否为 `COMMUNITY_ADMIN`。
    *   数据查询需强制追加 `WHERE community_id = ?` 条件，防止越权访问。
