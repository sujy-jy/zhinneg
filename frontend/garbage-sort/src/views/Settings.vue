<template>
  <div class="settings-page">
    <div class="page-bg">
      <div class="leaf leaf-1">🍃</div>
      <div class="leaf leaf-2">🌿</div>
      <div class="leaf leaf-3">🌱</div>
    </div>

    <div class="page-container">
      <div class="page-header">
        <div class="header-main">
          <div class="back-btn" @click="goBack">
            <el-icon><ArrowLeft /></el-icon>
            <span>返回</span>
          </div>
          <div class="title-wrapper">
            <div class="title-icon">
              <el-icon><Setting /></el-icon>
            </div>
            <div class="title-text">
              <h1 class="page-title">系统设置</h1>
              <p class="page-subtitle">定制您的绿色环保体验</p>
            </div>
          </div>
        </div>
      </div>

      <div class="settings-content">
        <el-row :gutter="24">
          <el-col :span="16">
            <div class="settings-card">
              <div class="card-header">
                <div class="header-title">
                  <el-icon><Tools /></el-icon>
                  <span>系统配置</span>
                </div>
              </div>
              
              <div class="setting-list">
                <div class="setting-item">
                  <div class="item-left">
                    <div class="item-icon config-icon">
                      <el-icon><Setting /></el-icon>
                    </div>
                    <div class="item-info">
                      <span class="item-label">当前配置</span>
                      <span class="item-desc">查看系统当前配置信息</span>
                    </div>
                  </div>
                  <div class="item-action">
                    <el-button class="action-btn" @click="loadConfig">
                      <el-icon><Refresh /></el-icon>
                      获取配置
                    </el-button>
                  </div>
                </div>
                <div class="config-display" v-if="config">
                  <div class="config-item">
                    <span class="config-label">图片最大值</span>
                    <span class="config-value">{{ config.recognition?.imageMaxSize || '-' }} bytes</span>
                  </div>
                </div>

                <el-divider />

                <div class="setting-item">
                  <div class="item-left">
                    <div class="item-icon threshold-icon">
                      <el-icon><Odometer /></el-icon>
                    </div>
                    <div class="item-info">
                      <span class="item-label">置信度阈值</span>
                      <span class="item-desc">AI识别垃圾分类的置信度要求</span>
                    </div>
                  </div>
                  <div class="item-action">
                    <div class="threshold-control">
                      <el-slider 
                        v-model="threshold" 
                        :min="0.5" 
                        :max="0.9" 
                        :step="0.05"
                        :format-tooltip="val => (val * 100).toFixed(0) + '%'"
                      />
                      <span class="threshold-value">{{ (threshold * 100).toFixed(0) }}%</span>
                    </div>
                    <el-button type="primary" class="update-btn" @click="updateThreshold">
                      更新阈值
                    </el-button>
                  </div>
                </div>

                <el-divider />

                <div class="setting-item">
                  <div class="item-left">
                    <div class="item-icon cache-icon">
                      <el-icon><Delete /></el-icon>
                    </div>
                    <div class="item-info">
                      <span class="item-label">缓存管理</span>
                      <span class="item-desc">清理本地缓存数据</span>
                    </div>
                  </div>
                  <div class="item-action">
                    <el-button class="action-btn warning-btn" @click="cleanCache">
                      <el-icon><Delete /></el-icon>
                      清理缓存
                    </el-button>
                  </div>
                </div>

                <el-divider />

                <div class="setting-item">
                  <div class="item-left">
                    <div class="item-icon version-icon">
                      <el-icon><InfoFilled /></el-icon>
                    </div>
                    <div class="item-info">
                      <span class="item-label">版本信息</span>
                      <span class="item-desc">查看当前系统版本</span>
                    </div>
                  </div>
                  <div class="item-action">
                    <el-button class="action-btn" @click="checkVersion">
                      <el-icon><Search /></el-icon>
                      检查版本
                    </el-button>
                    <span class="version-text" v-if="version">{{ version }}</span>
                  </div>
                </div>
              </div>
            </div>
          </el-col>

          <el-col :span="8">
            <div class="info-card">
              <div class="card-decoration"></div>
              <div class="info-header">
                <span class="info-icon">💡</span>
                <span class="info-title">使用提示</span>
              </div>
              <div class="info-content">
                <ul class="tip-list">
                  <li>
                    <span class="tip-icon">🌿</span>
                    <span>置信度越高，识别结果越可靠</span>
                  </li>
                  <li>
                    <span class="tip-icon">♻️</span>
                    <span>定期清理缓存可提升系统性能</span>
                  </li>
                  <li>
                    <span class="tip-icon">📱</span>
                    <span>建议保持最新版本以获得最佳体验</span>
                  </li>
                </ul>
              </div>
            </div>

            <div class="eco-stats-card">
              <div class="eco-header">
                <el-icon><DataAnalysis /></el-icon>
                <span>环保贡献</span>
              </div>
              <div class="eco-content">
                <div class="eco-item">
                  <span class="eco-num">128</span>
                  <span class="eco-label">累计识别</span>
                </div>
                <div class="eco-item">
                  <span class="eco-num">45.2kg</span>
                  <span class="eco-label">碳减排</span>
                </div>
                <div class="eco-item">
                  <span class="eco-num">1250</span>
                  <span class="eco-label">环保积分</span>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>
  </div>
</template>

<script>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { systemAPI } from '@/api/garbage'
import { ElMessage } from 'element-plus'
import { 
  ArrowLeft, 
  Setting, 
  Tools, 
  Refresh, 
  Odometer, 
  Delete,
  InfoFilled,
  Search,
  DataAnalysis
} from '@element-plus/icons-vue'

export default {
  name: 'Settings',
  components: {
    ArrowLeft,
    Setting,
    Tools,
    Refresh,
    Odometer,
    Delete,
    InfoFilled,
    Search,
    DataAnalysis
  },
  setup() {
    const router = useRouter()
    const config = ref(null)
    const threshold = ref(0.8)
    const version = ref('')
    
    const goBack = () => {
      router.back()
    }
    
    const loadConfig = async () => {
      try {
        const res = await systemAPI.getConfig()
        config.value = res.data || res
        ElMessage.success('配置加载成功')
      } catch (e) {
        ElMessage.error('配置加载失败')
      }
    }
    
    const updateThreshold = async () => {
      try {
        const res = await systemAPI.updateThreshold(threshold.value)
        ElMessage.success((res.data || res))
      } catch (e) {
        ElMessage.error('阈值更新失败')
      }
    }
    
    const cleanCache = async () => {
      try {
        const res = await systemAPI.cleanCache()
        ElMessage.success((res.data || res))
      } catch (e) {
        ElMessage.error('清理缓存失败')
      }
    }
    
    const checkVersion = async () => {
      try {
        const res = await systemAPI.checkVersion()
        version.value = res.data || res
        ElMessage.success('版本信息已获取')
      } catch (e) {
        ElMessage.error('检查版本失败')
      }
    }
    
    return { 
      config, 
      threshold, 
      version, 
      loadConfig, 
      updateThreshold, 
      cleanCache, 
      checkVersion, 
      goBack 
    }
  }
}
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=ZCOOL+XiaoWei&family=Noto+Sans+SC:wght@300;400;500;700&display=swap');

.settings-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #f0f9f4 0%, #e8f5e9 50%, #dcedc8 100%);
  position: relative;
  font-family: 'Noto Sans SC', 'ZCOOL XiaoWei', serif;
}

.page-bg {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  overflow: hidden;
  z-index: 0;
}

.leaf {
  position: absolute;
  font-size: 40px;
  opacity: 0.15;
  animation: leafFloat 15s ease-in-out infinite;
}

.leaf-1 { top: 10%; left: 5%; animation-delay: 0s; }
.leaf-2 { top: 40%; right: 8%; animation-delay: -5s; font-size: 50px; }
.leaf-3 { bottom: 15%; left: 15%; animation-delay: -10s; }

@keyframes leafFloat {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  25% { transform: translateY(-20px) rotate(10deg); }
  50% { transform: translateY(0) rotate(0deg); }
  75% { transform: translateY(20px) rotate(-10deg); }
}

.page-container {
  position: relative;
  z-index: 1;
  padding: 24px 32px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;
}

.header-main {
  background: linear-gradient(135deg, #ffffff 0%, #f1f8e9 100%);
  border-radius: 20px;
  padding: 20px 28px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 4px 20px rgba(76, 175, 80, 0.1);
  border: 1px solid rgba(76, 175, 80, 0.1);
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #666;
  cursor: pointer;
  padding: 10px 16px;
  border-radius: 12px;
  transition: all 0.3s ease;
  font-size: 14px;
  background: #f5f5f5;
}

.back-btn:hover {
  background: #e8f5e9;
  color: #4caf50;
}

.title-wrapper {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 16px;
}

.title-icon {
  width: 56px;
  height: 56px;
  background: linear-gradient(135deg, #81c784 0%, #4caf50 100%);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: #fff;
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.3);
}

.title-text {
  display: flex;
  flex-direction: column;
}

.page-title {
  font-size: 26px;
  font-weight: 700;
  color: #2e7d32;
  margin: 0;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 4px;
}

.page-subtitle {
  font-size: 13px;
  color: #81c784;
  margin: 4px 0 0 0;
  font-weight: 500;
}

.settings-content {
  position: relative;
  z-index: 1;
}

.settings-card {
  background: #ffffff;
  border-radius: 20px;
  padding: 24px;
  box-shadow: 0 4px 20px rgba(76, 175, 80, 0.08);
}

.card-header {
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 2px solid #f1f8e9;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: #2e7d32;
}

.setting-list {
  display: flex;
  flex-direction: column;
}

.setting-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 0;
}

.item-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.item-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}

.config-icon { background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%); color: #1976d2; }
.threshold-icon { background: linear-gradient(135deg, #fff3e0 0%, #ffe0b2 100%); color: #f57c00; }
.cache-icon { background: linear-gradient(135deg, #fce4ec 0%, #f8bbd0 100%); color: #c2185b; }
.version-icon { background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%); color: #388e3c; }

.item-info {
  display: flex;
  flex-direction: column;
}

.item-label {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.item-desc {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
}

.item-action {
  display: flex;
  align-items: center;
  gap: 12px;
}

.action-btn {
  border-radius: 10px;
  background: #f1f8e9;
  border: 1px solid #c8e6c9;
  color: #4caf50;
}

.action-btn:hover {
  background: #e8f5e9;
  border-color: #81c784;
}

.warning-btn {
  background: #fff3e0;
  border: 1px solid #ffcc80;
  color: #f57c00;
}

.warning-btn:hover {
  background: #ffe0b2;
}

.config-display {
  background: #f5f5f5;
  border-radius: 12px;
  padding: 16px;
  margin-top: 12px;
}

.config-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.config-label {
  color: #666;
  font-size: 14px;
}

.config-value {
  color: #4caf50;
  font-weight: 600;
}

.threshold-control {
  display: flex;
  align-items: center;
  gap: 16px;
  width: 200px;
}

.threshold-value {
  font-size: 18px;
  font-weight: 700;
  color: #4caf50;
  min-width: 50px;
}

.update-btn {
  background: linear-gradient(135deg, #81c784 0%, #4caf50 100%);
  border: none;
}

.update-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.3);
}

.version-text {
  color: #4caf50;
  font-weight: 600;
  font-size: 14px;
}

:deep(.el-divider) {
  margin: 8px 0;
}

:deep(.el-slider__runway) {
  background: #e8f5e9;
}

:deep(.el-slider__bar) {
  background: linear-gradient(90deg, #81c784, #4caf50);
}

:deep(.el-slider__button) {
  border-color: #4caf50;
}

.info-card {
  background: #ffffff;
  border-radius: 20px;
  padding: 24px;
  margin-bottom: 20px;
  box-shadow: 0 4px 20px rgba(76, 175, 80, 0.08);
  position: relative;
  overflow: hidden;
}

.card-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 6px;
  background: linear-gradient(90deg, #81c784, #4caf50, #66bb6a, #81c784);
  background-size: 200% 100%;
  animation: gradientMove 3s linear infinite;
}

@keyframes gradientMove {
  0% { background-position: 0% 50%; }
  100% { background-position: 200% 50%; }
}

.info-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.info-icon {
  font-size: 24px;
}

.info-title {
  font-size: 16px;
  font-weight: 600;
  color: #2e7d32;
}

.tip-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.tip-list li {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px dashed #e8f5e9;
  font-size: 14px;
  color: #666;
}

.tip-list li:last-child {
  border-bottom: none;
}

.tip-icon {
  font-size: 18px;
}

.eco-stats-card {
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
  border-radius: 20px;
  padding: 24px;
  border: 1px solid #a5d6a7;
}

.eco-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
  font-size: 16px;
  font-weight: 600;
  color: #2e7d32;
}

.eco-content {
  display: flex;
  justify-content: space-around;
}

.eco-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.eco-num {
  font-size: 20px;
  font-weight: 700;
  color: #2e7d32;
}

.eco-label {
  font-size: 12px;
  color: #558b2f;
}

@media (max-width: 768px) {
  .page-container {
    padding: 16px;
  }
  
  .header-main {
    flex-direction: column;
    text-align: center;
  }
  
  .title-wrapper {
    flex-direction: column;
  }
  
  .setting-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .item-action {
    width: 100%;
    justify-content: flex-end;
  }
  
  .threshold-control {
    width: 100%;
  }
}
</style>
