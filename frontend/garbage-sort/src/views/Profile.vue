<template>
  <div class="profile-page">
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
              <el-icon><User /></el-icon>
            </div>
            <div class="title-text">
              <h1 class="page-title">个人中心</h1>
              <p class="page-subtitle">绿色生活，从每一个细节开始</p>
            </div>
          </div>
          <div class="header-action">
            <el-button class="edit-btn" @click="editProfile">
              <el-icon><Edit /></el-icon>
              编辑资料
            </el-button>
          </div>
        </div>
      </div>

      <div class="profile-content">
        <el-row :gutter="24">
          <el-col :span="8">
            <div class="profile-card user-card">
              <div class="card-decoration"></div>
              <div class="user-header">
                <div class="avatar-wrapper">
                  <el-avatar :size="100" class="user-avatar">
                    <el-icon :size="50"><User /></el-icon>
                  </el-avatar>
                  <div class="avatar-badge">🌿</div>
                </div>
                <h2 class="username">{{ userInfo.username }}</h2>
                <el-tag class="role-tag" :class="userInfo.role.toLowerCase()">
                  {{ roleName }}
                </el-tag>
              </div>
              
              <div class="user-details">
                <div class="detail-row">
                  <div class="detail-icon">
                    <el-icon><Ticket /></el-icon>
                  </div>
                  <div class="detail-content">
                    <span class="detail-label">用户ID</span>
                    <span class="detail-value">{{ userInfo.userId }}</span>
                  </div>
                </div>
                <div class="detail-row">
                  <div class="detail-icon">
                    <el-icon><Calendar /></el-icon>
                  </div>
                  <div class="detail-content">
                    <span class="detail-label">加入时间</span>
                    <span class="detail-value">{{ userInfo.joinDate }}</span>
                  </div>
                </div>
                <div class="detail-row">
                  <div class="detail-icon">
                    <el-icon><Medal /></el-icon>
                  </div>
                  <div class="detail-content">
                    <span class="detail-label">环保等级</span>
                    <span class="detail-value">🌱 环保达人</span>
                  </div>
                </div>
              </div>
              
              <div class="user-footer">
                <div class="eco-badge">
                  <span class="badge-icon">🌍</span>
                  <span class="badge-text">低碳生活倡导者</span>
                </div>
              </div>
            </div>
          </el-col>
          
          <el-col :span="16">
            <div class="stats-section">
              <div class="section-title">
                <el-icon><DataAnalysis /></el-icon>
                <span>环保贡献</span>
              </div>
              <el-row :gutter="16">
                <el-col :span="8">
                  <div class="stat-card points-card">
                    <div class="stat-icon">⭐</div>
                    <div class="stat-info">
                      <span class="stat-value">{{ stats.points }}</span>
                      <span class="stat-label">环保积分</span>
                    </div>
                    <div class="stat-trend">
                      <el-icon><TrendCharts /></el-icon>
                      <span>持续增长中</span>
                    </div>
                  </div>
                </el-col>
                <el-col :span="8">
                  <div class="stat-card carbon-card">
                    <div class="stat-icon">🌱</div>
                    <div class="stat-info">
                      <span class="stat-value">{{ stats.carbonReduction }}</span>
                      <span class="stat-label">碳减排(kg)</span>
                    </div>
                    <div class="stat-trend">
                      <el-icon><TrendCharts /></el-icon>
                      <span>相当于{{ (stats.carbonReduction / 21).toFixed(1) }}棵树</span>
                    </div>
                  </div>
                </el-col>
                <el-col :span="8">
                  <div class="stat-card ident-card">
                    <div class="stat-icon">🔍</div>
                    <div class="stat-info">
                      <span class="stat-value">{{ stats.identifications }}</span>
                      <span class="stat-label">识别次数</span>
                    </div>
                    <div class="stat-trend">
                      <el-icon><TrendCharts /></el-icon>
                      <span>今日识别 {{ todayCount }} 次</span>
                    </div>
                  </div>
                </el-col>
              </el-row>
            </div>

            <div class="settings-section">
              <div class="section-title">
                <el-icon><Setting /></el-icon>
                <span>账户设置</span>
              </div>
              <div class="settings-card">
                <div class="setting-item" @click="goToSettings">
                  <div class="setting-left">
                    <div class="setting-icon">
                      <el-icon><Tools /></el-icon>
                    </div>
                    <div class="setting-text">
                      <span class="setting-title">系统设置</span>
                      <span class="setting-desc">通知、主题、隐私</span>
                    </div>
                  </div>
                  <el-icon class="setting-arrow"><ArrowRight /></el-icon>
                </div>
                
                <div class="setting-item" @click="changePassword">
                  <div class="setting-left">
                    <div class="setting-icon">
                      <el-icon><Lock /></el-icon>
                    </div>
                    <div class="setting-text">
                      <span class="setting-title">修改密码</span>
                      <span class="setting-desc">保障账户安全</span>
                    </div>
                  </div>
                  <el-icon class="setting-arrow"><ArrowRight /></el-icon>
                </div>
                
                <div class="setting-item logout-item" @click="logout">
                  <div class="setting-left">
                    <div class="setting-icon logout-icon">
                      <el-icon><SwitchButton /></el-icon>
                    </div>
                    <div class="setting-text">
                      <span class="setting-title">退出登录</span>
                      <span class="setting-desc">下次再见</span>
                    </div>
                  </div>
                  <el-icon class="setting-arrow"><ArrowRight /></el-icon>
                </div>
              </div>
            </div>

            <div class="eco-tips">
              <div class="tip-header">
                <span class="tip-icon">💡</span>
                <span class="tip-title">今日环保小贴士</span>
              </div>
              <p class="tip-content">{{ dailyTip }}</p>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  User, 
  ArrowLeft, 
  Edit, 
  Ticket, 
  Calendar, 
  Medal,
  DataAnalysis,
  TrendCharts,
  Setting,
  Tools,
  Lock,
  SwitchButton,
  ArrowRight
} from '@element-plus/icons-vue'

export default {
  name: 'Profile',
  components: { 
    User, 
    ArrowLeft, 
    Edit, 
    Ticket, 
    Calendar, 
    Medal,
    DataAnalysis,
    TrendCharts,
    Setting,
    Tools,
    Lock,
    SwitchButton,
    ArrowRight
  },
  setup() {
    const router = useRouter()
    
    const userInfo = ref({
      username: localStorage.getItem('username') || '环保小达人',
      userId: localStorage.getItem('userId') || 'Unknown',
      role: localStorage.getItem('role') || 'USER',
      joinDate: '2024-01-15'
    })
    
    const stats = ref({
      points: 1250,
      carbonReduction: 45.2,
      identifications: 128
    })

    const todayCount = computed(() => {
      return Math.floor(Math.random() * 5) + 1
    })

    const dailyTips = [
      '分类投放垃圾可减少30%的处理成本，让资源得到更好利用',
      '1公斤废纸可再生0.8公斤纸张，节约木材',
      '厨余垃圾堆肥后可以作为有机肥料使用',
      '有害垃圾随意丢弃会污染土壤和水源，请妥善处理',
      '可回收垃圾再利用可减少80%的空气污染',
      '垃圾分类能让回收效率提升50%以上'
    ]

    const dailyTip = computed(() => {
      const dayOfYear = Math.floor((new Date() - new Date(new Date().getFullYear(), 0, 0)) / 86400000)
      return dailyTips[dayOfYear % dailyTips.length]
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
    
    const logout = async () => {
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        localStorage.removeItem('isLoggedIn')
        localStorage.removeItem('username')
        localStorage.removeItem('userId')
        localStorage.removeItem('role')
        router.push('/login')
        ElMessage.success('已退出登录')
      } catch {}
    }
    
    const loadStats = async () => {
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
      todayCount,
      dailyTip,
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
@import url('https://fonts.googleapis.com/css2?family=ZCOOL+XiaoWei&family=Noto+Sans+SC:wght@300;400;500;700&display=swap');

.profile-page {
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
  max-width: 1200px;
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

.edit-btn {
  background: linear-gradient(135deg, #81c784 0%, #4caf50 100%);
  border: none;
  color: #fff;
  border-radius: 12px;
  padding: 12px 20px;
}

.edit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(76, 175, 80, 0.4);
}

.profile-content {
  position: relative;
  z-index: 1;
}

.profile-card {
  background: #ffffff;
  border-radius: 20px;
  padding: 30px;
  box-shadow: 0 4px 20px rgba(76, 175, 80, 0.08);
  position: relative;
  overflow: hidden;
}

.card-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 6px;
  background: linear-gradient(90deg, #81c784, #4caf50, #66bb6a, #81c784);
  background-size: 200% 100%;
  animation: gradientMove 3s linear infinite;
}

@keyframes gradientMove {
  0% { background-position: 0% 50%; }
  100% { background-position: 200% 50%; }
}

.user-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-bottom: 24px;
  border-bottom: 2px solid #f1f8e9;
  margin-bottom: 24px;
}

.avatar-wrapper {
  position: relative;
  margin-bottom: 16px;
}

.user-avatar {
  background: linear-gradient(135deg, #81c784 0%, #4caf50 100%);
  border: 4px solid #e8f5e9;
}

.avatar-badge {
  position: absolute;
  bottom: 0;
  right: 0;
  font-size: 24px;
  background: #fff;
  border-radius: 50%;
  padding: 4px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.username {
  font-size: 22px;
  font-weight: 700;
  color: #2e7d32;
  margin: 0 0 10px 0;
}

.role-tag {
  border: none;
  font-weight: 500;
}

.role-tag.user { background: #e8f5e9; color: #4caf50; }
.role-tag.community_admin { background: #fff3e0; color: #ff9800; }
.role-tag.super_admin { background: #fce4ec; color: #e91e63; }

.user-details {
  padding: 10px 0;
}

.detail-row {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 0;
  border-bottom: 1px dashed #e8f5e9;
}

.detail-row:last-child {
  border-bottom: none;
}

.detail-icon {
  width: 40px;
  height: 40px;
  background: #f1f8e9;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #4caf50;
  font-size: 18px;
}

.detail-content {
  display: flex;
  flex-direction: column;
}

.detail-label {
  font-size: 12px;
  color: #999;
}

.detail-value {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.user-footer {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 2px solid #f1f8e9;
}

.eco-badge {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
  padding: 12px 20px;
  border-radius: 30px;
}

.badge-icon {
  font-size: 20px;
}

.badge-text {
  color: #2e7d32;
  font-weight: 500;
  font-size: 14px;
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

.stat-card {
  background: #ffffff;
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

.stat-icon {
  font-size: 28px;
  margin-bottom: 12px;
}

.stat-info {
  display: flex;
  flex-direction: column;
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

.stat-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 12px;
  font-size: 11px;
  color: #999;
  padding-top: 12px;
  border-top: 1px dashed #e8f5e9;
}

.points-card { border-left: 4px solid #ffa726; }
.carbon-card { border-left: 4px solid #66bb6a; }
.ident-card { border-left: 4px solid #42a5f5; }

.settings-section {
  margin-bottom: 24px;
}

.settings-card {
  background: #ffffff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(76, 175, 80, 0.08);
}

.setting-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  border-bottom: 1px solid #f5f5f5;
}

.setting-item:last-child {
  border-bottom: none;
}

.setting-item:hover {
  background: #f1f8e9;
}

.setting-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.setting-icon {
  width: 44px;
  height: 44px;
  background: #e8f5e9;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #4caf50;
  font-size: 20px;
}

.logout-icon {
  background: #ffebee;
  color: #ef5350;
}

.setting-text {
  display: flex;
  flex-direction: column;
}

.setting-title {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.setting-desc {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
}

.setting-arrow {
  color: #ccc;
  font-size: 18px;
}

.eco-tips {
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
  border-radius: 16px;
  padding: 20px;
  border: 1px solid #a5d6a7;
}

.tip-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.tip-icon {
  font-size: 24px;
}

.tip-title {
  font-size: 15px;
  font-weight: 600;
  color: #2e7d32;
}

.tip-content {
  font-size: 14px;
  color: #558b2f;
  line-height: 1.8;
  margin: 0;
  padding-left: 34px;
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
  
  .profile-content .el-col {
    margin-bottom: 20px;
  }
}
</style>
