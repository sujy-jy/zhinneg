<template>
  <div class="loyalty-program">
    <!-- 装饰性背景元素 -->
    <div class="eco-bg-pattern"></div>
    <div class="eco-leaf leaf-1"></div>
    <div class="eco-leaf leaf-2"></div>
    <div class="eco-circle circle-1"></div>
    <div class="eco-circle circle-2"></div>
    
    <el-page-header @back="goBack" class="custom-page-header">
      <template #content>
        <div class="header-title">
          <span class="main-text">绿色积分权益</span>
          <el-tag type="success" effect="dark" size="small" round>环保积分</el-tag>
        </div>
      </template>
    </el-page-header>

    <div class="main-container">
      <!-- 顶部资产卡片 -->
      <el-card class="assets-card eco-card-gradient" shadow="hover">
        <div class="assets-wrapper">
          <div class="assets-left">
            <div class="assets-label">
              <el-icon><Coin /></el-icon>
              可用环保积分
            </div>
            <div class="assets-value">{{ pointsData.availablePoints }}</div>
            <div class="assets-actions">
              <el-button type="primary" round @click="scrollToRewards">
                <el-icon><ShoppingCart /></el-icon> 立即兑换
              </el-button>
              <el-button plain round @click="scrollToTasks">
                <el-icon><Plus /></el-icon> 获取积分
              </el-button>
            </div>
          </div>
          <div class="assets-divider"></div>
          <div class="assets-right">
            <div class="stat-item">
              <div class="stat-val">{{ pointsData.totalPoints }}</div>
              <div class="stat-lbl">累计获得</div>
            </div>
            <div class="stat-item">
              <div class="stat-val">{{ pointsData.consumedPoints }}</div>
              <div class="stat-lbl">累计使用</div>
            </div>
            <div class="stat-item">
              <div class="stat-val">{{ currentLevel.name }}</div>
              <div class="stat-lbl">当前等级</div>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 主要内容区 -->
      <div class="content-area">
        <el-row :gutter="20">
          <!-- 左侧内容 -->
          <el-col :xs="24" :lg="16">
            <!-- 积分体系与等级概览 -->
            <el-row :gutter="16">
              <el-col :span="12">
                <el-card class="info-card compact-card" shadow="hover">
                  <template #header>
                    <div class="card-header compact">
                      <el-icon><InfoFilled /></el-icon>
                      <span>积分体系</span>
                    </div>
                  </template>
                  <div class="compact-content">
                    <p class="intro-text">环保积分是绿源智分为鼓励用户参与垃圾分类和环保行动而设立的奖励机制。</p>
                    <div class="value-show">
                      <div class="value-item">
                        <span class="num">10</span><span class="txt">积分 = 1环保币</span>
                      </div>
                      <div class="value-item">
                        <span class="num">100</span><span class="txt">积分 = ¥1元</span>
                      </div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="12">
                <el-card class="info-card compact-card" shadow="hover">
                  <template #header>
                    <div class="card-header compact">
                      <el-icon><Medal /></el-icon>
                      <span>我的等级</span>
                    </div>
                  </template>
                  <div class="compact-content">
                    <div class="level-badge-large" :style="{ background: currentLevel.color }">
                      <el-icon><component :is="currentLevel.icon" /></el-icon>
                      {{ currentLevel.name }}
                    </div>
                    <div class="level-progress-mini">
                      <el-progress 
                        :percentage="levelProgress" 
                        :stroke-width="8" 
                        :color="currentLevel.color"
                        :show-text="false"
                      />
                      <span class="progress-tip">距离下一级还需 {{ pointsToNextLevel }} 积分</span>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>

            <!-- 权益等级展示 -->
            <el-card class="info-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <div class="header-icon level-icon-bg">
                    <el-icon><Medal /></el-icon>
                  </div>
                  <span>等级权益</span>
                  <el-button link type="primary" size="small" @click="showBenefitsDialog = true">
                    查看详情 <el-icon><ArrowRight /></el-icon>
                  </el-button>
                </div>
              </template>
              <div class="level-cards-mini">
                <div 
                  v-for="level in levels" 
                  :key="level.id" 
                  class="level-card-mini"
                  :class="{ active: level.id === currentLevel.id, reached: level.id <= currentLevel.id }"
                >
                  <div class="level-icon-mini" :style="{ background: level.color }">
                    <el-icon><component :is="level.icon" /></el-icon>
                  </div>
                  <div class="level-name-mini">{{ level.name }}</div>
                  <div class="level-points-mini">≥{{ level.minPoints }}</div>
                </div>
              </div>
            </el-card>

            <!-- 商品展示区 -->
            <el-card class="info-card rewards-card" shadow="hover" id="rewards-section">
              <template #header>
                <div class="card-header">
                  <div class="header-icon reward-icon-bg">
                    <el-icon><Present /></el-icon>
                  </div>
                  <span>权益商城</span>
                  <div class="header-filter">
                    <el-radio-group v-model="rewardCategory" size="small">
                      <el-radio-button label="all">全部</el-radio-button>
                      <el-radio-button label="physical">实物</el-radio-button>
                      <el-radio-button label="virtual">虚拟</el-radio-button>
                      <el-radio-button label="cultural">体验</el-radio-button>
                    </el-radio-group>
                  </div>
                </div>
              </template>
              
              <div class="rewards-grid" v-if="filteredRewards.length > 0">
                <div
                  v-for="(reward, index) in paginatedRewards"
                  :key="reward.id"
                  class="reward-card"
                  :class="{ 'disabled': !reward.canExchange }"
                  :style="{ animationDelay: (index % 8) * 0.05 + 's' }"
                >
                  <div class="reward-img-box">
                    <img :src="reward.image || defaultImage" :alt="reward.name" @error="handleImgError">
                    <div class="reward-tag" v-if="reward.type === 'physical'">实物</div>
                    <div class="reward-tag level-tag" v-if="reward.levelRequired > 1">
                      {{ getLevelNameById(reward.levelRequired) }}
                    </div>
                    <div class="reward-overlay">
                      <el-button
                        type="primary"
                        size="small"
                        round
                        :disabled="!reward.canExchange"
                        @click="redeemReward(reward)"
                      >
                        {{ getExchangeButtonText(reward) }}
                      </el-button>
                    </div>
                  </div>
                  <div class="reward-body">
                    <h4 class="reward-name">{{ reward.name }}</h4>
                    <p class="reward-desc">{{ reward.description }}</p>
                    <div class="reward-footer">
                      <span class="point-cost">
                        <el-icon><Coin /></el-icon>
                        {{ reward.points }}
                      </span>
                      <el-tag
                        :type="getExchangeTagType(reward)"
                        size="small"
                        effect="dark"
                      >
                        {{ getExchangeTagText(reward) }}
                      </el-tag>
                    </div>
                  </div>
                </div>
              </div>
              
              <el-empty v-else description="暂无相关权益" />
              
              <!-- 分页 -->
              <div class="pagination-wrapper" v-if="filteredRewards.length > pageSize">
                <el-pagination
                  v-model:current-page="currentPage"
                  :page-size="pageSize"
                  :total="filteredRewards.length"
                  layout="prev, pager, next, total"
                  background
                  @current-change="handlePageChange"
                />
              </div>
            </el-card>
          </el-col>

          <!-- 右侧边栏 - 使用标签页整合 -->
          <el-col :xs="24" :lg="8">
            <el-card class="sidebar-main-card" shadow="hover" id="tasks-section">
              <el-tabs v-model="activeSidebarTab" class="sidebar-tabs">
                <el-tab-pane label="任务" name="tasks">
                  <!-- 积分任务 -->
                  <div class="tasks-list-mini">
                    <div class="task-item-mini" v-for="task in taskList" :key="task.id" @click="task.action">
                      <div class="task-icon-mini" :class="task.type">
                        <el-icon><component :is="task.icon" /></el-icon>
                      </div>
                      <div class="task-info-mini">
                        <span class="task-title-mini">{{ task.title }}</span>
                        <span class="task-points-mini">+{{ task.points }}</span>
                      </div>
                      <el-tag :type="task.completed ? 'info' : 'success'" size="small" effect="dark">
                        {{ task.btnText }}
                      </el-tag>
                    </div>
                  </div>
                </el-tab-pane>
                
                <el-tab-pane label="激励" name="incentives">
                  <!-- 环保激励 -->
                  <div class="incentive-list-mini">
                    <div class="incentive-item-mini" v-for="item in incentives" :key="item.id">
                      <div class="incentive-icon-mini" :style="{ background: item.color }">
                        <el-icon><component :is="item.icon" /></el-icon>
                      </div>
                      <div class="incentive-info-mini">
                        <span class="title">{{ item.title }}</span>
                        <span class="reward">+{{ item.reward }}积分</span>
                      </div>
                    </div>
                  </div>
                </el-tab-pane>
                
                <el-tab-pane label="规则" name="rules">
                  <!-- 兑换规则 -->
                  <div class="rules-list-mini">
                    <div class="rule-item-mini" v-for="(rule, index) in exchangeRules" :key="index">
                      <span class="rule-num">{{ index + 1 }}</span>
                      <span class="rule-text">{{ rule.title }}</span>
                    </div>
                  </div>
                </el-tab-pane>
                
                <el-tab-pane label="明细" name="history">
                  <!-- 收支明细 -->
                  <div class="history-list" v-if="recentHistory.length > 0">
                    <div class="history-item" v-for="item in recentHistory" :key="item.date + item.name">
                      <div class="history-icon" :class="item.type">
                        <el-icon v-if="item.type === 'earn'"><Plus /></el-icon>
                        <el-icon v-else><Minus /></el-icon>
                      </div>
                      <div class="history-info">
                        <span class="history-name">{{ item.name }}</span>
                        <span class="history-date">{{ item.date }}</span>
                      </div>
                      <div class="history-points" :class="item.type">
                        {{ item.type === 'earn' ? '+' : '-' }}{{ item.points }}
                      </div>
                    </div>
                  </div>
                  <el-empty v-else description="暂无记录" :image-size="60" />
                </el-tab-pane>
                
                <el-tab-pane label="权益" name="benefits">
                  <!-- 当前等级权益 -->
                  <div class="benefits-mini">
                    <div class="benefit-mini" v-for="benefit in currentLevel.benefits" :key="benefit">
                      <el-icon class="check"><Check /></el-icon>
                      <span>{{ benefit }}</span>
                    </div>
                  </div>
                </el-tab-pane>
              </el-tabs>
            </el-card>

            <!-- 快捷入口 - 保持独立 -->
            <el-card class="sidebar-card quick-actions" shadow="hover">
              <template #header>
                <div class="card-header">
                  <div class="header-icon action-icon-bg">
                    <el-icon><Lightning /></el-icon>
                  </div>
                  <span>快捷入口</span>
                </div>
              </template>
              <div class="action-grid">
                <div class="action-item" @click="jumpToThrow">
                  <div class="action-icon throw">
                    <el-icon><Delete /></el-icon>
                  </div>
                  <span>模拟投掷</span>
                </div>
                <div class="action-item" @click="jumpToBlindBox">
                  <div class="action-icon box">
                    <el-icon><Present /></el-icon>
                  </div>
                  <span>垃圾盲盒</span>
                </div>
                <div class="action-item" @click="jumpToCarbon">
                  <div class="action-icon carbon">
                    <el-icon><DataLine /></el-icon>
                  </div>
                  <span>碳足迹</span>
                </div>
                <div class="action-item" @click="showInviteDialog = true">
                  <div class="action-icon invite">
                    <el-icon><Share /></el-icon>
                  </div>
                  <span>邀请好友</span>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </div>

    <!-- 兑换确认弹窗 -->
    <el-dialog v-model="showPointsDialog" title="确认兑换" width="400px" align-center class="eco-dialog">
      <div class="confirm-content" v-if="selectedReward">
        <div class="confirm-img-wrapper">
          <img :src="selectedReward.image || defaultImage" class="confirm-img" @error="handleImgError" />
        </div>
        <p class="confirm-text">确定消耗 <strong class="highlight-points">{{ selectedReward.points }}</strong> 积分兑换</p>
        <p class="confirm-name">"{{ selectedReward.name }}" 吗？</p>
        <div class="confirm-balance">
          当前余额: <span>{{ pointsData.availablePoints }}</span> 积分
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showPointsDialog = false" round>取消</el-button>
          <el-button 
            type="primary" 
            @click="confirmRedeem" 
            :disabled="pointsData.availablePoints < selectedReward?.points"
            round
          >
            确认兑换
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 邀请好友弹窗 -->
    <el-dialog v-model="showInviteDialog" title="邀请好友" width="420px" align-center class="eco-dialog">
      <div class="invite-box">
        <p class="invite-tip">邀请好友注册，双方各得 <span class="highlight-points">200</span> 积分</p>
        <div class="qr-box">
          <canvas ref="qrcodeCanvas"></canvas>
        </div>
        <div class="link-box">
          <el-input v-model="inviteLink" readonly size="large">
            <template #append>
              <el-button @click="copyInviteLink">复制</el-button>
            </template>
          </el-input>
        </div>
        <div class="invite-rewards">
          <div class="reward-item">
            <el-icon><User /></el-icon>
            <span>好友得 200 积分</span>
          </div>
          <div class="reward-item">
            <el-icon><Coin /></el-icon>
            <span>您得 200 积分</span>
          </div>
        </div>
      </div>
    </el-dialog>
    
    <!-- 挑战弹窗 -->
    <el-dialog title="选择挑战模式" v-model="showChallengeDialog" width="380px" align-center class="eco-dialog">
      <div class="challenge-options">
        <div class="c-option" @click="jumpToThrow">
          <div class="c-icon throw">
            <el-icon><Delete /></el-icon>
          </div>
          <span>模拟投掷</span>
        </div>
        <div class="c-option" @click="jumpToBlindBox">
          <div class="c-icon box">
            <el-icon><Present /></el-icon>
          </div>
          <span>垃圾盲盒</span>
        </div>
      </div>
    </el-dialog>

    <!-- 全部权益弹窗 -->
    <el-dialog v-model="showBenefitsDialog" title="等级权益详情" width="600px" align-center class="eco-dialog">
      <div class="benefits-dialog-content">
        <el-tabs v-model="activeLevelTab">
          <el-tab-pane 
            v-for="level in levels" 
            :key="level.id" 
            :name="level.id"
          >
            <template #label>
              <span class="level-tab-label">
                <el-icon><component :is="level.icon" /></el-icon>
                {{ level.name }}
              </span>
            </template>
            <div class="level-detail">
              <div class="level-badge" :style="{ background: level.color }">
                <el-icon><component :is="level.icon" /></el-icon>
                {{ level.name }}
              </div>
              <div class="level-require">
                升级所需: ≥{{ level.minPoints }} 积分
              </div>
              <div class="level-benefits-list">
                <h4>专属权益</h4>
                <div class="benefit-item" v-for="benefit in level.benefits" :key="benefit">
                  <el-icon class="check-icon"><Check /></el-icon>
                  <span>{{ benefit }}</span>
                </div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { 
  Coin, Document, ShoppingCart, Present, Trophy, Share, 
  UserFilled, Delete, Medal, Star, Plus, Minus, Check,
  InfoFilled, TrendCharts, Wallet, Flag, Lightning, Sunrise,
  ArrowRight, ArrowDown, DataLine, ChatDotRound, Grape, Camera, Calendar, User
} from '@element-plus/icons-vue'
import QRCode from 'qrcode'
import { ElMessage } from 'element-plus'
import { virtualWalletAPI, levelAPI, rewardAPI, checkInAPI } from '@/api/garbage'

export default {
  name: 'LoyaltyProgram',
  components: {
    Coin, Document, ShoppingCart, Present, Trophy, Share,
    UserFilled, Delete, Medal, Star, Plus, Minus, Check,
    InfoFilled, TrendCharts, Wallet, Flag, Lightning, Sunrise,
    ArrowRight, ArrowDown, DataLine, ChatDotRound, Grape, Camera, Calendar, User
  },
  setup() {
    const router = useRouter()
    const activeTab = ref('rewards')
    const activeSidebarTab = ref('tasks')
    const rewardCategory = ref('all')
    const currentPage = ref(1)
    const pageSize = ref(8)
    const activeLevelTab = ref(1)

    const showPointsDialog = ref(false)
    const showInviteDialog = ref(false)
    const showChallengeDialog = ref(false)
    const showBenefitsDialog = ref(false)

    const inviteLink = ref('https://garbage-sort.example.com/register?ref=' + (localStorage.getItem('userId') || 'anonymous'))
    const qrcodeCanvas = ref(null)
    const defaultImage = '/images/default-reward.png'

    // 从后端获取的数据
    const levelConfigs = ref([])
    const userLevelInfo = ref(null)
    
    const selectedReward = ref(null)
    
    const pointsData = reactive({
      totalPoints: 0,
      availablePoints: 0,
      consumedPoints: 0
    })
    
    const historyData = reactive({
      earning: [],
      consumption: []
    })
    
    const rewardsList = ref([])
    
    const earnMethods = [
      { id: 1, name: '垃圾分类识别', icon: 'Camera', points: 10, color: '#67c23a' },
      { id: 2, name: '邀请好友注册', icon: 'UserFilled', points: 200, color: '#409eff' },
      { id: 3, name: '分享成就', icon: 'Share', points: 100, color: '#e6a23c' },
      { id: 4, name: '每日签到', icon: 'Calendar', points: 10, color: '#f56c6c' },
      { id: 5, name: '参与挑战', icon: 'Trophy', points: 50, color: '#909399' },
      { id: 6, name: '社区互动', icon: 'ChatDotRound', points: 20, color: '#c71585' }
    ]

    // 从后端获取的等级配置
    const levels = computed(() => {
      if (levelConfigs.value.length === 0) {
        // 默认等级配置
        return [
          { id: 1, name: '环保新手', minPoints: 0, color: '#909399', icon: 'Star', benefits: ['基础积分奖励', '参与环保活动'] },
          { id: 2, name: '环保学徒', minPoints: 500, color: '#67c23a', icon: 'Medal', benefits: ['5%积分加成', '专属环保任务', '优先客服支持'] },
          { id: 3, name: '环保达人', minPoints: 2000, color: '#409eff', icon: 'Trophy', benefits: ['10%积分加成', '专属兑换商品', '生日双倍积分', '优先体验新功能'] },
          { id: 4, name: '环保先锋', minPoints: 5000, color: '#e6a23c', icon: 'Sunrise', benefits: ['15%积分加成', '专属兑换商品', '生日双倍积分', '每月免费盲盒', '线下活动优先报名'] },
          { id: 5, name: '环保大师', minPoints: 10000, color: '#f56c6c', icon: 'Grape', benefits: ['20%积分加成', '专属兑换商品', '生日双倍积分', '每周免费盲盒', '线下活动VIP席位', '专属客服通道'] },
          { id: 6, name: '环保传奇', minPoints: 20000, color: '#9B59B6', icon: 'Medal', benefits: ['30%积分加成', '所有商品兑换权限', '永久双倍积分', '每日免费盲盒', '线下活动VIP席位', '专属客服通道', '年度环保大使称号'] }
        ]
      }
      return levelConfigs.value.map(config => ({
        id: config.level,
        name: config.levelName,
        minPoints: config.minPoints,
        color: config.color || '#909399',
        icon: config.icon || 'Star',
        benefits: config.benefits ? JSON.parse(config.benefits) : []
      }))
    })

    const exchangeRules = [
      { title: '积分有效期', description: '积分自获得之日起有效期为12个月，逾期未使用将被清零' },
      { title: '兑换限制', description: '每日最多兑换5次，部分商品有等级和限购要求' },
      { title: '积分返还', description: '兑换商品后如退款，积分将原路返还到账户' },
      { title: '等级要求', description: '部分高价值商品需要达到对应等级方可兑换' }
    ]

    const incentives = [
      { id: 1, title: '正确分类', description: '每次正确分类垃圾', reward: 10, color: '#67c23a', icon: 'Check' },
      { id: 2, title: '连续签到', description: '连续7天签到', reward: 100, color: '#409eff', icon: 'Calendar' },
      { id: 3, title: '邀请好友', description: '成功邀请好友注册', reward: 200, color: '#e6a23c', icon: 'UserFilled' },
      { id: 4, title: '分享环保', description: '分享环保知识到社交平台', reward: 50, color: '#f56c6c', icon: 'Share' }
    ]

    // 当前等级（从后端获取或计算）
    const currentLevel = computed(() => {
      if (userLevelInfo.value) {
        return {
          id: userLevelInfo.value.currentLevel,
          name: userLevelInfo.value.levelName,
          color: userLevelInfo.value.levelColor || '#909399',
          icon: userLevelInfo.value.levelIcon || 'Star',
          benefits: userLevelInfo.value.benefits || []
        }
      }
      // 根据积分计算当前等级
      const sortedLevels = [...levels.value].sort((a, b) => b.minPoints - a.minPoints)
      for (const level of sortedLevels) {
        if (pointsData.totalPoints >= level.minPoints) {
          return level
        }
      }
      return levels.value[0] || { id: 1, name: '环保新手', color: '#909399', icon: 'Star', benefits: [] }
    })

    // 等级进度
    const levelProgress = computed(() => {
      if (userLevelInfo.value) {
        return userLevelInfo.value.progressPercentage || 0
      }
      const currentIdx = levels.value.findIndex(l => l.id === currentLevel.value.id)
      if (currentIdx === -1 || currentIdx === levels.value.length - 1) return 100
      const currentMin = levels.value[currentIdx].minPoints
      const nextMin = levels.value[currentIdx + 1]?.minPoints || currentMin
      if (nextMin <= currentMin) return 100
      return Math.min(100, Math.round(((pointsData.totalPoints - currentMin) / (nextMin - currentMin)) * 100))
    })

    // 距离下一级所需积分
    const pointsToNextLevel = computed(() => {
      if (userLevelInfo.value) {
        return userLevelInfo.value.pointsToNextLevel || 0
      }
      const currentIdx = levels.value.findIndex(l => l.id === currentLevel.value.id)
      if (currentIdx === -1 || currentIdx === levels.value.length - 1) return 0
      return Math.max(0, levels.value[currentIdx + 1].minPoints - pointsData.totalPoints)
    })
    
    const taskList = ref([
      { 
        id: 1, type: 'daily', icon: 'Calendar', title: '每日签到', desc: '连续登录获取更多奖励', 
        points: 10, btnText: '签到', action: () => handleCheckIn(), completed: false 
      },
      { 
        id: 2, type: 'invite', icon: 'UserFilled', title: '邀请好友', desc: '邀请好友注册使用', 
        points: 200, btnText: '去邀请', action: () => showInviteDialog.value = true, completed: false 
      },
      { 
        id: 3, type: 'share', icon: 'Share', title: '分享成就', desc: '分享你的碳足迹海报', 
        points: 100, btnText: '去分享', action: () => router.push('/carbon'), completed: false 
      },
      { 
        id: 4, type: 'challenge', icon: 'Trophy', title: '参与挑战', desc: '完成垃圾分类挑战', 
        points: 50, btnText: '去挑战', action: () => showChallengeDialog.value = true, completed: false 
      },
      { 
        id: 5, type: 'classify', icon: 'Camera', title: '分类识别', desc: '拍照识别垃圾种类', 
        points: 10, btnText: '去识别', action: () => router.push('/image'), completed: false 
      }
    ])

    const checkInStatus = reactive({
      todayCheckedIn: false,
      continuousDays: 0,
      totalCheckIns: 0,
      totalCheckInPoints: 0
    })

    const handleCheckIn = async () => {
      try {
        const res = await checkInAPI.checkIn()
        if (res.data.success) {
          ElMessage.success(`签到成功！获得 ${res.data.points} 积分，已连续签到 ${res.data.continuousDays} 天`)
          checkInStatus.todayCheckedIn = true
          checkInStatus.continuousDays = res.data.continuousDays
          const task = taskList.value.find(t => t.id === 1)
          if (task) {
            task.completed = true
            task.btnText = '已签到'
          }
          await loadData()
        } else {
          ElMessage.warning(res.data.message || '签到失败')
        }
      } catch (error) {
        console.error('签到失败', error)
        ElMessage.error('签到失败，请稍后重试')
      }
    }

    const loadCheckInStatus = async () => {
      try {
        const res = await checkInAPI.getStatus()
        if (res.data.success) {
          Object.assign(checkInStatus, res.data)
          const task = taskList.value.find(t => t.id === 1)
          if (task) {
            task.completed = res.data.todayCheckedIn
            task.btnText = res.data.todayCheckedIn ? '已签到' : '签到'
            if (res.data.continuousDays > 0) {
              task.desc = `已连续签到 ${res.data.continuousDays} 天`
            }
          }
        }
      } catch (error) {
        console.error('获取签到状态失败', error)
      }
    }

    const filteredRewards = computed(() => {
      if (rewardCategory.value === 'all') return rewardsList.value
      return rewardsList.value.filter(r => r.type === rewardCategory.value)
    })
    
    const paginatedRewards = computed(() => {
      const start = (currentPage.value - 1) * pageSize.value
      return filteredRewards.value.slice(start, start + pageSize.value)
    })
    
    const recentHistory = computed(() => {
      const all = [...historyData.earning, ...historyData.consumption]
      return all.sort((a, b) => new Date(b.date) - new Date(a.date)).slice(0, 5)
    })

    const loadData = async () => {
      try {
        // 并行加载等级配置、用户等级信息和商品列表
        const [levelConfigsRes, levelInfoRes, rewardsRes, walletRes] = await Promise.all([
          levelAPI.getAllLevelConfigs().catch(() => ({ data: [] })),
          levelAPI.getUserLevelInfo().catch(() => ({ data: null })),
          rewardAPI.getAvailableRewards().catch(() => ({ data: [] })),
          virtualWalletAPI?.getWallet?.().catch(() => ({ data: null }))
        ])

        // 处理等级配置
        levelConfigs.value = Array.isArray(levelConfigsRes.data) ? levelConfigsRes.data : []

        // 处理用户等级信息
        userLevelInfo.value = levelInfoRes.data
        if (userLevelInfo.value) {
          pointsData.totalPoints = userLevelInfo.value.totalPoints || 0
          pointsData.availablePoints = userLevelInfo.value.availablePoints || 0
          pointsData.consumedPoints = userLevelInfo.value.consumedPoints || 0
        }

        // 处理钱包信息（作为备用）
        const wallet = walletRes?.data
        if (wallet) {
          // 如果后端返回了新的积分字段，使用它们
          if (wallet.points !== undefined) {
            pointsData.availablePoints = wallet.points
          }
          if (wallet.totalPoints !== undefined) {
            pointsData.totalPoints = wallet.totalPoints
          }
          if (wallet.consumedPoints !== undefined) {
            pointsData.consumedPoints = wallet.consumedPoints
          }
        }

        // 处理商品列表
        const rewards = Array.isArray(rewardsRes.data) ? rewardsRes.data : []
        rewardsList.value = rewards.map(reward => ({
          id: reward.id,
          type: reward.type?.toLowerCase() || 'physical',
          name: reward.name,
          description: reward.description,
          points: reward.points,
          image: reward.imageUrl ? `/images/rewards/${reward.imageUrl}` : '/images/default-reward.png',
          levelRequired: reward.levelRequired,
          canExchange: reward.canExchange,
          levelSufficient: reward.levelSufficient,
          pointsSufficient: reward.pointsSufficient,
          stock: reward.stock,
          inStock: reward.inStock
        }))

        // 加载积分记录
        await loadPointsRecords()

        // 加载兑换记录
        await loadExchangeRecords()

      } catch (e) {
        console.error('加载数据失败', e)
        // 使用默认数据
        pointsData.totalPoints = 0
        pointsData.availablePoints = 0
        pointsData.consumedPoints = 0
      }
    }

    // 加载积分记录
    const loadPointsRecords = async () => {
      try {
        const res = await levelAPI.getUserPointsRecords(0, 10)
        const records = Array.isArray(res.data?.content) ? res.data.content : Array.isArray(res.data) ? res.data : []

        historyData.earning = records
          .filter(r => r.type === 'EARN')
          .map(r => ({
            date: r.createdAt?.split('T')[0] || new Date().toISOString().split('T')[0],
            name: r.description || r.source || '获得积分',
            points: r.points,
            type: 'earn'
          }))

        historyData.consumption = records
          .filter(r => r.type === 'CONSUME')
          .map(r => ({
            date: r.createdAt?.split('T')[0] || new Date().toISOString().split('T')[0],
            name: r.description || '消耗积分',
            points: Math.abs(r.points),
            type: 'consume'
          }))
      } catch (e) {
        console.error('加载积分记录失败', e)
        historyData.earning = []
        historyData.consumption = []
      }
    }

    // 加载兑换记录
    const loadExchangeRecords = async () => {
      try {
        const res = await rewardAPI.getUserExchangeRecords()
        const exchanges = Array.isArray(res.data) ? res.data : []

        // 将兑换记录添加到消费记录中
        const exchangeConsumptions = exchanges
          .filter(e => e.status !== 'CANCELLED')
          .map(e => ({
            date: e.exchangeTime?.split('T')[0] || new Date().toISOString().split('T')[0],
            name: `兑换 ${e.rewardName}`,
            points: e.points,
            type: 'consume'
          }))

        historyData.consumption = [...historyData.consumption, ...exchangeConsumptions]
      } catch (e) {
        console.error('加载兑换记录失败', e)
      }
    }

    const handlePageChange = (page) => {
      currentPage.value = page
      window.scrollTo({ top: 400, behavior: 'smooth' })
    }

    const redeemReward = (reward) => {
      selectedReward.value = reward
      showPointsDialog.value = true
    }
    
    const confirmRedeem = async () => {
      if (!selectedReward.value) return

      // 先检查是否可以兑换
      try {
        const checkRes = await rewardAPI.checkCanExchange(selectedReward.value.id)
        const checkData = checkRes.data

        if (checkData && !checkData.canExchange) {
          if (!checkData.levelSufficient) {
            ElMessage.warning(`等级不足，需要达到 ${selectedReward.value.levelRequired} 级`)
          } else if (!checkData.pointsSufficient) {
            ElMessage.warning('积分不足')
          } else if (!checkData.inStock) {
            ElMessage.warning('商品库存不足')
          } else {
            ElMessage.warning(checkData.message || '暂不可兑换')
          }
          return
        }
      } catch (e) {
        console.error('检查兑换资格失败', e)
      }

      // 执行兑换
      try {
        const res = await rewardAPI.exchangeReward(selectedReward.value.id)
        const result = res.data

        if (result.success) {
          // 更新积分数据
          pointsData.availablePoints = result.remainingPoints || (pointsData.availablePoints - selectedReward.value.points)
          pointsData.consumedPoints += selectedReward.value.points

          // 添加到消费记录
          historyData.consumption.unshift({
            date: new Date().toISOString().split('T')[0],
            name: `兑换 ${selectedReward.value.name}`,
            points: selectedReward.value.points,
            type: 'consume'
          })

          ElMessage.success(result.message || '兑换成功！')
          showPointsDialog.value = false

          // 刷新数据
          await loadData()
        } else {
          ElMessage.error(result.message || '兑换失败')
        }
      } catch (e) {
        console.error('兑换失败', e)
        ElMessage.error(e.response?.data?.message || '兑换失败，请稍后重试')
      }
    }
    
    const copyInviteLink = () => {
      navigator.clipboard.writeText(inviteLink.value)
        .then(() => ElMessage.success('已复制到剪贴板'))
        .catch(() => ElMessage.error('复制失败'))
    }
    
    const generateQRCode = () => {
      nextTick(() => {
        if (qrcodeCanvas.value) {
          QRCode.toCanvas(qrcodeCanvas.value, inviteLink.value, { width: 160, margin: 2 }, (error) => {
            if (error) console.error(error)
          })
        }
      })
    }
    
    const scrollToRewards = () => {
      document.getElementById('rewards-section')?.scrollIntoView({ behavior: 'smooth' })
    }
    
    const scrollToTasks = () => {
      activeSidebarTab.value = 'tasks'
      setTimeout(() => {
        document.getElementById('tasks-section')?.scrollIntoView({ behavior: 'smooth' })
      }, 100)
    }

    const goBack = () => router.go(-1)
    const jumpToThrow = () => { showChallengeDialog.value = false; router.push('/throw') }
    const jumpToBlindBox = () => { showChallengeDialog.value = false; router.push('/blindbox') }
    const jumpToCarbon = () => router.push('/carbon')
    const handleImgError = (e) => { e.target.src = defaultImage }

    // 根据等级ID获取等级名称
    const getLevelNameById = (levelId) => {
      const level = levels.value.find(l => l.id === levelId)
      return level ? level.name : `Lv.${levelId}`
    }

    // 获取兑换按钮文字
    const getExchangeButtonText = (reward) => {
      if (!reward.canExchange) {
        if (!reward.levelSufficient) {
          return '等级不足'
        } else if (!reward.pointsSufficient) {
          return '积分不足'
        } else if (!reward.inStock) {
          return '缺货'
        }
        return '不可兑换'
      }
      return '兑换'
    }

    // 获取兑换标签类型
    const getExchangeTagType = (reward) => {
      if (!reward.canExchange) {
        if (!reward.levelSufficient) return 'warning'
        if (!reward.pointsSufficient) return 'info'
        if (!reward.inStock) return 'danger'
        return 'info'
      }
      return 'success'
    }

    // 获取兑换标签文字
    const getExchangeTagText = (reward) => {
      if (!reward.canExchange) {
        if (!reward.levelSufficient) {
          return `需${getLevelNameById(reward.levelRequired)}`
        } else if (!reward.pointsSufficient) {
          return '积分不足'
        } else if (!reward.inStock) {
          return '缺货'
        }
        return '不可兑换'
      }
      return '可兑换'
    }

    watch(showInviteDialog, (val) => {
      if (val) generateQRCode()
    })

    watch(rewardCategory, () => {
      currentPage.value = 1
    })

    onMounted(() => {
      loadData()
      loadCheckInStatus()
    })

    return {
      activeTab, activeSidebarTab, rewardCategory, currentPage, pageSize, activeLevelTab,
      showPointsDialog, showInviteDialog, showChallengeDialog, showBenefitsDialog,
      pointsData, taskList, filteredRewards, paginatedRewards, recentHistory,
      selectedReward, inviteLink, qrcodeCanvas, defaultImage,
      earnMethods, levels, exchangeRules, incentives,
      currentLevel, levelProgress, pointsToNextLevel,
      checkInStatus, handleCheckIn,
      redeemReward, confirmRedeem, copyInviteLink, handlePageChange,
      goBack, jumpToThrow, jumpToBlindBox, jumpToCarbon, scrollToRewards, scrollToTasks, handleImgError,
      getLevelNameById, getExchangeButtonText, getExchangeTagType, getExchangeTagText
    }
  }
}
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Noto+Sans+SC:wght@300;400;500;600;700&display=swap');

.loyalty-program {
  min-height: 100vh;
  background: #f0f5f0;
  padding-bottom: 60px;
  position: relative;
  overflow: hidden;
  font-family: 'Noto Sans SC', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
}

/* 装饰背景 */
.eco-bg-pattern {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(circle at 20% 20%, rgba(103, 194, 58, 0.03) 0%, transparent 50%),
    radial-gradient(circle at 80% 80%, rgba(64, 158, 255, 0.03) 0%, transparent 50%),
    radial-gradient(circle at 50% 50%, rgba(230, 162, 60, 0.02) 0%, transparent 50%);
  pointer-events: none;
  z-index: 0;
}

.eco-leaf {
  position: fixed;
  width: 120px;
  height: 120px;
  opacity: 0.08;
  pointer-events: none;
  z-index: 0;
}

.eco-leaf.leaf-1 {
  top: 10%;
  right: 5%;
  background: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'%3E%3Cpath fill='%2367c23a' d='M50 10 Q80 30 90 60 Q70 70 50 90 Q30 70 10 60 Q20 30 50 10Z'/%3E%3C/svg%3E") no-repeat center;
  animation: float 8s ease-in-out infinite;
}

.eco-leaf.leaf-2 {
  bottom: 20%;
  left: 3%;
  width: 80px;
  height: 80px;
  background: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'%3E%3Cpath fill='%23409eff' d='M50 10 Q80 30 90 60 Q70 70 50 90 Q30 70 10 60 Q20 30 50 10Z'/%3E%3C/svg%3E") no-repeat center;
  animation: float 10s ease-in-out infinite reverse;
}

.eco-circle {
  position: fixed;
  border-radius: 50%;
  opacity: 0.05;
  pointer-events: none;
  z-index: 0;
}

.eco-circle.circle-1 {
  width: 300px;
  height: 300px;
  background: #67c23a;
  top: -100px;
  right: -100px;
}

.eco-circle.circle-2 {
  width: 200px;
  height: 200px;
  background: #409eff;
  bottom: 10%;
  left: -50px;
}

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(5deg); }
}

/* 页面头部 */
.custom-page-header {
  background: #fff;
  padding: 12px 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
  position: relative;
  z-index: 1;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 10px;
}

.main-text {
  font-weight: 600;
  font-size: 18px;
  color: #303133;
}

/* 主容器 */
.main-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
  position: relative;
  z-index: 1;
}

/* 通用卡片样式 */
.eco-card-gradient {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 50%, #a3d97a 100%);
  color: #fff;
  border: none;
  border-radius: 16px;
  margin-bottom: 24px;
  transition: transform 0.3s, box-shadow 0.3s;
}

.eco-card-gradient:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 24px rgba(103, 194, 58, 0.25);
}

.info-card, .sidebar-card {
  border-radius: 16px;
  margin-bottom: 20px;
  border: none;
  transition: transform 0.3s, box-shadow 0.3s;
}

.info-card:hover, .sidebar-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(0,0,0,0.06);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: 600;
  font-size: 16px;
  color: #303133;
}

.header-icon {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  color: #fff;
}

.eco-icon-bg { background: linear-gradient(135deg, #67c23a, #85ce61); }
.level-icon-bg { background: linear-gradient(135deg, #e6a23c, #f0c78a); }
.rule-icon-bg { background: linear-gradient(135deg, #409eff, #79bbff); }
.incentive-icon-bg { background: linear-gradient(135deg, #f56c6c, #f89898); }
.reward-icon-bg { background: linear-gradient(135deg, #909399, #b1b3b8); }
.task-icon-bg { background: linear-gradient(135deg, #c71585, #e066a0); }
.action-icon-bg { background: linear-gradient(135deg, #67c23a, #85ce61); }
.history-icon-bg { background: linear-gradient(135deg, #409eff, #79bbff); }
.benefit-icon-bg { background: linear-gradient(135deg, #e6a23c, #f0c78a); }

/* 资产卡片 */
.assets-card .assets-wrapper {
  display: flex;
  align-items: center;
  padding: 10px;
}

.assets-left {
  flex: 1;
}

.assets-label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.assets-value {
  font-size: 42px;
  font-weight: 700;
  margin-bottom: 16px;
  text-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.assets-actions {
  display: flex;
  gap: 12px;
}

.assets-actions .el-button {
  font-weight: 500;
}

.assets-divider {
  width: 1px;
  height: 70px;
  background: rgba(255,255,255,0.25);
  margin: 0 30px;
}

.assets-right {
  display: flex;
  gap: 30px;
}

.stat-item {
  text-align: center;
}

.stat-val {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 4px;
}

.stat-lbl {
  font-size: 12px;
  opacity: 0.85;
}

/* 积分体系说明 */
.points-system {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.system-intro p {
  color: #606266;
  line-height: 1.8;
  font-size: 14px;
  margin: 0;
}

.earn-methods h4, .points-value h4 {
  font-size: 14px;
  color: #303133;
  margin: 0 0 12px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.method-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.method-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 10px;
  transition: all 0.2s;
}

.method-item:hover {
  background: #ecf5ff;
  transform: translateX(4px);
}

.method-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
}

.method-info {
  display: flex;
  flex-direction: column;
}

.method-name {
  font-size: 13px;
  color: #303133;
  font-weight: 500;
}

.method-points {
  font-size: 12px;
  color: #67c23a;
  font-weight: 600;
}

.value-grid {
  display: flex;
  gap: 30px;
}

.value-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  background: linear-gradient(135deg, #f5f7fa, #fff);
  border-radius: 10px;
  border: 1px solid #ebeef5;
}

.value-num {
  font-size: 20px;
  font-weight: 700;
  color: #67c23a;
}

.value-unit {
  font-size: 13px;
  color: #909399;
}

.value-arrow {
  color: #c0c4cc;
}

.value-result {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

/* 权益等级 */
.level-display {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.level-progress {
  display: flex;
  align-items: center;
  gap: 16px;
}

.current-level-badge {
  padding: 8px 16px;
  border-radius: 20px;
  color: #fff;
  font-weight: 600;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 6px;
  white-space: nowrap;
}

.progress-bar-wrapper {
  flex: 1;
}

.progress-bar {
  height: 10px;
  background: #ebeef5;
  border-radius: 5px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  border-radius: 5px;
  transition: width 0.5s ease;
}

.progress-text {
  font-size: 12px;
  color: #909399;
  margin-top: 6px;
}

.level-cards {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  padding-bottom: 8px;
}

.level-card {
  flex: 0 0 auto;
  width: 130px;
  padding: 15px 10px;
  background: #f5f7fa;
  border-radius: 12px;
  text-align: center;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.level-card.reached {
  background: #fff;
}

.level-card.active {
  border-color: #67c23a;
  background: linear-gradient(135deg, #f0f9eb, #fff);
}

.level-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 6px 16px rgba(0,0,0,0.1);
}

.level-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 8px;
  color: #fff;
  font-size: 20px;
}

.level-name {
  font-weight: 600;
  font-size: 13px;
  color: #303133;
  margin-bottom: 4px;
}

.level-requirement {
  font-size: 11px;
  color: #909399;
  margin-bottom: 8px;
}

.level-benefits {
  display: flex;
  flex-direction: column;
  gap: 4px;
  align-items: center;
}

.level-benefits .el-tag {
  font-size: 10px;
  padding: 0 6px;
}

/* 兑换规则 */
.exchange-rules {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.rule-item {
  display: flex;
  gap: 14px;
  align-items: flex-start;
}

.rule-number {
  width: 26px;
  height: 26px;
  background: linear-gradient(135deg, #67c23a, #85ce61);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 600;
  font-size: 13px;
  flex-shrink: 0;
}

.rule-title {
  font-weight: 600;
  font-size: 14px;
  color: #303133;
  margin-bottom: 4px;
}

.rule-desc {
  font-size: 13px;
  color: #909399;
  line-height: 1.5;
}

/* 环保激励机制 */
.incentive-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.incentive-highlight {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: linear-gradient(135deg, #f0f9eb, #e1f3d8);
  border-radius: 12px;
  border: 1px solid #c8e6c9;
}

.highlight-icon {
  width: 50px;
  height: 50px;
  background: #67c23a;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 26px;
}

.highlight-text h4 {
  margin: 0 0 4px;
  font-size: 16px;
  color: #303133;
}

.highlight-text p {
  margin: 0;
  font-size: 13px;
  color: #67c23a;
}

.incentive-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.incentive-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 10px;
  transition: all 0.2s;
}

.incentive-item:hover {
  background: #fff;
  box-shadow: 0 4px 12px rgba(0,0,0,0.06);
  transform: translateX(4px);
}

.incentive-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 20px;
  flex-shrink: 0;
}

.incentive-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.incentive-title {
  font-weight: 600;
  font-size: 13px;
  color: #303133;
}

.incentive-desc {
  font-size: 11px;
  color: #909399;
}

.incentive-reward {
  font-size: 12px;
  color: #67c23a;
  font-weight: 600;
}

/* 商品展示 */
.header-filter {
  margin-left: auto;
}

.rewards-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.reward-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid #ebeef5;
  transition: all 0.3s;
  animation: fadeInUp 0.4s ease backwards;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.reward-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 24px rgba(0,0,0,0.1);
  border-color: #67c23a;
}

.reward-card.disabled {
  opacity: 0.7;
}

.reward-card.disabled .reward-img-box img {
  filter: grayscale(50%);
}

.reward-tag.level-tag {
  background: rgba(230, 162, 60, 0.9);
  left: 10px;
  right: auto;
}

.reward-img-box {
  height: 130px;
  background: linear-gradient(135deg, #f5f7fa, #fff);
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.reward-img-box img {
  max-width: 90%;
  max-height: 90%;
  object-fit: contain;
  transition: transform 0.3s;
}

.reward-card:hover .reward-img-box img {
  transform: scale(1.08);
}

.reward-tag {
  position: absolute;
  top: 10px;
  right: 10px;
  background: rgba(103, 194, 58, 0.9);
  color: #fff;
  font-size: 11px;
  padding: 3px 8px;
  border-radius: 4px;
}

.reward-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}

.reward-card:hover .reward-overlay {
  opacity: 1;
}

.reward-body {
  padding: 14px;
}

.reward-name {
  margin: 0 0 6px;
  font-size: 14px;
  color: #303133;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.reward-desc {
  font-size: 12px;
  color: #909399;
  margin: 0 0 12px;
  height: 32px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
}

.reward-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.point-cost {
  color: #f56c6c;
  font-weight: 700;
  font-size: 16px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.point-cost .unit {
  font-size: 12px;
  font-weight: normal;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

/* 任务列表 */
.tasks-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.task-item {
  display: flex;
  align-items: center;
  padding: 14px;
  border: 1px solid #ebeef5;
  border-radius: 12px;
  transition: all 0.2s;
}

.task-item:hover {
  background: #fcfcfc;
  border-color: #dcdfe6;
}

.task-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  margin-right: 14px;
  flex-shrink: 0;
}

.task-icon.daily { background: linear-gradient(135deg, #e1f3d8, #f0f9eb); color: #67c23a; }
.task-icon.invite { background: linear-gradient(135deg, #ecf5ff, #d9ecff); color: #409eff; }
.task-icon.share { background: linear-gradient(135deg, #fdf6ec, #fbe6cd); color: #e6a23c; }
.task-icon.challenge { background: linear-gradient(135deg, #fef0f0, #fde2e2); color: #f56c6c; }
.task-icon.classify { background: linear-gradient(135deg, #f0f0f0, #e8e8e8); color: #909399; }

.task-info {
  flex: 1;
}

.task-title {
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
  font-size: 14px;
}

.task-desc {
  font-size: 12px;
  color: #909399;
}

.task-reward {
  display: flex;
  align-items: center;
  gap: 12px;
}

.task-reward .coin {
  color: #f56c6c;
  font-weight: 700;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 侧边栏 */
.quick-actions .action-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px 10px;
  background: #f5f7fa;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.action-item:hover {
  background: #fff;
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
  transform: translateY(-4px);
}

.action-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}

.action-icon.throw { background: linear-gradient(135deg, #e1f3d8, #c8e6c9); color: #67c23a; }
.action-icon.box { background: linear-gradient(135deg, #ecf5ff, #cce5ff); color: #409eff; }
.action-icon.carbon { background: linear-gradient(135deg, #fdf6ec, #faecd8); color: #e6a23c; }
.action-icon.invite { background: linear-gradient(135deg, #fef0f0, #fadbd8); color: #f56c6c; }

.action-item span {
  font-size: 13px;
  color: #606266;
  font-weight: 500;
}

/* 收支明细 */
.history-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.history-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 10px;
}

.history-icon {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
}

.history-icon.earn { background: #e1f3d8; color: #67c23a; }
.history-icon.consume { background: #fef0f0; color: #f56c6c; }

.history-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.history-name {
  font-size: 13px;
  color: #303133;
  font-weight: 500;
}

.history-date {
  font-size: 11px;
  color: #909399;
}

.history-points {
  font-weight: 700;
  font-size: 14px;
}

.history-points.earn { color: #67c23a; }
.history-points.consume { color: #f56c6c; }

/* 等级权益 */
.benefits-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.benefit-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
  color: #606266;
}

.check-icon {
  color: #67c23a;
  font-weight: bold;
}

.view-more {
  text-align: center;
  margin-top: 14px;
  padding-top: 14px;
  border-top: 1px solid #ebeef5;
}

/* 弹窗样式 */
.eco-dialog :deep(.el-dialog) {
  border-radius: 16px;
}

.eco-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid #ebeef5;
  padding-bottom: 16px;
}

.confirm-content {
  text-align: center;
  padding: 10px 0;
}

.confirm-img-wrapper {
  width: 120px;
  height: 120px;
  margin: 0 auto 16px;
  border-radius: 12px;
  overflow: hidden;
  background: #f5f7fa;
}

.confirm-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.confirm-text {
  font-size: 15px;
  color: #606266;
  margin: 0 0 6px;
}

.highlight-points {
  color: #67c23a;
  font-weight: 700;
  font-size: 18px;
}

.confirm-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 16px;
}

.confirm-balance {
  font-size: 13px;
  color: #909399;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 8px;
}

.confirm-balance span {
  color: #67c23a;
  font-weight: 600;
}

.invite-box {
  text-align: center;
  padding: 10px 0;
}

.invite-tip {
  color: #606266;
  margin-bottom: 20px;
  font-size: 15px;
}

.qr-box {
  margin: 0 auto 20px;
  width: 160px;
  height: 160px;
  background: #fff;
  border-radius: 12px;
  padding: 10px;
}

.link-box {
  margin-bottom: 20px;
}

.invite-rewards {
  display: flex;
  justify-content: center;
  gap: 30px;
}

.invite-rewards .reward-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #909399;
}

/* 挑战选项 */
.challenge-options {
  display: flex;
  justify-content: space-around;
  padding: 20px 0;
}

.c-option {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 20px;
  border-radius: 16px;
  transition: all 0.3s;
}

.c-option:hover {
  background: #f5f7fa;
  transform: scale(1.05);
}

.c-icon {
  width: 70px;
  height: 70px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  transition: transform 0.2s;
}

.c-icon.throw { background: linear-gradient(135deg, #e1f3d8, #c8e6c9); color: #67c23a; }
.c-icon.box { background: linear-gradient(135deg, #ecf5ff, #cce5ff); color: #409eff; }

.c-option:hover .c-icon { transform: scale(1.1); }

.c-option span {
  font-size: 15px;
  color: #303133;
  font-weight: 500;
}

/* 权益详情弹窗 */
.benefits-dialog-content {
  padding: 10px 0;
}

.level-tab-label {
  display: flex;
  align-items: center;
  gap: 6px;
}

.level-detail {
  padding: 20px;
}

.level-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  border-radius: 20px;
  color: #fff;
  font-weight: 600;
  font-size: 16px;
  margin-bottom: 16px;
}

.level-require {
  font-size: 14px;
  color: #909399;
  margin-bottom: 20px;
}

.level-benefits-list h4 {
  font-size: 14px;
  color: #303133;
  margin: 0 0 12px;
}

.level-benefits-list .benefit-item {
  padding: 8px 0;
  font-size: 14px;
}

/* 响应式 */
@media (max-width: 1200px) {
  .rewards-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 992px) {
  .rewards-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .method-list {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .value-grid {
    flex-direction: column;
    gap: 12px;
  }
  
  .incentive-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .main-container {
    padding: 12px;
  }
  
  .assets-wrapper {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .assets-divider {
    display: none;
  }
  
  .assets-right {
    margin-top: 20px;
    width: 100%;
    justify-content: space-between;
  }
  
  .rewards-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }
  
  .reward-img-box {
    height: 100px;
  }
  
  .method-list {
    grid-template-columns: 1fr;
  }
  
  .level-cards {
    flex-wrap: nowrap;
    overflow-x: auto;
    -webkit-overflow-scrolling: touch;
  }
  
  .level-card {
    min-width: 110px;
  }
  
  .header-filter {
    display: none;
  }
  
  .action-grid {
    grid-template-columns: repeat(4, 1fr);
  }
  
  .action-item {
    padding: 12px 6px;
  }
  
  .action-item span {
    font-size: 11px;
  }
}

@media (max-width: 480px) {
  .assets-value {
    font-size: 32px;
  }
  
  .rewards-grid {
    grid-template-columns: 1fr;
  }
  
  .action-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

/* 紧凑卡片样式 */
.compact-card {
  height: auto;
}

.compact-card :deep(.el-card__body) {
  padding: 16px;
}

.card-header.compact {
  padding: 0;
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
}

.compact-content {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.intro-text {
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
  margin: 0;
}

.value-show {
  display: flex;
  gap: 16px;
}

.value-show .value-item {
  display: flex;
  align-items: center;
  gap: 4px;
  background: linear-gradient(135deg, #f0f9eb, #e1f3d8);
  padding: 6px 12px;
  border-radius: 8px;
}

.value-show .num {
  font-size: 16px;
  font-weight: 700;
  color: #67c23a;
}

.value-show .txt {
  font-size: 12px;
  color: #606266;
}

.level-badge-large {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 20px;
  color: #fff;
  font-weight: 600;
  font-size: 15px;
}

.level-progress-mini {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.level-progress-mini :deep(.el-progress-bar__outer) {
  border-radius: 10px;
}

.progress-tip {
  font-size: 12px;
  color: #909399;
}

/* 紧凑等级卡片 */
.level-cards-mini {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  padding: 8px 0;
}

.level-card-mini {
  flex: 0 0 auto;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 12px 16px;
  background: #f5f7fa;
  border-radius: 12px;
  transition: all 0.3s;
  opacity: 0.6;
}

.level-card-mini.reached {
  opacity: 1;
}

.level-card-mini.active {
  background: linear-gradient(135deg, #e1f3d8, #f0f9eb);
  box-shadow: 0 4px 12px rgba(103, 194, 58, 0.2);
}

.level-icon-mini {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
}

.level-name-mini {
  font-size: 12px;
  font-weight: 600;
  color: #303133;
}

.level-points-mini {
  font-size: 11px;
  color: #909399;
}

/* 紧凑任务列表 */
.tasks-list-mini {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.task-item-mini {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: #fafafa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.task-item-mini:hover {
  background: #f0f9eb;
}

.task-icon-mini {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 16px;
}

.task-icon-mini.daily {
  background: linear-gradient(135deg, #67c23a, #85ce61);
}

.task-icon-mini.newbie {
  background: linear-gradient(135deg, #409eff, #66b1ff);
}

.task-icon-mini.challenge {
  background: linear-gradient(135deg, #e6a23c, #ebb563);
}

.task-info-mini {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.task-title-mini {
  font-size: 13px;
  font-weight: 500;
  color: #303133;
}

.task-points-mini {
  font-size: 11px;
  color: #67c23a;
  font-weight: 600;
}

/* 紧凑激励列表 */
.incentive-list-mini {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.incentive-item-mini {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 10px;
  background: #fafafa;
  border-radius: 8px;
}

.incentive-icon-mini {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 16px;
}

.incentive-info-mini {
  flex: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.incentive-info-mini .title {
  font-size: 13px;
  color: #303133;
}

.incentive-info-mini .reward {
  font-size: 12px;
  color: #67c23a;
  font-weight: 600;
}

/* 紧凑规则列表 */
.rules-list-mini {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.rule-item-mini {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}

.rule-num {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: #67c23a;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-weight: 600;
}

.rule-text {
  color: #606266;
}

/* 紧凑权益列表 */
.benefits-mini {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.benefit-mini {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #606266;
}

.benefit-mini .check {
  color: #67c23a;
}

/* 侧边栏标签页样式 */
.sidebar-main-card {
  margin-bottom: 16px;
}

.sidebar-main-card :deep(.el-card__body) {
  padding: 0;
}

.sidebar-tabs {
  width: 100%;
}

.sidebar-tabs :deep(.el-tabs__header) {
  margin: 0;
}

.sidebar-tabs :deep(.el-tabs__nav-wrap) {
  padding: 0 12px;
}

.sidebar-tabs :deep(.el-tabs__item) {
  padding: 0 12px;
  height: 44px;
  line-height: 44px;
  font-size: 13px;
}

.sidebar-tabs :deep(.el-tabs__content) {
  padding: 12px;
  max-height: 320px;
  overflow-y: auto;
}

.sidebar-tabs :deep(.el-tabs__content)::-webkit-scrollbar {
  width: 4px;
}

.sidebar-tabs :deep(.el-tabs__content)::-webkit-scrollbar-thumb {
  background: #dcdfe6;
  border-radius: 2px;
}
</style>
