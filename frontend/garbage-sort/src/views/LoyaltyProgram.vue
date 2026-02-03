<template>
  <div class="loyalty-program">
    <el-page-header @back="goBack" title="返回">
      <template #content>
        <span class="font-bold">环保积分</span>
      </template>
    </el-page-header>

    <!-- 积分概览 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card class="points-summary-card">
          <template #header>
            <h3><el-icon><Coin /></el-icon>我的环保积分</h3>
          </template>
          <div class="points-summary-content">
            <el-row :gutter="20">
              <el-col :span="8">
                <div class="points-item">
                  <div class="points-value">{{ pointsData.totalPoints }}</div>
                  <div class="points-label">总积分</div>
                </div>
              </el-col>
              <el-col :span="8">
                <div class="points-item">
                  <div class="points-value">{{ pointsData.availablePoints }}</div>
                  <div class="points-label">可用环保币</div>
                </div>
              </el-col>
              <el-col :span="8">
                <div class="points-item">
                  <div class="points-value">{{ pointsData.consumedPoints }}</div>
                  <div class="points-label">已使用积分</div>
                </div>
              </el-col>
            </el-row>
            
            <div class="points-actions">
              <el-button type="primary" @click="showPointsDialog = true">积分兑换</el-button>
              <el-button type="success" @click="showInviteDialog = true">邀请好友</el-button>
              <el-button type="warning" @click="shareCarbonFootprint">分享碳足迹</el-button>
              <el-button type="info" @click="showChallengeDialog = true">参与挑战</el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 积分获取记录 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card class="points-history-card">
          <template #header>
            <h3><el-icon><Document /></el-icon>积分获取记录</h3>
          </template>
          <div class="points-history-content">
            <el-table :data="pointsData.earningHistory" style="width: 100%" size="small">
              <el-table-column prop="date" label="日期" width="120" />
              <el-table-column prop="activity" label="活动" />
              <el-table-column prop="points" label="积分" width="80" />
            </el-table>
          </div>
        </el-card>
      </el-col>
      
      <!-- 积分消费记录 -->
      <el-col :span="12">
        <el-card class="points-consume-card">
          <template #header>
            <h3><el-icon><ShoppingCart /></el-icon>积分消费记录</h3>
          </template>
          <div class="points-consume-content">
            <el-table :data="pointsData.consumptionHistory" style="width: 100%" size="small">
              <el-table-column prop="date" label="日期" width="120" />
              <el-table-column prop="item" label="兑换项目" />
              <el-table-column prop="points" label="消耗积分" width="80" />
            </el-table>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 可兑换权益 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card class="rewards-card">
          <template #header>
            <h3><el-icon><Present /></el-icon>可兑换权益</h3>
          </template>
          <div class="rewards-content">
            <el-tabs v-model="activeRewardTab">
              <el-tab-pane label="实体权益" name="physical">
                <el-row :gutter="20">
                  <el-col :span="8" v-for="reward in rewardsData.physicalRewards" :key="reward.id">
                    <el-card class="reward-item-card">
                      <div class="reward-item">
                        <div class="reward-image">
                          <img :src="reward.image" :alt="reward.name">
                        </div>
                        <div class="reward-info">
                          <h4>{{ reward.name }}</h4>
                          <p class="reward-description">{{ reward.description }}</p>
                          <div class="reward-points">
                            <span>{{ reward.points }} 积分</span>
                          </div>
                          <el-button 
                            type="primary" 
                            size="small" 
                            @click="redeemReward(reward)"
                            :disabled="pointsData.availablePoints < reward.points"
                          >
                            兑换
                          </el-button>
                        </div>
                      </div>
                    </el-card>
                  </el-col>
                </el-row>
              </el-tab-pane>
              
              <el-tab-pane label="虚拟权益" name="virtual">
                <el-row :gutter="20">
                  <el-col :span="8" v-for="reward in rewardsData.virtualRewards" :key="reward.id">
                    <el-card class="reward-item-card">
                      <div class="reward-item">
                        <div class="reward-image">
                          <img :src="reward.image" :alt="reward.name">
                        </div>
                        <div class="reward-info">
                          <h4>{{ reward.name }}</h4>
                          <p class="reward-description">{{ reward.description }}</p>
                          <div class="reward-points">
                            <span>{{ reward.points }} 积分</span>
                          </div>
                          <el-button 
                            type="primary" 
                            size="small" 
                            @click="redeemReward(reward)"
                            :disabled="pointsData.availablePoints < reward.points"
                          >
                            兑换
                          </el-button>
                        </div>
                      </div>
                    </el-card>
                  </el-col>
                </el-row>
              </el-tab-pane>
              
              <el-tab-pane label="文化体验" name="cultural">
                <el-row :gutter="20">
                  <el-col :span="8" v-for="reward in rewardsData.culturalRewards" :key="reward.id">
                    <el-card class="reward-item-card">
                      <div class="reward-item">
                        <div class="reward-image">
                          <img :src="reward.image" :alt="reward.name">
                        </div>
                        <div class="reward-info">
                          <h4>{{ reward.name }}</h4>
                          <p class="reward-description">{{ reward.description }}</p>
                          <div class="reward-points">
                            <span>{{ reward.points }} 积分</span>
                          </div>
                          <el-button 
                            type="primary" 
                            size="small" 
                            @click="redeemReward(reward)"
                            :disabled="pointsData.availablePoints < reward.points"
                          >
                            兑换
                          </el-button>
                        </div>
                      </div>
                    </el-card>
                  </el-col>
                </el-row>
              </el-tab-pane>
            </el-tabs>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 兑换对话框 -->
    <el-dialog title="积分兑换" v-model="showPointsDialog" width="400px">
      <el-form :model="redeemForm" label-width="80px">
        <el-form-item label="兑换项目">
          <el-select v-model="redeemForm.rewardId" placeholder="请选择兑换项目">
            <el-option
              v-for="reward in allRewards"
              :key="reward.id"
              :label="reward.name + ' (' + reward.points + '积分)'"
              :value="reward.id">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="兑换数量">
          <el-input-number v-model="redeemForm.quantity" :min="1" :max="10"></el-input-number>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showPointsDialog = false">取 消</el-button>
          <el-button type="primary" @click="confirmRedeem">确 定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 邀请好友对话框 -->
    <el-dialog title="邀请好友" v-model="showInviteDialog" width="400px">
      <div class="invite-content">
        <p>邀请好友使用智能垃圾分类助手，您和好友都将获得积分奖励！</p>
        <div class="invite-link">
          <el-input v-model="inviteLink" readonly>
            <template #append>
              <el-button @click="copyInviteLink">复制链接</el-button>
            </template>
          </el-input>
        </div>
        <div class="invite-qrcode">
          <div ref="qrcode" class="qrcode-container"></div>
        </div>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showInviteDialog = false">关 闭</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 挑战选择对话框 -->
    <el-dialog title="选择挑战" v-model="showChallengeDialog" width="360px">
      <div style="display:flex; gap:12px; justify-content:center;">
        <el-button type="primary" @click="jumpToThrow">垃圾投掷</el-button>
        <el-button type="success" @click="jumpToBlindBox">垃圾盲盒</el-button>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showChallengeDialog = false">取 消</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { Coin, Document, ShoppingCart, Present } from '@element-plus/icons-vue'
import QRCode from 'qrcode'
import { ElMessage } from 'element-plus'
import { virtualWalletAPI } from '@/api/garbage'

export default {
  name: 'LoyaltyProgram',
  components: {
    Coin,
    Document,
    ShoppingCart,
    Present
  },
  setup() {
    const router = useRouter()
    const showPointsDialog = ref(false)
    const showInviteDialog = ref(false)
    const showChallengeDialog = ref(false)
    const activeRewardTab = ref('physical')
    const inviteLink = ref('https://garbage-sort.example.com/register?ref=' + (localStorage.getItem('userId') || 'anonymous'))
    
    const pointsData = reactive({
      totalPoints: 0,
      availablePoints: 0,
      consumedPoints: 0,
      earningHistory: [],
      consumptionHistory: []
    })
    
    const rewardsData = reactive({
      physicalRewards: [],
      virtualRewards: [],
      culturalRewards: []
    })
    
    const redeemForm = reactive({
      rewardId: '',
      quantity: 1
    })
    
    const qrcode = ref(null)
    
    // 获取积分数据
    const loadPointsData = async () => {
      try {
        // 从API获取真实数据
        const totalPointsResponse = await virtualWalletAPI.getTotalPoints()
        const walletResponse = await virtualWalletAPI.getWallet()
        
        const totalPoints = totalPointsResponse.data || totalPointsResponse
        const walletInfo = walletResponse.data || walletResponse
        
        // 使用与VirtualWallet.vue相同的计算方式
        pointsData.totalPoints = totalPoints || 0
        pointsData.availablePoints = (walletInfo && walletInfo.balance) || 0
        // 已使用积分 = 总积分 - 可用积分
        pointsData.consumedPoints = Math.max(0, pointsData.totalPoints - pointsData.availablePoints)
        
        pointsData.earningHistory = [
          { date: '2023-06-15', activity: '垃圾分类记录', points: 50 },
          { date: '2023-06-10', activity: '碳足迹分享', points: 100 },
          { date: '2023-06-05', activity: '邀请好友', points: 200 },
          { date: '2023-06-01', activity: '连续登录7天', points: 150 },
          { date: '2023-05-28', activity: '垃圾分类记录', points: 50 },
          { date: '2023-05-25', activity: '碳足迹分享', points: 100 },
          { date: '2023-05-20', activity: '参与挑战活动', points: 200 }
        ]
        
        pointsData.consumptionHistory = [
          { date: '2023-06-01', item: '环保购物袋', points: 300 },
          { date: '2023-05-15', item: '月度分类达人勋章', points: 100 }
        ]
      } catch (error) {
        console.error('加载积分数据失败:', error)
        // 出错时使用默认值
        pointsData.totalPoints = 0
        pointsData.availablePoints = 0
        pointsData.consumedPoints = 0
      }
    }
    
    // 获取可兑换权益数据
    const loadRewardsData = async () => {
      try {
        // 模拟数据
        rewardsData.physicalRewards = [
          { 
            id: 1, 
            name: '可降解垃圾袋', 
            description: '环保可降解垃圾袋20个装', 
            points: 300, 
            image: '/images/rewards/Degradable_Waste.jpg.jpg' 
          },
          { 
            id: 2, 
            name: '环保购物袋', 
            description: '时尚环保购物袋', 
            points: 300, 
            image: '/images/rewards/Friendly_Shopping_Bag.jpg' 
          },
          { 
            id: 3, 
            name: '免费上门回收服务', 
            description: '社区回收点免费上门回收服务一次', 
            points: 500, 
            image: '/images/rewards/doorstep-recycling-service.jpg' 
          }
        ]
        
        rewardsData.virtualRewards = [
          { 
            id: 4, 
            name: '碳减排证书', 
            description: '月度碳减排证书', 
            points: 100, 
            image: '/images/rewards/carbon-certificate.jpg' 
          },
          { 
            id: 5, 
            name: '月度分类达人', 
            description: '月度垃圾分类达人勋章', 
            points: 100, 
            image: '/images/rewards/classification-expert.jpg' 
          },
          { 
            id: 6, 
            name: '环保先锋', 
            description: '年度环保先锋勋章', 
            points: 500, 
            image: '/images/rewards/environmental-pioneer.jpg' 
          }
        ]
        
        rewardsData.culturalRewards = [
          { 
            id: 7, 
            name: '非遗手工体验课', 
            description: '传统手工艺与环保结合的线下体验课程', 
            points: 800, 
            image: '/images/rewards/cultural-experience.jpg' 
          },
          { 
            id: 8, 
            name: '环保文创套装', 
            description: '融合非遗元素的环保文创产品套装', 
            points: 600, 
            image: '/images/rewards/cultural-gift.jpg' 
          }
        ]
      } catch (error) {
        console.error('加载权益数据失败:', error)
      }
    }
    
    // 生成二维码
    const generateQRCode = async () => {
      try {
        if (qrcode.value) {
          await QRCode.toCanvas(qrcode.value, inviteLink.value, {
            width: 200,
            margin: 2
          })
        }
      } catch (error) {
        console.error('生成二维码失败:', error)
      }
    }
    
    // 兑换权益
    const redeemReward = (reward) => {
      redeemForm.rewardId = reward.id
      redeemForm.quantity = 1
      showPointsDialog.value = true
    }
    
    // 确认兑换
    const confirmRedeem = () => {
      if (!redeemForm.rewardId) {
        ElMessage.warning('请选择兑换项目')
        return
      }
      
      const allRewards = [...rewardsData.physicalRewards, ...rewardsData.virtualRewards, ...rewardsData.culturalRewards]
      const reward = allRewards.find(r => r.id === redeemForm.rewardId)
      
      if (!reward) {
        ElMessage.error('未找到兑换项目')
        return
      }
      
      if (pointsData.availablePoints < reward.points * redeemForm.quantity) {
        ElMessage.warning('积分不足')
        return
      }
      
      // 模拟兑换过程
      pointsData.availablePoints -= reward.points * redeemForm.quantity
      pointsData.consumedPoints += reward.points * redeemForm.quantity
      
      pointsData.consumptionHistory.unshift({
        date: new Date().toISOString().split('T')[0],
        item: reward.name,
        points: reward.points * redeemForm.quantity
      })
      
      ElMessage.success('兑换成功！')
      showPointsDialog.value = false
    }
    
    // 分享碳足迹
    const shareCarbonFootprint = () => {
      // 模拟分享过程
      pointsData.availablePoints += 100
      pointsData.totalPoints += 100
      
      pointsData.earningHistory.unshift({
        date: new Date().toISOString().split('T')[0],
        activity: '碳足迹分享',
        points: 100
      })
      
      ElMessage.success('分享成功，获得100积分！')
    }
    
    // 复制邀请链接
    const copyInviteLink = () => {
      navigator.clipboard.writeText(inviteLink.value)
        .then(() => {
          ElMessage.success('链接已复制到剪贴板')
        })
        .catch(() => {
          ElMessage.error('复制失败')
        })
    }
    
    // 返回上一页
    const goBack = () => {
      router.go(-1)
    }
    
    // 跳转到挑战页面
    const jumpToThrow = () => { showChallengeDialog.value = false; router.push('/throw') }
    const jumpToBlindBox = () => { showChallengeDialog.value = false; router.push('/blindbox') }
    
    // 计算所有权益
    const allRewards = computed(() => {
      return [...rewardsData.physicalRewards, ...rewardsData.virtualRewards, ...rewardsData.culturalRewards]
    })
    
    onMounted(() => {
      loadPointsData()
      loadRewardsData()
    })
    
    // 监听邀请对话框显示状态
    watch(showInviteDialog, (newVal) => {
      if (newVal) {
        // 延迟生成二维码，确保DOM已渲染
        setTimeout(() => {
          generateQRCode()
        }, 100)
      }
    })
    
    return {
      showPointsDialog,
      showInviteDialog,
      showChallengeDialog,
      activeRewardTab,
      inviteLink,
      pointsData,
      rewardsData,
      redeemForm,
      qrcode,
      allRewards,
      loadPointsData,
      loadRewardsData,
      redeemReward,
      confirmRedeem,
      shareCarbonFootprint,
      copyInviteLink,
      goBack,
      jumpToThrow,
      jumpToBlindBox
    }
  }
}
</script>

<style scoped>
.loyalty-program {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: 100vh;
}

.points-summary-card,
.points-history-card,
.points-consume-card,
.rewards-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.points-summary-card :deep(.el-card__header),
.points-history-card :deep(.el-card__header),
.points-consume-card :deep(.el-card__header),
.rewards-card :deep(.el-card__header) {
  border-bottom: 1px solid #ebeef5;
  padding: 15px 20px;
}

.points-summary-card :deep(.el-card__header) h3,
.points-history-card :deep(.el-card__header) h3,
.points-consume-card :deep(.el-card__header) h3,
.rewards-card :deep(.el-card__header) h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  color: #303133;
}

.points-summary-content {
  padding: 20px 0;
}

.points-item {
  text-align: center;
  padding: 20px;
}

.points-value {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 5px;
}

.points-label {
  color: #909399;
  font-size: 14px;
}

.points-actions {
  text-align: center;
  margin-top: 20px;
}

.points-actions .el-button {
  margin: 0 10px;
}

.reward-item-card {
  margin-bottom: 20px;
}

.reward-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.reward-image {
  width: 100%;
  height: 150px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  border-radius: 8px;
  margin-bottom: 15px;
}

.reward-image img {
  max-width: 100%;
  max-height: 100%;
  object-fit: cover;
}

.reward-info {
  text-align: center;
  width: 100%;
}

.reward-info h4 {
  margin: 0 0 10px 0;
  color: #303133;
}

.reward-description {
  color: #909399;
  font-size: 14px;
  margin: 0 0 10px 0;
  min-height: 40px;
}

.reward-points {
  margin: 10px 0;
}

.reward-points span {
  font-weight: bold;
  color: #409eff;
  font-size: 16px;
}

.invite-content {
  text-align: center;
}

.invite-link {
  margin: 20px 0;
}

.qrcode-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.dialog-footer {
  text-align: right;
}
</style>