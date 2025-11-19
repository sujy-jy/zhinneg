## 改动内容
- 删除 /api/green-alternatives/by-record/{recordId} 接口
- 删除 GreenAlternativeService 中 getAlternativesByRecordId 方法及相关依赖注入
- 前端 API 移除 greenAlternativeAPI.getByRecord 方法（已移除按钮与调用）

## 修改文件
- src/main/java/.../controller/GreenAlternativeController.java：移除 by-record 映射方法
- src/main/java/.../service/GreenAlternativeService.java：移除 getAlternativesByRecordId 及 @Autowired SubstituteInfoRepository/GarbageRecordRepository/AiChatService
- frontend/garbage-sort/src/api/garbage.js：移除 greenAlternativeAPI.getByRecord

## 验证
- 构建后，后端不再暴露按记录ID查询替代品接口；前端无调用入口与方法，点击页面不会触发该请求