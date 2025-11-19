## 问题定位
- 前端在 viewAlternatives 中用 `saved.data.id || saved.id` 取 ID，但后端返回的结构可能与预期不一致（有时直接返回实体，有时被拦截器包装），导致取不到 `id`
- 实际记录已写入 `garbage_record`，因此需要前端兜底查询最近一条记录的 ID

## 前端修复（ImageRecognition.vue）
- 在 viewAlternatives 中改为更稳健的取值与兜底逻辑：
```js
const savedResp = await recordAPI.saveRecord(payload)
const savedData = savedResp?.data ?? savedResp
let recordId = savedData?.id
if (!recordId) {
  const pageResp = await recordAPI.getRecordsByUserId(userId, 0, 1)
  const pageData = pageResp?.data ?? pageResp
  const list = pageData?.content ?? pageData ?? []
  recordId = list[0]?.id
}
if (!recordId) {
  ElMessage.error('无法获取识别记录ID'); return
}
const altRes = await greenAlternativeAPI.getByRecord(recordId)
```
- 说明：兼容 axios 返回值与直接数据两种形态，并在取不到 id 时按用户分页拿最近一条记录（倒序）

## 后端优化（可选但推荐）
- 在 `RecordController.saveRecord` 返回统一结构，增加 id 字段，减少前端取值差异：
```java
@PostMapping("/save")
public Map<String,Object> saveRecord(@RequestBody GarbageRecord record, HttpSession session) {
  Long userId = (Long) session.getAttribute("userId");
  if (userId != null) record.setUserId(userId.toString());
  GarbageRecord saved = recordService.saveRecord(record);
  return Map.of("success", true, "id", saved.getId(), "data", saved);
}
```
- 或新增 `GET /api/records/last?userId&garbageName` 返回最近一条匹配记录的 ID（避免分页解析）

## 验证
- 点击“查看替代品”能够正确获取记录ID并查询替代品；即使保存响应无 id，也可通过兜底查询拿到 id
- 后端优化上线后，前端可直接使用 `saved.data.id` 简化取值

## 影响范围
- 前端仅改动 `viewAlternatives` 方法逻辑；后端优化不影响其他接口契约（仅返回结构更友好）