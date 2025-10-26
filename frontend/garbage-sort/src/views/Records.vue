<template>
  <div class="records">
    <el-page-header @back="goBack" content="分类记录" />
    
    <el-card class="main-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-button @click="loadRecords" :icon="Refresh">刷新</el-button>
          </div>
          <div class="header-right">
            <el-button type="primary" @click="goToCarbonFootprint">碳足迹统计</el-button>
          </div>
        </div>
      </template>
      
      <el-table :data="records" style="width: 100%" v-loading="loading">
        <el-table-column prop="garbageName" label="垃圾名称" />
        <el-table-column prop="category" label="分类">
          <template #default="scope">
            <el-tag :type="getCategoryType(scope.row.category)">
              {{ scope.row.category }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="method" label="识别方式" />
        <el-table-column prop="createTime" label="识别时间">
          <template #default="scope">
            {{ formatTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="carbonReduction" label="碳减排(kg CO₂)">
          <template #default="scope">
            {{ formatNumber(scope.row.carbonReduction) }}
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="scope">
            <el-button @click="deleteRecord(scope.row.id)" type="danger" size="small">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { recordAPI } from '@/api/garbage'
import { Refresh } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'

export default {
  name: 'Records',
  setup() {
    const records = ref([])
    const loading = ref(false)
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(0)
    
    const router = useRouter()
    
    const loadRecords = async () => {
      try {
        loading.value = true
        // 使用存储在localStorage中的userId，如果没有则使用默认的anonymous
        const userId = localStorage.getItem('userId') || 'anonymous'
        const response = await recordAPI.getRecordsByUserId(userId, currentPage.value - 1, pageSize.value)
        records.value = response.data.content
        total.value = response.data.totalElements
      } catch (error) {
        console.error('加载记录失败:', error)
      } finally {
        loading.value = false
      }
    }
    
    const deleteRecord = async (id) => {
      try {
        await recordAPI.deleteRecord(id)
        loadRecords()
      } catch (error) {
        console.error('删除记录失败:', error)
      }
    }
    
    const handleSizeChange = (val) => {
      pageSize.value = val
      loadRecords()
    }
    
    const handleCurrentChange = (val) => {
      currentPage.value = val
      loadRecords()
    }
    
    const getCategoryType = (category) => {
      const typeMap = {
        '可回收垃圾': 'success',
        '有害垃圾': 'danger',
        '厨余垃圾': 'warning',
        '其他垃圾': 'info'
      }
      return typeMap[category] || 'info'
    }
    
    const formatTime = (time) => {
      if (!time) return ''
      return new Date(time).toLocaleString('zh-CN')
    }
    
    const formatNumber = (num) => {
      return num ? num.toFixed(2) : '0.00'
    }
    
    const goBack = () => {
      router.go(-1)
    }
    
    const goToCarbonFootprint = () => {
      router.push('/carbon')
    }
    
    onMounted(() => {
      loadRecords()
    })
    
    return {
      records,
      loading,
      currentPage,
      pageSize,
      total,
      Refresh,
      loadRecords,
      deleteRecord,
      handleSizeChange,
      handleCurrentChange,
      getCategoryType,
      formatTime,
      formatNumber,
      goBack,
      goToCarbonFootprint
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

.main-card {
  margin-top: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>