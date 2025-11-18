<template>
  <div class="blind-box" :class="themeClass">
    <el-page-header @back="goBack" content="垃圾盲盒" />
    <div class="ambient">
      <span class="blob b1"></span>
      <span class="blob b2"></span>
      <span class="blob b3"></span>
      <span class="blob b4"></span>
    </div>
    <div class="icon-tiling"></div>
    <div class="float-trash-layer">
      <span class="trash t1"></span>
      <span class="trash t2"></span>
      <span class="trash t3"></span>
      <span class="trash t4"></span>
      <span class="trash t5"></span>
    </div>
    <div class="interactive-trash-layer">
      <span
        v-for="item in trashItems"
        :key="item.id"
        :class="['trash-item', item.type, { flyout: item.flyout }]"
        :style="{ left: item.left + '%', top: item.top + '%' }"
        @contextmenu.prevent="openTrashMenu($event, item)"
      ></span>
    </div>
    <div
      class="trash-menu"
      v-if="trashMenu.visible"
      :style="{ left: trashMenu.x + 'px', top: trashMenu.y + 'px' }"
    >
      <div class="trash-menu-title">选择分类投放</div>
      <div class="trash-menu-actions">
        <el-button size="small" type="primary" @click="classifyTrash('可回收垃圾')">可回收</el-button>
        <el-button size="small" type="success" @click="classifyTrash('厨余垃圾')">厨余</el-button>
        <el-button size="small" type="warning" @click="classifyTrash('有害垃圾')">有害</el-button>
        <el-button size="small" type="info" @click="classifyTrash('其他垃圾')">其他</el-button>
      </div>
    </div>
    
    <!-- 游戏设置界面 -->
    <el-card class="setup-card" v-if="!gameStarted">
      <template #header>
        <div class="card-header">
          <span>游戏设置</span>
        </div>
      </template>
      
      <div class="setup-content">
        <el-row :gutter="20">
          <el-col :xs="24" :md="14">
            <div class="difficulty-selector">
              <h3>选择难度</h3>
              <el-radio-group v-model="selectedDifficulty">
                <el-radio :label="1">初级 · 日常常见垃圾 🧴</el-radio>
                <el-radio :label="2">中级 · 易混淆坑点 ❓</el-radio>
                <el-radio :label="3">高级 · 混合复杂挑战 🗳️</el-radio>
              </el-radio-group>
              <el-divider content-position="center">参数设置</el-divider>
            </div>
            <div class="config-section">
              <h3>游戏参数</h3>
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="题量">
                    <el-select v-model="questionCount" placeholder="选择题量">
                      <el-option :value="5" label="5题" />
                      <el-option :value="10" label="10题" />
                      <el-option :value="20" label="20题" />
                    </el-select>
                    <el-tag class="inline-tip" :type="questionTipType" effect="plain">{{ questionTip }}</el-tag>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="倒计时">
                    <el-select v-model="timerSeconds" placeholder="倒计时秒数">
                      <el-option :value="10" label="10秒" />
                      <el-option :value="15" label="15秒" />
                    </el-select>
                    <el-tag class="inline-tip" :type="timerTipType" effect="plain">{{ timerTip }}</el-tag>
                  </el-form-item>
                </el-col>
              </el-row>
            </div>
          </el-col>
          <el-col :xs="24" :md="10">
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
            <el-card class="tips-card" shadow="never">
              <template #header>
                <div class="card-header"><span>操作小技巧</span></div>
              </template>
              <el-timeline>
                <el-timeline-item timestamp="快捷键" type="success">数字键 1/2/3/4 快速选择分类</el-timeline-item>
                <el-timeline-item timestamp="导航" type="primary">N 进入下一题，Esc 结束游戏</el-timeline-item>
                <el-timeline-item timestamp="暂停" type="info">随时暂停/继续，不影响计分</el-timeline-item>
              </el-timeline>
            </el-card>
          </el-col>
        </el-row>
        
        <div class="actions">
          <el-button type="primary" @click="startGame" size="large">
            开始游戏
          </el-button>
          <el-popover placement="top" width="300" trigger="click">
            <template #reference>
              <el-button class="rule-btn" type="default" size="large">规则说明</el-button>
            </template>
            <ul class="guide-list">
              <li>数字键 1/2/3/4 选择分类</li>
              <li>Esc 结束；N 下一题</li>
              <li>正确 +1 分，按难度结算环保币</li>
            </ul>
          </el-popover>
          <el-button @click="goToWrongAnswers" size="large">
            错题本
          </el-button>
        </div>
      </div>
  </el-card>
  
  <!-- 游戏界面 -->
  <el-card class="game-card" v-if="gameStarted">
    <div class="bg-decor">
      <span class="decor leaf"></span>
      <span class="decor recycle"></span>
      <span class="decor drop"></span>
    </div>
    <template #header>
      <div class="card-header">
        <span>垃圾盲盒</span>
        <div class="game-info">
            <span>得分: {{ score }}</span>
            <span>进度: {{ answeredQuestions }}/{{ totalQuestions }}</span>
            <el-button @click="pauseGame" v-if="!paused && showQuestion" size="small">暂停</el-button>
            <el-button @click="resumeGame" v-if="paused && showQuestion" size="small" type="primary">继续</el-button>
            <el-button type="danger" @click="endGame" size="small">结束游戏</el-button>
          </div>
        </div>
      </template>
      <div class="coin-toast" v-if="showCoinToast">
        <el-tag type="success" class="coin-toast-tag">
          <el-icon><Coin /></el-icon>
          恭喜获得 {{ coinToastAmount }} 环保币
        </el-tag>
      </div>
      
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
          <el-divider />
          <el-row :gutter="20">
            <el-col :span="12">
              <el-button 
                type="primary" 
                @click="answerQuestion('可回收垃圾')" 
                class="option-btn"
                :disabled="timeUp || paused"
              >
                可回收垃圾
              </el-button>
            </el-col>
            <el-col :span="12">
              <el-button 
                type="success" 
                @click="answerQuestion('厨余垃圾')" 
                class="option-btn"
                :disabled="timeUp || paused"
              >
                厨余垃圾
              </el-button>
            </el-col>
            <el-col :span="12">
              <el-button 
                type="warning" 
                @click="answerQuestion('有害垃圾')" 
                class="option-btn"
                :disabled="timeUp || paused"
              >
                有害垃圾
              </el-button>
            </el-col>
            <el-col :span="12">
              <el-button 
                type="info" 
                @click="answerQuestion('其他垃圾')" 
                class="option-btn"
                :disabled="timeUp || paused"
              >
                其他垃圾
              </el-button>
            </el-col>
          </el-row>
          <div class="option-extra">
            <el-button text type="primary" @click="skipQuestion" :disabled="paused">跳过本题 (不计分)</el-button>
            <el-popover placement="top" width="280" trigger="click">
              <template #reference>
                <el-button text type="info">说明</el-button>
              </template>
              <ul class="guide-list">
                <li>数字键 1/2/3/4 选择分类</li>
                <li>Esc 结束；N 下一题</li>
                <li>正确 +1 分，按难度结算环保币</li>
              </ul>
            </el-popover>
          </div>
          <el-alert title="答题后可按 N 快速进入下一题" type="info" show-icon closable class="next-tip" />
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
          <el-descriptions :column="1" border class="final-stats">
            <el-descriptions-item label="答题数">{{ answeredQuestions }}</el-descriptions-item>
            <el-descriptions-item label="正确率">{{ totalQuestions > 0 ? Math.round((score / totalQuestions) * 100) : 0 }}%</el-descriptions-item>
            <el-descriptions-item label="当前环保币">{{ userEcoCoins }}</el-descriptions-item>
          </el-descriptions>
          <el-divider />
          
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
            <p class="eco-coins-description">当前环保币余额：{{ userEcoCoins }}</p>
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
    
    <!-- 环保币奖励弹窗（游戏结束显示） -->
    <el-dialog v-model="showCoinRewardDialog" title="环保币奖励" width="420px">
      <div class="coin-reward-content">
        <p>本次获得：<strong>{{ ecoCoinsEarned }}</strong> 环保币</p>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button type="primary" @click="showCoinRewardDialog = false">我知道了</el-button>
        </span>
      </template>
    </el-dialog>
    <!-- 分类知识锦囊弹窗 -->
    <el-dialog v-model="knowledgeDialog" title="分类知识锦囊" width="520px">
      <el-collapse>
        <el-collapse-item title="可回收垃圾" name="recycle">
          主要包括纸类、金属、玻璃、塑料等，可再生利用。
        </el-collapse-item>
        <el-collapse-item title="厨余垃圾" name="food">
          食物残余、果皮菜叶、骨头等，尽量沥干水分再投放。
        </el-collapse-item>
        <el-collapse-item title="有害垃圾" name="hazard">
          废电池、药品、油漆、化学品等，需严格分类，避免污染。
        </el-collapse-item>
        <el-collapse-item title="其他垃圾" name="other">
          不可回收且不含有害成分的生活垃圾，如污染纸巾等。
        </el-collapse-item>
      </el-collapse>
      <template #footer>
        <span class="dialog-footer">
          <el-button type="primary" @click="knowledgeDialog = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 错题本界面 -->
    <el-card class="wrong-answers-card" v-if="showWrongAnswers">
      <template #header>
        <div class="card-header">
          <span>错题本</span>
          <el-button @click="backToSetup" size="small">返回</el-button>
        </div>
      </template>
      
      <div class="wrong-answers-content">
        <el-empty v-if="wrongAnswers.length === 0" description="恭喜！您还没有错题">
          <el-button type="primary" @click="backToSetup">返回设置</el-button>
        </el-empty>
        
        <el-table :data="pagedWrongAnswers" v-else>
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
        <div style="margin-top: 10px; text-align: right;">
          <el-pagination
            background
            layout="prev, pager, next"
            :total="wrongAnswers.length"
            :page-size="wrongPageSize"
            :current-page="wrongPage"
            @current-change="val => wrongPage = val"
          />
        </div>
      </div>
    </el-card>
    <el-backtop />
    <el-tooltip content="分类知识锦囊，点击查看" placement="left">
      <el-button class="fab-knowledge" circle type="success" @click="knowledgeDialog = true">
        <el-icon><QuestionFilled /></el-icon>
      </el-button>
    </el-tooltip>
    <el-tooltip content="垃圾分类冷知识，点击查看" placement="right">
      <el-button class="fab-egg" circle type="primary" @click="showRandomFact">
        <el-icon><QuestionFilled /></el-icon>
      </el-button>
    </el-tooltip>
    <div class="progress-fab">
      <el-progress :percentage="practicePercent" :stroke-width="6" status="success" show-text />
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { blindBoxAPI } from '@/api/garbage'
import { Check, Close, Coin, SuccessFilled, QuestionFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

export default {
  name: 'BlindBox',
  components: {
    Check,
    Close,
    Coin,
    SuccessFilled,
    QuestionFilled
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
    const questionCount = ref(10)
    const timerSeconds = ref(10)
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
    const wrongPage = ref(1)
    const wrongPageSize = ref(10)
    const pagedWrongAnswers = computed(() => {
      const start = (wrongPage.value - 1) * wrongPageSize.value
      return wrongAnswers.value.slice(start, start + wrongPageSize.value)
    })
    const ecoCoinsEarned = ref(0) // 新增环保币奖励
    const userEcoCoins = ref(0) // 用户当前环保币余额
    const paused = ref(false)
    const showCoinToast = ref(false)
    const coinToastAmount = ref(0)
    const showCoinRewardDialog = ref(false)
    const correctByCategory = ref({ '可回收垃圾': 0, '厨余垃圾': 0, '有害垃圾': 0, '其他垃圾': 0 })
    const categoryWeights = { '可回收垃圾': 1, '厨余垃圾': 1, '有害垃圾': 2, '其他垃圾': 1 }
    
    // 倒计时
    const countdown = ref(10)
    const countdownInterval = ref(null)
    const countdownPercentage = ref(100)
    const themeClass = computed(() => {
      switch (selectedDifficulty.value) {
        case 1: return 'theme-easy'
        case 2: return 'theme-medium'
        case 3: return 'theme-hard'
        default: return 'theme-easy'
      }
    })
    const knowledgeDialog = ref(false)
    const questionTip = computed(() => {
      const v = questionCount.value
      if (v <= 5) return '轻松热身'
      if (v <= 10) return '新手友好'
      if (v <= 20) return '进阶挑战'
      return '耐力测试'
    })
    const questionTipType = computed(() => {
      const map = { '轻松热身': 'success', '新手友好': 'success', '进阶挑战': 'warning', '耐力测试': 'danger' }
      return map[questionTip.value] || 'info'
    })
    const timerTip = computed(() => {
      const t = timerSeconds.value
      if (t <= 10) return '快速反应'
      if (t <= 15) return '稳扎稳打'
      return '从容不迫'
    })
    const timerTipType = computed(() => {
      const map = { '快速反应': 'primary', '稳扎稳打': 'success', '从容不迫': 'info' }
      return map[timerTip.value] || 'info'
    })
    const practiceCount = ref(0)
    const dailyTarget = ref(5)
    const practicePercent = computed(() => {
      const v = Math.min(100, Math.round((practiceCount.value / dailyTarget.value) * 100))
      return v
    })
    const facts = [
      '蟹壳通常属于其他垃圾',
      '玻璃瓶可回收，但破碎玻璃需注意安全投放',
      '电池多为有害垃圾，应单独收集',
      '餐厨垃圾建议沥干水分再投放',
      '涂油污染的纸张一般归为其他垃圾'
    ]
    const showRandomFact = () => {
      const f = facts[Math.floor(Math.random() * facts.length)]
      ElMessage({ message: f, type: 'success' })
    }
    const trashInterval = ref(null)
    const trashItems = ref([])
    const trashMenu = ref({ visible: false, x: 0, y: 0, id: null })
    const spawnTrash = () => {
      if (trashItems.value.length >= 8) return
      const types = ['plane', 'can', 'peel']
      const type = types[Math.floor(Math.random() * types.length)]
      const sideLeft = Math.random() < 0.5
      const left = sideLeft ? Math.round(2 + Math.random() * 6) : Math.round(92 + Math.random() * 6)
      const top = Math.round(8 + Math.random() * 74)
      const id = Date.now() + Math.floor(Math.random() * 1000)
      trashItems.value.push({ id, type, left, top, flyout: false })
    }
    const openTrashMenu = (e, item) => {
      trashMenu.value = { visible: true, x: e.clientX + 8, y: e.clientY + 8, id: item.id }
    }
    const classifyTrash = (category) => {
      const idx = trashItems.value.findIndex(i => i.id === trashMenu.value.id)
      if (idx >= 0) {
        trashItems.value[idx].flyout = true
        setTimeout(() => { trashItems.value.splice(idx, 1) }, 600)
        ElMessage({ message: `已分类投放：${category}`, type: 'success' })
      }
      trashMenu.value.visible = false
    }
    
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
      const bonus = (
        (correctByCategory.value['可回收垃圾'] * categoryWeights['可回收垃圾']) +
        (correctByCategory.value['厨余垃圾'] * categoryWeights['厨余垃圾']) +
        (correctByCategory.value['有害垃圾'] * categoryWeights['有害垃圾']) +
        (correctByCategory.value['其他垃圾'] * categoryWeights['其他垃圾'])
      ) * 0.5
      coins += bonus
      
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
          
      if (coins > 0) {
        coinToastAmount.value = coins
        showCoinToast.value = true
        setTimeout(() => { showCoinToast.value = false }, 3000)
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
          totalQuestions.value = Math.min(response.data.totalQuestions || 0, questionCount.value)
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
      if (currentQuestionIndex.value < totalQuestions.value && currentQuestionIndex.value < questions.value.length) {
        currentQuestion.value = questions.value[currentQuestionIndex.value]
        showQuestion.value = true
        showFeedback.value = false
        timeUp.value = false
        countdown.value = timerSeconds.value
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
        if (paused.value) return
        countdown.value--
        countdownPercentage.value = Math.max(0, (countdown.value / timerSeconds.value) * 100)
        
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
      if (paused.value) return
      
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
            const cat = currentQuestion.value.category
            if (cat && correctByCategory.value[cat] !== undefined) {
              correctByCategory.value[cat]++
            }
          }
          
          showFeedback.value = true
        } else {
          console.error('回答问题失败:', response.data.errorMsg)
        }
      } catch (error) {
        console.error('回答问题失败:', error)
      }
    }

    const skipQuestion = () => {
      if (!currentQuestion.value) return
      clearInterval(countdownInterval.value)
      showQuestion.value = false
      isCorrect.value = false
      answeredQuestions.value++
      showFeedback.value = true
    }

    const pauseGame = () => { paused.value = true }
    const resumeGame = () => { paused.value = false }

    const handleKeyDown = (e) => {
      if (!showQuestion.value || paused.value) return
      const map = {
        'Digit1': '可回收垃圾',
        'Digit2': '厨余垃圾',
        'Digit3': '有害垃圾',
        'Digit4': '其他垃圾'
      }
      if (map[e.code]) {
        e.preventDefault()
        answerQuestion(map[e.code])
      } else if (e.code === 'Escape') {
        e.preventDefault()
        endGame()
      } else if (e.code === 'KeyN' && showFeedback.value) {
        e.preventDefault()
        nextQuestion()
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
      
      if (ecoCoinsEarned.value >= 0) {
        coinToastAmount.value = ecoCoinsEarned.value
        showCoinToast.value = false
        showCoinRewardDialog.value = true
      }
      const c = Number(localStorage.getItem('blindBoxPracticeCount') || '0')
      const next = (isNaN(c) ? 0 : c) + 1
      localStorage.setItem('blindBoxPracticeCount', String(next))
      practiceCount.value = next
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
      correctByCategory.value = { '可回收垃圾': 0, '厨余垃圾': 0, '有害垃圾': 0, '其他垃圾': 0 }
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
      window.removeEventListener('keydown', handleKeyDown)
      if (trashInterval.value) clearInterval(trashInterval.value)
    })
    
    // 组件加载时获取用户徽章和环保币余额
    onMounted(() => {
      loadUserBadges()
      loadUserEcoCoins()
      window.addEventListener('keydown', handleKeyDown)
      const c = Number(localStorage.getItem('blindBoxPracticeCount') || '0')
      practiceCount.value = isNaN(c) ? 0 : c
      for (let i = 0; i < 6; i++) spawnTrash()
      trashInterval.value = setInterval(spawnTrash, 7000)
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
      questionCount,
      timerSeconds,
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
      wrongPage,
      wrongPageSize,
      pagedWrongAnswers,
      ecoCoinsEarned,
      userEcoCoins,
      paused,
      showCoinToast,
      coinToastAmount,
      showCoinRewardDialog,
      themeClass,
      knowledgeDialog,
      questionTip,
      questionTipType,
      timerTip,
      timerTipType,
      practicePercent,
      showRandomFact,
      trashItems,
      trashMenu,
      openTrashMenu,
      classifyTrash,
      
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
      skipQuestion,
      pauseGame,
      resumeGame,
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
  position: relative;
  border-radius: 16px;
  min-height: 100vh;
}

.blind-box::before {
  content: '';
  position: fixed;
  inset: 0;
  background:
    radial-gradient(1200px 600px at 20% -10%, rgba(103, 194, 58, 0.08), transparent 60%),
    radial-gradient(1000px 500px at 100% 10%, rgba(64, 158, 255, 0.08), transparent 60%),
    radial-gradient(800px 400px at 50% 120%, rgba(255, 211, 145, 0.08), transparent 60%),
    repeating-linear-gradient(45deg, rgba(0,0,0,0.03) 0 2px, rgba(0,0,0,0.0) 2px 6px);
  pointer-events: none;
  z-index: -1;
}

.theme-easy {
  background: linear-gradient(180deg, #E6F7E9 0%, #E4F3F9 100%);
}

.theme-medium {
  background: linear-gradient(180deg, #DEF7FB 0%, #E6F0FF 100%);
}

.theme-hard {
  background: linear-gradient(180deg, #E3F2FD 0%, #DFF6FE 100%);
}

.ambient {
  position: fixed;
  inset: -10% -10% -10% -10%;
  pointer-events: none;
  z-index: -1;
}
.blob {
  position: absolute;
  width: 380px;
  height: 380px;
  border-radius: 50%;
  filter: blur(60px);
  opacity: 0.2;
  animation: blobFloat 18s ease-in-out infinite;
}
.blob.b1 { top: -6%; left: 8%; background: radial-gradient(circle at 30% 30%, #b7f5c4 0%, #67C23A 35%, transparent 70%); animation-delay: 0s; }
.blob.b2 { top: 20%; right: -4%; background: radial-gradient(circle at 30% 30%, #cbe5ff 0%, #409EFF 35%, transparent 70%); animation-delay: 2s; }
.blob.b3 { bottom: -8%; left: 22%; background: radial-gradient(circle at 30% 30%, #ffe7b8 0%, #f7c56b 35%, transparent 70%); animation-delay: 4s; }
.blob.b4 { bottom: 12%; right: 20%; background: radial-gradient(circle at 30% 30%, #a0fff0 0%, #13c2c2 35%, transparent 70%); animation-delay: 6s; }

@keyframes blobFloat {
  0% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(20px, -15px) scale(1.08); }
  100% { transform: translate(0, 0) scale(1); }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.setup-content {
  text-align: center;
}

.config-section {
  margin: 20px 0;
}

.difficulty-selector {
  margin-bottom: 30px;
}

.badge-section {
  margin-bottom: 30px;
}

.info-card,
.tips-card {
  margin-top: 16px;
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
.actions .el-button--primary {
  transition: transform 0.2s ease, box-shadow 0.2s ease, background 0.2s ease;
}
.actions .el-button--primary:hover {
  transform: translateY(-1px) scale(1.02);
  box-shadow: 0 6px 16px rgba(64, 158, 255, 0.25);
  background: linear-gradient(135deg, #409EFF, #66b1ff);
}
.rule-btn { margin-left: 8px; }

.game-info {
  display: flex;
  gap: 20px;
  align-items: center;
}

.game-card {
  position: relative;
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

.next-tip { margin-top: 8px; }

.option-btn {
  width: 100%;
  height: 60px;
  font-size: 18px;
  margin-bottom: 15px;
}

.option-extra {
  margin-top: 10px;
  text-align: center;
}

.guide-list {
  text-align: left;
  padding-left: 16px;
}
.guide-list li { color: #606266; margin-bottom: 6px; }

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

.coin-toast {
  position: absolute;
  top: 10px;
  right: 10px;
  z-index: 10;
}

.coin-toast-tag {
  font-size: 14px;
  padding: 8px 12px;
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

/* 奖励弹窗简单样式 */
.coin-reward-content {
  text-align: center;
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

.bg-decor {
  position: absolute;
  inset: 0;
  pointer-events: none;
  z-index: 0;
}
.bg-decor .decor {
  position: absolute;
  width: 40px;
  height: 40px;
  opacity: 0.12;
  animation: floatSoft 6s ease-in-out infinite;
}
.bg-decor .decor.leaf { left: -10px; top: 20%; background: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%2367C23A' d='M12 2C7 6 6 10 6 14a6 6 0 0 0 12 0c0-4-1-8-6-12z'/%3E%3C/svg%3E") no-repeat center/contain; }
.bg-decor .decor.recycle { right: -8px; top: 35%; background: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%23409EFF' d='M7 7l5-3 5 3-5 3-5-3zm0 6l5-3 5 3-5 3-5-3zm5 6l-5-3 5-3 5 3-5 3z'/%3E%3C/svg%3E") no-repeat center/contain; }
.bg-decor .decor.drop { left: 40%; bottom: -10px; background: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%23A0CFFF' d='M12 2C9 6 6 9 6 13a6 6 0 0 0 12 0c0-4-3-7-6-11z'/%3E%3C/svg%3E") no-repeat center/contain; }

@keyframes floatSoft {
  0% { transform: translateY(0); }
  50% { transform: translateY(-6px); }
  100% { transform: translateY(0); }
}
</style>
<style scoped>
.icon-tiling {
  position: fixed;
  inset: 0;
  pointer-events: none;
  z-index: -1;
  opacity: 0.08;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='120' height='120' viewBox='0 0 120 120'%3E%3Cg fill='none' stroke='%23606d7f' stroke-width='1'%3E%3Crect x='10' y='10' width='24' height='28' rx='4'/%3E%3Cpath d='M10 14h24M16 10v-6h12v6'/%3E%3Cpath d='M70 18l10 10-10 10-10-10 10-10'/%3E%3Ccircle cx='95' cy='95' r='14'/%3E%3Cpath d='M89 95h12M95 89v12'/%3E%3C/g%3E%3C/svg%3E");
  background-repeat: repeat;
  background-size: 120px 120px;
}

.float-trash-layer {
  position: fixed;
  inset: 0;
  pointer-events: none;
  z-index: 0;
}

.interactive-trash-layer {
  position: fixed;
  inset: 0;
  pointer-events: auto;
  z-index: 1;
}

.trash-item {
  position: absolute;
  width: 42px;
  height: 42px;
  opacity: 0.9;
  cursor: pointer;
  filter: drop-shadow(0 4px 8px rgba(0,0,0,0.12));
  animation: floatSlow 10s ease-in-out infinite;
  background-repeat: no-repeat;
  background-size: contain;
}
.trash-item.plane { background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%23409EFF' d='M2 12l20-8-7 8 7 8-20-8z'/%3E%3C/svg%3E"); }
.trash-item.can { background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Crect x='8' y='5' width='8' height='14' rx='2' fill='%23f7c56b'/%3E%3Crect x='9' y='3' width='6' height='2' fill='%23d9a441'/%3E%3C/svg%3E"); }
.trash-item.peel { background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%2367C23A' d='M12 4c2 2 3 4 3 6s-1 4-3 6c-2-2-3-4-3-6s1-4 3-6z'/%3E%3C/svg%3E"); }
.trash-item.flyout { animation: flyOut 0.6s ease-in forwards; }

@keyframes floatSlow { 0% { transform: translateY(0) } 50% { transform: translateY(-6px) } 100% { transform: translateY(0) } }
@keyframes flyOut { 0% { transform: translateY(0); opacity: 1 } 100% { transform: translateY(40px); opacity: 0 } }

.trash-menu {
  position: fixed;
  width: 220px;
  padding: 10px;
  background: rgba(255,255,255,0.95);
  border-radius: 12px;
  box-shadow: 0 8px 20px rgba(0,0,0,0.12);
  z-index: 11;
}
.trash-menu-title { font-weight: 600; margin-bottom: 8px; color: #606266; }
.trash-menu-actions { display: grid; grid-template-columns: repeat(2, 1fr); gap: 8px; }

.trash {
  position: absolute;
  width: 36px;
  height: 36px;
  opacity: 0.12;
  animation: drift 14s linear infinite;
  background-repeat: no-repeat;
  background-size: contain;
}
.trash.t1 { left: 8%; top: 20%; background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%2367C23A' d='M7 4h10l-1 16H8L7 4zm2-2h6v2H9z'/%3E%3C/svg%3E"); }
.trash.t2 { left: 22%; top: 60%; background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%23409EFF' d='M12 3l5 5-5 5-5-5 5-5z'/%3E%3C/svg%3E"); animation-delay: 3s; }
.trash.t3 { left: 68%; top: 28%; background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Ccircle cx='12' cy='12' r='5' fill='%23f7c56b'/%3E%3C/svg%3E"); animation-delay: 6s; }
.trash.t4 { left: 84%; top: 70%; background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%2313c2c2' d='M4 14l8-8 8 8H4z'/%3E%3C/svg%3E"); animation-delay: 1s; }
.trash.t5 { left: 38%; top: 8%; background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%23a0cfff' d='M6 18l6-10 6 10H6z'/%3E%3C/svg%3E"); animation-delay: 9s; }

@keyframes drift {
  0% { transform: translate3d(0,0,0) rotate(0deg); }
  50% { transform: translate3d(20px,-10px,0) rotate(8deg); }
  100% { transform: translate3d(0,0,0) rotate(0deg); }
}
.icon-tiling {
  position: fixed;
  inset: 0;
  pointer-events: none;
  z-index: 0;
  opacity: 0.08;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='120' height='120' viewBox='0 0 120 120'%3E%3Cg fill='none' stroke='%23606d7f' stroke-width='1'%3E%3Crect x='10' y='10' width='24' height='28' rx='4'/%3E%3Cpath d='M10 14h24M16 10v-6h12v6'/%3E%3Cpath d='M70 18l10 10-10 10-10-10 10-10'/%3E%3Ccircle cx='95' cy='95' r='14'/%3E%3Cpath d='M89 95h12M95 89v12'/%3E%3C/g%3E%3C/svg%3E");
  background-repeat: repeat;
  background-size: 120px 120px;
}

.float-trash-layer {
  position: fixed;
  inset: 0;
  pointer-events: none;
  z-index: 0;
}

.interactive-trash-layer {
  position: fixed;
  inset: 0;
  pointer-events: auto;
  z-index: 1;
}

.trash-item {
  position: absolute;
  width: 42px;
  height: 42px;
  opacity: 0.9;
  cursor: pointer;
  filter: drop-shadow(0 4px 8px rgba(0,0,0,0.12));
  animation: floatSlow 10s ease-in-out infinite;
  background-repeat: no-repeat;
  background-size: contain;
}
.trash-item.plane { background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%23409EFF' d='M2 12l20-8-7 8 7 8-20-8z'/%3E%3C/svg%3E"); }
.trash-item.can { background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Crect x='8' y='5' width='8' height='14' rx='2' fill='%23f7c56b'/%3E%3Crect x='9' y='3' width='6' height='2' fill='%23d9a441'/%3E%3C/svg%3E"); }
.trash-item.peel { background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%2367C23A' d='M12 4c2 2 3 4 3 6s-1 4-3 6c-2-2-3-4-3-6s1-4 3-6z'/%3E%3C/svg%3E"); }
.trash-item.flyout { animation: flyOut 0.6s ease-in forwards; }

@keyframes floatSlow { 0% { transform: translateY(0) } 50% { transform: translateY(-6px) } 100% { transform: translateY(0) } }
@keyframes flyOut { 0% { transform: translateY(0); opacity: 1 } 100% { transform: translateY(40px); opacity: 0 } }

.trash-menu {
  position: fixed;
  width: 220px;
  padding: 10px;
  background: rgba(255,255,255,0.95);
  border-radius: 12px;
  box-shadow: 0 8px 20px rgba(0,0,0,0.12);
  z-index: 11;
}
.trash-menu-title { font-weight: 600; margin-bottom: 8px; color: #606266; }
.trash-menu-actions { display: grid; grid-template-columns: repeat(2, 1fr); gap: 8px; }

.trash {
  position: absolute;
  width: 36px;
  height: 36px;
  opacity: 0.12;
  animation: drift 14s linear infinite;
  background-repeat: no-repeat;
  background-size: contain;
}
.trash.t1 { left: 8%; top: 20%; background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%2367C23A' d='M7 4h10l-1 16H8L7 4zm2-2h6v2H9z'/%3E%3C/svg%3E"); }
.trash.t2 { left: 22%; top: 60%; background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%23409EFF' d='M12 3l5 5-5 5-5-5 5-5z'/%3E%3C/svg%3E"); animation-delay: 3s; }
.trash.t3 { left: 68%; top: 28%; background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Ccircle cx='12' cy='12' r='5' fill='%23f7c56b'/%3E%3C/svg%3E"); animation-delay: 6s; }
.trash.t4 { left: 84%; top: 70%; background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%2313c2c2' d='M4 14l8-8 8 8H4z'/%3E%3C/svg%3E"); animation-delay: 1s; }
.trash.t5 { left: 38%; top: 8%; background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%23a0cfff' d='M6 18l6-10 6 10H6z'/%3E%3C/svg%3E"); animation-delay: 9s; }

@keyframes drift {
  0% { transform: translate3d(0,0,0) rotate(0deg); }
  50% { transform: translate3d(20px,-10px,0) rotate(8deg); }
  100% { transform: translate3d(0,0,0) rotate(0deg); }
}

.blind-box::before {
  content: '';
  position: fixed;
  inset: 0;
  background:
    radial-gradient(1200px 600px at 20% -10%, rgba(103, 194, 58, 0.08), transparent 60%),
    radial-gradient(1000px 500px at 100% 10%, rgba(64, 158, 255, 0.08), transparent 60%),
    radial-gradient(800px 400px at 50% 120%, rgba(255, 211, 145, 0.08), transparent 60%);
  pointer-events: none;
  z-index: -1;
}

.theme-easy {
  background: linear-gradient(180deg, #E8F5E9 0%, #F1F8E9 100%);
}

.theme-medium {
  background: linear-gradient(180deg, #E0F7FA 0%, #E3F2FD 100%);
}

.theme-hard {
  background: linear-gradient(180deg, #E3F2FD 0%, #E1F5FE 100%);
}
.fab-knowledge {
  position: fixed;
  right: 18px;
  bottom: 18px;
  z-index: 10;
  box-shadow: 0 6px 16px rgba(103, 194, 58, 0.3);
  animation: pulseOutline 2s ease-in-out infinite;
}

.fab-egg {
  position: fixed;
  left: 18px;
  bottom: 18px;
  z-index: 10;
  box-shadow: 0 6px 16px rgba(64, 158, 255, 0.3);
  animation: pulseOutline 2.4s ease-in-out infinite;
}

.progress-fab {
  position: fixed;
  left: 18px;
  bottom: 76px;
  z-index: 9;
  width: 140px;
  padding: 8px 10px;
  background: rgba(255,255,255,0.8);
  border-radius: 12px;
  box-shadow: 0 6px 16px rgba(0,0,0,0.08);
}

.inline-tip { margin-left: 8px; }

.new-badges .badge-tag {
  animation: badgeFlyIn 600ms ease-out both;
}
@keyframes badgeFlyIn {
  0% { opacity: 0; transform: translate3d(20px, -20px, 0) scale(0.9); }
  100% { opacity: 1; transform: translate3d(0, 0, 0) scale(1); }
}
.icon-tiling {
  position: fixed;
  inset: 0;
  pointer-events: none;
  z-index: -1;
  opacity: 0.08;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='120' height='120' viewBox='0 0 120 120'%3E%3Cg fill='none' stroke='%23606d7f' stroke-width='1'%3E%3Crect x='10' y='10' width='24' height='28' rx='4'/%3E%3Cpath d='M10 14h24M16 10v-6h12v6'/%3E%3Cpath d='M70 18l10 10-10 10-10-10 10-10'/%3E%3Ccircle cx='95' cy='95' r='14'/%3E%3Cpath d='M89 95h12M95 89v12'/%3E%3C/g%3E%3C/svg%3E");
  background-repeat: repeat;
  background-size: 120px 120px;
}

.float-trash-layer {
  position: fixed;
  inset: 0;
  pointer-events: none;
  z-index: -1;
}
.interactive-trash-layer {
  position: fixed;
  inset: 0;
  pointer-events: auto;
  z-index: 1;
}
.trash-item {
  position: absolute;
  width: 42px;
  height: 42px;
  opacity: 0.9;
  cursor: pointer;
  filter: drop-shadow(0 4px 8px rgba(0,0,0,0.12));
  animation: floatSlow 10s ease-in-out infinite;
  background-repeat: no-repeat;
  background-size: contain;
}
.trash-item.plane { background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%23409EFF' d='M2 12l20-8-7 8 7 8-20-8z'/%3E%3C/svg%3E"); }
.trash-item.can { background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Crect x='8' y='5' width='8' height='14' rx='2' fill='%23f7c56b'/%3E%3Crect x='9' y='3' width='6' height='2' fill='%23d9a441'/%3E%3C/svg%3E"); }
.trash-item.peel { background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%2367C23A' d='M12 4c2 2 3 4 3 6s-1 4-3 6c-2-2-3-4-3-6s1-4 3-6z'/%3E%3C/svg%3E"); }
.trash-item.flyout { animation: flyOut 0.6s ease-in forwards; }

@keyframes floatSlow { 0% { transform: translateY(0) } 50% { transform: translateY(-6px) } 100% { transform: translateY(0) } }
@keyframes flyOut { 0% { transform: translateY(0); opacity: 1 } 100% { transform: translateY(40px); opacity: 0 } }

.trash-menu {
  position: fixed;
  width: 220px;
  padding: 10px;
  background: rgba(255,255,255,0.95);
  border-radius: 12px;
  box-shadow: 0 8px 20px rgba(0,0,0,0.12);
  z-index: 11;
}
.trash-menu-title { font-weight: 600; margin-bottom: 8px; color: #606266; }
.trash-menu-actions { display: grid; grid-template-columns: repeat(2, 1fr); gap: 8px; }
.trash {
  position: absolute;
  width: 36px;
  height: 36px;
  opacity: 0.12;
  animation: drift 14s linear infinite;
  background-repeat: no-repeat;
  background-size: contain;
}
.trash.t1 { left: 8%; top: 20%; background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%2367C23A' d='M7 4h10l-1 16H8L7 4zm2-2h6v2H9z'/%3E%3C/svg%3E"); }
.trash.t2 { left: 22%; top: 60%; background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%23409EFF' d='M12 3l5 5-5 5-5-5 5-5z'/%3E%3C/svg%3E"); animation-delay: 3s; }
.trash.t3 { left: 68%; top: 28%; background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Ccircle cx='12' cy='12' r='5' fill='%23f7c56b'/%3E%3C/svg%3E"); animation-delay: 6s; }
.trash.t4 { left: 84%; top: 70%; background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%2313c2c2' d='M4 14l8-8 8 8H4z'/%3E%3C/svg%3E"); animation-delay: 1s; }
.trash.t5 { left: 38%; top: 8%; background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%23a0cfff' d='M6 18l6-10 6 10H6z'/%3E%3C/svg%3E"); animation-delay: 9s; }

@keyframes drift {
  0% { transform: translate3d(0,0,0) rotate(0deg); }
  50% { transform: translate3d(20px,-10px,0) rotate(8deg); }
  100% { transform: translate3d(0,0,0) rotate(0deg); }
}

@keyframes pulseOutline {
  0% { box-shadow: 0 0 0 0 rgba(64, 158, 255, 0.3); }
  70% { box-shadow: 0 0 0 12px rgba(64, 158, 255, 0); }
  100% { box-shadow: 0 0 0 0 rgba(64, 158, 255, 0); }
}
</style>
