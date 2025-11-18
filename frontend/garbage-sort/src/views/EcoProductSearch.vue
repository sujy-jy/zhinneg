<template>
  <div class="eco-product-search">
    <el-page-header @back="goBack" content="环保商品查询" />
    
    <!-- 搜索框 -->
    <el-card class="search-card">
      <el-form :model="searchForm" @submit.prevent="searchProducts">
        <el-row :gutter="20">
          <el-col :span="18">
            <el-form-item>
              <el-input 
                v-model="searchForm.productName" 
                placeholder="请输入商品名称，如：洗发水、牙膏等" 
                size="large"
                clearable
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item>
              <el-button 
                type="primary" 
                size="large" 
                @click="searchProducts"
                :loading="searchLoading"
                style="width: 100%"
              >
                搜索
              </el-button>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="18">
            <el-form-item label="品牌（可选）">
              <el-input 
                v-model="searchForm.brand" 
                placeholder="请输入品牌名称" 
                clearable
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>
    
    <!-- 搜索结果 -->
    <div v-if="searchResults.length > 0" class="results-section">
      <el-card class="results-card">
        <template #header>
          <h3>搜索结果</h3>
        </template>
        
        <el-row :gutter="20">
          <el-col 
            :span="24" 
            v-for="result in searchResults" 
            :key="result.product.id"
            class="result-item"
          >
            <el-card class="product-card">
              <div class="product-header">
                <h4>{{ result.product.productName }}</h4>
                <span class="brand" v-if="result.product.brand">{{ result.product.brand }}</span>
              </div>
              
              <div class="product-content">
                <!-- 碳排放信息 -->
                <div class="carbon-info" v-if="result.additionalCarbonEmission">
                  <el-tag type="warning" size="small">
                    <el-icon><Lightning /></el-icon>
                    碳排放: {{ result.additionalCarbonEmission.toFixed(2) }}kg CO₂
                  </el-tag>
                </div>
                
                <!-- 垃圾分类属性 -->
                <div class="waste-category" v-if="result.wasteCategory">
                  <el-tag 
                    :type="getCategoryType(result.wasteCategory)" 
                    size="small"
                  >
                    {{ result.wasteCategory }}
                  </el-tag>
                </div>
                
                <!-- 包装信息 -->
                <div class="packaging-info" v-if="result.product.packagingInfo">
                  <p><strong>包装材质:</strong> {{ result.product.packagingInfo }}</p>
                </div>
                
                <!-- 处理建议 -->
                <div class="disposal-instructions" v-if="result.disposalInstructions">
                  <p><strong>处理建议:</strong> {{ result.disposalInstructions }}</p>
                </div>
                
                <!-- 回收信息 -->
                <div class="recycling-info" v-if="result.recyclingInfo">
                  <p><strong>回收信息:</strong> {{ result.recyclingInfo }}</p>
                </div>
                
                <!-- 用户碳足迹 -->
                <div class="user-footprint" v-if="result.userTotalCarbonFootprint">
                  <p><strong>您的累计碳减排:</strong> {{ result.userTotalCarbonFootprint.toFixed(2) }}kg CO₂</p>
                </div>
                <div class="actions">
                  <el-button type="primary" size="small" @click="goToMall(result.product.productName)">去绿色商城购买</el-button>
                  <el-button size="small" @click="goToMall()">打开绿色商城</el-button>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-card>
    </div>
    
    <!-- 无结果提示 -->
    <div v-else-if="searchPerformed && searchResults.length === 0" class="no-results">
      <el-empty description="未找到相关环保商品信息" />
    </div>
    
    <!-- 使用说明 -->
    <el-card class="instructions-card" style="margin-top: 20px;">
      <template #header>
        <h3>使用说明</h3>
      </template>
      <div class="instructions-content">
        <p>• 输入商品名称搜索环保信息，如"洗发水"、"牙膏"等</p>
        <p>• 可选择指定品牌进行精确搜索</p>
        <p>• 系统将显示商品的碳排放、垃圾分类属性及处理建议</p>
        <p>• 结合您的历史碳足迹，提供个性化环保建议</p>
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Lightning } from '@element-plus/icons-vue'
import { ecoProductAPI } from '@/api/garbage'
import { ElMessage } from 'element-plus'

export default {
  name: 'EcoProductSearch',
  components: {
    Search,
    Lightning
  },
  setup() {
    const router = useRouter()
    const searchLoading = ref(false)
    const searchResults = ref([])
    const searchPerformed = ref(false)
    
    const searchForm = reactive({
      productName: '',
      brand: ''
    })
    
    // 搜索环保商品
    const searchProducts = async () => {
      if (!searchForm.productName.trim()) {
        ElMessage.warning('请输入商品名称')
        return
      }
      
      try {
        searchLoading.value = true
        const userId = localStorage.getItem('userId') || 'anonymous'
        
        const response = await ecoProductAPI.searchEcoProducts(
          searchForm.productName,
          searchForm.brand || undefined,
          userId
        )
        
        searchResults.value = response.data
        searchPerformed.value = true
        
        if (response.data.length === 0) {
          ElMessage.info('未找到相关商品信息')
        } else {
          ElMessage.success(`找到 ${response.data.length} 个商品`)
        }
      } catch (error) {
        console.error('搜索商品失败:', error)
        ElMessage.error('搜索失败，请稍后重试')
      } finally {
        searchLoading.value = false
      }
    }
    
    // 返回上一页
    const goBack = () => {
      router.go(-1)
    }
    const goToMall = (name) => {
      if (name) {
        router.push({ path: '/virtual-wallet', query: { recommend: name } })
      } else {
        router.push('/virtual-wallet')
      }
    }
    
    // 获取垃圾分类标签类型
    const getCategoryType = (category) => {
      const typeMap = {
        '可回收垃圾': 'success',
        '有害垃圾': 'danger',
        '厨余垃圾': 'warning',
        '其他垃圾': 'info'
      }
      return typeMap[category] || 'info'
    }
    
    return {
      searchForm,
      searchLoading,
      searchResults,
      searchPerformed,
      searchProducts,
      goBack,
      getCategoryType,
      goToMall
    }
  }
}
</script>

<style scoped>
.eco-product-search {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: 100vh;
}

.search-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.search-card :deep(.el-card__body) {
  padding: 30px;
}

.results-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.results-card :deep(.el-card__header) {
  border-bottom: 1px solid #ebeef5;
  padding: 15px 20px;
}

.results-card :deep(.el-card__header) h3 {
  margin: 0;
  color: #303133;
}

.result-item {
  margin-bottom: 20px;
}

.product-card {
  border-radius: 8px;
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

.product-content {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.actions {
  margin-top: 10px;
}

.carbon-info,
.waste-category {
  margin-bottom: 5px;
}

.instructions-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.instructions-card :deep(.el-card__header) {
  border-bottom: 1px solid #ebeef5;
  padding: 15px 20px;
}

.instructions-card :deep(.el-card__header) h3 {
  margin: 0;
  color: #303133;
}

.instructions-content p {
  margin: 10px 0;
  color: #606266;
  line-height: 1.6;
}

.no-results {
  text-align: center;
  padding: 40px 0;
}
</style>