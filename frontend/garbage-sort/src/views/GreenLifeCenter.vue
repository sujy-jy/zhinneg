<template>
  <div class="green-life-center">
    <div class="header">
      <el-page-header @back="goBack">
        <template #content>
          <span class="header-title">绿色生活中心</span>
        </template>
      </el-page-header>
      <h1>数据驱动绿色生活</h1>
      <p>一站式环保生活服务平台</p>
    </div>

    <div class="content">
      <el-row :gutter="20">
        <!-- 绿色消费建议 -->
        <el-col :span="12">
          <el-card class="feature-card" @click="goToEcoProductSearch">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#67C23A"><ShoppingBag /></el-icon>
              </div>
              <h3>绿色消费建议</h3>
              <p>环保商品推荐与替代方案</p>
            </div>
          </el-card>
        </el-col>

        <!-- 碳足迹场景延伸 -->
        <el-col :span="12">
          <el-card class="feature-card" @click="goToCarbonFootprint">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#909399"><DataAnalysis /></el-icon>
              </div>
              <h3>碳足迹场景延伸</h3>
              <p>全面的碳排放统计与分析</p>
            </div>
          </el-card>
        </el-col>

        <!-- AI回收分类深化 -->
        <el-col :span="12">
          <el-card class="feature-card" @click="goToImageRecognition">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#409EFF"><Picture /></el-icon>
              </div>
              <h3>AI回收分类深化</h3>
              <p>智能识别与精准分类建议</p>
            </div>
          </el-card>
        </el-col>

        <!-- 绿色积分权益 -->
        <el-col :span="12">
          <el-card class="feature-card" @click="goToLoyaltyProgram">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#E6A23C"><Coin /></el-icon>
              </div>
              <h3>绿色积分权益</h3>
              <p>积分兑换与环保成就</p>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 环保数据概览 -->
      <el-card class="data-overview">
        <template #header>
          <div class="card-header">
            <span>我的环保数据概览</span>
          </div>
        </template>
        <el-row :gutter="20">
          <el-col :span="8">
            <div class="data-item">
              <div class="data-value">{{ carbonReduction }}kg</div>
              <div class="data-label">累计减碳量</div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="data-item">
              <div class="data-value">{{ treeCount }}</div>
              <div class="data-label">虚拟公益树</div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="data-item">
              <div class="data-value">{{ points }}</div>
              <div class="data-label">环保积分</div>
            </div>
          </el-col>
        </el-row>
      </el-card>
    </div>
  </div>
</template>

<script>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { 
  ShoppingBag, 
  DataAnalysis, 
  Picture, 
  Coin 
} from '@element-plus/icons-vue'

export default {
  name: 'GreenLifeCenter',
  components: {
    ShoppingBag,
    DataAnalysis,
    Picture,
    Coin
  },
  setup() {
    const router = useRouter()
    
    // 模拟数据
    const carbonReduction = ref(12.5)
    const treeCount = ref(25)
    const points = ref(1280)

    const goBack = () => {
      router.go(-1)
    }
    
    const goToEcoProductSearch = () => {
      router.push('/eco-product-search')
    }
    
    const goToCarbonFootprint = () => {
      router.push('/carbon')
    }
    
    const goToImageRecognition = () => {
      router.push('/image')
    }
    
    const goToLoyaltyProgram = () => {
      router.push('/loyalty')
    }

    return {
      carbonReduction,
      treeCount,
      points,
      goBack,
      goToEcoProductSearch,
      goToCarbonFootprint,
      goToImageRecognition,
      goToLoyaltyProgram
    }
  }
}
</script>

<style scoped>
.green-life-center {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: 100vh;
}

.header {
  text-align: center;
  margin-bottom: 30px;
}

.header-title {
  font-size: 20px;
  font-weight: bold;
}

.header h1 {
  font-size: 24px;
  color: #303133;
  margin: 10px 0;
}

.header p {
  font-size: 16px;
  color: #909399;
}

.content {
  max-width: 800px;
  margin: 0 auto;
}

.feature-card {
  margin-bottom: 20px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.feature-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.card-content {
  text-align: center;
  padding: 20px 0;
}

.icon {
  margin-bottom: 15px;
}

.card-content h3 {
  margin: 0 0 10px 0;
  color: #303133;
  font-size: 18px;
}

.card-content p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.data-overview {
  margin-top: 20px;
  border-radius: 12px;
}

.card-header {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.data-item {
  text-align: center;
  padding: 15px 0;
}

.data-value {
  font-size: 24px;
  font-weight: bold;
  color: #67C23A;
  margin-bottom: 5px;
}

.data-label {
  font-size: 14px;
  color: #909399;
}
</style>