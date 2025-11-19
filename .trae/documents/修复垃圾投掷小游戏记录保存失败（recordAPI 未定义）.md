## 问题
- 报错：`ReferenceError: recordAPI is not defined`，出现在 `GarbageThrow.vue:421` 的 `recognizeGarbageWithoutScoring` 方法中。
- 原因：页面未导入 `recordAPI` 或使用了已移除的 `submitRecord` 方法名。

## 修复方案
- 在 `frontend/garbage-sort/src/views/GarbageThrow.vue`：
  1) 补充 `import { recordAPI } from '@/api/garbage'`；
  2) 将记录保存调用统一为 `recordAPI.saveRecord(payload)`，避免使用不存在的 `submitRecord`；
  3) `userId` 从 `localStorage.userId` 读取，若无则使用会话接口或兜底为 `'anonymous'`；
  4) 统一字段映射：`garbageName/category/confidence/description/processingMethod/carbonReductionCoefficient/recyclingValue/environmentalTip/degradationTime`，与后端 `/api/records/save` 保持一致。

## 验证
- 进入垃圾投掷小游戏，执行识别并保存记录，不再出现 `recordAPI is not defined` 报错；保存成功提示正常。

## 影响面
- 仅前端 `GarbageThrow.vue` 引入与方法调用修复，不影响其他页面。