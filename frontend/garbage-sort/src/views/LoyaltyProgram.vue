<template>
  <div class="loyalty-program">
    <el-page-header @back="goBack" class="custom-header">
      <template #content>
        <span class="header-title">绿色积分权益</span>
      </template>
    </el-page-header>

    <div class="main-container">
      <!-- 顶部资产卡片 -->
      <el-card class="assets-card" shadow="hover">
        <div class="assets-wrapper">
          <div class="assets-left">
            <div class="assets-label">可用环保积分</div>
            <div class="assets-value">{{ pointsData.availablePoints }}</div>
            <div class="assets-actions">
              <el-button type="primary" round @click="activeTab = 'rewards'">立即兑换</el-button>
              <el-button plain round @click="activeTab = 'tasks'">获取积分</el-button>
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
          </div>
        </div>
      </el-card>

      <!-- 主要内容区 -->
      <div class="content-tabs">
        <el-tabs v-model="activeTab" class="custom-tabs">
          <!-- 权益商城 -->
          <el-tab-pane name="rewards">
            <template #label>
              <span class="tab-label"><el-icon><Present /></el-icon> 权益商城</span>
            </template>
            
            <div class="rewards-filter">
              <el-radio-group v-model="rewardCategory" size="small">
                <el-radio-button label="all">全部</el-radio-button>
                <el-radio-button label="physical">实物奖品</el-radio-button>
                <el-radio-button label="virtual">虚拟权益</el-radio-button>
                <el-radio-button label="cultural">文化体验</el-radio-button>
              </el-radio-group>
            </div>

            <div class="rewards-grid">
              <el-empty v-if="filteredRewards.length === 0" description="暂无相关权益" />
              <div 
                v-for="reward in filteredRewards" 
                :key="reward.id" 
                class="reward-card"
              >
                <div class="reward-img-box">
                  <img :src="reward.image || defaultImage" :alt="reward.name" @error="handleImgError">
                  <div class="reward-tag" v-if="reward.type === 'physical'">实物</div>
                </div>
                <div class="reward-body">
                  <h4 class="reward-name">{{ reward.name }}</h4>
                  <p class="reward-desc">{{ reward.description }}</p>
                  <div class="reward-footer">
                    <span class="point-cost">{{ reward.points }} <span class="unit">积分</span></span>
                    <el-button 
                      type="primary" 
                      size="small" 
                      round
                      :disabled="pointsData.availablePoints < reward.points"
                      @click="redeemReward(reward)"
                    >
                      兑换
                    </el-button>
                  </div>
                </div>
              </div>
            </div>
          </el-tab-pane>

          <!-- 积分任务 -->
          <el-tab-pane name="tasks">
            <template #label>
              <span class="tab-label"><el-icon><Trophy /></el-icon> 积分任务</span>
            </template>
            
            <div class="tasks-list">
              <div class="task-item" v-for="task in taskList" :key="task.id">
                <div class="task-icon" :class="task.type">
                  <el-icon><component :is="task.icon" /></el-icon>
                </div>
                <div class="task-info">
                  <div class="task-title">{{ task.title }}</div>
                  <div class="task-desc">{{ task.desc }}</div>
                </div>
                <div class="task-reward">
                  <span class="coin">+{{ task.points }}</span>
                  <el-button type="primary" size="small" round @click="task.action">{{ task.btnText }}</el-button>
                </div>
              </div>
            </div>
          </el-tab-pane>

          <!-- 收支明细 -->
          <el-tab-pane name="history">
            <template #label>
              <span class="tab-label"><el-icon><Document /></el-icon> 收支明细</span>
            </template>
            
            <el-table :data="allHistory" style="width: 100%" :row-class-name="tableRowClassName">
              <el-table-column prop="date" label="时间" width="180" />
              <el-table-column prop="name" label="项目" />
              <el-table-column label="变动" width="150" align="right">
                <template #default="scope">
                  <span :class="scope.row.type === 'earn' ? 'text-success' : 'text-danger'">
                    {{ scope.row.type === 'earn' ? '+' : '-' }}{{ scope.row.points }}
                  </span>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <!-- 兑换确认弹窗 -->
    <el-dialog v-model="showPointsDialog" title="确认兑换" width="360px" align-center>
      <div class="confirm-content" v-if="selectedReward">
        <img :src="selectedReward.image || defaultImage" class="confirm-img" />
        <p class="confirm-text">确定消耗 <strong>{{ selectedReward.points }}</strong> 积分兑换</p>
        <p class="confirm-name">"{{ selectedReward.name }}" 吗？</p>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showPointsDialog = false" round>取消</el-button>
          <el-button type="primary" @click="confirmRedeem" round>确认兑换</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 邀请好友弹窗 -->
    <el-dialog v-model="showInviteDialog" title="邀请好友" width="400px" align-center>
      <div class="invite-box">
        <p class="invite-tip">邀请好友注册，双方各得 200 积分</p>
        <div class="qr-box">
          <canvas ref="qrcodeCanvas"></canvas>
        </div>
        <div class="link-box">
          <el-input v-model="inviteLink" readonly size="small">
            <template #append>
              <el-button @click="copyInviteLink">复制</el-button>
            </template>
          </el-input>
        </div>
      </div>
    </el-dialog>
    
    <!-- 挑战弹窗 -->
    <el-dialog title="选择挑战模式" v-model="showChallengeDialog" width="360px" align-center>
      <div class="challenge-options">
        <div class="c-option" @click="jumpToThrow">
          <div class="c-icon throw"><el-icon><Delete /></el-icon></div>
          <span>模拟投掷</span>
        </div>
        <div class="c-option" @click="jumpToBlindBox">
          <div class="c-icon box"><el-icon><Present /></el-icon></div>
          <span>垃圾盲盒</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { 
  Coin, Document, ShoppingCart, Present, Trophy, Share, 
  UserFilled, Delete, Medal, Star 
} from '@element-plus/icons-vue'
import QRCode from 'qrcode'
import { ElMessage } from 'element-plus'
import { virtualWalletAPI } from '@/api/garbage'

export default {
  name: 'LoyaltyProgram',
  components: {
    Coin, Document, ShoppingCart, Present, Trophy, Share, 
    UserFilled, Delete, Medal, Star
  },
  setup() {
    const router = useRouter()
    const activeTab = ref('rewards')
    const rewardCategory = ref('all')
    
    const showPointsDialog = ref(false)
    const showInviteDialog = ref(false)
    const showChallengeDialog = ref(false)
    
    const inviteLink = ref('https://garbage-sort.example.com/register?ref=' + (localStorage.getItem('userId') || 'anonymous'))
    const qrcodeCanvas = ref(null)
    const defaultImage = '/images/default-reward.png'
    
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
    
    // 任务列表配置
    const taskList = [
      { 
        id: 1, type: 'daily', icon: 'Star', title: '每日登录', desc: '连续登录获取更多奖励', 
        points: 10, btnText: '已完成', action: () => {} 
      },
      { 
        id: 2, type: 'invite', icon: 'Share', title: '邀请好友', desc: '邀请好友注册使用', 
        points: 200, btnText: '去邀请', action: () => showInviteDialog.value = true 
      },
      { 
        id: 3, type: 'share', icon: 'Medal', title: '分享成就', desc: '分享你的碳足迹海报', 
        points: 100, btnText: '去分享', action: () => router.push('/carbon') 
      },
      { 
        id: 4, type: 'challenge', icon: 'Trophy', title: '参与挑战', desc: '完成垃圾分类挑战', 
        points: 50, btnText: '去挑战', action: () => showChallengeDialog.value = true 
      }
    ]

    // 加载数据
    const loadData = async () => {
      try {
        const totalRes = await virtualWalletAPI.getTotalPoints()
        const walletRes = await virtualWalletAPI.getWallet()
        
        const total = Number(totalRes.data || totalRes) || 0
        const wallet = walletRes.data || walletRes
        
        pointsData.totalPoints = total
        pointsData.availablePoints = wallet.balance || 0
        pointsData.consumedPoints = Math.max(0, total - pointsData.availablePoints)
        
        // 模拟历史数据
        historyData.earning = [
          { date: '2023-06-15', name: '垃圾分类记录', points: 50, type: 'earn' },
          { date: '2023-06-10', name: '碳足迹分享', points: 100, type: 'earn' },
          { date: '2023-06-05', name: '邀请好友', points: 200, type: 'earn' }
        ]
        historyData.consumption = [
          { date: '2023-06-01', name: '兑换环保购物袋', points: 300, type: 'consume' },
          { date: '2023-05-15', name: '兑换达人勋章', points: 100, type: 'consume' }
        ]
        
        // 模拟权益数据
    rewardsList.value = [
      { 
        id: 1, type: 'physical', name: '可降解垃圾袋', description: '环保材质，20个装', points: 300, 
        image: '/images/rewards/Degradable_Waste.jpg.jpg' 
      },
      { 
        id: 2, type: 'physical', name: '环保购物袋', description: '时尚设计，重复使用', points: 300, 
        image: '/images/rewards/Friendly_Shopping_Bag.jpg' 
      },
      { 
        id: 3, type: 'physical', name: '上门回收服务', description: '免费上门一次', points: 500, 
        image: '/images/rewards/doorstep-recycling-service.jpg' 
      },
      { 
        id: 4, type: 'virtual', name: '碳减排证书', description: '电子荣誉证书', points: 100, 
        image: '/images/rewards/carbon-certificate.jpg' 
      },
      { 
        id: 5, type: 'virtual', name: '分类达人勋章', description: 'App内佩戴展示', points: 100, 
        image: '/images/rewards/classification-expert.jpg' 
      },
      { 
        id: 6, type: 'cultural', name: '非遗体验课', description: '线下手工体验', points: 800, 
        image: '/images/rewards/cultural-experience.jpg' 
      },
    ]
      } catch (e) {
        console.error('加载数据失败', e)
      }
    }

    // 计算属性
    const filteredRewards = computed(() => {
      if (rewardCategory.value === 'all') return rewardsList.value
      return rewardsList.value.filter(r => r.type === rewardCategory.value)
    })
    
    const allHistory = computed(() => {
      return [...historyData.earning, ...historyData.consumption]
        .sort((a, b) => new Date(b.date) - new Date(a.date))
    })

    // 操作方法
    const redeemReward = (reward) => {
      selectedReward.value = reward
      showPointsDialog.value = true
    }
    
    const confirmRedeem = () => {
      if (!selectedReward.value) return
      if (pointsData.availablePoints < selectedReward.value.points) {
        ElMessage.warning('积分不足')
        return
      }
      
      pointsData.availablePoints -= selectedReward.value.points
      pointsData.consumedPoints += selectedReward.value.points
      
      historyData.consumption.unshift({
        date: new Date().toISOString().split('T')[0],
        name: `兑换 ${selectedReward.value.name}`,
        points: selectedReward.value.points,
        type: 'consume'
      })
      
      ElMessage.success('兑换成功！')
      showPointsDialog.value = false
    }
    
    const copyInviteLink = () => {
      navigator.clipboard.writeText(inviteLink.value)
        .then(() => ElMessage.success('已复制'))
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
    
    const tableRowClassName = ({ row }) => {
      return row.type === 'earn' ? 'earn-row' : 'consume-row'
    }

    const goBack = () => router.go(-1)
    const jumpToThrow = () => { showChallengeDialog.value = false; router.push('/throw') }
    const jumpToBlindBox = () => { showChallengeDialog.value = false; router.push('/blindbox') }
    const handleImgError = (e) => { e.target.src = defaultImage }

    watch(showInviteDialog, (val) => {
      if (val) generateQRCode()
    })

    onMounted(() => {
      loadData()
    })

    return {
      activeTab, rewardCategory,
      showPointsDialog, showInviteDialog, showChallengeDialog,
      pointsData, taskList, filteredRewards, allHistory,
      selectedReward, inviteLink, qrcodeCanvas, defaultImage,
      redeemReward, confirmRedeem, copyInviteLink,
      goBack, jumpToThrow, jumpToBlindBox, handleImgError, tableRowClassName
    }
  }
}
</script>

<style scoped>
.loyalty-program {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 40px;
}

.custom-header {
  background: #fff;
  padding: 15px 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}

.header-title {
  font-weight: 600;
  font-size: 16px;
  color: #303133;
}

.main-container {
  max-width: 1400px;
  margin: 20px auto;
  padding: 0 15px;
}

/* 资产卡片 */
.assets-card {
  border-radius: 16px;
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  color: #fff;
  border: none;
  margin-bottom: 24px;
}

.assets-wrapper {
  display: flex;
  align-items: center;
  padding: 10px;
}

.assets-left {
  flex: 1;
}

.assets-label {
  font-size: 14px;
  opacity: 0.8;
  margin-bottom: 5px;
}

.assets-value {
  font-size: 36px;
  font-weight: bold;
  margin-bottom: 15px;
}

.assets-actions {
  display: flex;
  gap: 10px;
}

.assets-divider {
  width: 1px;
  height: 60px;
  background: rgba(255,255,255,0.2);
  margin: 0 30px;
}

.assets-right {
  display: flex;
  gap: 40px;
}

.stat-item {
  text-align: center;
}

.stat-val {
  font-size: 20px;
  font-weight: bold;
}

.stat-lbl {
  font-size: 12px;
  opacity: 0.8;
}

/* 内容Tabs */
.custom-tabs {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

.tab-label {
  display: flex;
  align-items: center;
  gap: 5px;
}

/* 权益商城 */
.rewards-filter {
  margin-bottom: 20px;
  text-align: center;
}

.rewards-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 20px;
}

.reward-card {
  border: 1px solid #ebeef5;
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s;
  background: #fff;
}

.reward-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0,0,0,0.1);
}

.reward-img-box {
  height: 140px;
  background: #f5f7fa;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.reward-img-box img {
  max-width: 100%;
  max-height: 100%;
  object-fit: cover;
}

.reward-tag {
  position: absolute;
  top: 10px;
  right: 10px;
  background: rgba(0,0,0,0.6);
  color: #fff;
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 4px;
}

.reward-body {
  padding: 15px;
}

.reward-name {
  margin: 0 0 5px;
  font-size: 15px;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.reward-desc {
  font-size: 12px;
  color: #909399;
  margin: 0 0 15px;
  height: 34px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.reward-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.point-cost {
  color: #f56c6c;
  font-weight: bold;
  font-size: 16px;
}

.point-cost .unit {
  font-size: 12px;
  font-weight: normal;
}

/* 任务列表 */
.tasks-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.task-item {
  display: flex;
  align-items: center;
  padding: 15px;
  border: 1px solid #ebeef5;
  border-radius: 12px;
  transition: all 0.2s;
}

.task-item:hover {
  background: #fcfcfc;
  border-color: #dcdfe6;
}

.task-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-right: 15px;
  flex-shrink: 0;
}

.task-icon.daily { background: #e1f3d8; color: #67c23a; }
.task-icon.invite { background: #ecf5ff; color: #409eff; }
.task-icon.share { background: #fdf6ec; color: #e6a23c; }
.task-icon.challenge { background: #fef0f0; color: #f56c6c; }

.task-info {
  flex: 1;
}

.task-title {
  font-weight: bold;
  color: #303133;
  margin-bottom: 4px;
}

.task-desc {
  font-size: 12px;
  color: #909399;
}

.task-reward {
  display: flex;
  align-items: center;
  gap: 15px;
}

.task-reward .coin {
  color: #f56c6c;
  font-weight: bold;
}

/* 弹窗样式 */
.confirm-content {
  text-align: center;
}

.confirm-img {
  width: 100px;
  height: 100px;
  border-radius: 8px;
  margin-bottom: 15px;
}

.confirm-text {
  font-size: 14px;
  color: #606266;
}

.confirm-name {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  margin-top: 5px;
}

.invite-box {
  text-align: center;
}

.invite-tip {
  color: #606266;
  margin-bottom: 20px;
}

.qr-box {
  margin: 20px auto;
  width: 160px;
  height: 160px;
}

.challenge-options {
  display: flex;
  justify-content: space-around;
  padding: 10px 0;
}

.c-option {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  cursor: pointer;
}

.c-icon {
  width: 60px;
  height: 60px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  transition: transform 0.2s;
}

.c-icon.throw { background: #e1f3d8; color: #67c23a; }
.c-icon.box { background: #ecf5ff; color: #409eff; }

.c-option:hover .c-icon { transform: scale(1.1); }

/* 收支明细样式 */
.text-success { color: #67c23a; font-weight: bold; }
.text-danger { color: #f56c6c; font-weight: bold; }

@media (max-width: 768px) {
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
    grid-template-columns: 1fr 1fr;
  }
}
</style>