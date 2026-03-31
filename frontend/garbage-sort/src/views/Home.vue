<template>
  <div class="green-source-home">
    <!-- 顶部导航栏 -->
    <header class="gs-header">
      <div class="gs-container">
        <div class="brand">
          <div class="logo-icon">
            <el-icon :size="32" color="#4CAF50"><Promotion /></el-icon>
          </div>
          <h1 class="brand-name">绿源智分</h1>
        </div>
        <div class="user-actions">
          <template v-if="isLoggedIn">
            <el-dropdown trigger="click" @command="handleCommand">
              <div class="user-profile">
                <el-avatar :size="36" icon="UserFilled" class="user-avatar" />
                <span class="user-name">个人中心</span>
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile" :icon="User">个人资料</el-dropdown-item>
                  <el-dropdown-item command="records">
                    <el-icon style="margin-right: 6px;"><Tickets /></el-icon>识别记录
                  </el-dropdown-item>
                  <el-dropdown-item command="settings" :icon="Setting">系统设置</el-dropdown-item>
                  <el-dropdown-item divided command="logout" :icon="SwitchButton" style="color: #F56C6C;">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" @click="$router.push('/login')">登录 / 注册</el-button>
          </template>
        </div>
      </div>
    </header>

    <!-- 核心功能区域 (Hero Section) -->
    <section class="gs-hero">
      <div class="gs-container">
        <div class="hero-content">
          <h2 class="hero-title">让垃圾分类成为一种<span class="highlight">生活方式</span></h2>
          <p class="hero-subtitle">智能识别 · 趣味互动 · 绿色积分 · 共建社区</p>
          
          <!-- 核心识别卡片 -->
          <div class="hero-action-card" @click="goToImageRecognition">
            <div class="action-icon-wrapper">
              <el-icon :size="48" color="#fff"><Camera /></el-icon>
              <div class="ripple-effect" v-if="showCameraRipple"></div>
            </div>
            <div class="action-text">
              <h3>拍照识别</h3>
              <p>AI 智能识别垃圾种类</p>
            </div>
            <div class="action-arrow">
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
        </div>
        

      </div>
      
      <!-- 背景装饰 -->
      <div class="hero-bg-shape"></div>
      <div class="hero-leaf leaf-1"></div>
      <div class="hero-leaf leaf-2"></div>
    </section>

    <!-- 主要内容区域 -->
    <main class="gs-main gs-container">
      
      <!-- 社区与公告 (Community) -->
      <section class="dashboard-section" v-if="isLoggedIn">
        <div class="section-header">
          <h3>我的社区</h3>
          <el-button link type="primary" @click="goToCommunity" v-if="communityStatus.hasCommunity">进入社区 <el-icon><ArrowRight /></el-icon></el-button>
        </div>
        
        <div class="community-status-card">
          <!-- 未加入 -->
          <div v-if="!communityStatus.hasCommunity && communityStatus.status !== 0 && communityStatus.status !== 2" class="status-content empty">
            <div class="status-icon"><el-icon><OfficeBuilding /></el-icon></div>
            <div class="status-info">
              <h4>尚未加入社区</h4>
              <p>加入社区，参与绿色行动，赢取专属权益</p>
            </div>
            <el-button type="primary" round @click="showApplyDialog = true">立即加入</el-button>
          </div>
          
          <!-- 审核中 -->
          <div v-else-if="communityStatus.status === 0" class="status-content pending">
            <div class="status-icon"><el-icon><Timer /></el-icon></div>
            <div class="status-info">
              <h4>申请审核中</h4>
              <p>您的社区加入申请正在处理，请耐心等待</p>
            </div>
            <el-tag type="warning">审核中</el-tag>
          </div>
          
          <!-- 已拒绝 -->
          <div v-else-if="communityStatus.status === 2" class="status-content rejected">
            <div class="status-icon"><el-icon><Close /></el-icon></div>
            <div class="status-info">
              <h4>申请未通过</h4>
              <p>{{ communityStatus.auditRemark || '请核对信息后重新申请' }}</p>
            </div>
            <el-button type="primary" plain size="small" @click="showApplyDialog = true">重新申请</el-button>
          </div>

          <!-- 已加入 -->
          <div v-else class="community-dashboard-grid">
            <!-- 公告信息卡片 (上方) -->
            <div class="dashboard-card announcement-card-home fixed-height-anno">
              <div class="card-header">
                <span class="card-title"><el-icon><Bell /></el-icon> 社区公告</span>
                <!-- 更多链接可以指向社区页面 -->
              </div>
              <div v-loading="loadingLatestAnno" class="anno-content-box">
                <div v-if="latestAnnouncement" class="latest-anno">
                   <div class="anno-title">{{ latestAnnouncement.title }}</div>
                   <div class="anno-meta">
                      <span class="anno-publisher"><el-icon><User /></el-icon> {{ latestAnnouncement.publisher || '管理员' }}</span>
                      <span class="anno-time"><el-icon><Clock /></el-icon> {{ formatDateTime(latestAnnouncement.publishTime) }}</span>
                   </div>
                </div>
                <div v-else class="empty-anno">
                  <span class="empty-text">暂无公告</span>
                </div>
              </div>
            </div>

            <!-- 社区信息卡片 (下方) -->
            <div class="dashboard-card community-info-card">
              <div class="card-header">
                <span class="card-title"><el-icon><HomeFilled /></el-icon> 我的社区</span>
                <div class="header-actions">
                  <el-button link type="danger" @click="leaveCommunity">退出社区</el-button>
                  <el-button link type="primary" @click="goToCommunity">进入社区 <el-icon><ArrowRight /></el-icon></el-button>
                </div>
              </div>
              <div class="community-badge-large">
                <div class="badge-icon"><el-icon><OfficeBuilding /></el-icon></div>
                <div class="badge-info">
                  <h4>{{ communityInfo.communityName || '我的社区' }}</h4>
                  <p>已加入成员</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 功能导航网格 -->
      <section class="features-grid">
        <!-- 社区活动 -->
        <div class="feature-card activity-card" @click="goToActivities">
          <div class="card-bg-icon"><el-icon><Flag /></el-icon></div>
          <div class="card-content">
            <h4>社区活动</h4>
            <p>参与活动赢积分</p>
            <el-tag size="small" type="success" effect="dark">NEW</el-tag>
          </div>
        </div>

        <!-- 互动游戏 -->
        <div class="feature-card game-card" @click="goToGarbageThrow">
          <div class="card-bg-icon"><el-icon><Basketball /></el-icon></div>
          <div class="card-content">
            <h4>垃圾投掷</h4>
            <p>趣味分类小游戏</p>
            <el-button type="warning" circle size="small"><el-icon><CaretRight /></el-icon></el-button>
          </div>
        </div>

        <!-- 挑战赛 -->
        <div class="feature-card challenge-card" @click="goToChallenges">
          <div class="card-bg-icon"><el-icon><Trophy /></el-icon></div>
          <div class="card-content">
            <h4>挑战赛</h4>
            <p>PK竞技赢大奖</p>
            <el-tag size="small" type="warning" effect="dark">PK</el-tag>
          </div>
        </div>

        <!-- 盲盒挑战 -->
        <div class="feature-card blindbox-card" @click="goToBlindBox">
          <div class="card-bg-icon"><el-icon><Present /></el-icon></div>
          <div class="card-content">
            <h4>知识盲盒</h4>
            <p>答题赢取积分</p>
            <el-tag size="small" type="danger" effect="dark">HOT</el-tag>
          </div>
        </div>

        <!-- 碳足迹 -->
        <div class="feature-card carbon-card" @click="goToCarbonFootprint">
          <div class="card-bg-icon"><el-icon><DataLine /></el-icon></div>
          <div class="card-content">
            <h4>碳足迹</h4>
            <p>记录环保贡献</p>
            <el-tag size="small" type="success" effect="dark">环保</el-tag>
            <div class="mini-progress" v-if="isLoggedIn">
              <div class="bar" style="width: 60%"></div>
            </div>
          </div>
        </div>

      </section>

      <!-- 更多服务 -->
      <section class="services-list">
        <h3 class="section-title">更多服务</h3>
        <div class="service-row">
          <div class="service-item" @click="goToScience">
            <div class="s-icon blue"><el-icon><Reading /></el-icon></div>
            <span>科普知识</span>
          </div>
          <div class="service-item" @click="goToVirtualWallet">
            <div class="s-icon green"><el-icon><Shop /></el-icon></div>
            <span>绿色商城</span>
          </div>
          <div class="service-item" @click="goToLoyaltyProgram">
            <div class="s-icon orange"><el-icon><Trophy /></el-icon></div>
            <span>积分权益</span>
          </div>
          <div class="service-item" @click="goToRegional">
            <div class="s-icon purple"><el-icon><Location /></el-icon></div>
            <span>区域政策</span>
          </div>
          <div class="service-item" @click="goToUpcycle">
            <div class="s-icon pink"><el-icon><MagicStick /></el-icon></div>
            <span>再生工坊</span>
          </div>
        </div>
      </section>

    </main>

    <!-- 底部 AI 悬浮按钮 -->
    <div class="floating-ai-btn" @click="openAIChat" :class="{ 'pulse': !aiChatDialog.visible }">
      <div class="ai-avatar">
        <el-icon><ChatDotRound /></el-icon>
      </div>
      <span class="ai-label">AI 助手</span>
    </div>

    <!-- 智能问答对话框 -->
    <el-dialog v-model="aiChatDialog.visible" title="绿源 AI 助手" class="gs-dialog ai-dialog responsive-dialog" :fullscreen="false">
      <div class="ai-chat-container">
        <div class="chat-messages" ref="chatMessagesRef">
          <div v-for="(message, index) in aiChatDialog.messages" :key="index" :class="['message', message.role]">
             <div class="msg-avatar">
               <el-icon v-if="message.role === 'user'"><User /></el-icon>
               <el-icon v-else><Service /></el-icon>
             </div>
             <div class="msg-bubble" v-html="message.content"></div>
          </div>
          <div v-if="aiChatDialog.loading" class="message assistant">
             <div class="msg-avatar"><el-icon><Service /></el-icon></div>
             <div class="msg-bubble loading">
               <span>.</span><span>.</span><span>.</span>
             </div>
          </div>
        </div>
        <div class="chat-input-area">
          <div class="quick-tags">
            <el-tag 
              v-for="(q, i) in aiChatDialog.quickQuestions" 
              :key="i" 
              size="small" 
              effect="plain" 
              round
              @click="selectQuickQuestion(q)"
            >
              {{ q }}
            </el-tag>
          </div>
          <div class="input-row">
            <el-input v-model="aiChatDialog.input" placeholder="输入垃圾名称或环保问题..." @keyup.enter="sendAIQuestion" />
            <el-button type="primary" circle @click="sendAIQuestion" :loading="aiChatDialog.loading">
              <el-icon><Promotion /></el-icon>
            </el-button>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 申请加入社区弹窗 -->
    <el-dialog v-model="showApplyDialog" title="加入社区" width="90%" class="gs-dialog" style="max-width: 500px;">
      <el-form :model="applyForm" label-position="top">
        <el-form-item label="选择社区">
          <el-select 
            v-model="applyForm.communityId" 
            placeholder="请选择社区" 
            style="width: 100%" 
            filterable
            :loading="loadingCommunities"
          >
            <el-option
              v-for="community in allCommunities"
              :key="community.id"
              :label="community.communityName"
              :value="community.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="真实姓名">
           <el-input v-model="applyForm.name" placeholder="您的姓名" />
        </el-form-item>
        <el-form-item label="联系电话">
           <el-input v-model="applyForm.phone" placeholder="您的电话" />
        </el-form-item>
        <el-form-item label="备注信息">
           <el-input v-model="applyForm.remark" type="textarea" placeholder="例如：1栋101业主" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showApplyDialog = false">取消</el-button>
        <el-button type="primary" @click="applyJoinCommunity" :loading="applying">提交申请</el-button>
      </template>
    </el-dialog>

    <!-- 公告详情弹窗 -->
    <el-dialog v-model="announcementDialogVisible" :title="currentAnnouncement.title" width="90%" class="gs-dialog" style="max-width: 600px;">
      <div class="announcement-content">
        <div class="meta-info">
          <span class="time">{{ formatDateTime(currentAnnouncement.publishTime) }}</span>
          <el-tag size="small" v-if="currentAnnouncement.isTop">置顶</el-tag>
        </div>
        <div class="body-text">
          {{ currentAnnouncement.content }}
        </div>
      </div>
    </el-dialog>

    <!-- 反馈提示 (Toast) -->
    <transition name="el-fade-in">
      <div class="gs-toast" v-if="feedbackDialog.visible">
        <el-icon color="#67C23A" :size="24"><CircleCheckFilled /></el-icon>
        <span>{{ feedbackDialog.message }}</span>
      </div>
    </transition>

  </div>
</template>

<script>
import { ref, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Picture, Document, Position, DataAnalysis, Tickets, Help, MagicStick,
  Location, User, Coin, Search, Refresh, ShoppingBag, Setting,
  SwitchButton, Check, Camera, Close, List, ChatDotRound, Avatar,
  More, Loading, ArrowRight, Flag, Present, Basketball, OfficeBuilding, Timer, Plus, Bell,
  Promotion, UserFilled, Microphone, FullScreen, HomeFilled, CaretRight, DataLine,
  Reading, Shop, Trophy, Service, CircleCheckFilled, ArrowDown, Clock
} from '@element-plus/icons-vue'
import axios from 'axios'

// 导入AI聊天API
import { aiChatAPI, communityAdminAPI, userAPI, superAdminAPI, communityAPI } from '@/api/garbage'

export default {
  name: 'Home',
  components: {
    Picture, Document, Position, DataAnalysis, Tickets, Help, MagicStick,
    Location, User, Coin, Search, Refresh, ShoppingBag, Setting,
    SwitchButton, Check, Camera, Close, List, ChatDotRound, Avatar,
    More, Loading, ArrowRight, Flag, Present, Basketball, OfficeBuilding, Timer, Plus, Bell,
    Promotion, UserFilled, Microphone, FullScreen, HomeFilled, CaretRight, DataLine,
    Reading, Shop, Trophy, Service, CircleCheckFilled, ArrowDown, Clock
  },
  setup() {
    const router = useRouter()
    const activeTab = ref('image')
    const isCommunityAdmin = ref(localStorage.getItem('role') === 'COMMUNITY_ADMIN')
    const isLoggedIn = ref(!!localStorage.getItem('isLoggedIn'))

    // 公告和活动
    const latestAnnouncement = ref(null)
    const loadingLatestAnno = ref(false)
    const latestActivity = ref(null)
    const announcementDialogVisible = ref(false)
    const currentAnnouncement = ref({})

    // 社区相关
    const communityStatus = ref({
      hasCommunity: false,
      status: null,
      statusText: '未加入社区',
      auditRemark: ''
    })
    const communityInfo = ref({})
    const showApplyDialog = ref(false)
    const allCommunities = ref([])
    const loadingCommunities = ref(false)
    const applying = ref(false)
    const applyForm = ref({
        communityId: null,
        name: '',
        phone: '',
        remark: ''
    })

    // 加载用户社区状态
    const loadCommunityStatus = async () => {
      // 只有在已登录的情况下才加载社区状态
      if (!localStorage.getItem('isLoggedIn')) return
      
      try {
        const res = await userAPI.getCommunityStatus()
        if (res.data && res.data.success) {
          communityStatus.value = res.data
          // 如果已加入社区，加载社区信息
          if (res.data.hasCommunity && res.data.communityId) {
            // 保存 communityId 到 localStorage 以便其他组件使用
            localStorage.setItem('communityId', res.data.communityId)
            
            try {
              const communityRes = await communityAPI.getCommunityInfo(res.data.communityId)
              if (communityRes.data && communityRes.data.success) {
                communityInfo.value = communityRes.data
              }
            } catch (err) {
              console.warn('获取社区详情失败', err)
            }
          }
        }
      } catch (error) {
        // 如果是 401 错误，说明登录过期或未登录，静默失败即可
        if (error.response && error.response.status === 401) {
          console.warn('用户登录状态已过期')
          localStorage.removeItem('isLoggedIn')
          localStorage.removeItem('communityId')
          isLoggedIn.value = false
        } else {
          console.error('加载社区状态失败', error)
        }
      }
    }

    // 加载所有社区列表
    const loadAllCommunities = async () => {
      loadingCommunities.value = true
      try {
        const res = await communityAPI.getAllCommunities()
        console.log('社区列表响应:', res)
        // 后端直接返回数组，res.data 就是社区列表
        if (Array.isArray(res.data)) {
          allCommunities.value = res.data
          console.log('加载社区列表成功，共', res.data.length, '个社区')
        } else {
          console.warn('社区列表数据格式不正确:', res.data)
          allCommunities.value = []
        }
      } catch (error) {
        console.error('加载社区列表失败', error)
        allCommunities.value = []
        ElMessage.error('加载社区列表失败，请稍后重试')
      } finally {
        loadingCommunities.value = false
      }
    }

    // 申请加入社区
    const applyJoinCommunity = async () => {
      if (!applyForm.value.communityId) return
      applying.value = true
      try {
        const res = await userAPI.applyJoinCommunity(applyForm.value)
        if (res.data.success) {
          ElMessage.success('申请已提交，请等待审核')
          showApplyDialog.value = false
          applyForm.value = { communityId: null, name: '', phone: '', remark: '' }
          await loadCommunityStatus()
        } else {
          ElMessage.error(res.data.message)
        }
      } catch (error) {
        ElMessage.error(error.response?.data?.message || '申请失败')
      } finally {
        applying.value = false
      }
    }

    // 退出社区
    const leaveCommunity = async () => {
      try {
        await ElMessageBox.confirm('确定要退出当前社区吗？', '退出确认', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        const res = await userAPI.leaveCommunity()
        if (res.data.success) {
          ElMessage.success('已退出社区')
          localStorage.removeItem('communityId')
          await loadCommunityStatus()
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error.response?.data?.message || '退出失败')
        }
      }
    }

    // 加载最新公告
    const fetchLatestAnnouncement = async () => {
      if (!communityStatus.value.hasCommunity) return
      loadingLatestAnno.value = true
      try {
        // 调用新接口
        const res = await axios.get('/api/community/latest-announcement')
        if (res.data.success) {
          latestAnnouncement.value = res.data.data
        }
      } catch (error) {
        console.error('获取最新公告失败', error)
      } finally {
        loadingLatestAnno.value = false
      }
    }

    // 监听社区状态变化，加载公告
    watch(() => communityStatus.value.hasCommunity, (newVal) => {
      if (newVal) {
        fetchLatestAnnouncement()
      }
    })
    
    // 监听弹窗打开，加载社区列表
    watch(() => showApplyDialog.value, (newVal) => {
      if (newVal) {
        loadAllCommunities()
      }
    })
    
    // 加载最新活动
    const loadLatestActivity = async () => {
      try {
        const communityId = localStorage.getItem('communityId')
        if (communityId) {
          const res = await communityAPI.getActivities(communityId, 0, 1)
          if (res.data && res.data.content && res.data.content.length > 0) {
            latestActivity.value = res.data.content[0]
          }
        }
      } catch (error) {
        console.error('加载活动失败', error)
      }
    }
    
    // 显示公告详情
    const showAnnouncementDetail = (item) => {
      currentAnnouncement.value = item
      announcementDialogVisible.value = true
    }
    
    const goToActivities = () => router.push('/community')
    
    onMounted(() => {
      // fetchLatestAnnouncement() // 由 watch 触发
      // loadLatestActivity() // 暂时注释掉，如果不需要
      loadCommunityStatus()
      loadAllCommunities()
    })
    
    const activeKnowledgePanels = ref(['science']) // 默认展开科普与问答面板
    const feedbackDialog = ref({
      visible: false,
      message: '',
      showTree: false,
      showCarbonInfo: false,
      carbonReduction: 0,
      treeCount: 0
    })
    
    // 记录相关
    const recordsEmpty = ref(true)
    const isRecordsIconPulsing = ref(false)
    
    // 动效相关
    const showLeafAnimation = ref(false)
    const showSoundWave = ref(false)
    const showCameraRipple = ref(false)
    const isSaplingGrowing = ref(false)
    const showFeedbackPanel = ref(false)
    const showSuggestionDialog = ref(false)
    const showProblemDialog = ref(false)
    const isFloatButtonGrowing = ref(true)
    const showTreeGrowAnimation = ref(false)
    
    // 智能问答相关
    const aiChatDialog = ref({
      visible: false,
      loading: false,
      input: '',
      messages: [
        {
          role: 'assistant',
          content: '<div class="ai-response"><h3>🌱 您好！我是绿源 AI 助手</h3><p>我可以帮您解答垃圾分类问题，也可以和您聊聊环保生活、节能减排等话题。</p></div>',
          timestamp: new Date().toLocaleTimeString()
        }
      ],
      quickQuestions: [
        '♻️ 废旧电池如何处理？',
        '💊 过期药品属于什么垃圾？',
        '🥤 塑料瓶是可回收垃圾吗？',
        '🌍 如何减少碳排放？'
      ]
    })
    
    const chatMessagesRef = ref(null)

    // 碳足迹进度条颜色
    const carbonProgressColor = ref([
      { color: '#A3E4B8', percentage: 50 },
      { color: '#38B09D', percentage: 100 }
    ])

    const showFeedback = (message, showTree = false, carbonReduction = 0, treeCount = 0) => {
      feedbackDialog.value = {
        visible: true,
        message,
        showTree,
        showCarbonInfo: carbonReduction > 0,
        carbonReduction,
        treeCount
      }

      // 3秒后自动关闭
      setTimeout(() => {
        feedbackDialog.value.visible = false
      }, 3000)
    }
    
    const handleTabChange = (tabName) => {
      // 标签切换时的处理
    }
    
    const goToImageRecognition = () => {
      router.push('/image')
      showFeedback('图像识别功能已启动', true, 0.1, 3)
      showCameraRipple.value = true
      setTimeout(() => {
        showCameraRipple.value = false
      }, 1000)
    }
    
    const goToGarbageThrow = () => {
      router.push('/throw')
      showFeedback('垃圾投掷游戏已启动', true, 0.2, 5)
    }
    
    const goToCarbonFootprint = () => {
      router.push('/carbon')
      showFeedback('碳足迹统计已打开', false)
    }
    
    const goToRecords = () => {
      router.push('/records')
      showFeedback('识别记录已打开', false)
    }
    
    const goToBlindBox = () => {
      router.push('/blindbox')
      showFeedback('垃圾盲盒已打开', true, 0.1, 2)
    }

    const goToChallenges = () => {
      router.push('/challenges')
      showFeedback('挑战赛已打开', false)
    }
    
    const goToScience = () => {
      router.push('/science')
      showFeedback('科普知识已打开', false)
    }
    
    const goToRegional = () => {
      router.push('/regional')
      showFeedback('区域化设置已打开', false)
    }
    
    const goToCommunity = () => {
      router.push('/community')
      showFeedback('社区排行榜已打开', false)
    }
    
    const goToLoyaltyProgram = () => {
      router.push('/loyalty')
      showFeedback('积分权益已打开', false)
    }
    const goToGreenLifeCenter = () => { router.push('/green-life-center'); showFeedback('绿色生活中心已打开', false) }
    const goToUpcycle = () => { router.push('/upcycle'); showFeedback('再生工坊已打开', false) }
    
    const goToVirtualWallet = () => {
      router.push('/virtual-wallet')
      showFeedback('绿色商城已打开', false)
    }
    
    const goToSettings = () => {
      router.push('/settings')
      showFeedback('系统设置已打开', false)
    }
    
    const logout = () => {
      localStorage.removeItem('isLoggedIn')
      localStorage.removeItem('username')
      localStorage.removeItem('userId')
      router.push('/login')
    }
    
    const handleCommand = (command) => {
      if (command === 'profile') {
        router.push('/profile')
      } else if (command === 'records') {
        goToRecords()
      } else if (command === 'settings') {
        goToSettings()
      } else if (command === 'logout') {
        logout()
      }
    }
    
    const toggleFeedbackPanel = () => {
      showFeedbackPanel.value = !showFeedbackPanel.value
    }
    
    const submitSuggestion = () => {
      showSuggestionDialog.value = false
      showFeedback('感谢您的建议！', true, 0.1, 1)
    }
    
    const submitProblem = () => {
      showProblemDialog.value = false
      showFeedback('问题已提交，我们会尽快处理！', true, 0.1, 1)
    }
    
    const openAIChat = () => {
      aiChatDialog.value.visible = true
      nextTick(() => {
        scrollToBottom()
      })
    }
    
    const closeAIChat = () => {
      // 清理逻辑
    }
    
    const handleAICommand = (command) => {
      switch (command) {
        case 'clear':
          clearAIChat()
          break
        case 'export':
          exportAIChat()
          break
        case 'feedback':
          openFeedbackDialog()
          break
      }
    }
    
    const clearAIChat = () => {
      aiChatDialog.value.messages = [
        {
          role: 'assistant',
          content: '您好！我是绿源 AI 助手，您可以问我任何关于垃圾分类的问题。',
          timestamp: new Date().toLocaleTimeString()
        }
      ]
    }
    
    const exportAIChat = () => {
      // 导出逻辑简化
      showFeedback('对话记录已导出', true, 0.1, 1)
    }
    
    const openFeedbackDialog = () => {
      showProblemDialog.value = true
    }
    
    const selectQuickQuestion = (question) => {
      aiChatDialog.value.input = question
      sendAIQuestion()
    }
    
    const sendAIQuestion = async () => {
      if (!aiChatDialog.value.input.trim() || aiChatDialog.value.loading) return
      
      const question = aiChatDialog.value.input.trim()
      
      aiChatDialog.value.messages.push({
        role: 'user',
        content: question,
        timestamp: new Date().toLocaleTimeString()
      })
      
      aiChatDialog.value.input = ''
      aiChatDialog.value.loading = true
      
      nextTick(() => {
        scrollToBottom()
      })
      
      try {
        const userId = localStorage.getItem('userId') || 'anonymous'
        const response = await aiChatAPI.askQuestion(question, userId)
        
        let answer = '抱歉，我暂时无法回答您的问题，请稍后重试。'
        const responseData = response.data || response;
        if (responseData) {
          if (responseData.success) {
            if (responseData.answer) {
              answer = responseData.answer
            }
          } else if (responseData.answer) {
            answer = responseData.answer
          }
        }
        
        const formattedAnswer = `<div class="ai-response">${answer}</div>`
        
        aiChatDialog.value.messages.push({
          role: 'assistant',
          content: formattedAnswer,
          timestamp: new Date().toLocaleTimeString()
        })
      } catch (error) {
        console.error('AI问答出错:', error)
        let errorMessage = '抱歉，我暂时无法回答您的问题，请稍后重试。'
        
        aiChatDialog.value.messages.push({
          role: 'assistant',
          content: `<div class="ai-response"><h3>⚠️ 抱歉，出现了点问题</h3><p>${errorMessage}</p></div>`,
          timestamp: new Date().toLocaleTimeString()
        })
      } finally {
        aiChatDialog.value.loading = false
        nextTick(() => {
          scrollToBottom()
        })
      }
    }
    
    const scrollToBottom = () => {
      if (chatMessagesRef.value) {
        chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight
      }
    }
    
    if (aiChatDialog.value && aiChatDialog.value.messages) {
      watch(() => aiChatDialog.value.messages, () => {
        nextTick(() => {
          scrollToBottom()
        })
      })
    }

    const formatDateTime = (dt) => {
      if (!dt) return ''
      return new Date(dt).toLocaleString()
    }
    
    return {
      activeTab,
      isCommunityAdmin,
      activeKnowledgePanels,
      feedbackDialog,
      recordsEmpty,
      showLeafAnimation,
      showSoundWave,
      showCameraRipple,
      isSaplingGrowing,
      showFeedbackPanel,
      showSuggestionDialog,
      showProblemDialog,
      isFloatButtonGrowing,
      carbonProgressColor,
      showTreeGrowAnimation,
      aiChatDialog,
      chatMessagesRef,
      handleTabChange,
      goToImageRecognition,
      goToGarbageThrow,
      goToCarbonFootprint,
      goToRecords,
      goToBlindBox,
      goToChallenges,
      goToScience,
      goToRegional,
      goToCommunity,
      goToLoyaltyProgram,
      goToGreenLifeCenter,
      goToUpcycle,
      goToVirtualWallet,
      goToSettings,
      logout,
      handleCommand,
      showFeedback,
      toggleFeedbackPanel,
      submitSuggestion,
      submitProblem,
      isRecordsIconPulsing,
      openAIChat,
      closeAIChat,
      handleAICommand,
      clearAIChat,
      exportAIChat,
      openFeedbackDialog,
      selectQuickQuestion,
      sendAIQuestion,
      // latestAnnouncements, // 已被 latestAnnouncement 替代
      latestAnnouncement,
      loadingLatestAnno,
      latestActivity,
      announcementDialogVisible,
      currentAnnouncement,
      showAnnouncementDetail,
      goToActivities,
      formatDateTime,
      isLoggedIn,
      communityStatus,
      communityInfo,
      showApplyDialog,
      applyForm,
      allCommunities,
      loadingCommunities,
      applying,
      applyJoinCommunity,
      leaveCommunity,
      User,
      Setting,
      SwitchButton
    }
  }
}
</script>

<style scoped>
.green-source-home {
  font-family: 'PingFang SC', 'Helvetica Neue', Helvetica, 'microsoft yahei', arial, STHeiTi, sans-serif;
  color: #333;
  background-color: #f5f9f6;
  min-height: 100vh;
  padding-bottom: 80px;
}

.gs-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 16px;
}

/* Header */
.gs-header {
  background: #fff;
  box-shadow: 0 2px 10px rgba(0,0,0,0.05);
  position: sticky;
  top: 0;
  z-index: 100;
  height: 60px;
}

.gs-header .gs-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
}

.brand {
  display: flex;
  align-items: center;
  gap: 8px;
}

.logo-icon {
  width: 36px;
  height: 36px;
  background: #E8F5E9;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.brand-name {
  font-size: 20px;
  font-weight: 600;
  color: #2E7D32;
  margin: 0;
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 20px;
  transition: background 0.2s;
}

.user-profile:hover {
  background: #f0f0f0;
}

.user-name {
  font-size: 14px;
  font-weight: 500;
}

.logout-btn {
  margin-left: 8px;
}

/* Hero Section */
.gs-hero {
  background: linear-gradient(135deg, #E8F5E9 0%, #C8E6C9 100%);
  padding: 40px 0;
  position: relative;
  overflow: hidden;
  margin-bottom: 24px;
}

.hero-content {
  text-align: center;
  position: relative;
  z-index: 2;
}

.hero-title {
  font-size: 32px;
  font-weight: 700;
  color: #1B5E20;
  margin-bottom: 8px;
}

.hero-title .highlight {
  color: #4CAF50;
  position: relative;
}

.hero-title .highlight::after {
  content: '';
  position: absolute;
  bottom: 2px;
  left: 0;
  width: 100%;
  height: 8px;
  background: rgba(76, 175, 80, 0.2);
  z-index: -1;
}

.hero-subtitle {
  font-size: 16px;
  color: #558B2F;
  margin-bottom: 32px;
}

.hero-action-card {
  background: #fff;
  border-radius: 24px;
  padding: 24px;
  width: 100%;
  max-width: 400px;
  margin: 0 auto 32px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 10px 30px rgba(76, 175, 80, 0.15);
  cursor: pointer;
  transition: transform 0.3s;
}

.hero-action-card:hover {
  transform: translateY(-5px);
}

.action-icon-wrapper {
  width: 72px;
  height: 72px;
  background: linear-gradient(135deg, #66BB6A 0%, #43A047 100%);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.ripple-effect {
  position: absolute;
  width: 100%;
  height: 100%;
  border-radius: 20px;
  border: 2px solid #66BB6A;
  animation: ripple 1.5s infinite;
}

@keyframes ripple {
  0% { transform: scale(1); opacity: 0.6; }
  100% { transform: scale(1.5); opacity: 0; }
}

.action-text {
  flex: 1;
  text-align: left;
}

.action-text h3 {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.action-text p {
  margin: 4px 0 0;
  color: #888;
  font-size: 13px;
}



.hero-bg-shape {
  position: absolute;
  bottom: -50px;
  left: -10%;
  width: 120%;
  height: 100px;
  background: #f5f9f6;
  border-radius: 50% 50% 0 0 / 100% 100% 0 0;
  z-index: 1;
}

/* Dashboard Section */
.dashboard-section {
  margin-bottom: 24px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.section-header h3 {
  font-size: 18px;
  margin: 0;
  font-weight: 600;
  border-left: 4px solid #4CAF50;
  padding-left: 10px;
}

.community-status-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

.status-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.status-icon {
  width: 48px;
  height: 48px;
  background: #F5F5F5;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #999;
}

.status-info {
  flex: 1;
}

.status-info h4 {
  margin: 0 0 4px;
  font-size: 16px;
}

.status-info p {
  margin: 0;
  font-size: 13px;
  color: #888;
}

.status-content.joined .community-badge {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 16px;
  color: #2E7D32;
}

.community-stats {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
  width: 100%;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.announcement-text {
  font-size: 13px;
  color: #555;
  flex: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* Features Grid */
.features-grid {
  display: flex;
  flex-wrap: nowrap;
  gap: 10px;
  margin-bottom: 24px;
  width: 100%;
}

.feature-card {
  flex: 1;
  min-width: 0;
  background: #fff;
  border-radius: 12px;
  padding: 14px 8px;
  position: relative;
  overflow: hidden;
  height: 95px;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
  transition: transform 0.2s;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  text-align: center;
}

.feature-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 16px rgba(0,0,0,0.06);
}

.card-bg-icon {
  position: absolute;
  right: -5px;
  bottom: -5px;
  font-size: 50px;
  opacity: 0.08;
  transform: rotate(-15deg);
}

.card-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  z-index: 1;
}

.card-content h4 {
  margin: 0 0 6px;
  font-size: 14px;
  color: #333;
  font-weight: 600;
}

.card-content p {
  margin: 0 0 8px;
  font-size: 11px;
  color: #888;
  line-height: 1.3;
}

.game-card .card-bg-icon { color: #FF9800; }
.challenge-card .card-bg-icon { color: #E6A23C; }
.blindbox-card .card-bg-icon { color: #F44336; }
.carbon-card .card-bg-icon {
  color: #43A047;
  opacity: 0.08;
  font-size: 50px;
}
.upcycle-card .card-bg-icon { color: #2196F3; }

/* Services List */
.services-list {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

.service-row {
  display: flex;
  justify-content: space-between;
  margin-top: 16px;
}

.service-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.s-icon {
  width: 44px;
  height: 44px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: #fff;
}

.s-icon.blue { background: #42A5F5; }
.s-icon.green { background: #66BB6A; }
.s-icon.orange { background: #FFA726; }
.s-icon.purple { background: #AB47BC; }
.s-icon.pink { background: #F06292; }

.service-item span {
  font-size: 12px;
  color: #555;
}

/* Floating AI Button */
.floating-ai-btn {
  position: fixed;
  bottom: 24px;
  right: 24px;
  background: #4CAF50;
  color: white;
  padding: 12px 20px;
  border-radius: 30px;
  display: flex;
  align-items: center;
  gap: 8px;
  box-shadow: 0 4px 16px rgba(76, 175, 80, 0.4);
  cursor: pointer;
  z-index: 900;
  transition: transform 0.2s;
}

.floating-ai-btn:hover {
  transform: scale(1.05);
}

.pulse {
  animation: floatPulse 2s infinite;
}

@keyframes floatPulse {
  0% { box-shadow: 0 0 0 0 rgba(76, 175, 80, 0.7); }
  70% { box-shadow: 0 0 0 10px rgba(76, 175, 80, 0); }
  100% { box-shadow: 0 0 0 0 rgba(76, 175, 80, 0); }
}

/* Toast */
.gs-toast {
  position: fixed;
  top: 80px;
  left: 50%;
  transform: translateX(-50%);
  background: #fff;
  padding: 12px 24px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
  display: flex;
  align-items: center;
  gap: 12px;
  z-index: 2000;
  font-weight: 500;
}

/* AI Dialog */

/* AI Dialog Responsive Styles */
:deep(.responsive-dialog) {
  width: 50% !important;
  max-width: 800px;
  border-radius: 16px;
  overflow: hidden;
}

@media (max-width: 768px) {
  :deep(.responsive-dialog) {
    width: 90% !important;
    margin-top: 10vh !important;
  }
}

.ai-chat-container {
  height: 500px;
  max-height: 60vh;
  display: flex;
  flex-direction: column;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  background: #f9f9f9;
  border-radius: 12px;
  margin-bottom: 16px;
}

.message {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.message.user {
  flex-direction: row-reverse;
}

.msg-avatar {
  width: 36px;
  height: 36px;
  background: #e0e0e0;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.message.user .msg-avatar { background: #4CAF50; color: white; }
.message.assistant .msg-avatar { background: #2196F3; color: white; }

.msg-bubble {
  max-width: 70%;
  padding: 10px 14px;
  border-radius: 12px;
  background: #fff;
  box-shadow: 0 2px 6px rgba(0,0,0,0.05);
  font-size: 14px;
  line-height: 1.5;
}

.message.user .msg-bubble {
  background: #E8F5E9;
  color: #1B5E20;
}

.loading span {
  display: inline-block;
  animation: dotBlink 1.4s infinite;
  margin: 0 2px;
  font-weight: bold;
}

@keyframes dotBlink { 0%, 100% { opacity: 0.2; } 20% { opacity: 1; } }

.chat-input-area {
  border-top: 1px solid #eee;
  padding-top: 12px;
}

.quick-tags {
  margin-bottom: 12px;
  display: flex;
  gap: 8px;
  overflow-x: auto;
  padding-bottom: 4px;
}

.input-row {
  display: flex;
  gap: 12px;
}

/* Responsive */
@media (min-width: 768px) {
  .features-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}

/* Dashboard Card Styles */
.community-dashboard-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-top: 12px;
}

@media (max-width: 768px) {
  .community-dashboard-grid {
    grid-template-columns: 1fr;
  }
  
  .features-grid {
    flex-wrap: wrap;
    gap: 10px;
  }
  
  .feature-card {
    flex: 1 1 calc(50% - 5px);
    height: 90px;
    padding: 12px 8px;
  }
  
  .card-content h4 {
    font-size: 13px;
  }
  
  .card-content p {
    font-size: 10px;
  }
}

@media (max-width: 480px) {
  .features-grid {
    gap: 8px;
  }
  
  .feature-card {
    flex: 1 1 calc(50% - 4px);
  }
}

.dashboard-card {
  background: #f9f9f9;
  border-radius: 12px;
  padding: 16px;
  transition: all 0.2s;
}

.dashboard-card:hover {
  background: #fff;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}

.community-info-card .card-header,
.announcement-card-home .card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  display: flex;
  align-items: center;
  gap: 6px;
}

.community-badge-large {
  display: flex;
  align-items: center;
  gap: 16px;
}

.badge-icon {
  width: 56px;
  height: 56px;
  background: #E8F5E9;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: #4CAF50;
}

.badge-info h4 {
  margin: 0 0 4px;
  font-size: 18px;
  color: #333;
}

.badge-info p {
  margin: 0;
  font-size: 13px;
  color: #888;
}

.anno-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.anno-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: pointer;
  padding: 8px;
  background: #fff;
  border-radius: 8px;
  transition: background 0.2s;
}

.anno-item:hover {
  background: #f0f0f0;
}

.anno-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  overflow: hidden;
}

.anno-text {
  font-size: 14px;
  color: #333;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.anno-date {
  font-size: 12px;
  color: #999;
  margin-left: 8px;
  flex-shrink: 0;
}

.empty-anno {
  display: flex;
  justify-content: center;
  padding: 20px 0;
}

/* Activity Card */
.activity-card .card-bg-icon {
  color: #E91E63;
}
</style>
