<template>
  <div class="blind-box-game">
    <!-- 背景动画 -->
    <div class="background-animation">
      <div class="bubble" v-for="n in 15" :key="n"></div>
    </div>
    
    <!-- 顶部导航 -->
    <div class="game-header">
      <div class="header-left">
        <el-button circle plain @click="goBack" class="back-btn">
          <el-icon><Back /></el-icon>
        </el-button>
        <div class="game-title">垃圾分类盲盒挑战</div>
      </div>
      <div class="header-right">
        <div class="user-coins" v-if="gameStarted">
          <el-icon><Coin /></el-icon>
          <span>{{ userEcoCoins }}</span>
        </div>
      </div>
    </div>

    <!-- 游戏准备/设置界面 -->
    <div class="setup-container" v-if="!gameStarted && !showResult">
      <div class="hero-section">
        <div class="mascot">🎁</div>
        <h1>盲盒大挑战</h1>
        <p>测试你的分类知识，赢取稀有徽章！</p>
      </div>
      
      <div class="setup-panel">
        <div class="difficulty-options">
          <div 
            class="difficulty-card" 
            :class="{ active: selectedDifficulty === 1 }"
            @click="selectedDifficulty = 1"
          >
            <div class="diff-icon">🟢</div>
            <div class="diff-info">
              <h3>初级</h3>
              <p>日常常见垃圾</p>
            </div>
          </div>
          <div 
            class="difficulty-card" 
            :class="{ active: selectedDifficulty === 2 }"
            @click="selectedDifficulty = 2"
          >
            <div class="diff-icon">🟡</div>
            <div class="diff-info">
              <h3>中级</h3>
              <p>易混淆坑点</p>
            </div>
          </div>
          <div 
            class="difficulty-card" 
            :class="{ active: selectedDifficulty === 3 }"
            @click="selectedDifficulty = 3"
          >
            <div class="diff-icon">🔴</div>
            <div class="diff-info">
              <h3>高级</h3>
              <p>混合复杂挑战</p>
            </div>
          </div>
        </div>

        <div class="game-settings">
          <div class="setting-item">
            <span class="label">题目数量</span>
            <el-radio-group v-model="questionCount" size="small">
              <el-radio-button :label="5">5题</el-radio-button>
              <el-radio-button :label="10">10题</el-radio-button>
              <el-radio-button :label="20">20题</el-radio-button>
            </el-radio-group>
          </div>
        </div>

        <div class="action-area">
          <el-button class="start-btn" type="primary" @click="initGame" :loading="loading">
            开始挑战
          </el-button>
          <div class="sub-actions">
            <el-button link @click="showRule = true">规则说明</el-button>
            <el-button link @click="goToWrongAnswers">错题本</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 盲盒开启过场动画 -->
    <div class="blind-box-opening" v-if="isOpeningBox">
      <div class="box-container" :class="{ 'shake': boxShaking, 'open': boxOpened }">
        <div class="box-lid"></div>
        <div class="box-body">
          <div class="box-question-mark">?</div>
        </div>
        <div class="light-beam" v-if="boxOpened"></div>
        <div class="item-reveal" v-if="boxOpened">
          <div class="reveal-content">{{ currentQuestion?.question }}</div>
        </div>
      </div>
    </div>

    <!-- 游戏主界面 -->
    <div class="game-play-container" v-if="gameStarted && !isOpeningBox && !showResult">
      <!-- 进度条 -->
      <div class="progress-bar">
        <div class="progress-fill" :style="{ width: `${(answeredQuestions / totalQuestions) * 100}%` }"></div>
      </div>
      
      <!-- 状态栏 -->
      <div class="game-status-bar">
        <div class="timer" :class="{ 'urgent': countdown <= 3 }">
          <el-icon><Timer /></el-icon> {{ countdown }}s
        </div>
        <div class="score-display">
          得分: <span class="score-value">{{ score }}</span>
        </div>
        <div class="streak-badge" v-if="streakCount > 1">
          🔥 {{ streakCount }}连击
        </div>
      </div>

      <!-- 问题卡片 -->
      <div class="question-card" :class="{ 'card-enter': showQuestionCard }">
        <div class="question-header">
          <span class="q-tag">第 {{ currentQuestionIndex + 1 }} 题</span>
          <span class="diff-tag">{{ difficultyLabel }}</span>
        </div>
        <div class="question-content">
          <h2>{{ currentQuestion?.question }}</h2>
        </div>
      </div>

      <!-- 选项区域 -->
      <div class="options-grid">
        <button 
          class="option-btn recyclable" 
          @click="handleAnswer('可回收垃圾')"
          :disabled="isAnswering"
        >
          <div class="opt-icon">♻️</div>
          <div class="opt-text">可回收垃圾</div>
        </button>
        <button 
          class="option-btn hazardous" 
          @click="handleAnswer('有害垃圾')"
          :disabled="isAnswering"
        >
          <div class="opt-icon">☠️</div>
          <div class="opt-text">有害垃圾</div>
        </button>
        <button 
          class="option-btn kitchen" 
          @click="handleAnswer('厨余垃圾')"
          :disabled="isAnswering"
        >
          <div class="opt-icon">🍎</div>
          <div class="opt-text">厨余垃圾</div>
        </button>
        <button 
          class="option-btn other" 
          @click="handleAnswer('其他垃圾')"
          :disabled="isAnswering"
        >
          <div class="opt-icon">🗑️</div>
          <div class="opt-text">其他垃圾</div>
        </button>
      </div>

      <!-- 反馈遮罩 -->
      <div class="feedback-overlay" v-if="showFeedback" @click="nextQuestion">
        <div class="feedback-card" :class="isCorrect ? 'correct' : 'wrong'">
          <div class="feedback-icon">
            <el-icon v-if="isCorrect"><Select /></el-icon>
            <el-icon v-else><CloseBold /></el-icon>
          </div>
          <h3 class="feedback-title">{{ isCorrect ? '回答正确！' : '回答错误' }}</h3>
          <p class="feedback-msg" v-if="!isCorrect">正确答案是：{{ currentQuestion?.category }}</p>
          <p class="feedback-tip">{{ currentQuestion?.tip || '继续加油！' }}</p>
          <div class="feedback-footer">点击任意处继续</div>
        </div>
      </div>
    </div>

    <!-- 结算界面 -->
    <div class="result-container" v-if="showResult">
      <div class="result-card">
        <div class="result-header">
          <h2>挑战完成</h2>
          <div class="result-score">{{ score }} <span class="total">/ {{ totalQuestions }}</span></div>
        </div>
        
        <div class="stats-grid">
          <div class="stat-item">
            <div class="stat-value">{{ Math.round((score / totalQuestions) * 100) }}%</div>
            <div class="stat-label">正确率</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ maxStreak }}</div>
            <div class="stat-label">最高连击</div>
          </div>
          <div class="stat-item highlight">
            <div class="stat-value">+{{ ecoCoinsEarned }}</div>
            <div class="stat-label">环保币</div>
          </div>
        </div>

        <div class="badges-earned" v-if="newBadges.length > 0">
          <h3>获得新徽章</h3>
          <div class="badge-list">
            <div class="badge-item" v-for="badge in newBadges" :key="badge.id">
              <div class="badge-img">🏅</div>
              <span>{{ badge.badgeName }}</span>
            </div>
          </div>
        </div>

        <div class="result-actions">
          <el-button type="primary" size="large" @click="restartGame" class="restart-btn">再来一局</el-button>
          <el-button size="large" @click="backToSetup">返回首页</el-button>
        </div>
      </div>
    </div>

    <!-- 规则弹窗 -->
    <el-dialog v-model="showRule" title="游戏规则" width="300px">
      <div class="rules-content">
        <p>1. 每次挑战随机抽取题目。</p>
        <p>2. 答对得分并获得连击加成。</p>
        <p>3. 挑战结束后根据表现结算环保币。</p>
        <p>4. 连击越多，奖励越丰厚！</p>
      </div>
    </el-dialog>
    
    <!-- 错题本弹窗 -->
    <el-dialog v-model="showWrongAnswers" title="我的错题本" width="800px" custom-class="wrong-answers-dialog">
       <div class="wrong-book-container">
         <div class="wrong-header">
           <div class="wrong-stat">共收录 <span class="count">{{ wrongAnswers.length }}</span> 道错题</div>
           <el-input 
             v-model="searchKeyword" 
             placeholder="搜索题目..." 
             prefix-icon="Search"
             clearable
             style="width: 200px"
             size="small"
           />
         </div>
         
         <div class="wrong-list-wrapper">
           <el-empty v-if="filteredWrongAnswers.length === 0" description="暂无相关错题，太棒了！" />
           <div class="wrong-card" v-for="(item, index) in filteredWrongAnswers" :key="index">
             <div class="card-left">
               <div class="q-text">{{ item.question }}</div>
               <div class="q-tip" v-if="item.tip">
                 <el-icon><InfoFilled /></el-icon> {{ item.tip }}
               </div>
             </div>
             <div class="card-right">
               <div class="correct-tag" :class="getCategoryClass(item.category)">
                 {{ item.category }}
               </div>
             </div>
           </div>
         </div>
       </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { blindBoxAPI, virtualWalletAPI } from '@/api/garbage'
import { Back, Coin, Timer, Select, CloseBold, Search, InfoFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

export default {
  name: 'BlindBox',
  components: { Back, Coin, Timer, Select, CloseBold, Search, InfoFilled },
  setup() {
    const router = useRouter()
    
    // 状态控制
    const loading = ref(false)
    const gameStarted = ref(false)
    const showResult = ref(false)
    const isOpeningBox = ref(false)
    const boxShaking = ref(false)
    const boxOpened = ref(false)
    const showFeedback = ref(false)
    const showQuestionCard = ref(false)
    const isAnswering = ref(false)
    const showRule = ref(false)
    const showWrongAnswers = ref(false)
    const searchKeyword = ref('')

    // 游戏数据
    const selectedDifficulty = ref(1)
    const questionCount = ref(5)
    const questions = ref([])
    const currentQuestionIndex = ref(0)
    const currentQuestion = ref(null)
    const score = ref(0)
    const streakCount = ref(0)
    const maxStreak = ref(0)
    const totalQuestions = ref(0)
    const answeredQuestions = ref(0)
    const userEcoCoins = ref(0)
    const ecoCoinsEarned = ref(0)
    const isCorrect = ref(false)
    const newBadges = ref([])
    const wrongAnswers = ref([])

    // 倒计时
    const countdown = ref(15)
    const timer = ref(null)

    // 计算属性
    const difficultyLabel = computed(() => {
      const map = { 1: '初级', 2: '中级', 3: '高级' }
      return map[selectedDifficulty.value]
    })

    const filteredWrongAnswers = computed(() => {
      if (!searchKeyword.value) return wrongAnswers.value
      const lower = searchKeyword.value.toLowerCase()
      return wrongAnswers.value.filter(item => 
        item.question.toLowerCase().includes(lower) || 
        item.category.toLowerCase().includes(lower)
      )
    })

    const getCategoryClass = (cat) => {
      const map = {
        '可回收垃圾': 'tag-recyclable',
        '有害垃圾': 'tag-hazardous',
        '厨余垃圾': 'tag-kitchen',
        '其他垃圾': 'tag-other'
      }
      return map[cat] || 'tag-other'
    }

    // 初始化
    onMounted(() => {
      loadUserEcoCoins()
      loadWrongAnswers()
    })

    onUnmounted(() => {
      clearInterval(timer.value)
    })

    const goBack = () => router.push('/home')

    const loadUserEcoCoins = async () => {
      // 模拟获取
      userEcoCoins.value = 120 
    }
    
    const loadWrongAnswers = async () => {
        try {
            const res = await blindBoxAPI.getWrongAnswers('anonymous')
            if(res.data.success) {
                wrongAnswers.value = res.data.questions || []
            }
        } catch(e) { console.error(e) }
    }
    
    const goToWrongAnswers = () => {
        showWrongAnswers.value = true
    }

    // 游戏流程
    const initGame = async () => {
      loading.value = true
      try {
        const res = await blindBoxAPI.startGame('anonymous', selectedDifficulty.value)
        if (res.data.success) {
          questions.value = res.data.questions.slice(0, questionCount.value) || []
          totalQuestions.value = questions.value.length
          
          // 重置状态
          score.value = 0
          streakCount.value = 0
          maxStreak.value = 0
          currentQuestionIndex.value = 0
          answeredQuestions.value = 0
          gameStarted.value = true
          showResult.value = false
          
          // 播放开箱动画
          playBoxAnimation()
        } else {
          ElMessage.error('无法开始游戏: ' + res.data.errorMsg)
        }
      } catch (e) {
        ElMessage.error('网络错误，请稍后重试')
      } finally {
        loading.value = false
      }
    }

    const playBoxAnimation = () => {
      isOpeningBox.value = true
      boxShaking.value = false
      boxOpened.value = false
      
      // 设置当前问题
      currentQuestion.value = questions.value[currentQuestionIndex.value]
      
      // 动画序列
      setTimeout(() => { boxShaking.value = true }, 500)
      setTimeout(() => { 
        boxShaking.value = false
        boxOpened.value = true
      }, 1500)
      setTimeout(() => {
        isOpeningBox.value = false
        showQuestionCard.value = true
        startTimer()
      }, 2500)
    }

    const startTimer = () => {
      countdown.value = 15
      clearInterval(timer.value)
      timer.value = setInterval(() => {
        countdown.value--
        if (countdown.value <= 0) {
          handleTimeout()
        }
      }, 1000)
    }

    const handleTimeout = () => {
      clearInterval(timer.value)
      handleAnswer(null) // 超时传 null
    }

    const handleAnswer = async (answer) => {
      if (isAnswering.value) return
      isAnswering.value = true
      clearInterval(timer.value)

      // 判断逻辑
      const correct = currentQuestion.value.category === answer
      isCorrect.value = correct
      
      if (correct) {
        score.value++
        streakCount.value++
        if (streakCount.value > maxStreak.value) maxStreak.value = streakCount.value
      } else {
        streakCount.value = 0
      }
      
      // 提交后台
      try {
          await blindBoxAPI.answerQuestion('anonymous', currentQuestion.value.id, answer || 'timeout')
      } catch(e) {}

      answeredQuestions.value++
      showFeedback.value = true
    }

    const nextQuestion = () => {
      showFeedback.value = false
      isAnswering.value = false
      currentQuestionIndex.value++
      
      if (currentQuestionIndex.value >= totalQuestions.value) {
        finishGame()
      } else {
        // 下一题不再播放开箱动画，直接切题
        currentQuestion.value = questions.value[currentQuestionIndex.value]
        showQuestionCard.value = false
        setTimeout(() => { showQuestionCard.value = true }, 100)
        startTimer()
      }
    }

    const finishGame = () => {
      gameStarted.value = true
      showResult.value = true

      // 计算奖励
      let base = Math.floor(score.value * 2 * (selectedDifficulty.value * 0.5 + 0.5))
      ecoCoinsEarned.value = base + Math.floor(maxStreak.value / 2)
      userEcoCoins.value += ecoCoinsEarned.value

      // 模拟徽章
      if (score.value === totalQuestions.value) {
          newBadges.value = [{ id: 1, badgeName: '全对大神' }]
      } else {
          newBadges.value = []
      }

      // 发放环保币和积分奖励
      rewardUser(ecoCoinsEarned.value, score.value * 5, '知识盲盒游戏')
    }

    // 发放奖励（环保币 + 积分）
    const rewardUser = async (coins, points, source) => {
      const userId = localStorage.getItem('userId')
      if (!userId || userId === 'anonymous') {
        console.log('[BlindBox] 未登录用户，跳过奖励发放')
        return
      }

      try {
        // 发放环保币
        const coinRes = await virtualWalletAPI.addBalance(coins)
        console.log(`[BlindBox] 发放 ${coins} 环保币成功:`, coinRes.data)

        // 发放积分
        const pointRes = await virtualWalletAPI.addPoints(points, source)
        console.log(`[BlindBox] 发放 ${points} 积分成功:`, pointRes.data)

        // 触发钱包更新事件
        window.dispatchEvent(new CustomEvent('ecoCoinUpdate', {
          detail: { coins, points, source, timestamp: Date.now() }
        }))

        ElMessage.success(`获得 ${coins} 环保币和 ${points} 积分！`)
      } catch (error) {
        console.error('[BlindBox] 奖励发放失败:', error)
      }
    }

    const restartGame = () => {
      showResult.value = false
      gameStarted.value = false
    }

    const backToSetup = () => {
      showResult.value = false
      gameStarted.value = false
    }

    return {
      loading, gameStarted, showResult, isOpeningBox, boxShaking, boxOpened,
      showFeedback, showQuestionCard, isAnswering, showRule, showWrongAnswers,
      selectedDifficulty, questionCount, score, streakCount, maxStreak,
      totalQuestions, answeredQuestions, userEcoCoins, ecoCoinsEarned,
      currentQuestion, currentQuestionIndex, difficultyLabel, countdown,
      isCorrect, newBadges, wrongAnswers, searchKeyword, filteredWrongAnswers,
      goBack, initGame, handleAnswer, nextQuestion, restartGame, backToSetup,
      goToWrongAnswers, getCategoryClass
    }
  }
}
</script>

<style scoped>
/* 错题本弹窗样式优化 */
:deep(.wrong-answers-dialog) {
  border-radius: 16px;
  overflow: hidden;
}
:deep(.wrong-answers-dialog .el-dialog__header) {
  margin: 0;
  padding: 20px;
  border-bottom: 1px solid #eee;
}
:deep(.wrong-answers-dialog .el-dialog__body) {
  padding: 0;
}

.wrong-book-container {
  height: 60vh;
  display: flex;
  flex-direction: column;
  background: #f8f9fa;
}

.wrong-header {
  padding: 15px 20px;
  background: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 10px rgba(0,0,0,0.05);
  z-index: 10;
}

.wrong-stat {
  font-size: 14px;
  color: #666;
}
.wrong-stat .count {
  font-weight: bold;
  color: #F56C6C;
  font-size: 16px;
}

.wrong-list-wrapper {
  flex: 1;
  overflow-y: auto;
  padding: 15px;
}

/* 滚动条美化 */
.wrong-list-wrapper::-webkit-scrollbar {
  width: 6px;
}
.wrong-list-wrapper::-webkit-scrollbar-thumb {
  background: #ddd;
  border-radius: 3px;
}
.wrong-list-wrapper::-webkit-scrollbar-track {
  background: transparent;
}

.wrong-card {
  background: #fff;
  border-radius: 12px;
  padding: 15px 20px;
  margin-bottom: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 5px rgba(0,0,0,0.03);
  transition: transform 0.2s, box-shadow 0.2s;
}

.wrong-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(0,0,0,0.08);
}

.card-left {
  flex: 1;
  margin-right: 20px;
}

.q-text {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 6px;
}

.q-tip {
  font-size: 12px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 4px;
  background: #f4f4f5;
  padding: 4px 8px;
  border-radius: 4px;
  display: inline-flex;
}

.card-right {
  flex-shrink: 0;
}

.correct-tag {
  font-size: 12px;
  font-weight: bold;
  padding: 4px 12px;
  border-radius: 20px;
  color: #fff;
}

.tag-recyclable { background: linear-gradient(135deg, #409EFF, #79bbff); }
.tag-hazardous { background: linear-gradient(135deg, #F56C6C, #f89898); }
.tag-kitchen { background: linear-gradient(135deg, #67C23A, #95d475); }
.tag-other { background: linear-gradient(135deg, #909399, #b1b3b8); }

/* 原有样式保持不变 */
.blind-box-game {
  width: 100%;
  height: 100vh;
  /* 绿色环保主题渐变：清新薄荷绿 -> 生态森林绿 */
  background: linear-gradient(135deg, #a8e6cf 0%, #134e5e 100%);
  position: relative;
  overflow: hidden;
  font-family: 'Segoe UI', sans-serif;
  color: #fff;
}

/* 动态背景气泡 */
.background-animation .bubble {
  position: absolute;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  animation: float 8s infinite ease-in-out;
}
.bubble:nth-child(odd) { width: 50px; height: 50px; left: 10%; animation-duration: 6s; }
.bubble:nth-child(even) { width: 80px; height: 80px; right: 20%; animation-duration: 10s; }

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-20px); }
}

/* 顶部栏 */
.game-header {
  padding: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
  z-index: 10;
}
.header-left { display: flex; align-items: center; gap: 15px; }
.game-title { font-size: 20px; font-weight: bold; text-shadow: 0 2px 4px rgba(0,0,0,0.2); }
.user-coins {
  background: rgba(0,0,0,0.3);
  padding: 5px 15px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  gap: 5px;
  font-weight: bold;
}

/* 准备界面 */
.setup-container {
  height: calc(100vh - 80px);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px;
}
.hero-section { text-align: center; margin-bottom: 40px; }
.mascot { font-size: 80px; animation: bounce 2s infinite; }
.hero-section h1 { font-size: 32px; margin: 10px 0; }
.hero-section p { opacity: 0.8; }

.setup-panel {
  background: rgba(255,255,255,0.1);
  backdrop-filter: blur(10px);
  padding: 30px;
  border-radius: 20px;
  width: 100%;
  max-width: 500px;
}

.difficulty-options {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
  margin-bottom: 30px;
}
.difficulty-card {
  background: rgba(255,255,255,0.1);
  border-radius: 12px;
  padding: 15px 10px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  border: 2px solid transparent;
}
.difficulty-card.active {
  background: rgba(255,255,255,0.2);
  border-color: #ffd700;
  transform: translateY(-5px);
}
.diff-icon { font-size: 24px; margin-bottom: 5px; }
.diff-info h3 { margin: 0; font-size: 14px; }
.diff-info p { margin: 0; font-size: 10px; opacity: 0.7; }

.game-settings { margin-bottom: 30px; text-align: center; }
.setting-item .label { margin-right: 15px; }

.action-area { text-align: center; }
.start-btn { 
  width: 100%; 
  height: 50px; 
  font-size: 18px; 
  border-radius: 25px; 
  /* 绿色渐变按钮 */
  background: linear-gradient(90deg, #67C23A 0%, #95d475 100%);
  border: none;
  font-weight: bold;
  color: #fff;
  box-shadow: 0 4px 10px rgba(103, 194, 58, 0.4);
}
.start-btn:hover {
  filter: brightness(1.1);
  transform: translateY(-2px);
  box-shadow: 0 6px 15px rgba(103, 194, 58, 0.5);
}
.sub-actions { margin-top: 15px; display: flex; justify-content: center; gap: 20px; }
.sub-actions .el-button { color: #fff; opacity: 0.8; }

/* 盲盒动画 */
.blind-box-opening {
  position: fixed;
  top: 0; left: 0; width: 100%; height: 100%;
  background: rgba(0,0,0,0.8);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 100;
}
.box-container {
  width: 200px; height: 200px;
  position: relative;
  transition: all 0.5s;
}
.box-body {
  width: 100%; height: 100%;
  /* 盲盒颜色调整为生态绿箱子 */
  background: #67C23A;
  border-radius: 20px;
  display: flex;
  justify-content: center;
  align-items: center;
  box-shadow: 0 10px 30px rgba(0,0,0,0.5);
}
.box-lid {
  position: absolute;
  top: 0; left: -10px; width: 220px; height: 60px;
  background: #95d475;
  border-radius: 10px;
  transform-origin: top;
  transition: transform 0.5s;
  z-index: 2;
}
.box-question-mark { font-size: 80px; font-weight: bold; color: rgba(255,255,255,0.4); }
.box-container.shake { animation: shake 0.5s infinite; }
.box-container.open .box-lid { transform: rotateX(120deg) translateY(-100px); opacity: 0; }
.light-beam {
  position: absolute;
  top: 50%; left: 50%;
  width: 0; height: 0;
  box-shadow: 0 0 100px 100px rgba(255, 255, 200, 0.8);
  animation: beam 1s forwards;
}
.item-reveal {
  position: absolute;
  top: -150px;
  width: 300px;
  text-align: center;
  animation: popUp 0.8s forwards;
  z-index: 10;
}
.reveal-content {
  background: #fff;
  color: #333;
  padding: 20px;
  border-radius: 15px;
  font-size: 24px;
  font-weight: bold;
  box-shadow: 0 5px 20px rgba(0,0,0,0.3);
}

/* 游戏主界面 */
.game-play-container {
  max-width: 600px;
  margin: 0 auto;
  padding: 20px;
  height: calc(100vh - 80px);
  display: flex;
  flex-direction: column;
}

.progress-bar {
  height: 6px;
  background: rgba(255,255,255,0.2);
  border-radius: 3px;
  margin-bottom: 20px;
  overflow: hidden;
}
.progress-fill { height: 100%; background: #67C23A; transition: width 0.3s; }

.game-status-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}
.timer {
  font-size: 24px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 5px;
}
.timer.urgent { color: #F56C6C; animation: pulse 0.5s infinite; }
.score-display { font-size: 18px; }
.score-value { font-weight: bold; font-size: 24px; color: #E6A23C; }
.streak-badge {
  background: #F56C6C;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
  font-weight: bold;
  animation: bounce 0.5s;
}

.question-card {
  background: #fff;
  color: #333;
  border-radius: 20px;
  padding: 30px;
  min-height: 200px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  text-align: center;
  margin-bottom: 40px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.2);
  transform: translateY(20px);
  opacity: 0;
  transition: all 0.5s;
}
.question-card.card-enter { transform: translateY(0); opacity: 1; }
.question-header { margin-bottom: 15px; display: flex; gap: 10px; }
.q-tag, .diff-tag { font-size: 12px; padding: 2px 8px; background: #f0f2f5; border-radius: 4px; color: #909399; }
.question-content h2 { font-size: 32px; margin: 0; }

.options-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
  flex: 1;
}
.option-btn {
  border: none;
  border-radius: 15px;
  background: rgba(255,255,255,0.9);
  padding: 15px;
  cursor: pointer;
  transition: transform 0.1s;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 0 rgba(0,0,0,0.1);
}
.option-btn:active { transform: translateY(4px); box-shadow: none; }
.option-btn:disabled { opacity: 0.7; cursor: not-allowed; }
.opt-icon { font-size: 32px; margin-bottom: 5px; }
.opt-text { font-size: 16px; font-weight: bold; color: #333; }

.option-btn.recyclable { color: #409EFF; }
.option-btn.hazardous { color: #F56C6C; }
.option-btn.kitchen { color: #67C23A; }
.option-btn.other { color: #909399; }

/* 反馈遮罩 */
.feedback-overlay {
  position: absolute;
  top: 0; left: 0; width: 100%; height: 100%;
  background: rgba(0,0,0,0.6);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 50;
  animation: fadeIn 0.2s;
}
.feedback-card {
  background: #fff;
  width: 80%;
  max-width: 320px;
  border-radius: 20px;
  padding: 30px;
  text-align: center;
  color: #333;
  animation: zoomIn 0.3s;
}
.feedback-icon { font-size: 50px; margin-bottom: 10px; }
.feedback-card.correct .feedback-icon { color: #67C23A; }
.feedback-card.wrong .feedback-icon { color: #F56C6C; }
.feedback-msg { font-size: 14px; color: #666; margin: 5px 0; }
.feedback-tip { font-size: 12px; color: #999; margin-top: 15px; padding-top: 15px; border-top: 1px solid #eee; }
.feedback-footer { margin-top: 20px; font-size: 12px; color: #bbb; }

/* 结算界面 */
.result-container {
  height: calc(100vh - 80px);
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
}
.result-card {
  background: #fff;
  color: #333;
  width: 100%;
  max-width: 400px;
  border-radius: 25px;
  padding: 40px 30px;
  text-align: center;
  box-shadow: 0 20px 50px rgba(0,0,0,0.3);
}
.result-header h2 { margin: 0; font-size: 24px; }
.result-score { font-size: 60px; font-weight: bold; color: #409EFF; margin: 10px 0; }
.result-score .total { font-size: 18px; color: #999; font-weight: normal; }

.stats-grid { display: flex; justify-content: space-around; margin: 30px 0; }
.stat-item .stat-value { font-size: 20px; font-weight: bold; }
.stat-item .stat-label { font-size: 12px; color: #999; }
.stat-item.highlight .stat-value { color: #E6A23C; }

.badges-earned { margin-bottom: 30px; }
.badge-list { display: flex; justify-content: center; gap: 15px; margin-top: 10px; }
.badge-item { display: flex; flex-direction: column; align-items: center; font-size: 12px; }
.badge-img { font-size: 30px; margin-bottom: 5px; }

.result-actions { display: flex; flex-direction: column; gap: 15px; }
.restart-btn { width: 100%; }

/* 动画 */
@keyframes shake { 0%, 100% { transform: rotate(0); } 25% { transform: rotate(-5deg); } 75% { transform: rotate(5deg); } }
@keyframes bounce { 0%, 100% { transform: translateY(0); } 50% { transform: translateY(-10px); } }
@keyframes pulse { 0% { opacity: 1; } 50% { opacity: 0.5; } 100% { opacity: 1; } }
@keyframes popUp { 0% { transform: translateY(50px) scale(0.5); opacity: 0; } 100% { transform: translateY(0) scale(1); opacity: 1; } }
@keyframes zoomIn { 0% { transform: scale(0.8); opacity: 0; } 100% { transform: scale(1); opacity: 1; } }
@keyframes fadeIn { 0% { opacity: 0; } 100% { opacity: 1; } }

/* 错题本 */
.wrong-list { padding: 10px; }
.wrong-item { background: #f9f9f9; padding: 15px; border-radius: 8px; margin-bottom: 10px; }
.wrong-q { font-weight: bold; margin-bottom: 5px; }
.wrong-a { font-size: 14px; margin-bottom: 5px; }
.wrong-tip { font-size: 12px; color: #666; }
</style>
