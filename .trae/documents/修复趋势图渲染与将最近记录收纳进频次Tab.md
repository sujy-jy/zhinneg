## 问题与目标
- 趋势图不显示：由于骨架屏切换时图表容器未渲染，绘制发生在 `chart.value` 为空的时机
- 最近记录隐藏：将“最近记录”收纳到频次统计卡片的 Tab 中，默认不展示，按需切换

## 解决方案
1. 修复趋势图渲染时机
- 在 `loadCarbonData` 成功与异常路径中：先将 `loading=false`，再 `await nextTick()`，然后调用 `drawChart()` 与 `drawFreqChart()`，确保 DOM 已渲染
- 引入 `nextTick`（仅前端改动）

2. 将最近记录移入频次卡片 Tab
- 在频次卡片的 `el-tabs` 中新增 `name="recent"` 的 TabPane“最近记录”
- 当 `frequencyTab !== 'recent'` 时渲染环形图；为 `recent` 时渲染最近记录表格
- 移除顶部区域的独立“最近记录”卡片，避免重复

## 变更范围
- 仅修改 `frontend/garbage-sort/src/views/CarbonFootprint.vue` 模板/脚本
- 不更改后端与接口

## 验收
- 趋势图正常显示，且切换骨架后渲染稳定
- 最近记录通过频次卡片的 Tab 切换显示/隐藏，默认展示频次图