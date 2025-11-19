## 改动内容
- 删除后端代码中与替代品表对应的文件：
  - entity：`src/main/java/com/atguigu/zhinenglajifenleizhushousheji/entity/SubstituteInfo.java`
  - repository：`src/main/java/com/atguigu/zhinenglajifenleizhushousheji/repository/SubstituteInfoRepository.java`
- 确认服务与控制器已无对 SubstituteInfo 的引用（之前已移除 by-record 接口与服务方法）
- 可选：提供数据库清理脚本以移除 `substitute_info` 表

## 验证
- 删除文件后进行后端编译检查，确保无残留引用导致编译失败
- 如需要彻底清理数据库，执行 `DROP TABLE substitute_info;`（生产环境谨慎）