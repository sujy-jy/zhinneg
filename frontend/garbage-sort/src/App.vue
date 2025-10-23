<template>
  <div id="app">
    <el-backtop :right="100" :bottom="100" />
    <router-view/>
    
    <!-- 新手引导弹窗 -->
    <el-dialog
      v-model="showGuide"
      title="使用指南"
      width="500px"
      :show-close="false"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div class="guide-content">
        <h3>欢迎使用智能垃圾分类助手</h3>
        <p>我们为您准备了以下功能：</p>
        <ul>
          <li>
            <el-tag type="success">图像识别</el-tag>
            拍照识别垃圾类型
          </li>
          <li>
            <el-tag type="primary">语音识别</el-tag>
            语音查询垃圾分类
          </li>
          <li>
            <el-tag type="warning">文字查询</el-tag>
            输入文字查询分类
          </li>
          <li>
            <el-tag type="danger">垃圾投掷</el-tag>
            游戏化学习分类知识
          </li>
        </ul>
        <p>在垃圾投掷游戏中，您可以：</p>
        <ol>
          <li>点击"投掷垃圾"按钮或按<kbd>空格键</kbd>投掷垃圾</li>
          <li>将垃圾图标拖拽到对应分类的垃圾桶中</li>
          <li>通过游戏学习垃圾分类知识</li>
        </ol>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-checkbox v-model="dontShowAgain">不再显示</el-checkbox>
          <el-button type="primary" @click="closeGuide">开始使用</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'App',
  data() {
    return {
      showGuide: false,
      dontShowAgain: false
    }
  },
  mounted() {
    // 检查是否需要显示新手引导
    const guideShown = localStorage.getItem('guideShown')
    const dontShow = localStorage.getItem('dontShowGuide') === 'true'
    
    if (!guideShown && !dontShow) {
      this.showGuide = true
    }
  },
  methods: {
    closeGuide() {
      this.showGuide = false
      localStorage.setItem('guideShown', 'true')
      if (this.dontShowAgain) {
        localStorage.setItem('dontShowGuide', 'true')
      }
    }
  }
}
</script>

<style>
#app {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  text-align: center;
  color: #2c3e50;
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
}

/* 滚动条样式 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-thumb {
  background: #c0c4cc;
  border-radius: 4px;
}

::-webkit-scrollbar-track {
  background: #f4f4f5;
  border-radius: 4px;
}

/* Element Plus 组件全局样式优化 */
.el-card {
  border: none;
  transition: all 0.3s ease;
}

.el-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12) !important;
}

.el-button {
  transition: all 0.3s ease;
}

.el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

/* 页面标题样式 */
.el-page-header {
  background: white;
  border-radius: 12px;
  padding: 15px 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.el-page-header__content {
  font-weight: 600;
  color: #303133;
}

/* 新手引导样式 */
.guide-content h3 {
  color: #303133;
  margin-bottom: 15px;
}

.guide-content ul, .guide-content ol {
  text-align: left;
  margin: 15px 0;
  padding-left: 20px;
}

.guide-content li {
  margin-bottom: 10px;
}

.guide-content .el-tag {
  margin-right: 8px;
}

.dialog-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

kbd {
  background-color: #f5f5f5;
  border: 1px solid #ccc;
  border-radius: 4px;
  padding: 2px 6px;
  font-family: monospace;
  box-shadow: 0 1px 1px rgba(0, 0, 0, 0.2);
}
</style>
