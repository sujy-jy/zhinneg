## 问题定位
- `ElProgress` 的 `percentage` 仍为 NaN，说明：
  1) API返回的 `monthCarbon/monthGoal` 未数值化或为空字符串/undefined
  2) 计算除数为 0（`goal=0`）或未就绪时参与计算
  3) 模板直接绑定原始值，而非经过健壮处理的计算值

## 修复要点
1) 统一数值化与默认值
```js
const toNum = v => {
  const n = Number(v)
  return Number.isFinite(n) ? n : 0
}

const todayCarbon = ref(0)
const weekCarbon = ref(0)
const monthCarbon = ref(0)
const monthGoal = ref(0)
const loading = ref(true)

const loadFootprint = async () => {
  try {
    const res = await carbonAPI.getCarbonFootprint()
    const d = res.data || {}
    todayCarbon.value = toNum(d.todayCarbon)
    weekCarbon.value = toNum(d.weekCarbon)
    monthCarbon.value = toNum(d.monthCarbon)
    monthGoal.value = toNum(d.monthGoal)
  } finally {
    loading.value = false
  }
}
```

2) 安全计算百分比（裁剪到 0–100）
```js
const goalPercent = computed(() => {
  const cur = toNum(monthCarbon.value)
  const goal = toNum(monthGoal.value)
  if (!Number.isFinite(cur) || !Number.isFinite(goal) || goal <= 0) return 0
  return Math.min(100, Math.max(0, Math.round((cur / goal) * 100)))
})
```

3) 渲染容错与状态控制
```html
<el-card class="summary-card">
  <template #header>
    <div class="card-header">本月减碳目标</div>
  </template>
  <el-skeleton v-if="loading" rows="2" animated />
  <div v-else>
    <el-progress
      :percentage="goalPercent"
      :status="goalPercent >= 100 ? 'success' : null"
      :stroke-width="20"
    />
    <div v-if="toNum(monthGoal) <= 0" class="hint">未设置本月目标</div>
  </div>
</el-card>
```
- 不传空字符串到 `status`；目标为 0 或缺失时百分比为 0，并显示提示

4) 动画（可选）
```js
const animatedPercent = ref(0)
watch(goalPercent, (val) => {
  const start = animatedPercent.value
  const end = toNum(val)
  const duration = 600
  const t0 = performance.now()
  const step = (t) => {
    const p = Math.min(1, (t - t0) / duration)
    animatedPercent.value = Math.round(start + (end - start) * p)
    if (p < 1) requestAnimationFrame(step)
  }
  requestAnimationFrame(step)
})
```
模板绑定 `animatedPercent`，同样通过数值化与裁剪保证合法值。

## 验证
- 目标缺失/为 0 → 进度条显示 0%，提示“未设置本月目标”，无警告
- 返回字符串数值 → 正常数值化与计算，无 NaN
- 加载中 → skeleton 占位，避免未就绪计算

## 改动范围
- 仅 CarbonFootprint.vue：统一数据数值化、健壮的百分比计算、模板容错与（可选）动画
- 无需改动后端接口