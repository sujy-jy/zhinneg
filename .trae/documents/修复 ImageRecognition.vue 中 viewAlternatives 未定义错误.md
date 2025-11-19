## 问题
- 页面模板使用了 @click="viewAlternatives"，但在 setup() 返回对象中未正确暴露该方法，导致运行时报错

## 修复方案
- 在 ImageRecognition.vue 的 setup() 中，确保定义 const viewAlternatives = async () => {...}
- 在 setup() 的返回对象中，显式返回 viewAlternatives，使模板可访问
- 同步确认无残留旧方法（如 goToAlternatives）引用

## 验证
- 重新打开图像识别页面，页面不再报错；点击“查看替代品”能正常触发方法逻辑