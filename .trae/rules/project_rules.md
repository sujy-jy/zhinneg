## 项目规则

### 目标与范围
- 约束本仓库后端与前端的开发一致性、代码风格与协作流程
- 优先复用既有技术栈与已有模块，避免引入不必要的新依赖

### 目录与模块约定
- 后端主代码路径：src/main/java/com/atguigu/zhinenglajifenleizhushousheji
- 后端分层建议：controller、service、repository、entity、config、component
- 前端主项目路径：frontend/garbage-sort
- 前端页面路径：frontend/garbage-sort/src/views
- 前端接口封装：frontend/garbage-sort/src/api/garbage.js

### 技术栈约定
- 后端：Spring Boot 3.2.5，Java 17，Spring Data JPA + MyBatis-Plus
- 数据存储：MySQL 8.0，Redis 6.2
- 前端：Vue 3 + Vite 5，Element Plus（PC），Vant（移动）

### 编码与命名
- Java 按官方推荐规范与项目包结构组织
- 变量与方法命名清晰可读，避免无意义缩写
- 除非需求明确，不新增注释
- 前端组件使用语义化命名，文件名与组件名保持一致

### 接口与数据
- Controller 仅处理请求参数与响应，业务逻辑放在 Service
- 数据库字段与实体字段保持一致，变更需同步 SQL 与实体
- API 返回结构保持稳定，涉及变更需同步前端调用方

### 安全与配置
- 禁止在代码中硬编码敏感信息
- 配置项集中在 application.yml 或环境变量中管理
- 任何对外接口需进行必要的参数校验与权限控制

### 性能与质量
- 避免无必要的循环查询与重复请求
- 大列表接口支持分页，分页参数与返回结构保持统一
- 修改后检查前后端依赖与调用链，确保不破坏现有功能

### 测试与验证
- 后端测试：优先使用 Maven 测试命令
  - mvn test
- 若后端或前端提供了 lint/typecheck 命令，修改后需执行并确保通过
