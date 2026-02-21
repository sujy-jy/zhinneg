<template>
  <div class="appointment-admin">
    <div class="header">
      <el-page-header @back="goBack">
        <template #content>
          <span class="header-title">预约管理</span>
        </template>
      </el-page-header>
      <div class="actions">
        <el-button type="primary" @click="load">刷新</el-button>
      </div>
    </div>
    <el-card>
      <el-table :data="items" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="username" label="用户" min-width="120" />
        <el-table-column prop="userId" label="用户ID" width="120" />
        <el-table-column prop="communityName" label="社区" min-width="140" />
        <el-table-column prop="disposalPointName" label="投放点" min-width="160" />
        <el-table-column prop="appointmentTime" label="预约时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.appointmentTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="garbageType" label="垃圾类型" width="120" />
        <el-table-column prop="status" label="状态" width="120" />
        <el-table-column label="操作" width="260">
          <template #default="scope">
            <el-popconfirm title="确认通过该预约？" @confirm="approve(scope.row)">
              <template #reference>
                <el-button type="success" size="small">通过</el-button>
              </template>
            </el-popconfirm>
            <el-popconfirm title="确认拒绝该预约？" @confirm="reject(scope.row)">
              <template #reference>
                <el-button type="danger" size="small">拒绝</el-button>
              </template>
            </el-popconfirm>
            <el-popconfirm title="确认完成投放？" @confirm="complete(scope.row)">
              <template #reference>
                <el-button type="primary" size="small">完成</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { regionalAPI } from '@/api/garbage'

export default {
  name: 'AppointmentAdmin',
  setup() {
    const router = useRouter()
    const items = ref([])
    const loading = ref(false)

    const normalizeResult = (response) => {
      return response?.data || response || {}
    }

    const load = async () => {
      loading.value = true
      try {
        const response = await regionalAPI.getPendingAppointmentsForAdmin()
        const result = normalizeResult(response)
        if (result.success) {
          items.value = Array.isArray(result.data) ? result.data : []
        } else {
          ElMessage.error(result.errorMsg || result.message || '获取预约失败')
        }
      } catch (error) {
        ElMessage.error('获取预约失败')
      } finally {
        loading.value = false
      }
    }

    const approve = async (row) => {
      try {
        const response = await regionalAPI.approveAppointment(row.id)
        const result = normalizeResult(response)
        if (result.success) {
          ElMessage.success('审批通过成功')
          load()
        } else {
          ElMessage.error(result.errorMsg || result.message || '审批通过失败')
        }
      } catch (error) {
        ElMessage.error('审批通过失败')
      }
    }

    const reject = async (row) => {
      try {
        const response = await regionalAPI.rejectAppointment(row.id)
        const result = normalizeResult(response)
        if (result.success) {
          ElMessage.success('审批拒绝成功')
          load()
        } else {
          ElMessage.error(result.errorMsg || result.message || '审批拒绝失败')
        }
      } catch (error) {
        ElMessage.error('审批拒绝失败')
      }
    }

    const complete = async (row) => {
      try {
        const response = await regionalAPI.completeAppointment(row.id)
        const result = normalizeResult(response)
        if (result.success) {
          ElMessage.success('完成投放成功')
          load()
        } else {
          ElMessage.error(result.errorMsg || result.message || '完成投放失败')
        }
      } catch (error) {
        ElMessage.error('完成投放失败')
      }
    }

    const goBack = () => {
      router.push('/admin-home')
    }

    const formatDateTime = (dateTime) => {
      if (!dateTime) return ''
      return dateTime.replace('T', ' ').substring(0, 19)
    }

    onMounted(() => {
      load()
    })

    return {
      items,
      loading,
      load,
      approve,
      reject,
      complete,
      goBack,
      formatDateTime
    }
  }
}
</script>

<style scoped>
.appointment-admin { padding: 20px; }
.header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 12px; }
.header-title { font-size: 18px; font-weight: bold; }
</style>
