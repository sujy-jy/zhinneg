<template>
  <div class="green-alternatives">
    <el-page-header @back="goBack" content="绿色替代推荐" />
    
    <el-card class="search-section">
      <div slot="header">
        <h3><el-icon><Search /></el-icon>查找替代品</h3>
      </div>
      
      <div class="search-content">
        <el-input
          v-model="searchKeyword"
          placeholder="请输入商品名称，如：塑料袋、一次性餐具等"
          size="large"
          @keyup.enter="searchAlternatives"
        >
          <template #append>
            <el-button icon="Search" @click="searchAlternatives">搜索</el-button>
          </template>
        </el-input>
      </div>
    </el-card>
    
    <div v-if="alternatives.length > 0" class="results-section">
      <el-card class="results-card">
        <template #header>
          <h3>环保替代推荐</h3>
        </template>
        
        <div class="alternatives-list">
          <el-row :gutter="20">
            <el-col 
              :span="24" 
              v-for="alternative in alternatives" 
              :key="alternative.id"
              class="alternative-item"
            >
              <el-card class="alternative-card">
                <div class="alternative-content">
                  <div class="product-header">
                    <h4>{{ alternative.alternativeProduct }}</h4>
                    <span class="brand" v-if="alternative.brand">{{ alternative.brand }}</span>
                  </div>
                  
                  <div class="product-description">
                    <p>{{ alternative.description }}</p>
                  </div>
                  
                  <div class="comparison-section">
                    <el-row :gutter="20">
                      <el-col :span="12">
                        <div class="degradation-comparison comparison-box">
                          <h5>降解时间对比</h5>
                          <div class="comparison-item">
                            <p class="original"><strong>原商品:</strong> {{ alternative.originalDegradationTime }}</p>
                            <p class="alternative"><strong>替代品:</strong> {{ alternative.alternativeDegradationTime }}</p>
                          </div>
                        </div>
                      </el-col>
                      <el-col :span="12">
                        <div class="carbon-comparison comparison-box">
                          <h5>碳排放对比</h5>
                          <div class="comparison-item">
                            <p class="original"><strong>原商品:</strong> {{ alternative.originalCarbonEmission }} kg CO₂</p>
                            <p class="alternative"><strong>替代品:</strong> {{ alternative.alternativeCarbonEmission }} kg CO₂</p>
                            <p class="saving"><strong>碳减排:</strong> {{ alternative.carbonSaving }} kg CO₂</p>
                          </div>
                        </div>
                      </el-col>
                    </el-row>
                  </div>
                  
                  <div class="disposal-instructions" v-if="alternative.disposalInstructions">
                    <p><strong>处理建议:</strong> {{ alternative.disposalInstructions }}</p>
                  </div>
                  
                  <div class="purchase-section" v-if="alternative.purchaseLink">
                    <el-button type="primary" @click="goToPurchase(alternative.purchaseLink)">
                      去购买环保替代品
                    </el-button>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>
      </el-card>
    </div>
    
    <div v-else-if="searchPerformed && alternatives.length === 0" class="no-results">
      <el-empty description="暂无相关环保替代品推荐" />
    </div>
    
    <el-card class="info-section">
      <template #header>
        <h3>环保小贴士</h3>
      </template>
      
      <div class="info-content">
        <p>• 选择可降解或可重复使用的产品，减少一次性用品的使用</p>
        <p>• 关注产品的包装材料，优先选择可回收包装</p>
        <p>• 购买本地产品，减少运输过程中的碳排放</p>
        <p>• 支持环保品牌，用消费行为推动可持续发展</p>
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { greenAlternativeAPI } from '@/api/garbage'
import { ElMessage } from 'element-plus'

export default {
  name: 'GreenAlternatives',
  components: {
    Search
  },
  setup() {
    const router = useRouter()
    const searchKeyword = ref('')
    const alternatives = ref([])
    const searchPerformed = ref(false)
    
    // 搜索替代品
    const searchAlternatives = async () => {
      if (!searchKeyword.value.trim()) {
        ElMessage.warning('请输入商品名称')
        return
      }
      
      try {
        const response = await greenAlternativeAPI.getGreenAlternatives(searchKeyword.value)
        alternatives.value = response.data
        searchPerformed.value = true
        
        if (response.data.length === 0) {
          ElMessage.info('暂无相关环保替代品推荐')
        }
      } catch (error) {
        console.error('搜索替代品失败:', error)
        ElMessage.error('搜索失败，请稍后重试')
      }
    }
    
    // 返回上一页
    const goBack = () => {
      router.go(-1)
    }
    
    // 跳转到购买链接
    const goToPurchase = (link) => {
      window.open(link, '_blank')
    }
    
    return {
      searchKeyword,
      alternatives,
      searchPerformed,
      searchAlternatives,
      goBack,
      goToPurchase
    }
  }
}
</script>

<style scoped>
.green-alternatives {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: 100vh;
}

.search-section,
.results-card,
.info-section {
  margin-bottom: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.search-section :deep(.el-card__header),
.results-card :deep(.el-card__header),
.info-section :deep(.el-card__header) {
  border-bottom: 1px solid #ebeef5;
  padding: 15px 20px;
}

.search-section :deep(.el-card__header) h3,
.results-card :deep(.el-card__header) h3,
.info-section :deep(.el-card__header) h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  color: #303133;
}

.search-content {
  padding: 20px;
}

.results-card :deep(.el-card__body) {
  padding: 0;
}

.alternative-item {
  margin-bottom: 20px;
}

.alternative-card {
  border-radius: 8px;
}

.alternative-content {
  padding: 20px;
}

.product-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.product-header h4 {
  margin: 0;
  color: #303133;
}

.brand {
  color: #909399;
  font-size: 14px;
}

.product-description {
  margin-bottom: 20px;
  color: #606266;
}

.comparison-section {
  margin-bottom: 20px;
}

.comparison-box {
  background-color: #f4f4f5;
  border-radius: 8px;
  padding: 15px;
  height: 100%;
}

.comparison-box h5 {
  margin: 0 0 10px 0;
  color: #303133;
}

.comparison-item p {
  margin: 5px 0;
}

.original {
  color: #F56C6C;
}

.alternative {
  color: #67C23A;
}

.saving {
  color: #409EFF;
  font-weight: bold;
}

.disposal-instructions {
  margin-bottom: 20px;
  padding: 10px;
  background-color: #eef5ff;
  border-radius: 4px;
}

.purchase-section {
  text-align: center;
}

.info-content {
  padding: 20px;
}

.info-content p {
  margin: 10px 0;
  color: #606266;
  line-height: 1.6;
}

.no-results {
  text-align: center;
  padding: 40px 0;
}
</style>