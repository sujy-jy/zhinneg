<template>
  <div class="admin-container">
    <!-- 侧边栏导航 -->
    <div class="sidebar">
      <div class="logo-area">
        <span class="logo-emoji">🌿</span>
        <h2 class="app-title">绿意社区管理</h2>
      </div>
      
      <div class="nav-menu">
        <div 
          v-for="item in menuList"
          :key="item.key"
          class="nav-item" 
          :class="{ active: activeTab === item.key }"
          @click="handleMenuClick(item.key)"
        >
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </div>
      </div>
      
      <div class="user-profile">
        <el-avatar :size="40" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
        <div class="user-info">
          <span class="username">管理员</span>
          <span class="role">社区负责人</span>
        </div>
        <el-button link type="danger" @click="logout">
          <el-icon><SwitchButton /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="main-content">
      <!-- 顶部栏 -->
      <div class="top-bar">
        <div class="breadcrumb">
          <span class="current-page">{{ getPageTitle }}</span>
        </div>
        <div class="actions">
          <el-tooltip content="消息通知" placement="bottom">
            <el-button circle plain @click="handleNotification">
              <el-icon><Bell /></el-icon>
            </el-button>
          </el-tooltip>
          <el-tooltip content="系统设置" placement="bottom">
            <el-button circle plain @click="handleSettings">
              <el-icon><Setting /></el-icon>
            </el-button>
          </el-tooltip>
        </div>
      </div>

      <!-- 内容滚动区 -->
      <div class="content-scroll">
        
        <!-- 仪表盘视图 -->
        <div v-if="activeTab === 'dashboard'" class="dashboard-view animate__animated animate__fadeIn">
          <div class="welcome-banner">
            <div class="text">
              <h2>欢迎回来，管理员！</h2>
              <p>{{ settings.welcomeMsg || '今天也是充满绿色活力的一天，来管理一下社区活动吧。' }}</p>
            </div>
            <img src="https://cdn-icons-png.flaticon.com/512/2964/2964514.png" class="banner-img" alt="eco" />
          </div>

          <!-- 数据统计卡片 -->
          <div class="stats-grid">
            <div class="stat-card green">
              <div class="icon-wrapper">
                <el-icon><Flag /></el-icon>
              </div>
              <div class="stat-info">
                <span class="label">活动总数</span>
                <span class="value">{{ stats.activityCount }}</span>
              </div>
            </div>
            <div class="stat-card blue">
              <div class="icon-wrapper">
                <el-icon><DataBoard /></el-icon>
              </div>
              <div class="stat-info">
                <span class="label">公告总数</span>
                <span class="value">{{ stats.announcementCount }}</span>
              </div>
            </div>
            <div class="stat-card orange">
              <div class="icon-wrapper">
                <el-icon><User /></el-icon>
              </div>
              <div class="stat-info">
                <span class="label">参与人数</span>
                <span class="value">{{ stats.totalParticipants }}</span>
              </div>
            </div>
          </div>

          <!-- 快捷操作 -->
          <h3 class="section-title">快捷操作</h3>
          <div class="quick-actions">
            <div class="action-card" @click="handleQuickAction('activity')">
              <div class="action-icon">
                <el-icon><Plus /></el-icon>
              </div>
              <span>发布新活动</span>
              <p>创建环保主题活动，邀请居民参与</p>
            </div>
            <div class="action-card" @click="handleQuickAction('announcement')">
              <div class="action-icon">
                <el-icon><Notification /></el-icon>
              </div>
              <span>发布公告</span>
              <p>传达社区重要通知与新闻</p>
            </div>
            <div class="action-card" @click="handleQuickAction('upcycle')">
              <div class="action-icon">
                <el-icon><Finished /></el-icon>
              </div>
              <span>再生工坊审核</span>
              <p>审核居民提交的再生方案草稿</p>
            </div>
          </div>
        </div>

        <!-- 运营管理视图 -->
        <div v-if="activeTab === 'operation'" class="operation-view animate__animated animate__fadeIn">
          <el-card class="operation-card" shadow="never">
            <el-tabs v-model="operationActiveTab" class="custom-tabs">
              <!-- 活动管理 -->
              <el-tab-pane label="活动管理" name="activity">
                <div class="table-header">
                  <h3>活动列表</h3>
                  <el-button type="primary" class="add-btn" @click="openActivityDialog">
                    <el-icon><Plus /></el-icon> 新增活动
                  </el-button>
                </div>
                
                <el-table :data="activities" style="width: 100%" stripe :header-cell-style="{ background: '#f0f9f4', color: '#2c3e50' }">
                  <el-table-column prop="title" label="活动主题" min-width="150" />
                  <el-table-column prop="date" label="时间" width="180">
                    <template #default="scope">
                      <el-tag type="success" effect="plain">{{ formatDate(scope.row.startTime) }}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="location" label="地点" width="150" />
                  <el-table-column prop="rewardPoints" label="环保币奖励" width="120">
                    <template #default="scope">
                      <span class="coin-text">+{{ scope.row.rewardPoints }} 环保币</span>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="200" fixed="right">
                    <template #default="scope">
                      <el-button size="small" type="primary" plain @click="editActivity(scope.row)">编辑</el-button>
                      <el-button size="small" type="danger" plain @click="deleteActivity(scope.row.id)">删除</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </el-tab-pane>

              <!-- 公告管理 -->
              <el-tab-pane label="公告管理" name="announcement">
                <div class="table-header">
                  <h3>公告列表</h3>
                  <el-button type="primary" class="add-btn" @click="openAnnouncementDialog">
                    <el-icon><Plus /></el-icon> 发布公告
                  </el-button>
                </div>

                <el-table :data="announcements" style="width: 100%" stripe :header-cell-style="{ background: '#f0f9f4', color: '#2c3e50' }">
                  <el-table-column prop="title" label="标题" min-width="200" />
                  <el-table-column prop="content" label="内容摘要" min-width="300" show-overflow-tooltip />
                  <el-table-column prop="createTime" label="发布时间" width="180">
                    <template #default="scope">
                      {{ formatDate(scope.row.createTime) }}
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="120" fixed="right">
                    <template #default="scope">
                      <el-button size="small" type="danger" plain @click="deleteAnnouncement(scope.row.id)">删除</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </el-tab-pane>
            </el-tabs>
          </el-card>
        </div>

        <!-- 活动审核视图 -->
        <div v-if="activeTab === 'audit'" class="audit-view animate__animated animate__fadeIn">
          <el-card class="audit-card" shadow="never">
            <el-tabs v-model="auditActiveTab" class="custom-tabs">
              <!-- 活动打卡审核 -->
              <el-tab-pane label="活动打卡审核" name="activity-checkin">
                <div class="table-header">
                  <h3>活动打卡审核</h3>
                  <el-tag type="info">待审核: {{ pendingCheckInsCount }}</el-tag>
                </div>
                
                <el-table :data="checkIns" style="width: 100%" stripe :header-cell-style="{ background: '#f0f9f4', color: '#2c3e50' }">
                  <el-table-column prop="activityTitle" label="活动名称" min-width="150" />
                  <el-table-column prop="userName" label="参与用户" width="120" />
                  <el-table-column prop="checkInTime" label="打卡时间" width="180">
                    <template #default="scope">
                      {{ formatDate(scope.row.checkInTime) }}
                    </template>
                  </el-table-column>
                  <el-table-column prop="imageUrl" label="打卡凭证" width="120">
                    <template #default="scope">
                      <el-image 
                        v-if="scope.row.imageUrl"
                        style="width: 50px; height: 50px; border-radius: 4px;"
                        :src="scope.row.imageUrl" 
                        :preview-src-list="[scope.row.imageUrl]"
                        fit="cover"
                      />
                      <span v-else class="no-img">无图片</span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="status" label="状态" width="100">
                    <template #default="scope">
                      <el-tag :type="getStatusType(scope.row.status)">
                        {{ getStatusText(scope.row.status) }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="180" fixed="right">
                    <template #default="scope">
                      <div v-if="scope.row.status === 0">
                        <el-button size="small" type="success" @click="auditCheckIn(scope.row.id, 1)">通过</el-button>
                        <el-button size="small" type="danger" @click="auditCheckIn(scope.row.id, 2)">驳回</el-button>
                      </div>
                      <span v-else class="audited-text">已审核</span>
                    </template>
                  </el-table-column>
                </el-table>
              </el-tab-pane>
            </el-tabs>
          </el-card>
        </div>
        
        <!-- 人员审核与管理 -->
        <div v-if="activeTab === 'person-audit'" class="person-audit-view animate__animated animate__fadeIn">
          <PersonAuditManage />
        </div>

        <!-- 投放点管理 -->
        <div v-if="activeTab === 'disposal-points'" class="disposal-points-view animate__animated animate__fadeIn">
          <CommunityDisposalPoints />
        </div>

        <!-- 区域政策 -->
        <div v-if="activeTab === 'region-policy'" class="region-policy-view animate__animated animate__fadeIn">
          <AdminRegionPolicy />
        </div>

        <!-- 预约管理 -->
        <div v-if="activeTab === 'appointments'" class="appointments-view animate__animated animate__fadeIn">
          <CommunityAppointments />
        </div>

      </div>
    </div>

    <!-- 活动表单对话框 -->
    <el-dialog v-model="activityDialogVisible" :title="isEditActivity ? '编辑环保活动' : '创建环保活动'" width="500px" custom-class="custom-dialog">
      <el-form :model="activityForm" label-width="100px">
        <el-form-item label="活动主题">
          <el-input v-model="activityForm.title" placeholder="例如：社区垃圾分类宣讲" />
        </el-form-item>
        <el-form-item label="活动描述">
          <el-input type="textarea" v-model="activityForm.description" :rows="3" />
        </el-form-item>
        <el-form-item label="活动时间">
          <el-date-picker v-model="activityForm.startTime" type="datetime" placeholder="选择开始时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="activityForm.endTime" type="datetime" placeholder="选择结束时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="活动地点">
          <el-input v-model="activityForm.location" />
        </el-form-item>
        <el-form-item label="环保币奖励">
          <el-input-number v-model="activityForm.rewardPoints" :min="0" :step="5" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="activityDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveActivity">确认发布</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 公告表单对话框 -->
    <el-dialog v-model="announcementDialogVisible" title="发布社区公告" width="500px" custom-class="custom-dialog">
      <el-form :model="announcementForm" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="announcementForm.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input type="textarea" v-model="announcementForm.content" :rows="5" placeholder="请输入公告详细内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="announcementDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveAnnouncement">立即发布</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 系统设置对话框 -->
    <el-dialog v-model="settingsDialogVisible" title="系统设置" width="500px" custom-class="custom-dialog">
      <el-form :model="settings" label-width="120px" v-loading="settingsLoading">
        <el-form-item label="社区ID">
           <span>{{ communityId }}</span>
        </el-form-item>
        <el-form-item label="欢迎语">
           <el-input v-model="settings.welcomeMsg" type="textarea" placeholder="设置首页欢迎语" />
        </el-form-item>
        <el-form-item label="自动审核">
           <el-switch v-model="settings.autoAudit" active-text="开启" inactive-text="关闭" />
           <div class="form-tip">开启后，符合条件的入住申请将自动通过</div>
        </el-form-item>
        <el-form-item label="门禁控制">
           <el-switch v-model="settings.enableAccessControl" active-text="启用" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="settingsDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveSettings">保存配置</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { 
  Odometer, Operation, Finished, SwitchButton, 
  Flag, DataBoard, User, Plus, Notification, 
  Bell, Setting, MapLocation, Calendar, Document, Trophy
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request, { communitySettingsAPI } from '@/api/garbage'
import PersonAuditManage from '@/views/PersonAuditManage.vue'
import CommunityDisposalPoints from '@/views/CommunityDisposalPoints.vue'
import CommunityAppointments from '@/views/CommunityAppointments.vue'
import AdminRegionPolicy from '@/views/AdminRegionPolicy.vue'

const unwrapResponseData = (payload) => {
  if (!payload || typeof payload !== 'object') return payload
  if (Array.isArray(payload)) return payload
  if ('content' in payload || 'totalElements' in payload) return payload
  if ('records' in payload) return payload
  if ('data' in payload) return payload.data
  return payload
}

const normalizeList = (payload) => {
  const data = unwrapResponseData(payload)
  if (Array.isArray(data)) return data
  if (data && Array.isArray(data.content)) return data.content
  if (data && Array.isArray(data.records)) return data.records
  return []
}

const normalizePage = (payload) => {
  const data = unwrapResponseData(payload)
  if (Array.isArray(data)) return { content: data, totalElements: data.length }
  if (data && Array.isArray(data.content)) {
    const totalElements = Number(data.totalElements ?? data.total ?? data.content.length) || 0
    return { content: data.content, totalElements }
  }
  if (data && Array.isArray(data.records)) {
    const totalElements = Number(data.total ?? data.totalElements ?? data.records.length) || 0
    return { content: data.records, totalElements }
  }
  return { content: [], totalElements: 0 }
}

export default {
  name: 'AdminHome',
  components: {
    Odometer, Operation, Finished, SwitchButton,
    Flag, DataBoard, User, Plus, Notification,
    Bell, Setting, MapLocation, Calendar, Document, Trophy,
    PersonAuditManage, CommunityDisposalPoints, CommunityAppointments,
    AdminRegionPolicy
  },
  data() {
    return {
      activeTab: 'dashboard',
      operationActiveTab: 'activity',
      auditActiveTab: 'activity-checkin',
      communityId: null,
      
      menuList: [
        { key: 'dashboard', label: '控制台', icon: 'Odometer' },
        { key: 'operation', label: '运营管理', icon: 'Operation' },
        { key: 'audit', label: '活动审核', icon: 'Finished' },
        { key: 'upcycle', label: '再生工坊审核', icon: 'Finished' },
        { key: 'person-audit', label: '人员审核和管理', icon: 'User' },
        { key: 'disposal-points', label: '投放点管理', icon: 'MapLocation' },
        { key: 'region-policy', label: '区域政策', icon: 'Document' },
        { key: 'appointments', label: '预约管理', icon: 'Calendar' },
        { key: 'challenges', label: '挑战赛管理', icon: 'Trophy' }
      ],

      // 数据统计
      stats: {
        activityCount: 0,
        announcementCount: 0,
        totalParticipants: 0,
        pendingMembersCount: 0
      },
      
      // 列表数据
      activities: [],
      announcements: [],
      checkIns: [],
      
      // 表单控制
      activityDialogVisible: false,
      announcementDialogVisible: false,
      settingsDialogVisible: false,
      isEditActivity: false,
      
      // 表单数据
      activityForm: {
        id: null,
        title: '',
        description: '',
        startTime: '',
        endTime: '',
        location: '',
        rewardPoints: 10
      },
      announcementForm: {
        title: '',
        content: ''
      },
      
      // 系统设置
      settings: {
          welcomeMsg: '',
          autoAudit: false,
          enableAccessControl: true
      },
      settingsLoading: false
    }
  },
  computed: {
    getPageTitle() {
      const item = this.menuList.find(m => m.key === this.activeTab)
      return item ? item.label : '管理后台'
    },
    pendingCheckInsCount() {
      return this.checkIns.filter(item => item.status === 0).length
    }
  },
  mounted() {
    this.communityId = localStorage.getItem('communityId')
    if (!this.communityId) {
      ElMessage.error('无法获取社区信息，请重新登录')
      // this.$router.push('/login')
      return
    }
    
    // Check URL query for tab
    if (this.$route.query.tab && this.menuList.some(m => m.key === this.$route.query.tab)) {
        this.activeTab = this.$route.query.tab
    }
    
    this.fetchData()
    this.fetchSettings()
  },
  watch: {
      activeTab(val) {
          this.$router.replace({ query: { ...this.$route.query, tab: val } })
      }
  },
  methods: {
    handleMenuClick(key) {
        if (key === 'upcycle') {
          this.$router.push('/admin/upcycle')
          return
        }
        if (key === 'challenges') {
          this.$router.push('/admin/challenges')
          return
        }
        this.activeTab = key
    },
    // 格式化日期
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    },
    
    // 状态显示
    getStatusType(status) {
      const map = { 0: 'warning', 1: 'success', 2: 'danger' }
      return map[status] || 'info'
    },
    getStatusText(status) {
      const map = { 0: '待审核', 1: '已通过', 2: '已驳回' }
      return map[status] || '未知'
    },
    
    // 获取所有数据
    async fetchData() {
      if (!this.communityId) return
      try {
        const [acts, anns, checks] = await Promise.all([
          request.get('/community/admin/activities', { params: { communityId: this.communityId } }),
          request.get('/community/admin/announcements', { params: { communityId: this.communityId } }),
          request.get('/community/admin/activity/check-ins', { params: { communityId: this.communityId } })
        ])
        
        const activitiesPage = normalizePage(acts.data)
        const announcementsPage = normalizePage(anns.data)
        const checkInsList = normalizeList(checks.data)

        this.activities = activitiesPage.content
        this.announcements = announcementsPage.content
        this.checkIns = checkInsList
        
        // 更新统计数据
        this.stats.activityCount = activitiesPage.totalElements || this.activities.length
        this.stats.announcementCount = announcementsPage.totalElements || this.announcements.length
        // 简单模拟参与人数统计，实际可能需要后端聚合
        this.stats.totalParticipants = this.checkIns.length
        
      } catch (error) {
        console.error('获取数据失败', error)
        // 不显示错误消息，避免频繁提示
      }
    },
    
    async fetchSettings() {
        this.settingsLoading = true
        try {
            const res = await communitySettingsAPI.getSettings(this.communityId)
            if (res.data) {
                // Merge default with fetched
                this.settings = { ...this.settings, ...res.data }
                // Handle types (string to boolean)
                if (typeof this.settings.autoAudit === 'string') this.settings.autoAudit = this.settings.autoAudit === 'true'
                if (typeof this.settings.enableAccessControl === 'string') this.settings.enableAccessControl = this.settings.enableAccessControl === 'true'
            }
        } catch (error) {
            console.error('获取设置失败', error)
            // 不显示错误消息，使用默认设置
        } finally {
            this.settingsLoading = false
        }
    },
    
    // 快捷操作跳转
    handleQuickAction(type) {
      if (type === 'upcycle') {
        this.$router.push('/admin/upcycle')
        return
      }
      this.activeTab = 'operation'
      this.operationActiveTab = type
      if (type === 'activity') {
        this.openActivityDialog()
      } else {
        this.openAnnouncementDialog()
      }
    },
    
    // 活动相关方法
    openActivityDialog() {
      this.isEditActivity = false
      this.activityForm = {
        id: null,
        title: '',
        description: '',
        startTime: '',
        endTime: '',
        location: '',
        rewardPoints: 10
      }
      this.activityDialogVisible = true
    },
    editActivity(row) {
      this.isEditActivity = true
      this.activityForm = { ...row }
      this.activityDialogVisible = true
    },
    async saveActivity() {
      if (!this.activityForm.title || !this.activityForm.startTime) {
        ElMessage.warning('请完善活动信息')
        return
      }
      this.activityForm.communityId = this.communityId
      try {
        if (this.isEditActivity) {
          await request.put(`/community/admin/activity/${this.activityForm.id}`, this.activityForm)
          ElMessage.success('活动更新成功')
        } else {
          await request.post('/community/admin/activity', this.activityForm)
          ElMessage.success('活动发布成功')
        }
        this.activityDialogVisible = false
        this.fetchData()
      } catch (error) {
        console.error(error)
        ElMessage.error('操作失败')
      }
    },
    async deleteActivity(id) {
      try {
        await ElMessageBox.confirm('确定要删除该活动吗？', '提示', { type: 'warning' })
        await request.delete(`/community/admin/activity/${id}`, {
          params: { communityId: this.communityId }
        })
        ElMessage.success('删除成功')
        this.fetchData()
      } catch (e) {
        // 取消或错误
      }
    },
    
    // 公告相关方法
    openAnnouncementDialog() {
      this.announcementForm = { title: '', content: '' }
      this.announcementDialogVisible = true
    },
    async saveAnnouncement() {
      if (!this.announcementForm.title) {
        ElMessage.warning('请输入标题')
        return
      }
      this.announcementForm.communityId = this.communityId
      try {
        await request.post('/community/admin/announcement', this.announcementForm)
        ElMessage.success('公告发布成功')
        this.announcementDialogVisible = false
        this.fetchData()
      } catch (error) {
        ElMessage.error('发布失败')
      }
    },
    async deleteAnnouncement(id) {
      try {
        await ElMessageBox.confirm('确定删除此公告？', '提示', { type: 'warning' })
        await request.delete(`/community/admin/announcement/${id}`, {
            params: { communityId: this.communityId }
        })
        ElMessage.success('删除成功')
        this.fetchData()
      } catch (e) {}
    },
    
    // 审核相关方法
    async auditCheckIn(id, status) {
      try {
        await request.post('/community/admin/activity/check-in/audit', {
            signupId: id,
            approved: status === 1,
            rejectReason: status === 2 ? '审核不通过' : ''
        })
        ElMessage.success(status === 1 ? '审核通过，已发放奖励' : '已驳回')
        this.fetchData()
      } catch (error) {
        ElMessage.error('审核操作失败')
      }
    },
    
    // 顶部栏功能
    handleNotification() {
      ElMessage.info('暂无新消息')
    },
    handleSettings() {
      this.settingsDialogVisible = true
    },
    
    async saveSettings() {
        this.settingsLoading = true
        try {
            await communitySettingsAPI.saveSettings({
                communityId: this.communityId,
                settings: this.settings
            })
            ElMessage.success('设置保存成功')
            this.settingsDialogVisible = false
        } catch (error) {
            ElMessage.error('保存失败')
        } finally {
            this.settingsLoading = false
        }
    },

    logout() {
      const keys = ['token', 'user', 'isLoggedIn', 'username', 'userId', 'role', 'communityId']
      keys.forEach(key => localStorage.removeItem(key))
      this.$router.push('/login')
      ElMessage.success('已退出登录')
    }
  }
}
</script>

<style scoped>
/* 全局变量定义 - 绿色主题 */
.admin-container {
  display: flex;
  height: 100vh;
  background-color: #f5fbf7; /* 极淡的绿色背景 */
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
  color: #2c3e50;
}

/* 侧边栏样式 */
.sidebar {
  width: 240px;
  background: linear-gradient(180deg, #27ae60 0%, #219150 100%);
  color: white;
  display: flex;
  flex-direction: column;
  box-shadow: 4px 0 10px rgba(0, 0, 0, 0.05);
  z-index: 10;
}

.logo-area {
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 12px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.logo-emoji {
  font-size: 28px;
  line-height: 1;
}

.app-title {
  font-size: 18px;
  font-weight: 600;
  margin: 0;
  letter-spacing: 1px;
}

.nav-menu {
  flex: 1;
  padding: 20px 12px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 20px;
  margin-bottom: 8px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 15px;
}

.nav-item:hover {
  background-color: rgba(255, 255, 255, 0.1);
  transform: translateX(4px);
}

.nav-item.active {
  background-color: white;
  color: #27ae60;
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.user-profile {
  padding: 20px;
  background-color: rgba(0, 0, 0, 0.05);
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.username {
  font-size: 14px;
  font-weight: 600;
}

.role {
  font-size: 12px;
  opacity: 0.8;
}

/* 主内容区样式 */
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.top-bar {
  height: 64px;
  background-color: white;
  padding: 0 32px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.02);
}

.current-page {
  font-size: 18px;
  font-weight: 600;
  color: #2c3e50;
}

.content-scroll {
  flex: 1;
  overflow-y: auto;
  padding: 32px;
}

/* 欢迎 Banner */
.welcome-banner {
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
  border-radius: 16px;
  padding: 32px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
  position: relative;
  overflow: hidden;
}

.welcome-banner .text h2 {
  margin: 0 0 8px 0;
  color: #1b5e20;
}

.welcome-banner .text p {
  margin: 0;
  color: #388e3c;
}

.banner-img {
  height: 120px;
  opacity: 0.9;
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
  margin-bottom: 32px;
}

.stat-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.03);
  transition: transform 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
}

.stat-card .icon-wrapper {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
}

.stat-card.green .icon-wrapper { background: #e8f5e9; color: #4caf50; }
.stat-card.blue .icon-wrapper { background: #e3f2fd; color: #2196f3; }
.stat-card.orange .icon-wrapper { background: #fff3e0; color: #ff9800; }

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-info .label {
  font-size: 14px;
  color: #7f8c8d;
  margin-bottom: 4px;
}

.stat-info .value {
  font-size: 28px;
  font-weight: 700;
  color: #2c3e50;
}

/* 快捷操作 */
.quick-actions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24px;
}

.action-card {
  background: white;
  padding: 24px;
  border-radius: 16px;
  cursor: pointer;
  border: 1px solid transparent;
  transition: all 0.3s ease;
  text-align: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.02);
}

.action-card:hover {
  border-color: #27ae60;
  background-color: #f0f9f4;
  transform: translateY(-2px);
}

.action-icon {
  width: 50px;
  height: 50px;
  background: #27ae60;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  font-size: 24px;
}

.action-card span {
  display: block;
  font-weight: 600;
  font-size: 16px;
  margin-bottom: 8px;
}

.action-card p {
  margin: 0;
  font-size: 13px;
  color: #95a5a6;
}

/* 表格与Tabs */
.operation-card, .audit-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.04);
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.table-header h3 {
  margin: 0;
  color: #2c3e50;
  font-size: 18px;
}

.add-btn {
  background-color: #27ae60;
  border-color: #27ae60;
}

.add-btn:hover {
  background-color: #219150;
  border-color: #219150;
}

.coin-text {
  color: #f39c12;
  font-weight: 600;
}

.no-img {
  color: #bdc3c7;
  font-size: 12px;
}

.audited-text {
  color: #95a5a6;
  font-size: 13px;
}

.form-tip {
    font-size: 12px;
    color: #999;
    margin-top: 4px;
}

/* 动画 */
.animate__animated {
  animation-duration: 0.5s;
}

.animate__fadeIn {
  animation-name: fadeIn;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

/* 滚动条美化 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-thumb {
  background: #cbd5e0;
  border-radius: 4px;
}

::-webkit-scrollbar-track {
  background: transparent;
}
</style>
