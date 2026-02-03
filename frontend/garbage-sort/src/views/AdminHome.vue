<template>
  <div class="admin-home">
    <div class="header">
      <div class="title-row">
        <div class="actions">
          <el-button type="danger" plain @click="logout">退出登录</el-button>
        </div>
      </div>
    </div>
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="feature-card" @click="goToCommunity">
          <div class="card-content">
            <div class="icon">
              <el-icon :size="48" color="#409EFF"><DataAnalysis /></el-icon>
            </div>
            <h3>社区环保统计</h3>
            <p>进入社区环保统计与排行榜</p>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="feature-card" @click="goToUpcycleAdmin">
          <div class="card-content">
            <div class="icon">
              <el-icon :size="48" color="#67C23A"><Tickets /></el-icon>
            </div>
            <h3>再生工坊审核</h3>
            <p>审核居民创建的再利用草稿</p>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="feature-card" @click="goToAppointmentAdmin">
          <div class="card-content">
            <div class="icon">
              <el-icon :size="48" color="#F56C6C"><Calendar /></el-icon>
            </div>
            <h3>预约管理</h3>
            <p>审核与完成居民投放预约</p>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="feature-card" @click="goToGovDashboard">
          <div class="card-content">
            <div class="icon">
              <el-icon :size="48" color="#38BDF8"><DataAnalysis /></el-icon>
            </div>
            <h3>城市数据驾驶舱</h3>
            <p>查看各区回收趋势与分类统计</p>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { useRouter } from 'vue-router'
import { DataAnalysis, Tickets, Calendar } from '@element-plus/icons-vue'
import { userAPI } from '@/api/garbage'
export default {
  name: 'AdminHome',
  components: { DataAnalysis, Tickets, Calendar },
  setup() {
    const router = useRouter()
    const goToCommunity = () => router.push('/community')
    const goToUpcycleAdmin = () => router.push('/admin/upcycle')
    const goToAppointmentAdmin = () => router.push('/admin/appointments')
    const goToGovDashboard = () => router.push('/gov-dashboard')
    const logout = async () => {
      try { await userAPI.logout() } catch(e) {}
      localStorage.removeItem('isLoggedIn')
      localStorage.removeItem('username')
      localStorage.removeItem('userId')
      localStorage.removeItem('role')
      localStorage.removeItem('communityId')
      router.push('/login')
    }
    return { goToCommunity, goToUpcycleAdmin, goToAppointmentAdmin, goToGovDashboard, logout }
  }
}
</script>

<style scoped>
.admin-home { padding: 20px; background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%); min-height: 100vh; }
.header { text-align: center; margin-bottom: 20px; }
.title-row { display: flex; justify-content: space-between; align-items: center; }
.titles { text-align: left; }
.header-title { font-size: 20px; font-weight: bold; }
.actions { display: flex; align-items: center; }
.feature-card { margin-bottom: 20px; border-radius: 12px; cursor: pointer; transition: all 0.3s ease; }
.feature-card:hover { transform: translateY(-5px); box-shadow: 0 8px 24px rgba(0,0,0,0.12); }
.card-content { text-align: center; padding: 20px 0; }
.icon { margin-bottom: 15px; }
</style>
