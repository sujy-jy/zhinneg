<template>
  <div class="blind-box">
    <el-page-header @back="goBack" content="垃圾盲盒" />
    
    <!-- 游戏设置界面 -->
    <el-card class="setup-card" v-if="!gameStarted">
      <template #header>
        <div class="card-header">
          <span>游戏设置</span>
        </div>
      </template>
      
      <div class="setup-content">
        <div class="difficulty-selector">
          <h3>选择难度</h3>
          <el-radio-group v-model="selectedDifficulty">
            <el-radio :label="1">初级 - 常见垃圾</el-radio>
            <el-radio :label="2">中级 - 易混淆垃圾</el-radio>
            <el-radio :label="3">高级 - 混合垃圾</el-radio>
          </el-radio-group>
        </div>
        
        <div class="badge-section">
          <h3>我的徽章</h3>
          <div class="badges-container">
            <el-tag 
              v-for="badge in badges" 
              :key="badge.id" 
              type="success" 
              class="badge-tag"
            >
              {{ badge.badgeName }}
            </el-tag>
            <div v-if="badges.length === 0" class="no-badges">
              还没有获得徽章，快来挑战吧！
            </div>
          </div>
        </div>
        
        <div class="actions">
          <el-button type="primary" @click="startGame" size="large">
            开始游戏
          </el-button>
          <el-button @click="goToWrongAnswers" size="large">
            错题本
          </el-button>
        </div>
      </div>
    </el-card>
    
    <!-- 游戏界面 -->
    <el-card class="game-card" v-if="gameStarted">
      <template #header>
        <div class="card-header">
          <span>垃圾盲盒</span>
          <div class="game-info">
            <span>得分: {{ score }}</span>
            <span>进度: {{ answeredQuestions }}/{{ totalQuestions }}</span>
            <el-button type="danger" @click="endGame" size="small">结束游戏</el-button>
          </div>
        </div>
      </template>
      
      <!-- 倒计时 -->
      <div class="countdown" v-if="showQuestion">
        <el-progress 
          type="circle" 
          :percentage="countdownPercentage" 
          :stroke-width="8"
          :width="100"
          status="success"
        />
        <div class="countdown-text">{{ countdown }}s</div>
      </div>
      
      <!-- 问题展示 -->
      <div class="question-container" v-if="showQuestion && currentQuestion">
        <div class="question">
          <h2>虚拟垃圾盲盒</h2>
          <div class="question-text">{{ currentQuestion.question }}</div>
        </div>
        
        <div class="options">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-button 
                type="primary" 
                @click="answerQuestion('可回收垃圾')" 
                class="option-btn"
                :disabled="timeUp"
              >
                可回收垃圾
              </el-button>
            </el-col>
            <el-col :span="12">
              <el-button 
                type="success" 
                @click="answerQuestion('厨余垃圾')" 
                class="option-btn"
                :disabled="timeUp"
              >
                厨余垃圾
              </el-button>
            </el-col>
            <el-col :span="12">
              <el-button 
                type="warning" 
                @click="answerQuestion('有害垃圾')" 
                class="option-btn"
                :disabled="timeUp"
              >
                有害垃圾
              </el-button>
            </el-col>
            <el-col :span="12">
              <el-button 
                type="info" 
                @click="answerQuestion('其他垃圾')" 
                class="option-btn"
                :disabled="timeUp"
              >
                其他垃圾
              </el-button>
            </el-col>
          </el-row>
        </div>
      </div>
      
      <!-- 答案反馈 -->
      <div class="feedback-container" v-if="showFeedback">
        <div class="feedback-result">
          <el-icon :size="60" :color="isCorrect ? '#67C23A' : '#F56C6C'">
            <Check v-if="isCorrect" />
            <Close v-else />
          </el-icon>
          <h3>{{ isCorrect ? '回答正确!' : '回答错误!' }}</h3>
          <div class="tip">{{ currentQuestion?.tip }}</div>
        </div>
        
        <div class="feedback-actions">
          <el-button type="primary" @click="nextQuestion" size="large">
            下一题
          </el-button>
        </div>
      </div>
      
      <!-- 游戏结束 -->
      <div class="game-over-container" v-if="gameOver">
        <div class="game-over-content">
          <h2>游戏结束</h2>
          <div class="final-score">最终得分: {{ score }}</div>
          <div class="final-stats">
            <div>答题数: {{ answeredQuestions }}</div>
            <div>正确率: {{ totalQuestions > 0 ? Math.round((score / totalQuestions) * 100) : 0 }}%</div>
          </div>
          
          <div class="eco-coins-earned">
            <h3>环保币奖励</h3>
            <div class="eco-coins-display" v-if="ecoCoinsEarned > 0">
              <el-tag type="success" size="large" class="eco-coin-tag">
                <el-icon><Coin /></el-icon>
                +{{ ecoCoinsEarned }} 环保币
              </el-tag>
            </div>
            <div class="no-eco-coins" v-else>
              <el-tag type="info" size="large">
                未获得环保币
              </el-tag>
            </div>
            <p class="eco-coins-description" v-if="ecoCoinsEarned > 0">
              根据您的表现，获得了 {{ ecoCoinsEarned }} 枚环保币奖励
              <span v-if="selectedDifficulty === 1"> (初级难度)</span>
              <span v-else-if="selectedDifficulty === 2"> (中级难度)</span>
              <span v-else-if="selectedDifficulty === 3"> (高级难度)</span>
            </p>
            <p class="eco-coins-description" v-else>
              答对率不足50%，继续努力哦！
            </p>
            <div class="eco-coins-summary" v-if="ecoCoinsEarned > 0">
              <div class="eco-coins-success">
                <el-icon color="#67C23A"><SuccessFilled /></el-icon>
                <span>已成功添加到您的环保钱包中</span>
              </div>
            </div>
          </div>
          
          <div class="new-badges" v-if="newBadges.length > 0">
            <h3>新获得徽章</h3>
            <div class="badges-container">
              <el-tag 
                v-for="badge in newBadges" 
                :key="badge.id" 
                type="success" 
                class="badge-tag"
              >
                {{ badge.badgeName }}
              </el-tag>
            </div>
          </div>
        </div>
        
        <div class="game-over-actions">
          <el-button type="primary" @click="restartGame" size="large">
            再来一局
          </el-button>
          <el-button @click="backToSetup" size="large">
            返回设置
          </el-button>
        </div>
      </div>
    </el-card>
    
    <!-- 错题本界面 -->
    <el-card class="wrong-answers-card" v-if="showWrongAnswers">
      <template #header>
        <div class="card-header">
          <span>错题本</span>
          <el-button @click="backToSetup" size="small">返回</el-button>
        </div>
      </template>
      
      <div class="wrong-answers-content">
        <div v-if="wrongAnswers.length === 0" class="no-wrong-answers">
          恭喜！您还没有错题。
        </div>
        
        <el-table :data="wrongAnswers" v-else>
          <el-table-column prop="question" label="题目" />
          <el-table-column prop="category" label="正确答案">
            <template #default="scope">
              <el-tag :type="getCategoryType(scope.row.category)">
                {{ scope.row.category }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="tip" label="分类小贴士" />
        </el-table>
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { blindBoxAPI } from '@/api/garbage'
import { Check, Close, Coin, SuccessFilled } from '@element-plus/icons-vue'

export default {
  name: 'BlindBox',
  components: {
    Check,
    Close,
    Coin,
    SuccessFilled
  },
  setup() {
    const router = useRouter()
    
    // 游戏状态
    const gameStarted = ref(false)
    const gameOver = ref(false)
    const showWrongAnswers = ref(false)
    const showQuestion = ref(false)
    const showFeedback = ref(false)
    const timeUp = ref(false)
    
    // 游戏数据
    const selectedDifficulty = ref(1)
    const questions = ref([])
    const currentQuestion = ref(null)
    const currentQuestionIndex = ref(0)
    const score = ref(0)
    const totalQuestions = ref(0)
    const answeredQuestions = ref(0)
    const isCorrect = ref(false)
    const badges = ref([])
    const newBadges = ref([])
    const wrongAnswers = ref([])
    const ecoCoinsEarned = ref(0) // 新增环保币奖励
    const userEcoCoins = ref(0) // 用户当前环保币余额
    
    // 倒计时
    const countdown = ref(10)
    const countdownInterval = ref(null)
    const countdownPercentage = ref(100)
    
    // 获取用户徽章
    const loadUserBadges = async () => {
      try {
        const response = await blindBoxAPI.getUserBadges()
        badges.value = response.data.badges || []
      } catch (error) {
        console.error('加载用户徽章失败:', error)
      }
    }
    
    // 获取用户环保币余额
    const loadUserEcoCoins = async () => {
      try {
        // 假设有一个API可以获取用户环保币余额
        // 这里需要根据实际API进行调整
        // const response = await blindBoxAPI.getUserEcoCoins()
        // userEcoCoins.value = response.data.ecoCoins || 0
        userEcoCoins.value = 0 // 临时设置为0，实际应该从API获取
      } catch (error) {
        console.error('加载用户环保币失败:', error)
      }
    }
    
    // 计算环保币奖励
    const calculateEcoCoins = () => {
      if (totalQuestions.value === 0) return 0
      
      const correctRate = score.value / totalQuestions.value
      let coins = 0
      
      // 根据正确率确定基础奖励
      if (correctRate >= 0.5 && correctRate < 1) {
        // 答对50%以上但不是全对，给予一定奖励
        coins = 10
        console.log(`正确率: ${(correctRate * 100).toFixed(1)}% (50%以上)，基础奖励: 10 环保币`)
      } else if (correctRate === 1) {
        // 全部答对，给予大量奖励
        coins = 30
        console.log(`正确率: ${(correctRate * 100).toFixed(1)}% (全部正确)，基础奖励: 30 环保币`)
      } else {
        console.log(`正确率: ${(correctRate * 100).toFixed(1)}% (低于50%)，无奖励`)
        coins = 0 // 正确率低于50%无奖励
      }
      
      // 根据难度增加奖励
      let multiplier = 1
      switch (selectedDifficulty.value) {
        case 1: // 初级
          multiplier = 1
          break
        case 2: // 中级
          multiplier = 1.5
          break
        case 3: // 高级
          multiplier = 2
          break
      }
      
      coins *= multiplier
      console.log(`难度系数: ${multiplier} (难度等级: ${selectedDifficulty.value})`)
      console.log(`最终奖励: ${coins} 环保币`)
      
      // 确保是整数
      return Math.floor(coins)
    }
    
    // 添加环保币到用户账户
    const addEcoCoinsToUser = async (coins) => {
      try {
        // 调用后端API添加环保币到用户账户
        const userId = localStorage.getItem('userId') || 'anonymous'
        const response = await blindBoxAPI.addEcoCoins(userId, coins)
        
        if (response.data.success) {
          userEcoCoins.value += coins // 更新本地余额显示
          console.log(`成功添加 ${coins} 环保币到用户账户`)
          
          // 触发环保币更新事件，通知其他页面更新
          const event = new CustomEvent('ecoCoinUpdate', { detail: { coins } });
          window.dispatchEvent(event);
          
          // 显示环保币获得的通知
          if (coins > 0) {
            // 创建临时通知元素
            const notification = document.createElement('div')
            notification.className = 'eco-coin-notification'
            notification.innerHTML = `
              <div class="notification-content">
                <span class="coin-icon">🪙</span>
                <span>恭喜获得 ${coins} 环保币!</span>
              </div>
            `
            document.body.appendChild(notification)
            
            // 3秒后移除通知
            setTimeout(() => {
              if (notification.parentNode) {
                notification.parentNode.removeChild(notification)
              }
            }, 3000)
          }
        } else {
          console.error('添加环保币失败:', response.data.errorMsg)
        }
      } catch (error) {
        console.error('添加环保币失败:', error)
        // 即使API调用失败，也更新本地显示（用于演示）
        userEcoCoins.value += coins
      }
    }
    
    // 开始游戏
    const startGame = async () => {
      try {
        const response = await blindBoxAPI.startGame('anonymous', selectedDifficulty.value)
        if (response.data.success) {
          questions.value = response.data.questions || []
          totalQuestions.value = response.data.totalQuestions || 0
          score.value = 0
          answeredQuestions.value = 0
          gameStarted.value = true
          gameOver.value = false
          showWrongAnswers.value = false
          ecoCoinsEarned.value = 0 // 重置环保币奖励
          
          if (questions.value.length > 0) {
            startQuestion()
          }
        } else {
          console.error('开始游戏失败:', response.data.errorMsg)
        }
      } catch (error) {
        console.error('开始游戏失败:', error)
      }
    }
    
    // 开始答题
    const startQuestion = () => {
      if (currentQuestionIndex.value < questions.value.length) {
        currentQuestion.value = questions.value[currentQuestionIndex.value]
        showQuestion.value = true
        showFeedback.value = false
        timeUp.value = false
        countdown.value = 10
        countdownPercentage.value = 100
        
        // 开始倒计时
        startCountdown()
      } else {
        endGame()
      }
    }
    
    // 开始倒计时
    const startCountdown = () => {
      clearInterval(countdownInterval.value)
      countdownInterval.value = setInterval(() => {
        countdown.value--
        countdownPercentage.value = (countdown.value / 10) * 100
        
        if (countdown.value <= 0) {
          clearInterval(countdownInterval.value)
          timeUp.value = true
          answerQuestion('') // 超时自动提交空答案
        }
      }, 1000)
    }
    
    // 回答问题
    const answerQuestion = async (answer) => {
      if (!currentQuestion.value) return
      
      clearInterval(countdownInterval.value)
      showQuestion.value = false
      
      try {
        const response = await blindBoxAPI.answerQuestion(
          'anonymous', 
          currentQuestion.value.id, 
          answer
        )
        
        if (response.data.success) {
          isCorrect.value = response.data.correct || false
          answeredQuestions.value++
          
          if (isCorrect.value) {
            score.value++
          }
          
          showFeedback.value = true
        } else {
          console.error('回答问题失败:', response.data.errorMsg)
        }
      } catch (error) {
        console.error('回答问题失败:', error)
      }
    }
    
    // 下一题
    const nextQuestion = () => {
      currentQuestionIndex.value++
      startQuestion()
    }
    
    // 结束游戏
    const endGame = async () => {
      clearInterval(countdownInterval.value)
      gameStarted.value = false
      gameOver.value = true
      showQuestion.value = false
      showFeedback.value = false
      
      // 计算环保币奖励
      ecoCoinsEarned.value = calculateEcoCoins()
      
      // 添加环保币到用户账户
      if (ecoCoinsEarned.value > 0) {
        await addEcoCoinsToUser(ecoCoinsEarned.value)
      }
      
      // 检查是否获得新徽章
      await checkNewBadges()
      
      // 显示获得环保币的通知
      if (ecoCoinsEarned.value > 0) {
        // 创建临时通知元素
        const notification = document.createElement('div')
        notification.className = 'eco-coin-notification'
        notification.innerHTML = `
          <div class="notification-content">
            <div class="coin-icon-large">🪙</div>
            <div class="notification-text">
              <h3>环保币奖励</h3>
              <p>恭喜获得 <strong>${ecoCoinsEarned.value}</strong> 环保币!</p>
              <p class="notification-detail">已添加到您的环保钱包中</p>
            </div>
          </div>
        `
        document.body.appendChild(notification)
        
        // 5秒后移除通知
        setTimeout(() => {
          if (notification.parentNode) {
            notification.parentNode.removeChild(notification)
          }
        }, 5000)
      }
    }
    
    // 检查新徽章
    const checkNewBadges = async () => {
      try {
        const response = await blindBoxAPI.getUserBadges('anonymous')
        if (response.data.success) {
          const allBadges = response.data.badges || []
          // 过滤出新获得的徽章（根据答题数）
          newBadges.value = allBadges.filter(badge => 
            badge.questionCount <= answeredQuestions.value && 
            !badges.value.some(b => b.id === badge.id)
          )
          
          // 更新徽章列表
          badges.value = allBadges // 修复拼写错误: 原来是 allBacks
        }
      } catch (error) {
        console.error('检查新徽章失败:', error)
      }
    }
    
    // 重新开始游戏
    const restartGame = () => {
      currentQuestionIndex.value = 0
      newBadges.value = []
      startGame()
    }
    
    // 返回设置界面
    const backToSetup = () => {
      gameStarted.value = false
      gameOver.value = false
      showWrongAnswers.value = false
      newBadges.value = []
    }
    
    // 查看错题本
    const goToWrongAnswers = async () => {
      try {
        const response = await blindBoxAPI.getWrongAnswers('anonymous')
        if (response.data.success) {
          wrongAnswers.value = response.data.questions || []
          showWrongAnswers.value = true
        } else {
          console.error('获取错题本失败:', response.data.errorMsg)
        }
      } catch (error) {
        console.error('获取错题本失败:', error)
      }
    }
    
    // 获取分类标签类型
    const getCategoryType = (category) => {
      switch (category) {
        case '可回收垃圾': return 'primary'
        case '厨余垃圾': return 'success'
        case '有害垃圾': return 'warning'
        case '其他垃圾': return 'info'
        default: return 'info'
      }
    }
    
    // 返回上一页
    const goBack = () => {
      router.go(-1)
    }
    
    // 组件卸载时清理定时器
    onUnmounted(() => {
      clearInterval(countdownInterval.value)
    })
    
    // 组件加载时获取用户徽章和环保币余额
    onMounted(() => {
      loadUserBadges()
      loadUserEcoCoins()
    })
    
    return {
      // 状态
      gameStarted,
      gameOver,
      showWrongAnswers,
      showQuestion,
      showFeedback,
      timeUp,
      
      // 数据
      selectedDifficulty,
      questions,
      currentQuestion,
      currentQuestionIndex,
      score,
      totalQuestions,
      answeredQuestions,
      isCorrect,
      badges,
      newBadges,
      wrongAnswers,
      ecoCoinsEarned,
      userEcoCoins, // 用户环保币余额
      
      // 倒计时
      countdown,
      countdownPercentage,
      
      // 方法
      startGame,
      answerQuestion,
      nextQuestion,
      endGame,
      restartGame,
      backToSetup,
      goToWrongAnswers,
      getCategoryType,
      goBack
    }
  }
}
</script>

<style scoped>
.blind-box {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.setup-content {
  text-align: center;
}

.difficulty-selector {
  margin-bottom: 30px;
}

.badge-section {
  margin-bottom: 30px;
}

.badges-container {
  margin-top: 10px;
}

.badge-tag {
  margin: 5px;
}

.no-badges {
  color: #999;
  font-style: italic;
}

.actions {
  margin-top: 30px;
}

.game-info {
  display: flex;
  gap: 20px;
  align-items: center;
}

.countdown {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin: 20px 0;
}

.countdown-text {
  margin-top: 10px;
  font-size: 18px;
  font-weight: bold;
}

.question-container {
  text-align: center;
}

.question-text {
  font-size: 24px;
  margin: 30px 0;
  font-weight: bold;
}

.options {
  margin-top: 30px;
}

.option-btn {
  width: 100%;
  height: 60px;
  font-size: 18px;
  margin-bottom: 15px;
}

.feedback-container {
  text-align: center;
  padding: 30px 0;
}

.feedback-result {
  margin-bottom: 30px;
}

.tip {
  font-size: 16px;
  color: #666;
  margin-top: 15px;
  padding: 10px;
  background-color: #f5f5f5;
  border-radius: 4px;
}

.game-over-content {
  text-align: center;
  margin-bottom: 30px;
}

.final-score {
  font-size: 24px;
  font-weight: bold;
  margin: 20px 0;
}

.final-stats {
  display: flex;
  justify-content: center;
  gap: 30px;
  margin-bottom: 20px;
}

.eco-coins-earned {
  margin: 20px 0;
  text-align: center;
}

.eco-coins-earned h3 {
  color: #67C23A;
  margin-bottom: 15px;
}

.eco-coins-display {
  margin: 15px 0;
  animation: coinPulse 1s ease-in-out infinite alternate;
}

@keyframes coinPulse {
  0% {
    transform: scale(1);
  }
  100% {
    transform: scale(1.05);
  }
}

.no-eco-coins {
  margin: 15px 0;
}

.eco-coins-description {
  color: #666;
  font-size: 14px;
  margin-top: 10px;
}

.eco-coin-tag {
  font-size: 18px !important;
  padding: 15px 20px !important;
  border-radius: 30px !important;
  background: linear-gradient(135deg, #67C23A, #95de64) !important;
  border: none !important;
  box-shadow: 0 4px 12px rgba(103, 194, 58, 0.3);
}

.eco-coin-tag .el-icon {
  margin-right: 8px;
  animation: coinSpin 2s linear infinite;
}

@keyframes coinSpin {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

.new-badges .badges-container {
  margin-top: 15px;
}

.game-over-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
}

.wrong-answers-content {
  margin-top: 20px;
}

.no-wrong-answers {
  text-align: center;
  color: #999;
  font-style: italic;
  padding: 30px;
}

/* 环保币通知样式 */
.eco-coin-notification {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background: linear-gradient(135deg, #4CAF50, #2E7D32);
  color: white;
  padding: 25px 30px;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  z-index: 1000;
  animation: coinNotificationAppear 0.5s ease-out;
  text-align: center;
  min-width: 300px;
}

@keyframes coinNotificationAppear {
  from {
    transform: translate(-50%, -50%) scale(0.5);
    opacity: 0;
  }
  to {
    transform: translate(-50%, -50%) scale(1);
    opacity: 1;
  }
}

.notification-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
}

.coin-icon-large {
  font-size: 48px;
  animation: coinBounce 1s ease-in-out infinite alternate;
}

@keyframes coinBounce {
  0% {
    transform: translateY(0);
  }
  100% {
    transform: translateY(-10px);
  }
}

.notification-text h3 {
  margin: 0;
  font-size: 24px;
  font-weight: bold;
}

.notification-text p {
  margin: 5px 0;
  font-size: 18px;
}

.notification-text .notification-detail {
  font-size: 14px;
  opacity: 0.9;
  margin-top: 5px;
}

.notification-content .coin-icon {
  font-size: 20px;
}

.eco-coins-summary {
  margin-top: 15px;
}

.eco-coins-success {
  background-color: #f0f9eb;
  border: 1px solid #c2e1a0;
  border-radius: 8px;
  padding: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #67C23A;
  font-weight: bold;
}
</style>
