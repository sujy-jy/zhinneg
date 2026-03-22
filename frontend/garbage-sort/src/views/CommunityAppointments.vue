<template>
  <div class="appointments-page">
    <div class="page-header">
      <div class="header-content">
        <div class="header-decoration">
          <span class="leaf-icon">🌿</span>
          <span class="leaf-icon leaf-1">🍃</span>
        </div>
        <div class="header-text">
          <h2>预约管理</h2>
          <p class="subtitle">管理用户垃圾分类预约，确保垃圾及时处理</p>
        </div>
      </div>
      <div class="header-stats">
        <el-statistic
          class="stat-card"
          title="今日预约"
          :value="todayCount"
          value-style="color: #10b981"
        >
          <template #prefix>
            <el-icon class="icon"><Calendar /></el-icon>
          </template>
        </el-statistic>
        <el-statistic
          class="stat-card"
          title="总预约数"
          :value="total"
          value-style="color: #3b82f6"
        >
          <template #prefix>
            <el-icon class="icon"><Document /></el-icon>
          </template>
        </el-statistic>
      </div>
    </div>

    <el-card class="main-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <el-radio-group v-model="statusFilter" size="small" @change="loadAppointments" class="status-filter">
            <el-radio-button label="" class="filter-btn">全部</el-radio-button>
            <el-radio-button label="0" class="filter-btn warning">待确认</el-radio-button>
            <el-radio-button label="1" class="filter-btn primary">已确认</el-radio-button>
            <el-radio-button label="2" class="filter-btn success">已完成</el-radio-button>
            <el-radio-button label="3" class="filter-btn info">已取消</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <el-table 
        :data="appointments" 
        stripe 
        style="width: 100%" 
        v-loading="loading"
        :row-class-name="tableRowClassName"
      >
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="userName" label="预约用户" width="120">
          <template #header>
            <span class="table-header">
              <el-icon><User /></el-icon>
              预约用户
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="disposalPointName" label="投放点" min-width="150">
          <template #header>
            <span class="table-header">
              <el-icon><Location /></el-icon>
              投放点
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="garbageType" label="垃圾类型" width="100">
          <template #header>
            <span class="table-header">
              <el-icon><Delete /></el-icon>
              垃圾类型
            </span>
          </template>
          <template #default="scope">
            <el-tag :type="getGarbageTypeType(scope.row.garbageType)" size="small" effect="dark">
              {{ getGarbageTypeText(scope.row.garbageType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="estimatedWeight" label="预估重量" width="100">
          <template #header>
            <span class="table-header">
              <el-icon><Goods /></el-icon>
              预估重量
            </span>
          </template>
          <template #default="scope">
            <span class="weight-text">{{ scope.row.estimatedWeight }} kg</span>
          </template>
        </el-table-column>
        <el-table-column prop="appointmentTime" label="预约时间" width="160">
          <template #header>
            <span class="table-header">
              <el-icon><Clock /></el-icon>
              预约时间
            </span>
          </template>
          <template #default="scope">
            <span class="time-text">{{ formatDateTime(scope.row.appointmentTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #header>
            <span class="table-header">
              <el-icon><Flag /></el-icon>
              状态
            </span>
          </template>
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" effect="light">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160">
          <template #header>
            <span class="table-header">
              <el-icon><Timer /></el-icon>
              创建时间
            </span>
          </template>
          <template #default="scope">
            <span class="time-text">{{ formatDateTime(scope.row.createTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #header>
            <span class="table-header">
              <el-icon><Operation /></el-icon>
              操作
            </span>
          </template>
          <template #default="scope">
            <div class="operation-buttons">
              <div v-if="scope.row.status === 0" class="button-group">
                <el-button 
                  size="small" 
                  type="success" 
                  @click="confirmAppointment(scope.row.id)"
                  class="operation-btn success-btn"
                >
                  <el-icon><Check /></el-icon>
                  确认
                </el-button>
                <el-button 
                  size="small" 
                  type="danger" 
                  @click="cancelAppointment(scope.row.id)"
                  class="operation-btn danger-btn"
                >
                  <el-icon><Close /></el-icon>
                  取消
                </el-button>
              </div>
              <div v-else-if="scope.row.status === 1" class="button-group">
                <el-button 
                  size="small" 
                  type="primary" 
                  @click="showCompleteDialog(scope.row)"
                  class="operation-btn primary-btn"
                >
                  <el-icon><Check /></el-icon>
                  完成
                </el-button>
              </div>
              <span v-else class="text-gray">-</span>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper" v-if="total > 0">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="pageSize"
          :current-page="currentPage"
          @current-change="handlePageChange"
          class="pagination"
        />
      </div>

      <div v-if="!loading && appointments.length === 0" class="empty-state">
        <el-empty 
          description="暂无预约数据" 
          :image-size="200"
        >
          <template #description>
            <span class="empty-text">暂无预约数据</span>
          </template>
          <el-button type="primary" @click="loadAppointments(1)">
            <el-icon><Refresh /></el-icon>
            刷新数据
          </el-button>
        </el-empty>
      </div>
    </el-card>

    <el-dialog 
      v-model="completeDialogVisible" 
      title="完成预约" 
      width="400px"
      center
      :close-on-click-modal="false"
    >
      <el-form :model="completeForm" label-width="100px" class="complete-form">
        <el-form-item label="实际重量">
          <el-input-number 
            v-model="completeForm.actualWeight" 
            :min="0" 
            :precision="2" 
            style="width: 100%"
            :step="0.1"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="completeDialogVisible = false" class="dialog-btn">取消</el-button>
        <el-button type="primary" @click="completeAppointment" class="dialog-btn primary">确认完成</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Calendar, Document, User, Location, Delete, Goods, Clock, Flag, Timer, Operation, Check, Close, Refresh } from '@element-plus/icons-vue'
import { communityAdminAPI2 } from '@/api/garbage'

export default {
  name: 'CommunityAppointments',
  components: {
    Calendar,
    Document,
    User,
    Location,
    Delete,
    Goods,
    Clock,
    Flag,
    Timer,
    Operation,
    Check,
    Close,
    Refresh
  },
  setup() {
    const loading = ref(false)
    const appointments = ref([])
    const total = ref(0)
    const pageSize = ref(10)
    const currentPage = ref(1)
    const statusFilter = ref('')

    const completeDialogVisible = ref(false)
    const currentAppointmentId = ref(null)
    const completeForm = reactive({
      actualWeight: 0
    })

    const todayCount = computed(() => {
      const today = new Date().toDateString()
      return appointments.value.filter(a => {
        const appointmentDate = new Date(a.appointmentTime).toDateString()
        return appointmentDate === today && a.status !== 3
      }).length
    })

    const loadAppointments = async (page = 1) => {
      // 确保页码不会小于1
      const safePage = Math.max(1, page)
      loading.value = true
      currentPage.value = safePage
      try {
        const status = statusFilter.value === '' ? null : parseInt(statusFilter.value)
        const res = await communityAdminAPI2.getAppointments(safePage - 1, pageSize.value, status)
        if (res.data.success) {
          appointments.value = res.data.data?.content || []
          total.value = res.data.data?.totalElements || 0
          // 如果数据为空且当前页码大于1，自动跳转到第1页
          if (appointments.value.length === 0 && safePage > 1) {
            loadAppointments(1)
          }
        } else {
          ElMessage.error(res.data.message || '加载失败')
          appointments.value = []
          total.value = 0
        }
      } catch (error) {
        console.error('加载预约失败', error)
        ElMessage.error('加载预约失败')
        appointments.value = []
        total.value = 0
      } finally {
        loading.value = false
      }
    }

    const handlePageChange = (page) => {
      loadAppointments(page)
    }

    const confirmAppointment = async (id) => {
      try {
        await ElMessageBox.confirm('确定要确认此预约吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'info'
        })

        const res = await communityAdminAPI2.confirmAppointment(id)
        if (res.data.success) {
          ElMessage.success('确认成功')
          loadAppointments(currentPage.value)
        } else {
          ElMessage.error(res.data.message || '确认失败')
        }
      } catch (e) {
        if (e !== 'cancel') {
          console.error('确认预约失败', e)
        }
      }
    }

    const cancelAppointment = async (id) => {
      try {
        await ElMessageBox.confirm('确定要取消此预约吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })

        const res = await communityAdminAPI2.cancelAppointment(id)
        if (res.data.success) {
          ElMessage.success('取消成功')
          loadAppointments(currentPage.value)
        } else {
          ElMessage.error(res.data.message || '取消失败')
        }
      } catch (e) {
        if (e !== 'cancel') {
          console.error('取消预约失败', e)
        }
      }
    }

    const showCompleteDialog = (row) => {
      currentAppointmentId.value = row.id
      completeForm.actualWeight = row.estimatedWeight || 0
      completeDialogVisible.value = true
    }

    const completeAppointment = async () => {
      try {
        const res = await communityAdminAPI2.completeAppointment(
          currentAppointmentId.value,
          completeForm.actualWeight
        )
        if (res.data.success) {
          ElMessage.success('完成预约成功')
          completeDialogVisible.value = false
          loadAppointments(currentPage.value)
        } else {
          ElMessage.error(res.data.message || '操作失败')
        }
      } catch (error) {
        console.error('完成预约失败', error)
        ElMessage.error('操作失败')
      }
    }

    const getStatusType = (status) => {
      const types = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
      return types[status] || 'info'
    }

    const getStatusText = (status) => {
      const texts = { 0: '待确认', 1: '已确认', 2: '已完成', 3: '已取消' }
      return texts[status] || '未知'
    }

    const getGarbageTypeType = (type) => {
      const types = {
        'recyclable': 'success',
        'hazardous': 'danger',
        'wet': 'warning',
        'dry': 'info'
      }
      return types[type] || ''
    }

    const getGarbageTypeText = (type) => {
      const texts = {
        'recyclable': '可回收物',
        'hazardous': '有害垃圾',
        'wet': '厨余垃圾',
        'dry': '其他垃圾'
      }
      return texts[type] || type
    }

    const formatDateTime = (dateStr) => {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN', {
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    }

    const tableRowClassName = ({ row }) => {
      if (row.status === 0) {
        return 'row-warning'
      } else if (row.status === 1) {
        return 'row-primary'
      } else if (row.status === 2) {
        return 'row-success'
      } else if (row.status === 3) {
        return 'row-info'
      }
      return ''
    }

    onMounted(() => {
      loadAppointments()
    })

    return {
      loading,
      appointments,
      total,
      pageSize,
      currentPage,
      statusFilter,
      todayCount,
      completeDialogVisible,
      completeForm,
      loadAppointments,
      handlePageChange,
      confirmAppointment,
      cancelAppointment,
      showCompleteDialog,
      completeAppointment,
      getStatusType,
      getStatusText,
      getGarbageTypeType,
      getGarbageTypeText,
      formatDateTime,
      tableRowClassName
    }
  }
}
</script>

<style scoped>
.appointments-page {
  padding: 20px;
  background-color: #f8fafc;
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding: 20px;
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  border-radius: 12px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  color: white;
  animation: slideIn 0.5s ease-out;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-decoration {
  position: relative;
}

.leaf-icon {
  font-size: 32px;
  animation: float 3s ease-in-out infinite;
}

.leaf-icon.leaf-1 {
  position: absolute;
  top: -10px;
  left: 20px;
  animation-delay: 1s;
}

.header-text h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
}

.header-text .subtitle {
  margin: 5px 0 0 0;
  font-size: 14px;
  opacity: 0.9;
}

.header-stats {
  display: flex;
  gap: 20px;
}

.stat-card {
  background: rgba(255, 255, 255, 0.2);
  padding: 15px 20px;
  border-radius: 8px;
  backdrop-filter: blur(10px);
  min-width: 150px;
  text-align: center;
  transition: transform 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-card .el-icon {
  font-size: 20px;
  margin-right: 5px;
}

.main-card {
  border-radius: 12px;
  overflow: hidden;
  animation: fadeIn 0.5s ease-out;
}

.card-header {
  display: flex;
  justify-content: flex-start;
  align-items: center;
  padding: 15px 0;
}

.status-filter {
  display: flex;
  gap: 10px;
}

.filter-btn {
  border-radius: 20px;
  transition: all 0.3s ease;
}

.filter-btn:hover {
  transform: translateY(-2px);
}

.el-table {
  border-radius: 8px;
  overflow: hidden;
}

.el-table th {
  background-color: #f8fafc !important;
  font-weight: 600;
  color: #374151;
}

.table-header {
  display: flex;
  align-items: center;
  gap: 5px;
  font-weight: 600;
  color: #374151;
}

.table-header .el-icon {
  font-size: 14px;
}

.weight-text {
  font-weight: 500;
  color: #10b981;
}

.time-text {
  font-size: 13px;
  color: #6b7280;
}

.operation-buttons {
  display: flex;
  gap: 10px;
  align-items: center;
}

.button-group {
  display: flex;
  gap: 10px;
}

.operation-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  border-radius: 6px;
  transition: all 0.3s ease;
}

.operation-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.operation-btn .el-icon {
  font-size: 12px;
}

.pagination-wrapper {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}

.pagination {
  display: flex;
  align-items: center;
  gap: 10px;
}

.empty-state {
  padding: 60px 0;
  display: flex;
  justify-content: center;
  align-items: center;
}

.empty-text {
  font-size: 16px;
  color: #6b7280;
}

.complete-form {
  margin-top: 20px;
}

.dialog-btn {
  border-radius: 6px;
  padding: 8px 20px;
  transition: all 0.3s ease;
}

.dialog-btn:hover {
  transform: translateY(-1px);
}

/* 行样式 */
.row-warning {
  background-color: rgba(252, 211, 77, 0.1) !important;
}

.row-primary {
  background-color: rgba(59, 130, 246, 0.1) !important;
}

.row-success {
  background-color: rgba(16, 185, 129, 0.1) !important;
}

.row-info {
  background-color: rgba(107, 114, 128, 0.1) !important;
}

/* 动画效果 */
@keyframes slideIn {
  from {
    transform: translateY(-20px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 20px;
  }
  
  .header-stats {
    width: 100%;
    justify-content: space-between;
  }
  
  .stat-card {
    flex: 1;
    min-width: auto;
  }
  
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .status-filter {
    width: 100%;
    flex-wrap: wrap;
  }
  
  .filter-btn {
    flex: 1;
    min-width: 80px;
  }
}
</style>