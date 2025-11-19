## 问题
- 模板使用了 @click="copyItemSteps(result)"，但 setup 中可能未定义或未返回该方法，或出现命名不一致（如模板用 copyItemSteps，脚本中为 copySteps）。

## 方案
1) 检查 ImageRecognition.vue：
- 确认方法在 <script> 的 setup() 内正确定义：const copyItemSteps = async (item) => {...}
- 确认在 setup() 的 return {...} 中包含 copyItemSteps
- 清理可能残留的 copySteps/toggleSteps 引用，避免未定义引用。

2) 如缺失则添加定义并在返回对象中暴露；保持与模板一致的命名。

## 验证
- 页面恢复渲染；点击“复制”按钮提示“已复制处理步骤”。