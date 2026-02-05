# 智慧社区垃圾分类管理平台 - 数据库设计文档 (补充版)

## 1. 概述
本文档描述了为支持社区化管理功能所需的数据库变更，包括现有表的修改和新表的创建。

## 2. 实体关系图 (ERD 简述)
*   **User** (N) <--> (1) **Community**
*   **Community** (1) <--> (N) **Announcement**
*   **Community** (1) <--> (N) **Activity**
*   **User** (N) <--> (N) **Activity** (via **ActivitySignup**)
*   **User** (1) <--> (N) **GarbageRecord**

## 3. 表结构变更

### 3.1 用户表 (users) - 修改
| 字段名 | 类型 | 描述 | 变更说明 |
| :--- | :--- | :--- | :--- |
| community_id | BIGINT | 所属社区ID | 设为必填（业务逻辑控制） |
| status | INT | 状态 | 新增：0-待审核, 1-激活, 2-禁用 |
| role | VARCHAR | 角色 | 扩展枚举：RESIDENT, COMMUNITY_ADMIN, SUPER_ADMIN |

### 3.2 垃圾投放记录表 (garbage_records) - 修改
| 字段名 | 类型 | 描述 | 变更说明 |
| :--- | :--- | :--- | :--- |
| status | INT | 审核状态 | 新增：0-待审核, 1-已通过, 2-已拒绝 |
| audit_time | DATETIME | 审核时间 | 新增 |
| auditor_id | BIGINT | 审核人ID | 新增 |
| reject_reason | VARCHAR | 拒绝原因 | 新增 |
| image_url | VARCHAR | 投放凭证图 | 确保存储路径 |

### 3.3 社区公告表 (announcements) - 新增
| 字段名 | 类型 | 约束 | 描述 |
| :--- | :--- | :--- | :--- |
| id | BIGINT | PK | 主键 |
| community_id | BIGINT | FK | 所属社区 |
| title | VARCHAR(100) | NOT NULL | 标题 |
| content | TEXT | NOT NULL | 内容 |
| is_top | BOOLEAN | DEFAULT 0 | 是否置顶 |
| publish_time | DATETIME | | 发布时间 |
| created_at | DATETIME | | 创建时间 |

### 3.4 社区活动表 (activities) - 新增
| 字段名 | 类型 | 约束 | 描述 |
| :--- | :--- | :--- | :--- |
| id | BIGINT | PK | 主键 |
| community_id | BIGINT | FK | 所属社区 |
| title | VARCHAR(100) | NOT NULL | 活动名称 |
| description | TEXT | | 活动详情 |
| location | VARCHAR(255) | | 活动地点 |
| start_time | DATETIME | NOT NULL | 开始时间 |
| end_time | DATETIME | NOT NULL | 结束时间 |
| max_participants | INT | | 最大人数 |
| status | INT | | 0-报名中, 1-进行中, 2-已结束 |

### 3.5 活动报名表 (activity_signups) - 新增
| 字段名 | 类型 | 约束 | 描述 |
| :--- | :--- | :--- | :--- |
| id | BIGINT | PK | 主键 |
| activity_id | BIGINT | FK | 活动ID |
| user_id | BIGINT | FK | 用户ID |
| signup_time | DATETIME | | 报名时间 |
| status | INT | | 0-已报名, 1-已签到, 2-已取消 |

## 4. SQL 脚本
（见 `V2__Community_Features.sql`）
