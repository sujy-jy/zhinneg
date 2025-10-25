<template>
  <div class="text-search">
    <el-page-header @back="goBack" content="文字查询" />
    
    <el-card class="search-card">
      <div class="search-section">
        <h3>
          <el-icon color="#e6a23c"><Search /></el-icon>
          垃圾分类查询
        </h3>
        <p>输入垃圾名称，查询其分类信息</p>
        
        <div class="search-input-container">
          <el-input
            v-model="searchKeyword"
            placeholder="请输入垃圾名称，如：塑料瓶、电池..."
            size="large"
            clearable
            @keyup.enter="searchGarbage"
          >
            <template #append>
              <el-button :icon="Search" @click="searchGarbage" type="primary" />
            </template>
          </el-input>
        </div>
        
        <div class="popular-searches" v-if="popularGarbages.length > 0">
          <h4>热门搜索</h4>
          <div class="popular-tags">
            <el-tag 
              v-for="garbage in popularGarbages" 
              :key="garbage.id"
              @click="searchByTag(garbage.name)"
              class="popular-tag"
            >
              {{ garbage.name }}
            </el-tag>
          </div>
        </div>
      </div>
    </el-card>
    
    <el-card class="result-card" v-if="searchResults !== null">
      <div class="result-section">
        <h3>
          <el-icon color="#67c23a"><Document /></el-icon>
          查询结果
        </h3>
        <div v-if="searchResults.length > 0">
          <el-table :data="searchResults" style="width: 100%" stripe>
            <el-table-column prop="name" label="垃圾名称" width="180">
              <template #default="scope">
                <strong>{{ scope.row.name }}</strong>
              </template>
            </el-table-column>
            <el-table-column prop="category" label="分类" width="180">
              <template #default="scope">
                <el-tag :type="getCategoryType(scope.row.category)">{{ scope.row.category }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="描述">
              <template #default="scope">
                {{ scope.row.description || '暂无描述' }}
              </template>
            </el-table-column>
            <el-table-column prop="handlingMethod" label="处理方式" />
          </el-table>
        </div>
        <div v-else>
          <el-empty description="未找到相关垃圾分类信息" />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script>
import { Search, Document } from '@element-plus/icons-vue'
import { searchAPI } from '@/api/garbage'

export default {
  name: 'TextSearch',
  components: {
    Search,
    Document
  },
  data() {
    return {
      searchKeyword: '',
      searchResults: null,
      popularGarbages: []
    }
  },
  mounted() {
    this.loadPopularGarbages()
  },
  methods: {
    goBack() {
      this.$router.go(-1)
    },
    
    async searchGarbage() {
      if (!this.searchKeyword.trim()) {
        this.$message.warning('请输入垃圾名称')
        return
      }
      
      try {
        // 获取当前登录用户的ID
        const userId = localStorage.getItem('userId') || 'anonymous';
        const response = await searchAPI.searchText(this.searchKeyword, userId)
        this.searchResults = response.data
        this.$message.success('查询完成')
      } catch (error) {
        this.$message.error('查询失败: ' + error.message)
      }
    },
    
    async loadPopularGarbages() {
      try {
        const response = await searchAPI.getPopular()
        this.popularGarbages = response.data.slice(0, 10) // 只显示前10个
      } catch (error) {
        console.error('加载热门搜索失败:', error)
      }
    },
    
    searchByTag(name) {
      this.searchKeyword = name
      this.searchGarbage()
    },
    
    getCategoryType(category) {
      const typeMap = {
        '可回收垃圾': 'success',
        '有害垃圾': 'danger',
        '厨余垃圾': 'warning',
        '其他垃圾': 'info'
      }
      return typeMap[category] || 'info'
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

.search-card, .result-card {
  margin-top: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.search-section h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #303133;
  margin-bottom: 15px;
}

.search-section p {
  color: #606266;
  margin-bottom: 20px;
}

.search-input-container {
  margin-bottom: 20px;
}

.search-input-container :deep(.el-input-group__append) {
  background-color: #409eff;
  border-color: #409eff;
}

.search-input-container :deep(.el-button) {
  color: white;
}

.popular-searches h4 {
  color: #303133;
  margin-bottom: 15px;
}

.popular-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.popular-tag {
  cursor: pointer;
  transition: all 0.3s ease;
}

.popular-tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.result-section h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #303133;
  margin-bottom: 20px;
}
</style>
