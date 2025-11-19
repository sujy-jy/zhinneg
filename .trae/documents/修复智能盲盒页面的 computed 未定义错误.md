## 原因
- 在 `setup()` 中使用了 `computed`（用于错题本分页），但顶部未从 `vue` 导入 `computed`。

## 方案
- 将 `import { ref, onMounted, onUnmounted } from 'vue'` 修改为 `import { ref, computed, onMounted, onUnmounted } from 'vue'`。

## 变更范围
- 仅修改 `frontend/garbage-sort/src/views/BlindBox.vue` 的导入语句。

## 验收
- 页面不再报错；错题本分页正常工作；其他功能不受影响。