## 问题定位
- ElProgress 的 `percentage` 绑定到了一个非数值（NaN）。常见原因：
  1) `monthCarbon/monthGoal` 初始为 `undefined/null/''` 或尚未加载；
  2) 目标为 0 导致除以 0；
  3) 模板传入了空字符串到 `status`（如 `status=""`）。

## 改动文件
- `frontend/garbage-sort/src/views/CarbonFootprint.vue`

## 前端具体改动
1) 数值化工具与状态：
```js
const toNum = v => { const n = Number(v); return Number.isFinite(n) ? n : 0 }
const todayCarbon = ref(0), weekCarbon = ref(0), monthCarbon = ref(0), monthGoal = ref(0)
const loading = ref(true)
```
2) 加载并赋值（统一数值化）：
```js
const loadFootprint = async () => {
  try {
    const res = await carbonAPI.getCarbonFootprint()
    const d = res.data || {}
    todayCarbon.value = toNum(d.todayCarbon)
    weekCarbon.value  = toNum(d.weekCarbon)
    monthCarbon.value = toNum(d.monthCarbon)
    monthGoal.value   = toNum(d.monthGoal)
  } finally { loading.value = false }
}
onMounted(loadFootprint)
```
3) 安全计算百分比（裁剪到 0–100）：
```js
const goalPercent = computed(() => {
  const cur = toNum(monthCarbon.value)
  const goal = toNum(monthGoal.value)
  if (!Number.isFinite(cur) || !Number.isFinite(goal) || goal <= 0) return 0
  return Math.min(100, Math.max(0, Math.round((cur / goal) * 100)))
})
```
4) 模板渲染容错：
```html
<el-card class="summary-card">
  <template #header><div class="card-header">本月减碳目标</div></template>
  <el-skeleton v-if="loading" rows="2" animated />
  <div v-else>
    <el-progress :percentage="goalPercent" :status="goalPercent >= 100 ? 'success' : null" :stroke-width="20" />
    <div v-if="toNum(monthGoal) <= 0" class="hint">未设置本月目标</div>
  </div>
</el-card>
```
- 移除 `status=""`，使用 `null` 或不传，避免校验失败；
- 数据未加载时使用骨架屏，避免初始 NaN。

5) （可选）数字动画：
```js
const animatedPercent = ref(0)
watch(goalPercent, (val) => {
  const start = animatedPercent.value, end = toNum(val), duration = 600
  const t0 = performance.now()
  const step = (t) => { const p = Math.min(1, (t - t0) / duration); animatedPercent.value = Math.round(start + (end - start) * p); if (p < 1) requestAnimationFrame(step) }
  requestAnimationFrame(step)
})
// 模板绑定 :percentage="animatedPercent"
```

## 验证
- 目标为 0/缺失：进度条 0%，提示“未设置本月目标”，无 NaN 警告；
- 返回字符串数值：`toNum` 数值化后正常计算；
- 加载中：骨架屏展示，数据就绪后再渲染进度条。

## 影响面
- 仅前端页面逻辑增强与容错，不改动后端接口；
- 若其他位置也使用 `ElProgress`，可复用 `toNum` 与安全百分比计算模式。