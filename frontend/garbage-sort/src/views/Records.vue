<template>
  <div class="records">
    <el-page-header @back="goBack" content="分类记录" />
    
    <el-card class="records-card">
      <div class="records-header">
        <h3>
          <el-icon color="#909399"><Document /></el-icon>
          历史记录
        </h3>
        <div class="header-actions">
          <el-button 
            type="danger" 
            :icon="Delete" 
            @click="clearAllRecords"
            :disabled="records.length === 0"
          >
            清空记录
          </el-button>
        </div>
      </div>
      
      <div class="records-content" v-if="records.length > 0">
        <el-timeline>
          <el-timeline-item
            v-for="record in records"
            :key="record.id"
            :timestamp="formatDate(record.createdAt)"
            placement="top"
          >
            <el-card class="record-item-card">
              <div class="record-header">
                <div class="record-title">
                  <el-tag :type="getQueryTypeTag(record.queryType)">
                    {{ getQueryTypeName(record.queryType) }}
                  </el-tag>
                  <h4>{{ record.garbageName || '未知垃圾' }}</h4>
                </div>
                <el-button 
                  :icon="Delete" 
                  type="danger" 
                  circle 
                  size="small" 
                  @click="deleteRecord(record.id)"
                />
              </div>
              <div class="record-details">
                <div class="category-info">
                  <span class="label">分类：</span>
                  <el-tag :type="getCategoryType(record.category)">
                    {{ record.category || '未知分类' }}
                  </el-tag>
                </div>
                <div class="suggestion-info" v-if="record.suggestion">
                  <span class="label">建议：</span>
                  <span>{{ record.suggestion }}</span>
                </div>
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>
        
        <div class="pagination-container">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[5, 10, 20, 50]"
            :total="totalRecords"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </div>
      
      <div class="empty-records" v-else>
        <el-empty description="暂无分类记录">
          <el-button type="primary" @click="goToHome">开始分类</el-button>
        </el-empty>
      </div>
    </el-card>
  </div>
</template>

<script>
import { Document, Delete } from '@element-plus/icons-vue'
import { recordAPI } from '@/api/garbage'

export default {
  name: 'Records',
  components: {
    Document,
    Delete
  },
  data() {
    return {
      records: [],
      currentPage: 1,
      pageSize: 10,
      totalRecords: 0
    }
  },
  mounted() {
    this.loadRecords()
  },
  methods: {
    goBack() {
      this.$router.go(-1)
    },
    
    goToHome() {
      this.$router.push('/')
    },
    
    async loadRecords() {
      try {
        const response = await recordAPI.getRecords('anonymous', this.currentPage - 1, this.pageSize)
        this.records = response.data.content || response.data
        this.totalRecords = response.data.totalElements || this.records.length
      } catch (error) {
        console.error('加载记录失败:', error)
        this.$message.error('加载记录失败: ' + error.message)
      }
    },
    
    async deleteRecord(recordId) {
      try {
        await recordAPI.deleteRecord(recordId)
        this.$message.success('删除成功')
        this.loadRecords() // 重新加载记录
      } catch (error) {
        this.$message.error('删除失败: ' + error.message)
      }
    },
    
    async clearAllRecords() {
      try {
        // 这里应该调用清空所有记录的API
        this.$message.info('清空记录功能正在开发中')
      } catch (error) {
        this.$message.error('清空失败: ' + error.message)
      }
    },
    
    formatDate(dateString) {
      const date = new Date(dateString)
      return date.toLocaleString('zh-CN')
    },
    
    getQueryTypeName(queryType) {
      const typeMap = {
        1: '图像识别',
        2: '语音识别',
        3: '文字查询'
      }
      return typeMap[queryType] || '未知方式'
    },
    
    getQueryTypeTag(queryType) {
      const typeMap = {
        1: 'success',
        2: 'warning',
        3: 'primary'
      }
      return typeMap[queryType] || 'info'
    },
    
    getCategoryType(category) {
      const typeMap = {
        '可回收垃圾': 'success',
        '有害垃圾': 'danger',
        '厨余垃圾': 'warning',
        '其他垃圾': 'info'
      }
      return typeMap[category] || 'info'
    },
    
    handleSizeChange(newSize) {
      this.pageSize = newSize
      this.loadRecords()
    },
    
    handleCurrentChange(newPage) {
      this.currentPage = newPage
      this.loadRecords()
    }
  }
}
</script>

<style scoped>
.records {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: 100vh;
}

.records-card {
  margin-top: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.records-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.records-header h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #303133;
}

.record-item-card {
  margin-bottom: 10px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.record-title {
  display: flex;
  align-items: center;
  gap: 10px;
}

.record-title h4 {
  margin: 0;
  color: #303133;
}

.record-details {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.category-info, .suggestion-info {
  display: flex;
  align-items: flex-start;
  gap: 10px;
}

.label {
  font-weight: bold;
  color: #606266;
  white-space: nowrap;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
  padding: 20px 0;
}

.empty-records {
  text-align: center;
  padding: 40px 0;
}
</style>
