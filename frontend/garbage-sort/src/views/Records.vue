<template>
  <div class="records-page">
    <div class="page-bg">
      <div class="leaf leaf-1">🍃</div>
      <div class="leaf leaf-2">🌿</div>
      <div class="leaf leaf-3">🌱</div>
      <div class="leaf leaf-4">🍂</div>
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
              <el-icon><Filter /></el-icon>
            </div>
            <div class="title-text">
              <h1 class="page-title">分类记录</h1>
              <p class="page-subtitle">守护绿色地球，从垃圾分类开始</p>
            </div>
          </div>
          <div class="header-actions">
            <el-button class="action-btn refresh-btn" @click="loadRecords" :icon="Refresh">刷新</el-button>
            <el-button class="action-btn carbon-btn" @click="goToCarbonFootprint">
              <el-icon><TrendCharts /></el-icon>
              碳足迹
            </el-button>
          </div>
        </div>
      </div>

      <div class="stats-section">
        <div class="section-title">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据概览</span>
        </div>
        <div class="stats-grid">
          <div class="stat-card">
            <div class="stat-bg-icon">📋</div>
            <div class="stat-content">
              <span class="stat-value">{{ total }}</span>
              <span class="stat-label">总识别次数</span>
            </div>
            <div class="stat-decoration"></div>
          </div>
          <div class="stat-card carbon-card">
            <div class="stat-bg-icon">🌱</div>
            <div class="stat-content">
              <span class="stat-value">{{ totalCarbon.toFixed(2) }}</span>
              <span class="stat-label">碳减排量(kg)</span>
            </div>
            <div class="stat-decoration"></div>
          </div>
          <div class="stat-card recyclable-card">
            <div class="stat-bg-icon">♻️</div>
            <div class="stat-content">
              <span class="stat-value">{{ categoryStats.recyclable }}</span>
              <span class="stat-label">可回收垃圾</span>
            </div>
            <div class="stat-decoration"></div>
          </div>
          <div class="stat-card harmful-card">
            <div class="stat-bg-icon">⚠️</div>
            <div class="stat-content">
              <span class="stat-value">{{ categoryStats.harmful }}</span>
              <span class="stat-label">有害垃圾</span>
            </div>
            <div class="stat-decoration"></div>
          </div>
          <div class="stat-card kitchen-card">
            <div class="stat-bg-icon">🍊</div>
            <div class="stat-content">
              <span class="stat-value">{{ categoryStats.kitchen }}</span>
              <span class="stat-label">厨余垃圾</span>
            </div>
            <div class="stat-decoration"></div>
          </div>
          <div class="stat-card other-card">
            <div class="stat-bg-icon">🗑️</div>
            <div class="stat-content">
              <span class="stat-value">{{ categoryStats.other }}</span>
              <span class="stat-label">其他垃圾</span>
            </div>
            <div class="stat-decoration"></div>
          </div>
        </div>
      </div>

      <div class="main-card">
        <div class="card-header">
          <div class="table-title">
            <el-icon><List /></el-icon>
            <span>识别记录列表</span>
          </div>
          <div class="table-filter">
            <span class="filter-label">共 {{ total }} 条记录</span>
          </div>
        </div>
        
        <el-table 
          :data="records" 
          style="width: 100%" 
          v-loading="loading"
          class="custom-table"
          :row-class-name="tableRowClassName"
        >
          <el-table-column prop="garbageName" label="垃圾名称" min-width="140">
            <template #default="scope">
              <div class="garbage-name-cell">
                <div class="category-dot" :class="getCategoryClass(scope.row.category)"></div>
                <span class="garbage-name">{{ scope.row.garbageName }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="category" label="分类" width="130">
            <template #default="scope">
              <span class="category-badge" :class="getCategoryClass(scope.row.category)">
                {{ scope.row.category }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="method" label="识别方式" width="100">
            <template #default="scope">
              <span class="method-tag">{{ scope.row.method }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="识别时间" width="180">
            <template #default="scope">
              <div class="time-display">
                <el-icon><Clock /></el-icon>
                <span>{{ formatTime(scope.row.createTime) }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="carbonReduction" label="碳减排" width="130">
            <template #default="scope">
              <div class="carbon-display">
                <span class="carbon-num">-{{ formatNumber(scope.row.carbonReduction) }}</span>
                <span class="carbon-unit">kg CO₂</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160" fixed="right">
            <template #default="scope">
              <div class="action-btns">
                <el-button class="btn-view" @click="showFeedbackHistory(scope.row)" size="small">
                  <el-icon><View /></el-icon>
                  反馈
                </el-button>
                <el-popconfirm
                  title="确定删除这条记录吗？"
                  @confirm="deleteRecord(scope.row.id)"
                >
                  <template #reference>
                    <el-button class="btn-del" size="small">
                      <el-icon><Delete /></el-icon>
                    </el-button>
                  </template>
                </el-popconfirm>
              </div>
            </template>
          </el-table-column>
        </el-table>
        
        <div class="pagination-area">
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
      </div>
    </div>

    <el-dialog
      v-model="feedbackDialogVisible"
      title="识别反馈历史"
      width="750px"
      class="feedback-dialog"
    >
      <div v-if="feedbackLoading" class="loading-state">
        <el-skeleton :rows="4" animated />
      </div>
      <div v-else-if="feedbackList.length === 0" class="empty-state">
        <div class="empty-icon">🌿</div>
        <p class="empty-text">暂无反馈记录</p>
        <p class="empty-hint">您还没有对识别结果进行过反馈</p>
      </div>
      <div v-else class="feedback-list">
        <el-scrollbar max-height="350px">
          <div class="feedback-items">
            <div 
              v-for="feedback in feedbackList" 
              :key="feedback.id"
              class="feedback-item"
              :class="feedback.isCorrect ? 'correct-item' : 'wrong-item'"
            >
              <div class="feedback-icon">
                {{ feedback.isCorrect ? '✅' : '❌' }}
              </div>
              <div class="feedback-main">
                <div class="feedback-top">
                  <span class="fb-garbage">{{ feedback.garbageName }}</span>
                  <el-tag 
                    :type="feedback.isCorrect ? 'success' : 'danger'" 
                    size="small"
                    effect="light"
                  >
                    {{ feedback.isCorrect ? '识别正确' : '识别有误' }}
                  </el-tag>
                </div>
                <div class="feedback-detail">
                  <template v-if="!feedback.isCorrect">
                    <div class="category-change">
                      <span class="ai-label">AI识别：</span>
                      <span class="ai-value wrong">{{ feedback.aiCategory }}</span>
                      <el-icon class="arrow"><Right /></el-icon>
                      <span class="user-label">正确：</span>
                      <span class="user-value correct">{{ feedback.correctCategory }}</span>
                    </div>
                  </template>
                  <template v-else>
                    <div class="category-simple">
                      <span class="label">识别分类：</span>
                      <span class="value">{{ feedback.aiCategory }}</span>
                    </div>
                  </template>
                  <p v-if="feedback.comment" class="user-comment">
                    <el-icon><Comment /></el-icon>
                    {{ feedback.comment }}
                  </p>
                </div>
                <div class="feedback-time">
                  <el-icon><Clock /></el-icon>
                  {{ formatTime(feedback.createTime) }}
                </div>
              </div>
            </div>
          </div>
        </el-scrollbar>
      </div>
      
      <div v-if="feedbackStats" class="stats-section feedback-stats">
        <div class="section-title">
          <el-icon><PieChart /></el-icon>
          <span>反馈统计</span>
        </div>
        <div class="stats-row">
          <div class="accuracy-display">
            <el-progress 
              type="dashboard" 
              :percentage="parseFloat(feedbackStats.accuracy)" 
              :width="100"
              :stroke-width="10"
              :color="accuracyColors"
            >
              <template #default="{ percentage }">
                <span class="progress-value">{{ percentage }}%</span>
                <span class="progress-label">准确率</span>
              </template>
            </el-progress>
          </div>
          <div class="stats-details">
            <div class="detail-row">
              <span class="detail-icon correct">✓</span>
              <span class="detail-text">正确识别 <strong>{{ feedbackStats.correctCount }}</strong> 次</span>
            </div>
            <div class="detail-row">
              <span class="detail-icon wrong">✗</span>
              <span class="detail-text">识别有误 <strong>{{ feedbackStats.incorrectCount }}</strong> 次</span>
            </div>
            <div class="detail-row">
              <span class="detail-icon total">📊</span>
              <span class="detail-text">总反馈 <strong>{{ feedbackStats.totalFeedback }}</strong> 条</span>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import { recordAPI, feedbackAPI } from '@/api/garbage'
import { 
  Refresh, 
  ArrowLeft, 
  TrendCharts,
  Filter,
  DataAnalysis,
  List,
  Clock,
  View,
  Delete,
  Right,
  Comment,
  PieChart
} from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

export default {
  name: 'Records',
  setup() {
    const records = ref([])
    const loading = ref(false)
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(0)
    
    const feedbackDialogVisible = ref(false)
    const feedbackLoading = ref(false)
    const feedbackList = ref([])
    const feedbackStats = ref(null)
    
    const router = useRouter()
    
    const totalCarbon = computed(() => {
      return records.value.reduce((sum, record) => sum + (record.carbonReduction || 0), 0)
    })
    
    const categoryStats = computed(() => {
      const stats = { recyclable: 0, harmful: 0, kitchen: 0, other: 0 }
      records.value.forEach(record => {
        if (record.category === '可回收垃圾') stats.recyclable++
        else if (record.category === '有害垃圾') stats.harmful++
        else if (record.category === '厨余垃圾') stats.kitchen++
        else stats.other++
      })
      return stats
    })
    
    const accuracyColors = [
      { color: '#f56c6c', percentage: 30 },
      { color: '#e6a23c', percentage: 60 },
      { color: '#67c23a', percentage: 100 }
    ]
    
    const loadRecords = async () => {
      try {
        loading.value = true
        const userId = localStorage.getItem('userId') || 'anonymous'
        const response = await recordAPI.getRecordsByUserId(userId, currentPage.value - 1, pageSize.value)
        records.value = response.data.content || []
        total.value = response.data.totalElements || 0
      } catch (error) {
        console.error('加载记录失败:', error)
        ElMessage.error('加载记录失败，请稍后重试')
      } finally {
        loading.value = false
      }
    }
    
    const deleteRecord = async (id) => {
      try {
        await recordAPI.deleteRecord(id)
        ElMessage.success('删除成功')
        loadRecords()
      } catch (error) {
        console.error('删除记录失败:', error)
        ElMessage.error('删除失败')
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
    
    const getCategoryClass = (category) => {
      const classMap = {
        '可回收垃圾': 'recyclable',
        '有害垃圾': 'harmful',
        '厨余垃圾': 'kitchen',
        '其他垃圾': 'other'
      }
      return classMap[category] || 'other'
    }
    
    const formatTime = (time) => {
      if (!time) return ''
      const date = new Date(time)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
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
    
    const showFeedbackHistory = async (record) => {
      feedbackDialogVisible.value = true
      feedbackLoading.value = true
      
      const userId = localStorage.getItem('userId') || 'anonymous'
      
      try {
        const response = await feedbackAPI.getUserFeedbackHistory(userId, 0, 50)
        if (response.data && response.data.success) {
          feedbackList.value = response.data.data.content || []
        } else {
          feedbackList.value = []
        }
        
        const accuracyResponse = await feedbackAPI.getUserFeedbackAccuracy(userId)
        if (accuracyResponse.data && accuracyResponse.data.success) {
          const data = accuracyResponse.data.data
          feedbackStats.value = {
            totalFeedback: data.totalFeedback || 0,
            correctCount: data.correctCount || 0,
            incorrectCount: data.incorrectCount || 0,
            accuracy: data.accuracy ? data.accuracy.toFixed(1) : '0.0'
          }
        }
      } catch (error) {
        console.error('加载反馈历史失败:', error)
        ElMessage.error('加载反馈历史失败')
        feedbackList.value = []
      } finally {
        feedbackLoading.value = false
      }
    }
    
    const tableRowClassName = ({ row, rowIndex }) => {
      return rowIndex % 2 === 0 ? 'even-row' : 'odd-row'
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
      totalCarbon,
      categoryStats,
      feedbackDialogVisible,
      feedbackLoading,
      feedbackList,
      feedbackStats,
      accuracyColors,
      Refresh,
      ArrowLeft,
      TrendCharts,
      Filter,
      DataAnalysis,
      List,
      Clock,
      View,
      Delete,
      Right,
      Comment,
      PieChart,
      loadRecords,
      deleteRecord,
      handleSizeChange,
      handleCurrentChange,
      getCategoryClass,
      formatTime,
      formatNumber,
      goBack,
      goToCarbonFootprint,
      showFeedbackHistory,
      tableRowClassName
    }
  }
}
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=ZCOOL+XiaoWei&family=Noto+Sans+SC:wght@300;400;500;700&display=swap');

.records-page {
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
.leaf-2 { top: 30%; right: 8%; animation-delay: -3s; font-size: 50px; }
.leaf-3 { bottom: 20%; left: 10%; animation-delay: -6s; }
.leaf-4 { bottom: 40%; right: 5%; animation-delay: -9s; font-size: 35px; }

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
  max-width: 1400px;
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

.header-actions {
  display: flex;
  gap: 12px;
}

.action-btn {
  border-radius: 12px;
  font-weight: 500;
  padding: 12px 20px;
  transition: all 0.3s ease;
}

.refresh-btn {
  background: #f1f8e9;
  border: 1px solid #c8e6c9;
  color: #4caf50;
}

.refresh-btn:hover {
  background: #e8f5e9;
  border-color: #81c784;
}

.carbon-btn {
  background: linear-gradient(135deg, #81c784 0%, #4caf50 100%);
  border: none;
  color: #fff;
}

.carbon-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(76, 175, 80, 0.4);
}

.stats-section {
  margin-bottom: 24px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 600;
  color: #2e7d32;
  margin-bottom: 16px;
  padding-left: 12px;
}

.section-title::before {
  content: '';
  width: 4px;
  height: 20px;
  background: linear-gradient(180deg, #81c784 0%, #4caf50 100%);
  border-radius: 2px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 16px;
}

.stat-card {
  background: linear-gradient(135deg, #ffffff 0%, #f1f8e9 100%);
  border-radius: 16px;
  padding: 20px;
  position: relative;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(76, 175, 80, 0.08);
  border: 1px solid rgba(76, 175, 80, 0.1);
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(76, 175, 80, 0.15);
}

.stat-bg-icon {
  position: absolute;
  right: 10px;
  top: 10px;
  font-size: 36px;
  opacity: 0.2;
}

.stat-content {
  display: flex;
  flex-direction: column;
  position: relative;
  z-index: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #2e7d32;
  line-height: 1.2;
}

.stat-label {
  font-size: 12px;
  color: #81c784;
  margin-top: 4px;
  font-weight: 500;
}

.stat-decoration {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, transparent, rgba(76, 175, 80, 0.3), transparent);
}

.carbon-card { border-left: 4px solid #66bb6a; }
.recyclable-card { border-left: 4px solid #42a5f5; }
.harmful-card { border-left: 4px solid #ef5350; }
.kitchen-card { border-left: 4px solid #ffa726; }
.other-card { border-left: 4px solid #78909c; }

.main-card {
  background: #ffffff;
  border-radius: 20px;
  padding: 24px;
  box-shadow: 0 4px 20px rgba(76, 175, 80, 0.08);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 2px solid #f1f8e9;
}

.table-title {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #2e7d32;
  font-size: 17px;
  font-weight: 600;
}

.table-filter {
  display: flex;
  align-items: center;
}

.filter-label {
  color: #81c784;
  font-size: 14px;
  background: #f1f8e9;
  padding: 6px 14px;
  border-radius: 20px;
}

.custom-table {
  --el-table-bg-color: #fff;
  --el-table-tr-bg-color: #fafafa;
  --el-table-header-bg-color: #f1f8e9;
  --el-table-header-text-color: #2e7d32;
  --el-table-text-color: #444;
  --el-table-row-hover-bg-color: #e8f5e9;
  --el-table-border-color: #e8f5e9;
}

:deep(.el-table) {
  font-size: 14px;
  border-radius: 12px;
  overflow: hidden;
}

:deep(.el-table th.el-table__cell) {
  font-weight: 600;
  font-size: 12px;
  letter-spacing: 1px;
}

:deep(.el-table__empty-block) {
  background: #fafafa;
}

.garbage-name-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.category-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  flex-shrink: 0;
}

.category-dot.recyclable { background: #42a5f5; }
.category-dot.harmful { background: #ef5350; }
.category-dot.kitchen { background: #ffa726; }
.category-dot.other { background: #78909c; }

.garbage-name {
  font-weight: 500;
}

.category-badge {
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.category-badge.recyclable { background: #e3f2fd; color: #1976d2; }
.category-badge.harmful { background: #ffebee; color: #c62828; }
.category-badge.kitchen { background: #fff3e0; color: #e65100; }
.category-badge.other { background: #eceff1; color: #546e7a; }

.method-tag {
  color: #81c784;
  font-size: 12px;
}

.time-display {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #888;
  font-size: 13px;
}

.carbon-display {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.carbon-num {
  font-size: 16px;
  font-weight: 600;
  color: #4caf50;
}

.carbon-unit {
  font-size: 11px;
  color: #aaa;
}

.action-btns {
  display: flex;
  gap: 8px;
}

.btn-view {
  background: #e8f5e9;
  border: 1px solid #c8e6c9;
  color: #4caf50;
}

.btn-view:hover {
  background: #c8e6c9;
}

.btn-del {
  background: #ffebee;
  border: 1px solid #ffcdd2;
  color: #ef5350;
}

.btn-del:hover {
  background: #ef5350;
  color: #fff;
}

.pagination-area {
  margin-top: 24px;
  display: flex;
  justify-content: center;
  padding-top: 20px;
  border-top: 1px solid #f1f8e9;
}

:deep(.el-pagination .el-pager li) {
  border-radius: 8px;
  margin: 0 3px;
}

:deep(.el-pagination .el-pager li.is-active) {
  background: linear-gradient(135deg, #81c784 0%, #4caf50 100%);
}

.feedback-dialog :deep(.el-dialog) {
  background: #ffffff;
  border-radius: 20px;
}

.feedback-dialog :deep(.el-dialog__header) {
  border-bottom: 2px solid #f1f8e9;
  padding: 20px 24px;
}

.feedback-dialog :deep(.el-dialog__title) {
  color: #2e7d32;
  font-size: 18px;
  font-weight: 600;
}

.loading-state {
  padding: 20px;
}

.empty-state {
  padding: 60px 0;
  text-align: center;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.empty-text {
  font-size: 18px;
  color: #666;
  margin-bottom: 8px;
}

.empty-hint {
  font-size: 14px;
  color: #aaa;
}

.feedback-list {
  padding: 10px 0;
}

.feedback-items {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.feedback-item {
  display: flex;
  gap: 16px;
  padding: 16px;
  border-radius: 16px;
  background: #fafafa;
  border: 1px solid #eee;
}

.correct-item {
  border-left: 4px solid #4caf50;
}

.wrong-item {
  border-left: 4px solid #ef5350;
}

.feedback-icon {
  font-size: 28px;
  flex-shrink: 0;
}

.feedback-main {
  flex: 1;
}

.feedback-top {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 10px;
}

.fb-garbage {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.feedback-detail {
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
}

.category-change {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.ai-label, .user-label {
  color: #999;
  font-size: 12px;
}

.ai-value.wrong {
  color: #ef5350;
  font-weight: 500;
}

.user-value.correct {
  color: #4caf50;
  font-weight: 500;
}

.arrow {
  color: #ccc;
}

.category-simple .label {
  color: #999;
}

.category-simple .value {
  color: #4caf50;
  font-weight: 500;
}

.user-comment {
  margin-top: 10px;
  padding: 10px;
  background: #fff8e1;
  border-radius: 8px;
  color: #f57c00;
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-style: italic;
}

.feedback-time {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #aaa;
}

.feedback-stats {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 2px solid #f1f8e9;
}

.stats-row {
  display: flex;
  align-items: center;
  gap: 40px;
  justify-content: center;
}

.accuracy-display {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.progress-value {
  font-size: 24px;
  font-weight: 700;
  color: #2e7d32;
}

.progress-label {
  font-size: 12px;
  color: #81c784;
}

.stats-details {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.detail-row {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: #666;
}

.detail-icon {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
}

.detail-icon.correct { background: #e8f5e9; color: #4caf50; }
.detail-icon.wrong { background: #ffebee; color: #ef5350; }
.detail-icon.total { background: #e3f2fd; }

.detail-row strong {
  color: #2e7d32;
  font-size: 16px;
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }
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
  
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .stats-row {
    flex-direction: column;
  }
}
</style>
