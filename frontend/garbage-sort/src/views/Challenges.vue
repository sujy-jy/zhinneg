<template>
  <div class="challenges-page">
    <!-- 装饰性背景元素 -->
    <div class="eco-bg-pattern"></div>
    <div class="eco-leaf leaf-1"></div>
    <div class="eco-leaf leaf-2"></div>
    <div class="eco-leaf leaf-3"></div>
    <div class="eco-circle circle-1"></div>
    <div class="eco-circle circle-2"></div>

    <!-- 页面头部 -->
    <el-page-header @back="goBack" content="垃圾分类挑战赛" class="custom-page-header" />

    <!-- 统计卡片 -->
    <el-card class="stats-card eco-card-gradient">
      <div class="stats-header">
        <div class="stats-info">
          <h3><el-icon class="eco-icon"><Trophy /></el-icon> 挑战赛统计</h3>
          <div class="stats-grid">
            <div class="stat-item">
              <div class="stat-badge active-count">
                <el-icon><Lightning /></el-icon>
              </div>
              <div class="stat-content">
                <span class="stat-value">{{ activeCount }}</span>
                <span class="stat-label">进行中</span>
              </div>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <div class="stat-badge participants">
                <el-icon><User /></el-icon>
              </div>
              <div class="stat-content">
                <span class="stat-value">{{ totalParticipants }}</span>
                <span class="stat-label">参与人次</span>
              </div>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <div class="stat-badge points">
                <el-icon><Coin /></el-icon>
              </div>
              <div class="stat-content">
                <span class="stat-value">{{ totalPoints }}</span>
                <span class="stat-label">积分池总额</span>
              </div>
            </div>
          </div>
        </div>
        <div class="stats-icon eco-pulse">
          <el-icon :size="60" color="#4CAF50"><Trophy /></el-icon>
        </div>
      </div>
    </el-card>

    <!-- 标签页导航 -->
    <div class="tabs-section">
      <el-tabs v-model="activeTab" class="challenge-tabs">
        <el-tab-pane name="active">
          <template #label>
            <div class="tab-label">
              <el-icon><Lightning /></el-icon>
              <span>进行中</span>
              <span v-if="activeCount > 0" class="tab-badge">{{ activeCount }}</span>
            </div>
          </template>
        </el-tab-pane>
        <el-tab-pane label="全部" name="all">
          <template #label>
            <div class="tab-label">
              <el-icon><Grid /></el-icon>
              <span>全部</span>
            </div>
          </template>
        </el-tab-pane>
        <el-tab-pane label="我的挑战" name="mine">
          <template #label>
            <div class="tab-label">
              <el-icon><Star /></el-icon>
              <span>我的挑战</span>
            </div>
          </template>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 主要内容区 -->
    <div class="main-content">
      <!-- 左侧：挑战赛列表 -->
      <div class="challenges-main">
        <div v-loading="loading" class="challenge-list">
          <el-empty v-if="displayChallenges.length === 0" description="暂无挑战赛" :image-size="100" />

          <div v-else class="challenge-grid">
            <el-card
              v-for="(challenge, index) in displayChallenges"
              :key="challenge.id"
              class="challenge-card eco-product-card"
              :style="{ animationDelay: `${index * 0.1}s` }"
            >
              <!-- 挑战赛类型徽章 -->
              <div class="eco-product-badge" :class="getTypeClass(challenge.challengeType)">
                <el-icon><component :is="challenge.challengeType === 0 ? 'User' : 'House'" /></el-icon>
                {{ getTypeText(challenge.challengeType) }}
              </div>

              <!-- 卡片内容 -->
              <div class="card-content">
                <!-- 挑战赛状态 -->
                <div class="challenge-status-badge" :class="getStatusClass(challenge.status)">
                  {{ getStatusText(challenge.status) }}
                </div>

                <!-- 挑战赛信息 -->
                <h3 class="challenge-title">{{ challenge.challengeName }}</h3>
                <p class="challenge-desc">{{ challenge.description }}</p>

                <!-- 统计数据 -->
                <div class="challenge-stats">
                  <div class="stat-item">
                    <el-icon><User /></el-icon>
                    <span>{{ challenge.participantCount || 0 }} 人参与</span>
                  </div>
                  <div class="stat-item">
                    <el-icon><Document /></el-icon>
                    <span>{{ challenge.questionCount || 0 }} 道题目</span>
                  </div>
                  <div class="stat-item">
                    <el-icon><Coin /></el-icon>
                    <span>积分池: {{ challenge.totalPoints || 0 }}</span>
                  </div>
                </div>

                <!-- 时间 -->
                <div class="challenge-time">
                  <el-icon><Timer /></el-icon>
                  <span>{{ formatTimeRange(challenge.startTime, challenge.endTime) }}</span>
                </div>

                <!-- 操作按钮 -->
                <div class="card-actions">
                  <div class="action-left">
                    <div v-if="challenge.hasJoined" class="joined-badge">
                      <el-icon><CircleCheck /></el-icon>
                      已参加
                    </div>
                  </div>
                  <div class="action-right">
                    <el-button size="small" @click="viewRanking(challenge)" class="eco-btn-default">
                      <el-icon><DataLine /></el-icon>
                      排名
                    </el-button>
                    <el-button
                      v-if="challenge.status === 1"
                      :type="challenge.hasJoined ? 'primary' : 'success'"
                      size="small"
                      @click="challenge.hasJoined ? startChallenge(challenge) : handleJoinChallenge(challenge)"
                      class="eco-btn-primary"
                    >
                      {{ challenge.hasJoined ? '继续答题' : '立即参与' }}
                    </el-button>
                    <el-button v-else size="small" disabled>
                      {{ challenge.status === 0 ? '未开始' : '已结束' }}
                    </el-button>
                  </div>
                </div>
              </div>
            </el-card>
          </div>
        </div>
      </div>

      <!-- 右侧：排行榜和我的成绩 -->
      <div class="sidebar">
        <!-- 排行榜卡片 -->
        <el-card class="ranking-card eco-card">
          <template #header>
            <div class="card-header eco-header" @click="rankingCollapsed = !rankingCollapsed" style="cursor: pointer;">
              <div class="header-title">
                <div class="eco-badge">
                  <el-icon><Trophy /></el-icon>
                </div>
                <span>排行榜</span>
              </div>
              <div class="header-actions">
                <el-tag type="success" effect="plain" round size="small">Top 10</el-tag>
                <el-icon class="collapse-icon" :class="{ rotated: !rankingCollapsed }">
                  <ArrowDown />
                </el-icon>
              </div>
            </div>
          </template>
          
          <div v-show="!rankingCollapsed">
            <el-select 
              v-if="displayChallenges.length > 0" 
              v-model="selectedChallengeId" 
              placeholder="选择挑战赛" 
              size="small" 
              class="challenge-select"
              style="width: 100%; margin-bottom: 16px;"
            >
              <el-option
                v-for="c in displayChallenges"
                :key="c.id"
                :label="c.challengeName"
                :value="c.id"
              />
            </el-select>

            <div v-if="selectedChallenge" class="ranking-content">
              <h4 class="ranking-subtitle">{{ selectedChallenge.challengeName }}</h4>
              
              <!-- 个人排名 -->
              <div v-if="selectedChallenge.challengeType === 0" class="ranking-list">
                <div
                  v-for="(item, index) in rankings"
                  :key="item.id"
                  class="ranking-item"
                  :class="getRankClass(index)"
                >
                  <div class="rank-badge" :class="{ 'top-three': index < 3 }">
                    <el-icon v-if="index === 0"><Trophy /></el-icon>
                    <el-icon v-else-if="index === 1"><Medal /></el-icon>
                    <el-icon v-else-if="index === 2"><Medal /></el-icon>
                    <span v-else>{{ index + 1 }}</span>
                  </div>
                  <div class="rank-info">
                    <div class="rank-name">{{ item.name }}</div>
                    <div class="rank-community" v-if="item.communityName">{{ item.communityName }}</div>
                  </div>
                  <div class="rank-score">
                    <span class="score">{{ item.totalScore }}分</span>
                    <span class="accuracy">{{ item.accuracyRate?.toFixed(1) }}%</span>
                  </div>
                </div>
                <el-empty v-if="rankings.length === 0" description="暂无排名数据" :image-size="60" />
              </div>

              <!-- 社区排名 -->
              <div v-else class="ranking-list">
                <div
                  v-for="(item, index) in communityRankings"
                  :key="item.id"
                  class="ranking-item"
                  :class="getRankClass(index)"
                >
                  <div class="rank-badge" :class="{ 'top-three': index < 3 }">
                    <el-icon v-if="index === 0"><Trophy /></el-icon>
                    <el-icon v-else-if="index === 1"><Medal /></el-icon>
                    <el-icon v-else-if="index === 2"><Medal /></el-icon>
                    <span v-else>{{ index + 1 }}</span>
                  </div>
                  <div class="rank-info">
                    <div class="rank-name">{{ item.name }}</div>
                    <div class="rank-count">{{ item.participantCount }}人参与</div>
                  </div>
                  <div class="rank-score">
                    <span class="score">{{ item.totalScore }}分</span>
                  </div>
                </div>
                <el-empty v-if="communityRankings.length === 0" description="暂无排名数据" :image-size="60" />
              </div>
            </div>

            <el-empty v-else description="请选择一个挑战赛查看排名" :image-size="80" />
          </div>
        </el-card>

        <!-- 我的成绩 -->
        <el-card v-if="myResult" class="my-result-card eco-card">
          <template #header>
            <div class="card-header eco-header" @click="resultCollapsed = !resultCollapsed" style="cursor: pointer;">
              <div class="header-title">
                <div class="eco-badge green">
                  <el-icon><Medal /></el-icon>
                </div>
                <span>我的成绩</span>
              </div>
              <el-icon class="collapse-icon" :class="{ rotated: !resultCollapsed }">
                <ArrowDown />
              </el-icon>
            </div>
          </template>

          <div v-show="!resultCollapsed" class="result-content">
            <div class="result-rank">
              <div class="rank-icon">
                <el-icon><Trophy /></el-icon>
              </div>
              <div class="rank-info">
                <span class="rank-label">当前排名</span>
                <span class="rank-value">第 {{ myResult.rankPosition }} 名</span>
              </div>
            </div>
            <div class="result-stats">
              <div class="stat-box">
                <span class="label">总得分</span>
                <span class="value">{{ myResult.totalScore }}</span>
              </div>
              <div class="stat-box">
                <span class="label">正确率</span>
                <span class="value">{{ myResult.accuracyRate?.toFixed(1) }}%</span>
              </div>
              <div class="stat-box">
                <span class="label">答题进度</span>
                <span class="value">{{ myResult.answeredCount }}/{{ myResult.totalQuestions }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 加入挑战赛对话框 -->
    <el-dialog
      v-model="joinDialogVisible"
      title="加入挑战赛"
      width="420px"
      class="custom-dialog"
    >
      <div class="join-dialog-content">
        <div class="challenge-preview">
          <h3>{{ selectedChallenge?.challengeName }}</h3>
          <p>{{ selectedChallenge?.description }}</p>
          <div class="preview-stats">
            <span><el-icon><User /></el-icon> {{ selectedChallenge?.participantCount || 0 }}人</span>
            <span><el-icon><Coin /></el-icon> {{ selectedChallenge?.totalPoints || 0 }}积分</span>
          </div>
        </div>
        <div v-if="selectedChallenge?.challengeType === 1" class="community-hint">
          <el-icon><InfoFilled /></el-icon>
          <span>社区赛需要您先加入一个社区才能参与</span>
        </div>
      </div>
      <template #footer>
        <el-button @click="joinDialogVisible = false">取消</el-button>
        <el-button type="success" @click="confirmJoin" :loading="joinLoading">
          <el-icon><Check /></el-icon>
          确定加入
        </el-button>
      </template>
    </el-dialog>

    <!-- 答题对话框 -->
    <el-dialog
      v-model="quizDialogVisible"
      :title="'挑战赛答题 - ' + (selectedChallenge?.challengeName || '')"
      width="600px"
      :close-on-click-modal="false"
      class="custom-dialog quiz-dialog"
    >
      <div v-if="currentQuestion" class="quiz-content">
        <!-- 进度条 -->
        <div class="quiz-progress-wrapper">
          <div class="quiz-progress-info">
            <span class="question-num">第 {{ currentQuestionIndex + 1 }} 题</span>
            <span class="question-total">共 {{ questions.length }} 题</span>
          </div>
          <el-progress :percentage="quizProgress" :stroke-width="8" :show-text="false" />
        </div>

        <!-- 题目内容 -->
        <div class="question-wrapper">
          <div class="question-header">
            <el-tag :type="currentQuestion.questionType === 0 ? 'primary' : 'warning'" size="large">
              {{ currentQuestion.questionType === 0 ? '选择题' : '判断题' }}
            </el-tag>
            <el-tag type="info">{{ getDifficultyText(currentQuestion.difficulty) }}</el-tag>
          </div>

          <h4 class="question-text">{{ currentQuestion.questionText }}</h4>

          <!-- 选择题 -->
          <div v-if="currentQuestion.questionType === 0" class="options-list">
            <div
              v-for="(option, idx) in parsedOptions"
              :key="idx"
              class="option-item"
              :class="{ selected: selectedAnswer === option }"
              @click="selectedAnswer = option"
            >
              <span class="option-letter">{{ String.fromCharCode(65 + idx) }}</span>
              <span class="option-text">{{ option }}</span>
            </div>
          </div>

          <!-- 判断题 -->
          <div v-else class="true-false-options">
            <div
              class="tf-option"
              :class="{ selected: selectedAnswer === 'true' }"
              @click="selectedAnswer = 'true'"
            >
              <el-icon><CircleCheck /></el-icon>
              <span>正确</span>
            </div>
            <div
              class="tf-option"
              :class="{ selected: selectedAnswer === 'false' }"
              @click="selectedAnswer = 'false'"
            >
              <el-icon><CircleClose /></el-icon>
              <span>错误</span>
            </div>
          </div>
        </div>

        <!-- 计时器 -->
        <div class="quiz-timer">
          <el-icon><Timer /></el-icon>
          <span>{{ formatAnswerTime(answerTime) }}</span>
        </div>
      </div>

      <template #footer>
        <el-button @click="quizDialogVisible = false">退出答题</el-button>
        <el-button
          type="success"
          :disabled="!selectedAnswer"
          :loading="submitLoading"
          @click="submitAnswer"
        >
          {{ isLastQuestion ? '提交答案' : '下一题' }}
          <el-icon><ArrowRight /></el-icon>
        </el-button>
      </template>
    </el-dialog>

    <!-- 答题结果对话框 -->
    <el-dialog
      v-model="resultDialogVisible"
      :title="lastAnswerResult?.isCorrect ? '回答正确！' : '回答错误'"
      width="400px"
      :show-close="false"
      class="custom-dialog"
    >
      <div class="answer-result">
        <div class="result-icon" :class="lastAnswerResult?.isCorrect ? 'correct' : 'wrong'">
          <el-icon v-if="lastAnswerResult?.isCorrect" :size="64"><CircleCheck /></el-icon>
          <el-icon v-else :size="64"><CircleClose /></el-icon>
        </div>
        <div class="result-info">
          <p v-if="!lastAnswerResult?.isCorrect" class="correct-answer">
            正确答案：{{ lastAnswerResult?.correctAnswer }}
          </p>
          <div class="earned-points" :class="{ 'no-points': !lastAnswerResult?.earnedPoints }">
            <el-icon><Coin /></el-icon>
            <span>{{ lastAnswerResult?.isCorrect ? '+' : '' }}{{ lastAnswerResult?.earnedPoints || 0 }} 积分</span>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button type="primary" @click="continueQuiz">
          {{ isLastQuestion ? '查看总成绩' : '继续答题' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  User, Document, Coin, Timer, Trophy, Medal,
  CircleCheck, CircleClose, Lightning, Grid, Star,
  ArrowRight, Check, InfoFilled, House, DataLine, ArrowDown
} from '@element-plus/icons-vue'
import { challengeAPI } from '@/api/challenge'

const router = useRouter()

// 状态变量
const activeTab = ref('active')
const loading = ref(false)
const activeChallenges = ref([])
const allChallenges = ref([])
const myChallenges = ref([])
const selectedChallengeId = ref(null)
const rankings = ref([])
const communityRankings = ref([])
const myResult = ref(null)
const answerTime = ref(0)
let timerInterval = null

// 折叠状态
const rankingCollapsed = ref(false)
const resultCollapsed = ref(false)

// 加入对话框
const joinDialogVisible = ref(false)
const joinLoading = ref(false)

// 答题对话框
const quizDialogVisible = ref(false)
const questions = ref([])
const currentQuestionIndex = ref(0)
const currentQuestion = computed(() => questions.value[currentQuestionIndex.value])
const selectedAnswer = ref('')
const submitLoading = ref(false)
const answerStartTime = ref(0)

// 结果对话框
const resultDialogVisible = ref(false)
const lastAnswerResult = ref(null)

const currentUserId = computed(() => localStorage.getItem('userId'))
const currentCommunityId = computed(() => localStorage.getItem('communityId'))

// 计算属性
const displayChallenges = computed(() => {
  switch (activeTab.value) {
    case 'active':
      return activeChallenges.value
    case 'mine':
      return myChallenges.value
    default:
      return allChallenges.value
  }
})

const selectedChallenge = computed(() => {
  if (!selectedChallengeId.value) return null
  return displayChallenges.value.find(c => c.id === selectedChallengeId.value) || null
})

const activeCount = computed(() => activeChallenges.value.length)

const totalParticipants = computed(() => {
  return allChallenges.value.reduce((sum, c) => sum + (c.participantCount || 0), 0)
})

const totalPoints = computed(() => {
  return allChallenges.value.reduce((sum, c) => sum + (c.totalPoints || 0), 0)
})

const quizProgress = computed(() => {
  if (questions.value.length === 0) return 0
  return Math.round((currentQuestionIndex.value / questions.value.length) * 100)
})

const isLastQuestion = computed(() => {
  return currentQuestionIndex.value === questions.value.length - 1
})

const parsedOptions = computed(() => {
  if (!currentQuestion.value?.options) return []
  try {
    return JSON.parse(currentQuestion.value.options)
  } catch {
    return []
  }
})

// 方法
const goBack = () => {
  router.go(-1)
}

const viewChallengeDetail = (challenge) => {
  selectedChallengeId.value = challenge.id
}

onMounted(() => {
  loadActiveChallenges()
  loadAllChallenges()
})

onUnmounted(() => {
  if (timerInterval) clearInterval(timerInterval)
})

watch(activeTab, (newTab) => {
  if (newTab === 'mine') {
    loadMyChallenges()
  }
})

const loadActiveChallenges = async () => {
  loading.value = true
  try {
    const res = await challengeAPI.getActiveChallenges()
    if (res.data.success) {
      activeChallenges.value = res.data.data || []
      for (const challenge of activeChallenges.value) {
        await checkJoinStatus(challenge)
      }
      if (activeChallenges.value.length > 0 && !selectedChallengeId.value) {
        selectedChallengeId.value = activeChallenges.value[0].id
      }
    }
  } catch (error) {
    console.error('加载挑战赛失败', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const loadAllChallenges = async () => {
  try {
    const res = await challengeAPI.getAllChallenges()
    if (res.data.success) {
      allChallenges.value = res.data.data || []
      for (const challenge of allChallenges.value) {
        await checkJoinStatus(challenge)
      }
    }
  } catch (error) {
    console.error('加载挑战赛列表失败', error)
  }
}

const loadMyChallenges = async () => {
  if (!currentUserId.value) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    const res = await challengeAPI.getUserChallenges(currentUserId.value)
    if (res.data.success) {
      myChallenges.value = res.data.data || []
    }
  } catch (error) {
    console.error('加载我的挑战失败', error)
  }
}

const checkJoinStatus = async (challenge) => {
  if (!currentUserId.value) return
  try {
    const res = await challengeAPI.checkJoined(challenge.id, currentUserId.value)
    if (res.data.success) {
      challenge.hasJoined = res.data.data.hasJoined
    }
  } catch (error) {
    console.error('检查参与状态失败', error)
  }
}

const handleJoinChallenge = (challenge) => {
  if (!currentUserId.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  selectedChallengeId.value = challenge.id
  joinDialogVisible.value = true
}

const confirmJoin = async () => {
  if (!selectedChallenge.value) return

  joinLoading.value = true
  try {
    const res = await challengeAPI.joinChallenge(
      selectedChallenge.value.id,
      currentUserId.value,
      selectedChallenge.value.challengeType === 1 ? currentCommunityId.value : null
    )
    if (res.data.success) {
      ElMessage.success('加入成功！')
      selectedChallenge.value.hasJoined = true
      joinDialogVisible.value = false
    } else {
      ElMessage.error(res.data.message || '加入失败')
    }
  } catch (error) {
    console.error('加入挑战赛失败', error)
    ElMessage.error('加入失败，请重试')
  } finally {
    joinLoading.value = false
  }
}

const startChallenge = async (challenge) => {
  selectedChallengeId.value = challenge.id
  try {
    const res = await challengeAPI.getChallengeQuestions(challenge.id)
    if (res.data.success) {
      questions.value = res.data.data || []
      if (questions.value.length === 0) {
        ElMessage.warning('暂无题目')
        return
      }
      currentQuestionIndex.value = 0
      selectedAnswer.value = ''
      answerStartTime.value = Date.now()
      answerTime.value = 0
      timerInterval = setInterval(() => {
        answerTime.value++
      }, 1000)
      quizDialogVisible.value = true
    }
  } catch (error) {
    console.error('加载题目失败', error)
    ElMessage.error('加载题目失败')
  }
}

const submitAnswer = async () => {
  if (!selectedAnswer.value) return

  submitLoading.value = true
  const timeUsed = Math.round((Date.now() - answerStartTime.value) / 1000)

  try {
    const res = await challengeAPI.submitAnswer(
      selectedChallenge.value.id,
      currentQuestion.value.id,
      currentUserId.value,
      selectedAnswer.value,
      timeUsed
    )

    if (res.data.success) {
      lastAnswerResult.value = res.data.data
      resultDialogVisible.value = true
    }
  } catch (error) {
    console.error('提交答案失败', error)
    ElMessage.error('提交失败')
  } finally {
    submitLoading.value = false
  }
}

const continueQuiz = () => {
  resultDialogVisible.value = false

  if (isLastQuestion.value) {
    if (timerInterval) clearInterval(timerInterval)
    quizDialogVisible.value = false
    loadMyResult()
    loadRankings()
    ElMessage.success('挑战赛完成！')
  } else {
    currentQuestionIndex.value++
    selectedAnswer.value = ''
    answerStartTime.value = Date.now()
    answerTime.value = 0
  }
}

const viewRanking = async (challenge) => {
  selectedChallengeId.value = challenge.id
  await loadRankings()
  await loadMyResult()
}

const loadRankings = async () => {
  if (!selectedChallenge.value) return

  try {
    if (selectedChallenge.value.challengeType === 0) {
      const res = await challengeAPI.getChallengeRanking(selectedChallenge.value.id, 10)
      if (res.data.success) {
        rankings.value = res.data.data || []
      }
    } else {
      const res = await challengeAPI.getCommunityRanking(selectedChallenge.value.id)
      if (res.data.success) {
        communityRankings.value = res.data.data || []
      }
    }
  } catch (error) {
    console.error('加载排名失败', error)
  }
}

const loadMyResult = async () => {
  if (!selectedChallenge.value || !currentUserId.value) return

  try {
    const res = await challengeAPI.getUserChallengeResult(
      selectedChallenge.value.id,
      currentUserId.value
    )
    if (res.data.success) {
      myResult.value = res.data.data
    }
  } catch (error) {
    console.error('加载我的成绩失败', error)
  }
}

const getTypeText = (type) => type === 0 ? '个人赛' : '社区PK'
const getTypeClass = (type) => type === 0 ? 'type-personal' : 'type-community'

const getStatusText = (status) => {
  const map = { 0: '未开始', 1: '进行中', 2: '已结束' }
  return map[status] || '未知'
}
const getStatusClass = (status) => {
  const map = { 0: 'status-pending', 1: 'status-active', 2: 'status-ended' }
  return map[status] || ''
}

const getDifficultyText = (difficulty) => {
  const map = { 1: '简单', 2: '中等', 3: '困难' }
  return map[difficulty] || '未知'
}

const getRankClass = (index) => {
  if (index === 0) return 'rank-gold'
  if (index === 1) return 'rank-silver'
  if (index === 2) return 'rank-bronze'
  return ''
}

const formatTimeRange = (start, end) => {
  if (!start || !end) return ''
  const startDate = new Date(start)
  const endDate = new Date(end)
  const format = (d) => `${d.getMonth() + 1}/${d.getDate()} ${d.getHours()}:${String(d.getMinutes()).padStart(2, '0')}`
  return `${format(startDate)} - ${format(endDate)}`
}

const formatAnswerTime = (seconds) => {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`
}
</script>

<style scoped>
/* ==================== 页面容器 ==================== */
.challenges-page {
  min-height: 100vh;
  padding: 20px;
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #E8F5E9 0%, #C8E6C9 50%, #A5D6A7 100%);
  font-family: 'PingFang SC', 'Helvetica Neue', Helvetica, 'microsoft yahei', arial, STHeiTi, sans-serif;
}

/* 装饰性背景图案 */
.eco-bg-pattern {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: 
    radial-gradient(circle at 20% 80%, rgba(76, 175, 80, 0.08) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(129, 199, 132, 0.08) 0%, transparent 50%),
    radial-gradient(circle at 40% 40%, rgba(165, 214, 167, 0.05) 0%, transparent 40%);
  pointer-events: none;
  z-index: 0;
}

/* 装饰性叶子 */
.eco-leaf {
  position: fixed;
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.15) 0%, rgba(129, 199, 132, 0.1) 100%);
  border-radius: 0 50% 0 50%;
  transform: rotate(45deg);
  pointer-events: none;
  z-index: 0;
  animation: leafFloat 6s ease-in-out infinite;
}

.eco-leaf.leaf-1 {
  top: 10%;
  right: 5%;
  animation-delay: 0s;
}

.eco-leaf.leaf-2 {
  top: 40%;
  left: 3%;
  width: 40px;
  height: 40px;
  animation-delay: 2s;
}

.eco-leaf.leaf-3 {
  bottom: 20%;
  right: 8%;
  width: 50px;
  height: 50px;
  animation-delay: 4s;
}

@keyframes leafFloat {
  0%, 100% { transform: rotate(45deg) translateY(0); }
  50% { transform: rotate(45deg) translateY(-10px); }
}

/* 装饰性圆形 */
.eco-circle {
  position: fixed;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.1) 0%, rgba(129, 199, 132, 0.05) 100%);
  pointer-events: none;
  z-index: 0;
}

.eco-circle.circle-1 {
  width: 300px;
  height: 300px;
  top: -100px;
  left: -100px;
}

.eco-circle.circle-2 {
  width: 200px;
  height: 200px;
  bottom: 10%;
  right: -50px;
}

/* 页面头部 */
.custom-page-header {
  position: relative;
  z-index: 1;
  margin-bottom: 20px;
}

.custom-page-header :deep(.el-page-header__left) {
  color: #2E7D32;
}

.custom-page-header :deep(.el-page-header__content) {
  color: #1B5E20;
  font-weight: 600;
  font-size: 18px;
}

/* 统计卡片 */
.stats-card {
  margin-bottom: 24px;
  position: relative;
  z-index: 1;
}

.eco-card-gradient {
  background: linear-gradient(135deg, #ffffff 0%, #f1f8e9 100%);
  border-left: 4px solid #4CAF50;
}

.stats-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 20px;
}

.stats-info h3 {
  margin: 0 0 20px 0;
  color: #1B5E20;
  font-size: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.eco-icon {
  color: #4CAF50;
  margin-right: 8px;
}

.stats-grid {
  display: flex;
  align-items: center;
  gap: 24px;
  flex-wrap: wrap;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 12px;
  background: rgba(255, 255, 255, 0.8);
  padding: 16px 20px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(76, 175, 80, 0.1);
  transition: all 0.3s ease;
  flex-shrink: 0;
}

.stat-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.15);
}

.stat-badge {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.stat-badge.active-count {
  background: linear-gradient(135deg, #FFF8E1 0%, #FFECB3 100%);
  color: #FF9800;
}

.stat-badge.participants {
  background: linear-gradient(135deg, #E8F5E9 0%, #C8E6C9 100%);
  color: #4CAF50;
}

.stat-badge.points {
  background: linear-gradient(135deg, #E3F2FD 0%, #BBDEFB 100%);
  color: #1976D2;
}

.stat-content {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #1B5E20;
}

.stat-label {
  font-size: 12px;
  color: #666;
  font-weight: 500;
}

.stat-divider {
  width: 1px;
  height: 40px;
  background: linear-gradient(180deg, transparent 0%, rgba(76, 175, 80, 0.3) 50%, transparent 100%);
}

.stats-icon {
  background: linear-gradient(135deg, #66BB6A 0%, #43A047 100%);
  border-radius: 50%;
  width: 100px;
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 15px rgba(76, 175, 80, 0.4);
  flex-shrink: 0;
}

.eco-pulse {
  animation: ecoPulse 2s ease-in-out infinite;
}

@keyframes ecoPulse {
  0%, 100% { transform: scale(1); box-shadow: 0 4px 15px rgba(76, 175, 80, 0.4); }
  50% { transform: scale(1.05); box-shadow: 0 6px 25px rgba(76, 175, 80, 0.6); }
}

/* 通用卡片样式 */
.eco-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 4px 20px rgba(76, 175, 80, 0.1);
  position: relative;
  z-index: 1;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  margin-bottom: 16px;
  overflow: hidden;
}

.eco-card :deep(.el-card__header) {
  border-bottom: 1px solid rgba(76, 175, 80, 0.1);
  padding: 16px 20px;
}

/* 标签页区域 */
.tabs-section {
  margin-bottom: 24px;
  position: relative;
  z-index: 1;
}

.challenge-tabs {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(76, 175, 80, 0.1);
  backdrop-filter: blur(10px);
  overflow: hidden;
}

.challenge-tabs :deep(.el-tabs__header) {
  margin: 0;
  background: rgba(248, 250, 245, 0.8);
  border-bottom: 1px solid rgba(76, 175, 80, 0.1);
}

.challenge-tabs :deep(.el-tabs__nav-wrap::after) {
  display: none;
}

.challenge-tabs :deep(.el-tabs__active-bar) {
  height: 3px;
  border-radius: 3px;
  background: linear-gradient(90deg, #4CAF50, #81C784);
}

.challenge-tabs :deep(.el-tabs__item) {
  font-size: 15px;
  font-weight: 500;
  color: #666;
  padding: 0 24px;
  height: 56px;
  line-height: 56px;
  transition: all 0.3s ease;
  border-bottom: 2px solid transparent;
}

.challenge-tabs :deep(.el-tabs__item:hover) {
  color: #4CAF50;
  background: rgba(76, 175, 80, 0.05);
}

.challenge-tabs :deep(.el-tabs__item.is-active) {
  color: #4CAF50;
  font-weight: 600;
  background: rgba(255, 255, 255, 0.9);
}

.tab-label {
  display: flex;
  align-items: center;
  gap: 8px;
}

.tab-badge {
  background: #FF9800;
  color: #fff;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
  font-weight: 600;
  flex-shrink: 0;
}

/* 主要内容区 */
.main-content {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: 24px;
  align-items: start;
}

/* 挑战赛主区域 */
.challenges-main {
  min-height: 400px;
}

.challenge-list {
  min-height: 200px;
}

/* 挑战卡片网格 - 参考VirtualWallet的商品网格 */
.challenge-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}

/* 挑战卡片 - 采用VirtualWallet的产品卡片样式 */
.challenge-card {
  border-radius: 16px;
  overflow: hidden;
  border: none;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  animation: fadeInUp 0.6s ease forwards;
  opacity: 0;
  position: relative;
  background: #fff;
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

.challenge-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 30px rgba(76, 175, 80, 0.2);
}

/* 挑战赛类型徽章 - 参考VirtualWallet的徽章样式 */
.eco-product-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  background: linear-gradient(135deg, #66BB6A 0%, #43A047 100%);
  color: #fff;
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 4px;
  z-index: 2;
  box-shadow: 0 2px 8px rgba(76, 175, 80, 0.3);
}

.eco-product-badge.type-personal {
  background: linear-gradient(135deg, #66BB6A 0%, #43A047 100%);
}

.eco-product-badge.type-community {
  background: linear-gradient(135deg, #FF9800 0%, #F57C00 100%);
}

/* 挑战赛状态徽章 */
.challenge-status-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 6px 12px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 500;
  transition: all 0.3s ease;
  flex-shrink: 0;
  z-index: 2;
}

.status-pending {
  background: linear-gradient(135deg, #E3F2FD 0%, #BBDEFB 100%);
  color: #1976D2;
}

.status-active {
  background: linear-gradient(135deg, #E8F5E9 0%, #C8E6C9 100%);
  color: #4CAF50;
}

.status-ended {
  background: linear-gradient(135deg, #FAFAFA 0%, #EEEEEE 100%);
  color: #999;
}

.card-content {
  padding: 20px;
  padding-top: 40px;
}

.challenge-title {
  font-size: 18px;
  font-weight: 600;
  color: #1B5E20;
  margin: 0 0 12px;
  line-height: 1.3;
}

.challenge-desc {
  font-size: 14px;
  color: #666;
  margin: 0 0 16px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.challenge-stats {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 16px;
}

.challenge-stats .stat-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #666;
  background: #F5F7FA;
  padding: 6px 12px;
  border-radius: 8px;
  box-shadow: none;
  transform: none;
  flex-shrink: 0;
}

.challenge-stats .stat-item:hover {
  transform: none;
  box-shadow: none;
}

.challenge-time {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #999;
  margin-bottom: 16px;
  padding: 8px 12px;
  background: rgba(76, 175, 80, 0.05);
  border-radius: 8px;
}

.card-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid #F5F7FA;
  flex-wrap: wrap;
  gap: 12px;
}

.action-left {
  flex-shrink: 0;
}

.action-right {
  display: flex;
  gap: 10px;
  flex-shrink: 0;
}

.joined-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #4CAF50;
  font-size: 14px;
  font-weight: 500;
  padding: 6px 12px;
  background: rgba(76, 175, 80, 0.1);
  border-radius: 8px;
}

/* 按钮样式 */
.eco-btn-primary {
  border-radius: 10px;
  background: linear-gradient(135deg, #66BB6A 0%, #43A047 100%);
  border: none;
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.3);
  transition: all 0.3s ease;
  font-weight: 500;
}

.eco-btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(76, 175, 80, 0.4);
}

.eco-btn-default {
  border-radius: 10px;
  border: 1px solid rgba(76, 175, 80, 0.3);
  color: #4CAF50;
  transition: all 0.3s ease;
  font-weight: 500;
}

.eco-btn-default:hover {
  background: rgba(76, 175, 80, 0.05);
  border-color: #4CAF50;
  transform: translateY(-1px);
}

/* 侧边栏 - 参考VirtualWallet的侧边栏样式 */
.sidebar {
  display: flex;
  flex-direction: column;
  gap: 16px;
  flex-shrink: 0;
}

.ranking-card,
.my-result-card {
  margin-bottom: 0;
}

/* 卡片头部样式 - 参考VirtualWallet */
.eco-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 18px;
  font-weight: 600;
  color: #2E7D32;
  flex-shrink: 0;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-left: auto;
}

.collapse-icon {
  font-size: 16px;
  color: #909399;
  transition: transform 0.3s ease;
}

.collapse-icon.rotated {
  transform: rotate(180deg);
}

/* 环保徽章 - 参考VirtualWallet */
.eco-badge {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: linear-gradient(135deg, #FFECB3 0%, #FFE082 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #F57C00;
  font-size: 18px;
  flex-shrink: 0;
}

.eco-badge.green {
  background: linear-gradient(135deg, #C8E6C9 0%, #A5D6A7 100%);
  color: #2E7D32;
}

.challenge-select {
  width: 100%;
  flex-shrink: 0;
}

.ranking-content {
  padding: 12px 0;
}

.ranking-subtitle {
  font-size: 15px;
  color: #4CAF50;
  margin: 0 0 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid rgba(76, 175, 80, 0.1);
  font-weight: 500;
}

.ranking-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.ranking-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  background: linear-gradient(135deg, #F9FAFB 0%, #F5F7FA 100%);
  border-radius: 12px;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.ranking-item:hover {
  background: #E8F5E9;
  border-color: rgba(76, 175, 80, 0.2);
  transform: translateX(4px);
}

.ranking-item.rank-gold {
  background: linear-gradient(135deg, #FFF8E1 0%, #FFECB3 100%);
  border-color: rgba(255, 215, 0, 0.3);
  box-shadow: 0 2px 8px rgba(255, 152, 0, 0.2);
}

.ranking-item.rank-silver {
  background: linear-gradient(135deg, #FAFAFA 0%, #E0E0E0 100%);
  border-color: rgba(158, 158, 158, 0.3);
  box-shadow: 0 2px 8px rgba(158, 158, 158, 0.2);
}

.ranking-item.rank-bronze {
  background: linear-gradient(135deg, #FFF3E0 0%, #FFE0B2 100%);
  border-color: rgba(255, 138, 101, 0.3);
  box-shadow: 0 2px 8px rgba(255, 138, 101, 0.2);
}

.rank-badge {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, #F5F7FA 0%, #EEEEEE 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 13px;
  color: #666;
  flex-shrink: 0;
  transition: all 0.3s ease;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.ranking-item:hover .rank-badge {
  transform: scale(1.1);
  box-shadow: 0 3px 6px rgba(0, 0, 0, 0.15);
}

.rank-badge.top-three {
  color: #fff;
  box-shadow: 0 3px 6px rgba(0, 0, 0, 0.2);
}

.rank-badge .el-icon {
  font-size: 16px;
}

.ranking-item:nth-child(1) .rank-badge.top-three { 
  background: linear-gradient(135deg, #FFD700 0%, #FFA000 100%); 
}
.ranking-item:nth-child(2) .rank-badge.top-three { 
  background: linear-gradient(135deg, #C0C0C0 0%, #9E9E9E 100%); 
}
.ranking-item:nth-child(3) .rank-badge.top-three { 
  background: linear-gradient(135deg, #CD7F32 0%, #8D6E63 100%); 
}

.rank-info {
  flex: 1;
  min-width: 0;
}

.rank-name {
  font-size: 14px;
  font-weight: 500;
  color: #1B5E20;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.rank-community,
.rank-count {
  font-size: 12px;
  color: #999;
  margin-top: 3px;
}

.rank-score {
  text-align: right;
  flex-shrink: 0;
}

.rank-score .score {
  display: block;
  font-size: 15px;
  font-weight: 600;
  color: #4CAF50;
}

.rank-score .accuracy {
  font-size: 11px;
  color: #999;
  margin-top: 2px;
}

/* 我的成绩 */
.result-content {
  padding: 12px 0;
}

.result-rank {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: linear-gradient(135deg, #E8F5E9 0%, #fff 100%);
  border-radius: 12px;
  margin-bottom: 16px;
  border: 1px solid rgba(76, 175, 80, 0.1);
}

.result-rank .rank-icon {
  width: 52px;
  height: 52px;
  background: linear-gradient(135deg, #FFD700 0%, #FF9800 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #fff;
}

.result-rank .rank-info {
  display: flex;
  flex-direction: column;
  flex: none;
}

.result-rank .rank-label {
  font-size: 12px;
  color: #666;
}

.result-rank .rank-value {
  font-size: 22px;
  font-weight: 700;
  color: #4CAF50;
}

.result-stats {
  display: flex;
  gap: 12px;
}

.result-stats .stat-box {
  flex: 1;
  text-align: center;
  padding: 12px 8px;
  background: #F9FAFB;
  border-radius: 10px;
}

.result-stats .label {
  display: block;
  font-size: 11px;
  color: #999;
  margin-bottom: 4px;
}

.result-stats .value {
  font-size: 16px;
  font-weight: 600;
  color: #1B5E20;
}

/* 对话框 */
:deep(.custom-dialog .el-dialog__header) {
  padding: 16px 20px;
  border-bottom: 1px solid #F5F7FA;
}

:deep(.custom-dialog .el-dialog__title) {
  font-size: 16px;
  font-weight: 600;
  color: #1B5E20;
}

:deep(.custom-dialog .el-dialog__body) {
  padding: 20px;
}

:deep(.custom-dialog .el-dialog__footer) {
  padding: 12px 20px;
  border-top: 1px solid #F5F7FA;
}

/* 加入对话框 */
.join-dialog-content {
  text-align: center;
}

.challenge-preview {
  padding: 16px;
  background: #F9FAFB;
  border-radius: 12px;
  margin-bottom: 12px;
}

.challenge-preview h3 {
  margin: 0 0 8px;
  font-size: 16px;
  color: #1B5E20;
}

.challenge-preview p {
  margin: 0 0 12px;
  font-size: 13px;
  color: #666;
}

.preview-stats {
  display: flex;
  justify-content: center;
  gap: 20px;
}

.preview-stats span {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #666;
}

.community-hint {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 10px;
  background: #FFF3E0;
  border-radius: 8px;
  color: #FF9800;
  font-size: 13px;
}

/* 答题对话框 */
.quiz-progress-wrapper {
  margin-bottom: 20px;
}

.quiz-progress-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 13px;
}

.question-num {
  font-weight: 600;
  color: #4CAF50;
}

.question-total {
  color: #999;
}

.question-wrapper {
  background: #F9FAFB;
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 16px;
}

.question-header {
  display: flex;
  gap: 8px;
  margin-bottom: 14px;
}

.question-text {
  font-size: 16px;
  font-weight: 500;
  color: #1B5E20;
  margin: 0 0 16px;
  line-height: 1.6;
}

.options-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.option-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 14px;
  background: #fff;
  border: 2px solid #F0F0F0;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
}

.option-item:hover {
  border-color: #81C784;
  background: #E8F5E9;
}

.option-item.selected {
  border-color: #4CAF50;
  background: #E8F5E9;
}

.option-letter {
  width: 26px;
  height: 26px;
  background: #4CAF50;
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 13px;
  flex-shrink: 0;
}

.option-text {
  font-size: 14px;
  color: #333;
}

.true-false-options {
  display: flex;
  gap: 12px;
}

.tf-option {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 16px;
  background: #fff;
  border: 2px solid #F0F0F0;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
}

.tf-option:hover {
  border-color: #81C784;
}

.tf-option.selected {
  border-color: #4CAF50;
  background: #E8F5E9;
  color: #4CAF50;
}

.quiz-timer {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 14px;
  color: #666;
}

/* 答题结果对话框 */
.answer-result {
  text-align: center;
  padding: 20px;
}

.result-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 80px;
  height: 80px;
  border-radius: 50%;
  margin: 0 auto 16px;
}

.result-icon.correct {
  background: linear-gradient(135deg, #C8E6C9 0%, #A5D6A7 100%);
  color: #4CAF50;
}

.result-icon.wrong {
  background: linear-gradient(135deg, #FFCDD2 0%, #EF9A9A 100%);
  color: #F44336;
}

.result-info p {
  margin: 8px 0;
  font-size: 14px;
  color: #666;
}

.correct-answer {
  color: #4CAF50;
  font-weight: 600;
  font-size: 16px;
}

.earned-points {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 16px;
  font-weight: 600;
  color: #4CAF50;
  margin-top: 12px;
}

.earned-points.no-points {
  color: #999;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .main-content {
    grid-template-columns: 1fr 280px;
  }
}

@media (max-width: 992px) {
  .main-content {
    grid-template-columns: 1fr;
  }
  
  .sidebar {
    order: 2;
  }
  
  .challenges-main {
    order: 1;
  }
  
  .stats-grid {
    gap: 16px;
  }
  
  .stat-item {
    flex: 1;
    min-width: 200px;
  }
  
  .stat-divider {
    display: none;
  }
}

@media (max-width: 768px) {
  .challenges-page {
    padding: 12px;
  }
  
  .stats-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 20px;
  }
  
  .stats-icon {
    width: 80px;
    height: 80px;
  }
  
  .challenge-grid {
    grid-template-columns: 1fr;
  }
  
  .stat-item {
    min-width: 100%;
  }
}

/* 滚动条美化 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: rgba(76, 175, 80, 0.05);
  border-radius: 4px;
}

::-webkit-scrollbar-thumb {
  background: rgba(76, 175, 80, 0.3);
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: rgba(76, 175, 80, 0.5);
}
</style>
