<template>
  <div class="challenges">
    <el-page-header @back="goBack" content="环保挑战" />
    
    <el-card class="challenge-intro-card">
      <template #header>
        <h3><el-icon><Trophy /></el-icon>环保挑战活动</h3>
      </template>
      <div class="challenge-intro-content">
        <p>参与环保挑战活动，完成任务获取额外积分奖励！挑战活动定期更新，排名靠前的用户可获得赛事证书等奖励。</p>
      </div>
    </el-card>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card class="challenge-card" :class="{ 'active': activeChallenges.includes(1) }">
          <template #header>
            <h3><el-icon><Timer /></el-icon>7天零塑料挑战</h3>
          </template>
          <div class="challenge-content">
            <p class="challenge-description">在7天内避免使用任何一次性塑料制品，包括塑料袋、塑料瓶、吸管等。</p>
            <div class="challenge-info">
              <div class="challenge-reward">
                <el-tag type="success">完成奖励: 200积分</el-tag>
                <el-tag type="warning" style="margin-left: 10px;">排名奖励: 最多500积分</el-tag>
              </div>
              <div class="challenge-stats">
                <span>已参与: {{ challengeStats.plasticChallenge.participants }} 人</span>
                <span>完成率: {{ challengeStats.plasticChallenge.completionRate }}%</span>
              </div>
            </div>
            <div class="challenge-actions">
              <el-button 
                type="primary" 
                @click="joinChallenge(1)"
                :disabled="activeChallenges.includes(1)"
              >
                {{ activeChallenges.includes(1) ? '挑战进行中' : '参与挑战' }}
              </el-button>
              <el-button 
                type="success" 
                @click="viewLeaderboard(1)"
                style="margin-left: 10px;"
              >
                排行榜
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card class="challenge-card" :class="{ 'active': activeChallenges.includes(2) }">
          <template #header>
            <h3><el-icon><Food /></el-icon>厨余垃圾减量大赛</h3>
          </template>
          <div class="challenge-content">
            <p class="challenge-description">在14天内通过合理规划饮食和厨余处理方式，减少厨余垃圾产生量。</p>
            <div class="challenge-info">
              <div class="challenge-reward">
                <el-tag type="success">完成奖励: 250积分</el-tag>
                <el-tag type="warning" style="margin-left: 10px;">排名奖励: 最多500积分</el-tag>
              </div>
              <div class="challenge-stats">
                <span>已参与: {{ challengeStats.foodWasteChallenge.participants }} 人</span>
                <span>平均减量: {{ challengeStats.foodWasteChallenge.avgReduction }}%</span>
              </div>
            </div>
            <div class="challenge-actions">
              <el-button 
                type="primary" 
                @click="joinChallenge(2)"
                :disabled="activeChallenges.includes(2)"
              >
                {{ activeChallenges.includes(2) ? '挑战进行中' : '参与挑战' }}
              </el-button>
              <el-button 
                type="success" 
                @click="viewLeaderboard(2)"
                style="margin-left: 10px;"
              >
                排行榜
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card class="challenge-card" :class="{ 'active': activeChallenges.includes(3) }">
          <template #header>
            <h3><el-icon><Bicycle /></el-icon>绿色出行月</h3>
          </template>
          <div class="challenge-content">
            <p class="challenge-description">在30天内尽可能选择步行、骑行或公共交通出行，减少私家车使用。</p>
            <div class="challenge-info">
              <div class="challenge-reward">
                <el-tag type="success">完成奖励: 300积分</el-tag>
                <el-tag type="warning" style="margin-left: 10px;">排名奖励: 最多600积分</el-tag>
              </div>
              <div class="challenge-stats">
                <span>已参与: {{ challengeStats.greenTravelChallenge.participants }} 人</span>
                <span>平均减碳: {{ challengeStats.greenTravelChallenge.avgCarbonReduction }}kg</span>
              </div>
            </div>
            <div class="challenge-actions">
              <el-button 
                type="primary" 
                @click="joinChallenge(3)"
                :disabled="activeChallenges.includes(3)"
              >
                {{ activeChallenges.includes(3) ? '挑战进行中' : '参与挑战' }}
              </el-button>
              <el-button 
                type="success" 
                @click="viewLeaderboard(3)"
                style="margin-left: 10px;"
              >
                排行榜
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card class="challenge-card" :class="{ 'active': activeChallenges.includes(4) }">
          <template #header>
            <h3><el-icon><Lightning /></el-icon>节能减碳周</h3>
          </template>
          <div class="challenge-content">
            <p class="challenge-description">在7天内通过节约用电、用水等方式减少家庭能源消耗，实现低碳生活。</p>
            <div class="challenge-info">
              <div class="challenge-reward">
                <el-tag type="success">完成奖励: 150积分</el-tag>
                <el-tag type="warning" style="margin-left: 10px;">排名奖励: 最多400积分</el-tag>
              </div>
              <div class="challenge-stats">
                <span>已参与: {{ challengeStats.energySavingChallenge.participants }} 人</span>
                <span>平均节能: {{ challengeStats.energySavingChallenge.avgEnergySaving }}%</span>
              </div>
            </div>
            <div class="challenge-actions">
              <el-button 
                type="primary" 
                @click="joinChallenge(4)"
                :disabled="activeChallenges.includes(4)"
              >
                {{ activeChallenges.includes(4) ? '挑战进行中' : '参与挑战' }}
              </el-button>
              <el-button 
                type="success" 
                @click="viewLeaderboard(4)"
                style="margin-left: 10px;"
              >
                排行榜
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-dialog title="挑战排行榜" v-model="showLeaderboard" width="600px">
      <div class="leaderboard-content">
        <el-table :data="leaderboardData" style="width: 100%">
          <el-table-column type="index" label="排名" width="80" />
          <el-table-column prop="username" label="用户名" />
          <el-table-column prop="progress" label="完成进度">
            <template #default="scope">
              <el-progress :percentage="scope.row.progress" :show-text="false" />
              <span style="margin-left: 10px;">{{ scope.row.progress }}%</span>
            </template>
          </el-table-column>
          <el-table-column prop="points" label="积分奖励" />
        </el-table>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showLeaderboard = false">关 闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Trophy, Timer, Food, Bicycle, Lightning } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

export default {
  name: 'Challenges',
  components: {
    Trophy,
    Timer,
    Food,
    Bicycle,
    Lightning
  },
  setup() {
    const router = useRouter()
    const showLeaderboard = ref(false)
    const activeChallenges = ref([])
    const currentChallenge = ref(null)
    
    const challengeStats = reactive({
      plasticChallenge: {
        participants: 1245,
        completionRate: 78
      },
      foodWasteChallenge: {
        participants: 980,
        avgReduction: 35
      },
      greenTravelChallenge: {
        participants: 1560,
        avgCarbonReduction: 12.5
      },
      energySavingChallenge: {
        participants: 890,
        avgEnergySaving: 22
      }
    })
    
    const leaderboardData = ref([])
    
    // 获取排行榜数据
    const fetchLeaderboard = async (challengeId) => {
      try {
        // 模拟数据
        leaderboardData.value = [
          { username: '环保达人', progress: 100, points: 500 },
          { username: '绿色先锋', progress: 95, points: 450 },
          { username: '低碳使者', progress: 90, points: 400 },
          { username: '环保卫士', progress: 85, points: 350 },
          { username: '绿色使者', progress: 80, points: 300 },
          { username: '用户123456', progress: 75, points: 250 },
          { username: '环保小能手', progress: 70, points: 200 }
        ]
      } catch (error) {
        console.error('获取排行榜数据失败:', error)
      }
    }
    
    // 参与挑战
    const joinChallenge = (challengeId) => {
      if (!activeChallenges.value.includes(challengeId)) {
        activeChallenges.value.push(challengeId)
        ElMessage.success('成功参与挑战！加油完成挑战获取奖励积分！')
      }
    }
    
    // 查看排行榜
    const viewLeaderboard = async (challengeId) => {
      currentChallenge.value = challengeId
      await fetchLeaderboard(challengeId)
      showLeaderboard.value = true
    }
    
    // 返回上一页
    const goBack = () => {
      router.go(-1)
    }
    
    onMounted(() => {
      // 模拟用户已参与的挑战
      // activeChallenges.value = [1, 3] // 示例：用户已参与挑战1和3
    })
    
    return {
      showLeaderboard,
      activeChallenges,
      currentChallenge,
      challengeStats,
      leaderboardData,
      joinChallenge,
      viewLeaderboard,
      goBack
    }
  }
}
</script>

<style scoped>
.challenges {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: 100vh;
}

.challenge-intro-card,
.challenge-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.challenge-intro-card :deep(.el-card__header),
.challenge-card :deep(.el-card__header) {
  border-bottom: 1px solid #ebeef5;
  padding: 15px 20px;
}

.challenge-intro-card :deep(.el-card__header) h3,
.challenge-card :deep(.el-card__header) h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  color: #303133;
}

.challenge-intro-content {
  padding: 20px;
  text-align: center;
  font-size: 16px;
  color: #606266;
}

.challenge-content {
  padding: 15px 0;
}

.challenge-description {
  color: #606266;
  margin-bottom: 20px;
  line-height: 1.6;
}

.challenge-info {
  margin-bottom: 20px;
}

.challenge-stats {
  margin-top: 10px;
  color: #909399;
  font-size: 14px;
}

.challenge-stats span {
  margin-right: 15px;
}

.challenge-card.active {
  border: 2px solid #409eff;
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.3);
}

.challenge-card.active :deep(.el-card__header) h3 {
  color: #409eff;
}

.leaderboard-content {
  padding: 20px 0;
}

.dialog-footer {
  text-align: right;
}
</style>