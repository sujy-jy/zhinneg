## 背景视觉实现
- 渐变底色：在 `.blind-box` 根容器应用柔和绿色/浅蓝渐变（如 `#E8F5E9 → #C8E6C9 → #E3F2FD`），避免高饱和导致视觉疲劳
- 低干扰纹理：叠加极低不透明度的 SVG 微噪点/圆点纹理（data-URI），提升质感且不影响性能
- 轻动效（可选）：背景位置或角度以 20–30s 极慢速缓动，增添灵动但不分散注意力（移动端禁用或降低频率）
- 主题变量：提取 CSS 变量 `--bg-start`、`--bg-end`、`--noise-opacity`、`--card-bg`，并支持深色模式在 `[data-theme="dark"]` 下切换为深绿/深蓝（如 `#1B5E20/#263238`）

## 卡片与层次
- 卡片层：为 `.game-card/.setup-card/.wrong-answers-card` 统一加 `background: rgba(255,255,255,0.65); backdrop-filter: blur(6px);`，保证内容对比与可读性
- 内容分隔：适当使用 `el-divider` 分隔 HUD/题目/选项/说明区域，增强层次

## Element 组件丰富内容
- 顶部粘附导航：`el-affix + el-menu` 提供锚点（设置/游戏/结算/错题）快速跳转
- 统计信息：在 HUD 下增加 `el-descriptions` 显示得分、进度、难度、题量、倒计时参数；正确率用 `el-tag` 辅助标识
- 提示与说明：保留 `el-popover` 的简要规则；将“垃圾分类小贴士”改为 `el-collapse` 折叠组
- 空状态：错题本无数据时改用 `el-empty`；分页保留 `el-pagination`
- 反馈卡：在反馈阶段使用 `el-result` 或 `el-alert`（success/error）视觉化正确/错误
- 回到顶部：页面底部加入 `el-backtop` 提升长内容可用性

## 模板与样式落地（概述）
- 在 BlindBox.vue `<style scoped>` 中：
  - `.blind-box` 设置线性渐变 + SVG 纹理叠加，`background-blend-mode: soft-light`
  - 追加 `@keyframes bgDrift`（可选），并在桌面端应用
  - 卡片类统一半透明背景与 blur；深色主题变量覆盖
- 在 `<template>` 中：
  - `el-affix` 导航置于 `el-page-header` 下方
  - HUD 下方插入 `el-descriptions` 的统计信息块
  - 将“提示/说明”模块整理为 `el-collapse` 面板
  - 错题本空状态 `el-empty` 与分页保持

## 交互与逻辑不变
- 保持现有：键盘操作、倒计时、题量与难度配置、奖励发放、结束弹窗仅显示“本次获得 X 环保币”、错题分页等
- 仅样式与结构增强，不改动业务数据结构与接口

## 验收
- 页面背景更有层次，卡片内容对比明显，整体清爽不喧宾夺主
- 导航、统计、折叠与空状态使信息更易读，交互更友好
- 动效在桌面端轻微可感，移动端流畅无性能负担