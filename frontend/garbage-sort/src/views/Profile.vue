<template>
  <div class="profile-container">
    <el-page-header content="个人资料" @back="goBack" />
    
    <div class="profile-content">
      <el-row :gutter="20">
        <!-- 左侧个人信息卡片 -->
        <el-col :span="8">
          <el-card class="user-card">
            <div class="user-header">
              <el-avatar :size="100" icon="UserFilled" class="user-avatar" />
              <h2 class="username">{{ userInfo.username }}</h2>
              <el-tag size="small" :type="roleType">{{ roleName }}</el-tag>
            </div>
            
            <div class="user-details">
              <div class="detail-item">
                <el-icon><User /></el-icon>
                <span>用户ID: {{ userInfo.userId }}</span>
              </div>
              <div class="detail-item">
                <el-icon><Timer /></el-icon>
                <span>加入时间: {{ userInfo.joinDate || '2023-01-01' }}</span>
              </div>
            </div>
            
            <div class="user-actions">
              <el-button type="primary" plain block @click="editProfile">编辑资料</el-button>
            </div>
          </el-card>
        </el-col>
        
        <!-- 右侧统计与设置 -->
        <el-col :span="16">
          <el-card class="stats-card" header="我的贡献">
            <el-row :gutter="20">
              <el-col :span="8">
                <div class="stat-item">
                  <div class="stat-value">{{ stats.points || 0 }}</div>
                  <div class="stat-label">环保积分</div>
                </div>
              </el-col>
              <el-col :span="8">
                <div class="stat-item">
                  <div class="stat-value">{{ stats.carbonReduction || 0 }}kg</div>
                  <div class="stat-label">碳减排量</div>
                </div>
              </el-col>
              <el-col :span="8">
                <div class="stat-item">
                  <div class="stat-value">{{ stats.identifications || 0 }}</div>
                  <div class="stat-label">识别次数</div>
                </div>
              </el-col>
            </el-row>
          </el-card>
          
          <el-card class="settings-entry-card" style="margin-top: 20px;">
            <template #header>
              <div class="card-header">
                <span>账户设置</span>
              </div>
            </template>
            <el-menu default-active="1" class="el-menu-vertical-demo">
              <el-menu-item index="1" @click="goToSettings">
                <el-icon><Setting /></el-icon>
                <span>系统设置</span>
              </el-menu-item>
              <el-menu-item index="2" @click="changePassword">
                <el-icon><Key /></el-icon>
                <span>修改密码</span>
              </el-menu-item>
              <el-menu-item index="3" @click="logout" style="color: #F56C6C;">
                <el-icon><SwitchButton /></el-icon>
                <span>退出登录</span>
              </el-menu-item>
            </el-menu>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Timer, Setting, Key, SwitchButton, UserFilled } from '@element-plus/icons-vue'
import { userAPI } from '@/api/garbage'

export default {
  name: 'Profile',
  components: { User, Timer, Setting, Key, SwitchButton, UserFilled },
  setup() {
    const router = useRouter()
    
    const userInfo = ref({
      username: localStorage.getItem('username') || '用户',
      userId: localStorage.getItem('userId') || 'Unknown',
      role: localStorage.getItem('role') || 'USER',
      joinDate: '2023-05-20' // 模拟数据
    })
    
    const stats = ref({
      points: 0,
      carbonReduction: 0,
      identifications: 0
    })
    
    const roleType = computed(() => {
      return userInfo.value.role === 'ADMIN' ? 'danger' : 'success'
    })
    
    const roleName = computed(() => {
      const roles = {
        'USER': '普通用户',
        'COMMUNITY_ADMIN': '社区管理员',
        'SUPER_ADMIN': '超级管理员'
      }
      return roles[userInfo.value.role] || '未知角色'
    })
    
    const goBack = () => {
      router.back()
    }
    
    const goToSettings = () => {
      router.push('/settings')
    }
    
    const editProfile = () => {
      ElMessage.info('编辑功能开发中...')
    }
    
    const changePassword = () => {
      ElMessage.info('修改密码功能开发中...')
    }
    
    const logout = () => {
      localStorage.removeItem('isLoggedIn')
      localStorage.removeItem('username')
      localStorage.removeItem('userId')
      localStorage.removeItem('role')
      router.push('/login')
      ElMessage.success('已退出登录')
    }
    
    const loadStats = async () => {
      // 这里可以调用API获取真实数据
      // const res = await userAPI.getStats()
      // stats.value = res.data
      
      // 模拟数据
      stats.value = {
        points: 1250,
        carbonReduction: 45.2,
        identifications: 128
      }
    }
    
    onMounted(() => {
      loadStats()
    })
    
    return {
      userInfo,
      stats,
      roleType,
      roleName,
      goBack,
      goToSettings,
      editProfile,
      changePassword,
      logout
    }
  }
}
</script>

<style scoped>
.profile-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.profile-content {
  margin-top: 20px;
}

.user-card {
  text-align: center;
}

.user-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-bottom: 20px;
  border-bottom: 1px solid #EBEEF5;
}

.user-avatar {
  margin-bottom: 15px;
  background-color: #409EFF;
}

.username {
  margin: 10px 0;
  font-size: 20px;
  color: #303133;
}

.user-details {
  padding: 20px 0;
  text-align: left;
}

.detail-item {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  color: #606266;
  font-size: 14px;
}

.detail-item .el-icon {
  margin-right: 10px;
  font-size: 16px;
}

.stat-item {
  text-align: center;
  padding: 10px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.card-header {
  font-weight: bold;
}
</style>
