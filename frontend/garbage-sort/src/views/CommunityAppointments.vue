<template>
  <div class="appointments-page">
    <el-card class="main-card" shadow="never">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <h3>预约管理</h3>
            <el-radio-group v-model="statusFilter" size="small" @change="loadAppointments">
              <el-radio-button label="">全部</el-radio-button>
              <el-radio-button label="0">待确认</el-radio-button>
              <el-radio-button label="1">已确认</el-radio-button>
              <el-radio-button label="2">已完成</el-radio-button>
              <el-radio-button label="3">已取消</el-radio-button>
            </el-radio-group>
          </div>
          <div class="header-right">
            <el-statistic title="今日预约" :value="todayCount" />
          </div>
        </div>
      </template>

      <el-table :data="appointments" stripe style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="userName" label="预约用户" width="120" />
        <el-table-column prop="disposalPointName" label="投放点" min-width="150" />
        <el-table-column prop="garbageType" label="垃圾类型" width="100">
          <template #default="scope">
            <el-tag :type="getGarbageTypeType(scope.row.garbageType)" size="small">
              {{ getGarbageTypeText(scope.row.garbageType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="estimatedWeight" label="预估重量" width="100">
          <template #default="scope">
            {{ scope.row.estimatedWeight }} kg
          </template>
        </el-table-column>
        <el-table-column prop="appointmentTime" label="预约时间" width="160">
          <template #default="scope">
            {{ formatDateTime(scope.row.appointmentTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <div v-if="scope.row.status === 0">
              <el-button size="small" type="success" @click="confirmAppointment(scope.row.id)">确认</el-button>
              <el-button size="small" type="danger" @click="cancelAppointment(scope.row.id)">取消</el-button>
            </div>
            <div v-else-if="scope.row.status === 1">
              <el-button size="small" type="primary" @click="showCompleteDialog(scope.row)">完成</el-button>
            </div>
            <span v-else class="text-gray">-</span>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="pageSize"
          @current-change="handlePageChange"
        />
      </div>

      <el-empty v-if="!loading && appointments.length === 0" description="暂无预约数据" />
    </el-card>

    <el-dialog v-model="completeDialogVisible" title="完成预约" width="400px">
      <el-form :model="completeForm" label-width="100px">
        <el-form-item label="实际重量">
          <el-input-number v-model="completeForm.actualWeight" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="completeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="completeAppointment">确认完成</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { communityAdminAPI2 } from '@/api/garbage'

export default {
  name: 'CommunityAppointments',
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
      loading.value = true
      currentPage.value = page
      try {
        const status = statusFilter.value === '' ? null : parseInt(statusFilter.value)
        const res = await communityAdminAPI2.getAppointments(page - 1, pageSize.value, status)
        if (res.data.success) {
          appointments.value = res.data.data?.content || []
          total.value = res.data.data?.totalElements || 0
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

    onMounted(() => {
      loadAppointments()
    })

    return {
      loading,
      appointments,
      total,
      pageSize,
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
      formatDateTime
    }
  }
}
</script>

<style scoped>
.appointments-page {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-left h3 {
  margin: 0;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.text-gray {
  color: #909399;
}
</style>
