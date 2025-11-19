## 问题原因
- `ElProgress` 的 `percentage` 需要 0–100 的数字；当前值为 `NaN`，常见原因：
  - API返回值为 `null/undefined/string` 导致 `Number(...)` 失败
  - 计算公式中出现 `目标值为0/undefined` → `current/target` 变为 `Infinity/NaN`
  - 加载中就渲染进度条，数据尚未填充

## 修复方案
1) 计算百分比前做健壮性处理：
```js
const goalPercent = computed(() => {
  const cur = Number(monthCarbon.value ?? 0)
  const goal = Number(monthGoal.value ?? 0)
  if (!Number.isFinite(cur) || !Number.isFinite(goal) || goal <= 0) return 0
  return Math.min(100, Math.max(0, Math.round((cur / goal) * 100)))
})
```
- 保证 `percentage` 始终为数字，目标缺失或为0时返回0

2) API赋值时做数值化与默认值：
```js
const loadFootprint = async () => {
  const res = await carbonAPI.getCarbonFootprint()
  monthCarbon.value = Number(res.data?.monthCarbon ?? 0)
  monthGoal.value = Number(res.data?.monthGoal ?? 0)
  weekCarbon.value = Number(res.data?.weekCarbon ?? 0)
  todayCarbon.value = Number(res.data?.todayCarbon ?? 0)
}
```

3) 进度条渲染与状态：
```html
<ElProgress :percentage="goalPercent" :status="goalPercent >= 100 ? 'success' : ''" :stroke-width="20" />
<div v-if="monthGoal === 0" class="hint">未设置本月目标</div>
```
- 目标为0时显示提示，不显示错误状态

4) 加载骨架与容错：
- 在数据加载前显示 `ElSkeleton` 或占位卡；加载后再渲染进度条

## 验证
- 目标为0/缺失时百分比回退为0且显示“未设置目标”
- API返回字符串数值时仍能计算；无 NaN 警告
- 达成目标时进度条切换为 `success` 状态

## 改动范围
- 前端 CarbonFootprint.vue：computed 百分比、API赋值、渲染容错
- 不改动后端接口契约