<template>
  <div class="home">
    <el-container>
      <el-header>
        <h1 style="margin: 0; padding: 0;">智能垃圾分类助手</h1>
      </el-header>
      
      <el-main>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-card class="feature-card image-recognition" @click="goToImageRecognition">
              <div class="card-content">
                <el-icon :size="50"><Picture /></el-icon>
                <h3>图像识别</h3>
                <p>拍照识别垃圾类型</p>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="8">
            <el-card class="feature-card text-search" @click="goToTextSearch">
              <div class="card-content">
                <el-icon :size="50"><Search /></el-icon>
                <h3>文字查询</h3>
                <p>输入文字查询分类</p>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="8">
            <el-card class="feature-card garbage-throw" @click="goToGarbageThrow">
              <div class="card-content">
                <el-icon :size="50"><MagicStick /></el-icon>
                <h3>垃圾投掷</h3>
                <p>按空格键投掷垃圾</p>
              </div>
            </el-card>
          </el-col>
        </el-row>
        
        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="8">
            <el-card class="feature-card records" @click="goToRecords">
              <div class="card-content">
                <el-icon :size="50"><Document /></el-icon>
                <h3>分类记录</h3>
                <p>查看历史分类记录</p>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="8">
            <el-card class="feature-card carbon-footprint" @click="goToCarbonFootprint">
              <div class="card-content">
                <el-icon :size="50"><Coin /></el-icon>
                <h3>碳足迹</h3>
                <p>查看碳减排统计</p>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="8">
            <el-card class="feature-card science" @click="goToScience">
              <div class="card-content">
                <el-icon :size="50"><Reading /></el-icon>
                <h3>科普知识</h3>
                <p>学习垃圾分类知识</p>
              </div>
            </el-card>
          </el-col>
        </el-row>
        
        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="24">
            <el-card class="feature-card settings" @click="goToSettings">
              <div class="card-content">
                <el-icon :size="50"><Setting /></el-icon>
                <h3>系统设置</h3>
                <p>配置系统参数</p>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-main>
    </el-container>
    
    <!-- 今日碳减排悬浮卡片 -->
    <div class="carbon-floating-card" @click="goToCarbonFootprint">
      <div class="card-content">
        <el-icon :size="20"><Coin /></el-icon>
        <span class="text">今日碳减排: {{ formatNumber(todayCarbonReduction) }} kg</span>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { Picture, Search, Document, Reading, Setting, MagicStick, Coin } from '@element-plus/icons-vue'
import { carbonAPI } from '@/api/garbage'
import { useRouter } from 'vue-router'

export default {
  name: 'Home',
  components: {
    Picture,
    Search,
    Document,
    Reading,
    Setting,
    MagicStick,
    Coin
  },
  setup() {
    const router = useRouter()
    const todayCarbonReduction = ref(0)
    
    const loadCarbonData = async () => {
      try {
        const response = await carbonAPI.getCarbonFootprint()
        todayCarbonReduction.value = response.data.todayCarbonReduction || 0
      } catch (error) {
        console.error('加载碳足迹数据失败:', error)
      }
    }
    
    const goToImageRecognition = () => {
      router.push('/image')
    }
    
    const goToTextSearch = () => {
      router.push('/search')
    }
    
    const goToGarbageThrow = () => {
      router.push('/throw')
    }
    
    const goToRecords = () => {
      router.push('/records')
    }
    
    const goToCarbonFootprint = () => {
      router.push('/carbon')
    }
    
    const goToScience = () => {
      router.push('/science')
    }
    
    const goToSettings = () => {
      router.push('/settings')
    }
    
    const formatNumber = (num) => {
      return num ? num.toFixed(2) : '0.00'
    }
    
    onMounted(() => {
      loadCarbonData()
    })
    
    return {
      todayCarbonReduction,
      goToImageRecognition,
      goToTextSearch,
      goToGarbageThrow,
      goToRecords,
      goToCarbonFootprint,
      goToScience,
      goToSettings,
      formatNumber
    }
  }
}
</script>

<style scoped>
.home {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: 100vh;
  position: relative;
}

.el-header {
  background-color: #409eff;
  color: white;
  text-align: center;
  line-height: 60px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(64, 158, 255, 0.3);
  padding: 0 20px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.feature-card {
  cursor: pointer;
  transition: all 0.3s ease;
  height: 180px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.feature-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 24px 0 rgba(0, 0, 0, 0.15);
}

.feature-card.image-recognition {
  background: linear-gradient(135deg, #67c23a 0%, #95de64 100%);
  color: white;
}

.feature-card.speech-recognition {
  background: linear-gradient(135deg, #409eff 0%, #64b5f6 100%);
  color: white;
}

.feature-card.text-search {
  background: linear-gradient(135deg, #e6a23c 0%, #ebb563 100%);
  color: white;
}

.feature-card.garbage-throw {
  background: linear-gradient(135deg, #f56c6c 0%, #fab6b6 100%);
  color: white;
}

.feature-card.records {
  background: linear-gradient(135deg, #909399 0%, #c0c4cc 100%);
  color: white;
}

.feature-card.carbon-footprint {
  background: linear-gradient(135deg, #52c41a 0%, #73d13d 100%);
  color: white;
}

.feature-card.science {
  background: linear-gradient(135deg, #ff9800 0%, #ffc947 100%);
  color: white;
}

.feature-card.settings {
  background: linear-gradient(135deg, #303133 0%, #606266 100%);
  color: white;
}

.card-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
}

.card-content h3 {
  margin: 15px 0 5px 0;
  font-size: 18px;
  font-weight: 600;
}

.card-content p {
  color: rgba(255, 255, 255, 0.9);
  font-size: 14px;
}

.card-content .el-icon {
  transition: transform 0.3s ease;
}

.feature-card:hover .card-content .el-icon {
  transform: scale(1.2);
}

.carbon-floating-card {
  position: fixed;
  bottom: 20px;
  right: 20px;
  background: linear-gradient(135deg, #52c41a 0%, #73d13d 100%);
  color: white;
  border-radius: 20px;
  padding: 10px 15px;
  cursor: pointer;
  box-shadow: 0 2px 12px 0 rgba(82, 196, 26, 0.3);
  z-index: 1000;
  transition: all 0.3s ease;
}

.carbon-floating-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px 0 rgba(82, 196, 26, 0.4);
}

.carbon-floating-card .card-content {
  display: flex;
  align-items: center;
  gap: 8px;
}

.carbon-floating-card .text {
  font-size: 14px;
  font-weight: 500;
}
</style>