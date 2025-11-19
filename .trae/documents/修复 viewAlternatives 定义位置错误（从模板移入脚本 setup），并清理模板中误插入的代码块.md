## 问题
- viewAlternatives 方法被误插入到 <template> 区域，未在 <script setup> 中定义，导致运行时报错未定义

## 修复
- 删除模板中误插入的“const viewAlternatives = ...”代码块
- 在 <script> 的 setup() 中新增 viewAlternatives 方法定义，并保持在返回对象中暴露

## 验证
- 页面能正常渲染；点击“查看替代品”按钮触发后逻辑正常执行