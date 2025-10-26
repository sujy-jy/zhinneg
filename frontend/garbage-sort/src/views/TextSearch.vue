<template>
  <div class="text-search">
    <el-page-header @back="goBack" content="文本搜索" />
    
    <el-card class="search-section">
      <div slot="header">
        <h3><el-icon><Search /></el-icon>垃圾名称查询</h3>
      </div>
      
      <div class="search-content">
        <el-input
          v-model="searchForm.garbageName"
          placeholder="请输入垃圾名称，如：塑料瓶、废电池等"
          size="large"
          @keyup.enter="searchGarbage"
        >
          <template #append>
            <el-button icon="Search" @click="searchGarbage">搜索</el-button>
          </template>
        </el-input>
        
        <div class="popular-searches" v-if="popularSearches.length > 0">
          <h4>热门搜索：</h4>
          <el-tag 
            v-for="item in popularSearches" 
            :key="item" 
            @click="searchByKeyword(item)"
            class="popular-tag"
          >
            {{ item }}
          </el-tag>
        </div>
      </div>
    </el-card>
    
    <el-card class="result-section" v-if="searchResult">
      <div slot="header">
        <h3><el-icon><Document /></el-icon>查询结果</h3>
      </div>
      
      <div class="result-content">
        <div class="basic-result" v-if="searchResult.garbageName">
          <h4>查询结果</h4>
          <el-tag :type="getCategoryType(searchResult.category)">{{ searchResult.category }}</el-tag>
          <p class="garbage-name">{{ searchResult.garbageName }}</p>
          <p class="description">{{ searchResult.description }}</p>
          <p class="processing-method">{{ searchResult.processingMethod }}</p>
          
          <div class="carbon-info" v-if="searchResult.carbonReductionCoefficient">
            <el-tag type="warning">
              <el-icon><Lightning /></el-icon>
              碳减排: {{ searchResult.carbonReductionCoefficient }} kg/{{ searchResult.unit || '个' }}
            </el-tag>
          </div>
        </div>
        
        <div class="overall-result" v-if="searchResult.garbageName">
          <h4>详细信息</h4>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="垃圾名称">{{ searchResult.garbageName }}</el-descriptions-item>
            <el-descriptions-item label="分类">{{ searchResult.category }}</el-descriptions-item>
            <el-descriptions-item label="描述">{{ searchResult.description }}</el-descriptions-item>
            <el-descriptions-item label="处理方法">{{ searchResult.processingMethod }}</el-descriptions-item>
            <el-descriptions-item label="碳减排系数" v-if="searchResult.carbonReductionCoefficient">
              {{ searchResult.carbonReductionCoefficient }} kg/{{ searchResult.unit || '个' }}
            </el-descriptions-item>
          </el-descriptions>
        </div>
        
        <!-- 绿色替代品推荐 -->
        <div class="alternatives-section" v-if="searchResult.alternatives && searchResult.alternatives.length > 0">
          <h4>环保替代推荐</h4>
          <div class="alternatives-list">
            <el-card 
              v-for="alternative in searchResult.alternatives" 
              :key="alternative.id" 
              class="alternative-card"
            >
              <div class="alternative-content">
                <h5>{{ alternative.alternativeProduct }}</h5>
                <p class="brand" v-if="alternative.brand">品牌: {{ alternative.brand }}</p>
                <p class="description">{{ alternative.description }}</p>
                
                <div class="comparison-info">
                  <el-row :gutter="10">
                    <el-col :span="12">
                      <div class="degradation-comparison">
                        <p><strong>降解时间对比:</strong></p>
                        <p>原商品: {{ alternative.originalDegradationTime }}</p>
                        <p>替代品: {{ alternative.alternativeDegradationTime }}</p>
                      </div>
                    </el-col>
                    <el-col :span="12">
                      <div class="carbon-comparison">
                        <p><strong>碳排放对比:</strong></p>
                        <p>原商品: {{ alternative.originalCarbonEmission }} kg CO₂</p>
                        <p>替代品: {{ alternative.alternativeCarbonEmission }} kg CO₂</p>
                        <p class="carbon-saving">碳减排: {{ alternative.carbonSaving }} kg CO₂</p>
                      </div>
                    </el-col>
                  </el-row>
                </div>
                
                <div class="disposal-instructions" v-if="alternative.disposalInstructions">
                  <p><strong>处理建议:</strong> {{ alternative.disposalInstructions }}</p>
                </div>
                
                <div class="purchase-link" v-if="alternative.purchaseLink">
                  <el-button type="primary" size="small" @click="goToPurchase(alternative.purchaseLink)">
                    去购买
                  </el-button>
                </div>
              </div>
            </el-card>
          </div>
        </div>
        
        <div class="no-result" v-if="!searchResult.success">
          <el-alert
            :title="searchResult.errorMsg || '未找到相关垃圾信息'"
            type="warning"
            show-icon
          />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script>
import { Search, Document, Lightning } from '@element-plus/icons-vue'
import { searchAPI } from '@/api/garbage'
import { recordAPI } from '@/api/garbage'
import { greenAlternativeAPI } from '@/api/garbage'
import { ElMessage } from 'element-plus'

export default {
  name: 'TextSearch',
  components: {
    Search,
    Document,
    Lightning
  },
  setup() {
    const searchForm = reactive({
      garbageName: ''
    })
    const searchResult = ref(null)
    const popularSearches = ['塑料瓶', '废电池', '苹果皮', '废纸巾', '易拉罐', '塑料袋']
    const isSearching = ref(false)
    
    // 返回上一页
    const goBack = () => {
      window.history.back()
    }
    
    // 搜索垃圾
    const searchGarbage = async () => {
      if (!searchForm.garbageName.trim()) {
        ElMessage.warning('请输入垃圾名称')
        return
      }
      
      isSearching.value = true
      try {
        // 先进行本地搜索
        const localResult = await searchLocalGarbage(searchForm.garbageName)
        if (localResult) {
          searchResult.value = localResult
          return
        }
        
        // 本地没有找到，调用AI搜索
        const response = await searchAPI.searchText(searchForm.garbageName)
        console.log('搜索结果:', response)
        
        if (response.success) {
          searchResult.value = response
          
          // 保存到本地数据库
          saveLocalGarbage(response)
          
          // 保存记录到服务器（如果用户已登录）
          const userId = localStorage.getItem('userId')
          if (userId) {
            const record = {
              garbageName: response.garbageName,
              category: response.category,
              method: 'text',
              weight: 0.0, // 文字搜索没有重量
              carbonReduction: response.carbonReduction || 0.0
            }
            
            try {
              await recordAPI.saveRecord(record)
              console.log('记录保存成功')
            } catch (error) {
              console.error('记录保存失败:', error)
            }
          }
        } else {
          ElMessage.error(response.errorMsg || '搜索失败')
        }
      } catch (error) {
        console.error('搜索失败:', error)
        ElMessage.error('搜索失败，请稍后重试')
      } finally {
        isSearching.value = false
      }
    }
    
    // 通过关键字搜索
    const searchByKeyword = (keyword) => {
      searchForm.garbageName = keyword
      searchGarbage()
    }
    
    // 获取分类类型
    const getCategoryType = (category) => {
      const typeMap = {
        '可回收垃圾': 'success',
        '有害垃圾': 'danger',
        '厨余垃圾': 'warning',
        '其他垃圾': 'info'
      }
      return typeMap[category] || 'info'
    }
    
    // 保存到本地数据库
    const saveLocalGarbage = (garbage) => {
      const db = new Dexie('garbageDB')
      db.version(1).stores({
        garbage: 'garbageName, category, description, processingMethod, carbonReductionCoefficient, unit'
      })
      
      db.garbage.put(garbage)
        .then(() => {
          console.log('垃圾信息保存成功')
        })
        .catch((error) => {
          console.error('垃圾信息保存失败:', error)
        })
    }
    
    // 从本地数据库搜索
    const searchLocalGarbage = async (garbageName) => {
      const db = new Dexie('garbageDB')
      db.version(1).stores({
        garbage: 'garbageName, category, description, processingMethod, carbonReductionCoefficient, unit'
      })
      
      try {
        const result = await db.garbage.get(garbageName)
        if (result) {
          console.log('本地搜索结果:', result)
          return result
        }
      } catch (error) {
        console.error('本地搜索失败:', error)
      }
      
      return null
    }
    
    // 检查绿色替代品
    const checkGreenAlternatives = async (garbageName) => {
      try {
        const response = await greenAlternativeAPI.getGreenAlternatives(garbageName)
        if (response.data && response.data.length > 0) {
          // 将替代品信息添加到搜索结果中
          searchResult.value.alternatives = response.data
        }
      } catch (error) {
        console.error('获取绿色替代品失败:', error)
      }
    }
    
    // 跳转到购买链接
    const goToPurchase = (link) => {
      window.open(link, '_blank')
    }
    
    return {
      searchForm,
      searchResult,
      popularSearches,
      isSearching,
      goBack,
      searchGarbage,
      searchByKeyword,
      getCategoryType,
      checkGreenAlternatives,
      goToPurchase
    }
  }
}
</script>

<style scoped>
.text-search {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: 100vh;
}

.search-section,
.result-section {
  margin-bottom: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.search-section :deep(.el-card__header),
.result-section :deep(.el-card__header) {
  border-bottom: 1px solid #ebeef5;
  padding: 15px 20px;
}

.search-section :deep(.el-card__header) h3,
.result-section :deep(.el-card__header) h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  color: #303133;
}

.search-content {
  padding: 20px;
}

.popular-searches {
  margin-top: 20px;
}

.popular-searches h4 {
  margin: 0 0 10px 0;
  color: #303133;
}

.popular-tag {
  margin: 5px;
  cursor: pointer;
}

.result-content {
  padding: 20px 0;
}

.basic-result {
  text-align: center;
  margin-bottom: 30px;
}

.garbage-name {
  font-size: 24px;
  font-weight: bold;
  margin: 15px 0;
  color: #303133;
}

.description,
.processing-method {
  margin: 10px 0;
  color: #606266;
}

.carbon-info {
  margin-top: 15px;
}

.alternatives-section {
  margin-top: 30px;
}

.alternatives-section h4 {
  margin-bottom: 15px;
  color: #303133;
}

.alternative-card {
  margin-bottom: 15px;
}

.alternative-content h5 {
  margin: 0 0 10px 0;
  color: #303133;
}

.brand {
  color: #909399;
  font-size: 14px;
  margin-bottom: 10px;
}

.description {
  color: #606266;
  margin-bottom: 15px;
}

.comparison-info {
  margin: 15px 0;
}

.degradation-comparison,
.carbon-comparison {
  margin-bottom: 10px;
}

.carbon-saving {
  color: #67C23A;
  font-weight: bold;
}

.disposal-instructions {
  margin: 15px 0;
  padding: 10px;
  background-color: #f4f4f5;
  border-radius: 4px;
}

.purchase-link {
  text-align: right;
  margin-top: 15px;
}
</style>