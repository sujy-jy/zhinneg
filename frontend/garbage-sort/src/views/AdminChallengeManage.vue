<template>
  <div class="admin-challenge-manage">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-decoration">
          <span class="leaf-icon">🌿</span>
          <span class="leaf-icon leaf-1">🍃</span>
        </div>
        <div class="header-text">
          <h2>挑战赛管理</h2>
          <p class="subtitle">创建和管理垃圾分类挑战赛，激发用户环保热情</p>
        </div>
      </div>
      <el-button type="primary" size="large" class="create-btn" @click="openCreateDialog">
        <el-icon><Plus /></el-icon>
        发布新挑战赛
      </el-button>
    </div>

    <!-- 统计卡片区域 -->
    <div class="stats-section">
      <div class="stats-grid">
        <el-card class="stat-card glass-card" shadow="hover">
          <div class="stat-decoration stat-decoration-1"></div>
          <div class="stat-icon-wrapper green-gradient">
            <el-icon><Trophy /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.totalChallenges }}</span>
            <span class="stat-label">总挑战赛数</span>
          </div>
        </el-card>
        
        <el-card class="stat-card glass-card" shadow="hover">
          <div class="stat-decoration stat-decoration-2"></div>
          <div class="stat-icon-wrapper emerald-gradient">
            <el-icon><CircleCheck /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.activeChallenges }}</span>
            <span class="stat-label">进行中</span>
          </div>
        </el-card>
        
        <el-card class="stat-card glass-card" shadow="hover">
          <div class="stat-decoration stat-decoration-3"></div>
          <div class="stat-icon-wrapper orange-gradient">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.totalParticipants }}</span>
            <span class="stat-label">总参与人数</span>
          </div>
        </el-card>
        
        <el-card class="stat-card glass-card" shadow="hover">
          <div class="stat-decoration stat-decoration-4"></div>
          <div class="stat-icon-wrapper purple-gradient">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.totalQuestions }}</span>
            <span class="stat-label">题目总数</span>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 挑战赛列表区域 -->
    <el-card class="challenge-list-card" shadow="never">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <span class="header-icon">📋</span>
            <h3>挑战赛列表</h3>
          </div>
          <el-radio-group v-model="filterStatus" size="default" class="filter-tabs">
            <el-radio-button label="all">
              <span class="tab-text">全部</span>
            </el-radio-button>
            <el-radio-button label="active">
              <span class="tab-text">进行中</span>
            </el-radio-button>
            <el-radio-button label="pending">
              <span class="tab-text">未开始</span>
            </el-radio-button>
            <el-radio-button label="ended">
              <span class="tab-text">已结束</span>
            </el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <div class="table-container">
        <el-table 
          :data="filteredChallenges" 
          style="width: 100%" 
          v-loading="loading" 
          stripe
          :header-cell-style="{ background: 'transparent', color: '#2d5a3d', fontWeight: '600' }"
          :row-style="{ background: 'transparent' }"
        >
          <el-table-column label="挑战赛名称" min-width="220">
            <template #default="scope">
              <div class="challenge-name-cell">
                <div class="challenge-title">{{ scope.row.challengeName }}</div>
                <div class="challenge-tags">
                  <el-tag size="small" :type="getTypeTagType(scope.row.challengeType)" effect="dark" round>
                    {{ scope.row.challengeType === 0 ? '🏆 个人赛' : '⚔️ 社区PK' }}
                  </el-tag>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="时间范围" width="240">
            <template #default="scope">
              <div class="time-range">
                <div class="time-item">
                  <span class="time-label">开始</span>
                  <span class="time-value">{{ formatDate(scope.row.startTime) }}</span>
                </div>
                <div class="time-arrow">→</div>
                <div class="time-item">
                  <span class="time-label">结束</span>
                  <span class="time-value">{{ formatDate(scope.row.endTime) }}</span>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="110">
            <template #default="scope">
              <div class="status-wrapper">
                <span class="status-dot" :class="'status-' + scope.row.status"></span>
                <el-tag :type="getStatusTagType(scope.row.status)" effect="dark" round size="small">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="参与人数" width="100" align="center">
            <template #default="scope">
              <span class="data-value">{{ scope.row.participantCount || 0 }} <small>人</small></span>
            </template>
          </el-table-column>
          <el-table-column label="题目数" width="90" align="center">
            <template #default="scope">
              <span class="data-value">{{ scope.row.questionCount || 0 }} <small>题</small></span>
            </template>
          </el-table-column>
          <el-table-column label="积分池" width="100" align="center">
            <template #default="scope">
              <span class="points-value">{{ scope.row.totalPoints || 0 }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="300" fixed="right" align="center">
            <template #default="scope">
              <div class="action-buttons">
                <el-button size="small" type="primary" plain class="action-btn" @click="manageQuestions(scope.row)">
                  <el-icon><Edit /></el-icon>
                  题目管理
                </el-button>
                <el-button size="small" type="success" plain class="action-btn" @click="viewRanking(scope.row)">
                  <el-icon><TrendCharts /></el-icon>
                  查看排名
                </el-button>
                <el-button 
                  v-if="scope.row.status === 1" 
                  size="small" 
                  type="warning" 
                  plain 
                  class="action-btn"
                  @click="endChallenge(scope.row)"
                >
                  <el-icon><CircleClose /></el-icon>
                  结束
                </el-button>
                <el-button size="small" type="danger" plain class="action-btn" @click="deleteChallenge(scope.row)">
                  <el-icon><Delete /></el-icon>
                  删除
                </el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <!-- 创建/编辑挑战赛对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑挑战赛' : '发布新挑战赛'"
      width="650px"
      destroy-on-close
      class="custom-dialog"
      :show-close="true"
    >
      <div class="dialog-header-pattern"></div>
      <el-form :model="challengeForm" :rules="rules" ref="formRef" label-width="110px" class="challenge-form">
        <el-form-item label="挑战赛名称" prop="challengeName">
          <el-input v-model="challengeForm.challengeName" placeholder="请输入挑战赛名称" size="large">
            <template #prefix>
              <span class="input-icon">📝</span>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="挑战赛描述" prop="description">
          <el-input 
            v-model="challengeForm.description" 
            type="textarea" 
            :rows="3"
            placeholder="请输入挑战赛描述" 
            size="large"
          />
        </el-form-item>
        <el-form-item label="挑战赛类型" prop="challengeType">
          <el-radio-group v-model="challengeForm.challengeType" class="type-radio-group">
            <el-radio-button :label="0" class="type-radio">
              <span class="type-icon">🏆</span>
              <span class="type-text">个人赛</span>
            </el-radio-button>
            <el-radio-button :label="1" class="type-radio">
              <span class="type-icon">⚔️</span>
              <span class="type-text">社区PK</span>
            </el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="时间范围" prop="timeRange">
          <el-date-picker
            v-model="challengeForm.timeRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            size="large"
            class="date-picker"
          />
        </el-form-item>
        <el-form-item label="积分池" prop="totalPoints">
          <div class="points-input-wrapper">
            <el-input-number v-model="challengeForm.totalPoints" :min="0" :step="100" size="large" />
            <span class="form-tip">用于奖励发放的积分总额</span>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false" size="large">取消</el-button>
          <el-button type="primary" @click="saveChallenge" :loading="saving" size="large" class="submit-btn">
            {{ isEdit ? '保存' : '发布' }}
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 题目管理对话框 -->
    <el-dialog
      v-model="questionDialogVisible"
      title="题目管理"
      width="900px"
      destroy-on-close
      class="custom-dialog"
    >
      <div class="question-manage-header">
        <div class="question-header-left">
          <span class="header-icon">📚</span>
          <h4>{{ currentChallenge?.challengeName }}</h4>
          <el-tag type="success" effect="dark" round>
            {{ questions.length }} 道题目
          </el-tag>
        </div>
        <el-button type="primary" @click="openAddQuestionDialog" class="add-question-btn">
          <el-icon><Plus /></el-icon> 添加题目
        </el-button>
      </div>
      
      <el-table :data="questions" style="width: 100%" v-loading="questionLoading" stripe
        :header-cell-style="{ background: '#f0f9f4', color: '#2d5a3d', fontWeight: '600' }">
        <el-table-column type="index" label="序号" width="70" align="center">
          <template #default="scope">
            <div class="index-cell">{{ scope.$index + 1 }}</div>
          </template>
        </el-table-column>
        <el-table-column label="题目内容" min-width="280">
          <template #default="scope">
            <div class="question-content">
              <div class="question-text">{{ scope.row.questionText }}</div>
              <el-tag size="small" :type="getQuestionTypeTag(scope.row.questionType)" effect="plain" round>
                {{ getQuestionTypeText(scope.row.questionType) }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="正确答案" width="130" align="center">
          <template #default="scope">
            <span class="correct-answer">{{ scope.row.correctAnswer }}</span>
          </template>
        </el-table-column>
        <el-table-column label="分值" width="90" align="center">
          <template #default="scope">
            <span class="points-badge">{{ scope.row.points }} 分</span>
          </template>
        </el-table-column>
        <el-table-column label="难度" width="90" align="center">
          <template #default="scope">
            <el-tag size="small" :type="getDifficultyTag(scope.row.difficulty)" effect="dark" round>
              {{ getDifficultyText(scope.row.difficulty) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center">
          <template #default="scope">
            <el-button size="small" type="danger" link @click="deleteQuestion(scope.row)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div v-if="questions.length === 0 && !questionLoading" class="empty-questions">
        <span class="empty-icon">📭</span>
        <p>暂无题目，请添加题目</p>
      </div>
    </el-dialog>

    <!-- 添加题目对话框 -->
    <el-dialog
      v-model="addQuestionDialogVisible"
      title="添加题目"
      width="650px"
      destroy-on-close
      class="custom-dialog"
    >
      <el-form :model="questionForm" :rules="questionRules" ref="questionFormRef" label-width="100px" class="question-form">
        <el-form-item label="题目类型" prop="questionType">
          <el-radio-group v-model="questionForm.questionType" class="question-type-group">
            <el-radio-button :label="0">
              <span>📝 选择题</span>
            </el-radio-button>
            <el-radio-button :label="2">
              <span>❓ 判断题</span>
            </el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="题目内容" prop="questionText">
          <el-input 
            v-model="questionForm.questionText" 
            type="textarea" 
            :rows="3"
            placeholder="请输入题目内容" 
            size="large"
          />
        </el-form-item>
        <el-form-item v-if="questionForm.questionType === 0" label="选项" prop="options">
          <div class="options-input">
            <div v-for="(option, index) in questionForm.options" :key="index" class="option-row">
              <span class="option-label">{{ String.fromCharCode(65 + index) }}</span>
              <el-input 
                v-model="questionForm.options[index]"
                :placeholder="`选项 ${String.fromCharCode(65 + index)}`"
                class="option-item"
              >
                <template #prefix>
                  <span class="option-icon">{{ String.fromCharCode(65 + index) }}</span>
                </template>
              </el-input>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="正确答案" prop="correctAnswer">
          <div v-if="questionForm.questionType === 2" class="true-false-input">
            <el-radio-group v-model="questionForm.correctAnswer" size="large">
              <el-radio-button label="true" class="tf-option true-option">
                <span>✅ 正确</span>
              </el-radio-button>
              <el-radio-button label="false" class="tf-option false-option">
                <span>❌ 错误</span>
              </el-radio-button>
            </el-radio-group>
          </div>
          <el-input v-else v-model="questionForm.correctAnswer" placeholder="请输入正确答案(A/B/C/D)" size="large" />
        </el-form-item>
        <el-form-item label="分值" prop="points">
          <div class="points-input">
            <el-input-number v-model="questionForm.points" :min="1" :max="100" size="large" />
            <span class="points-unit">分</span>
          </div>
        </el-form-item>
        <el-form-item label="难度" prop="difficulty">
          <el-radio-group v-model="questionForm.difficulty" class="difficulty-group">
            <el-radio-button :label="1">
              <span class="diff-icon">🌱</span>
              <span>简单</span>
            </el-radio-button>
            <el-radio-button :label="2">
              <span class="diff-icon">🌿</span>
              <span>中等</span>
            </el-radio-button>
            <el-radio-button :label="3">
              <span class="diff-icon">🌳</span>
              <span>困难</span>
            </el-radio-button>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="addQuestionDialogVisible = false" size="large">取消</el-button>
          <el-button type="primary" @click="saveQuestion" :loading="savingQuestion" size="large" class="submit-btn">
            添加
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 排名查看对话框 -->
    <el-dialog
      v-model="rankingDialogVisible"
      title="挑战赛排名"
      width="750px"
      class="custom-dialog ranking-dialog"
    >
      <div class="ranking-header">
        <div class="ranking-title">
          <span class="trophy-icon">🏆</span>
          <h4>{{ currentChallenge?.challengeName }}</h4>
        </div>
        <el-tag :type="getTypeTagType(currentChallenge?.challengeType)" effect="dark" round size="large">
          {{ currentChallenge?.challengeType === 0 ? '🏆 个人赛' : '⚔️ 社区PK' }}
        </el-tag>
      </div>
      
      <el-table :data="rankings" style="width: 100%" v-loading="rankingLoading" stripe
        :header-cell-style="{ background: '#f0f9f4', color: '#2d5a3d', fontWeight: '600' }">
        <el-table-column label="排名" width="90" align="center">
          <template #default="scope">
            <div class="rank-cell" :class="'rank-' + (scope.$index + 1)">
              <span v-if="scope.$index < 3" class="rank-medal">
                {{ ['🥇', '🥈', '🥉'][scope.$index] }}
              </span>
              <span v-else class="rank-number">{{ scope.$index + 1 }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="名称" min-width="180">
          <template #default="scope">
            <div class="rank-name-cell">
              <span class="rank-name">{{ scope.row.name }}</span>
              <div v-if="scope.row.communityName" class="rank-community">
                <span class="community-icon">🏘️</span>
                {{ scope.row.communityName }}
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="总得分" width="120" align="center">
          <template #default="scope">
            <span class="rank-score">{{ scope.row.totalScore }}</span>
          </template>
        </el-table-column>
        <el-table-column label="正确率" width="120" align="center">
          <template #default="scope">
            <div class="accuracy-bar">
              <span class="accuracy-value">{{ scope.row.accuracyRate?.toFixed(1) }}%</span>
              <el-progress 
                :percentage="scope.row.accuracyRate || 0" 
                :stroke-width="8"
                :color="getAccuracyColor(scope.row.accuracyRate)"
                :show-text="false"
                class="accuracy-progress"
              />
            </div>
          </template>
        </el-table-column>
        <el-table-column v-if="currentChallenge?.challengeType === 1" label="参与人数" width="100" align="center">
          <template #default="scope">
            <span class="participant-count">{{ scope.row.participantCount }} <small>人</small></span>
          </template>
        </el-table-column>
      </el-table>
      
      <div v-if="rankings.length === 0 && !rankingLoading" class="empty-rankings">
        <span class="empty-icon">📊</span>
        <p>暂无排名数据</p>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Trophy, CircleCheck, User, Document, Edit, TrendCharts, CircleClose, Delete } from '@element-plus/icons-vue'
import { challengeAPI } from '@/api/challenge'

const loading = ref(false)
const saving = ref(false)
const questionLoading = ref(false)
const savingQuestion = ref(false)
const rankingLoading = ref(false)

const challenges = ref([])
const questions = ref([])
const rankings = ref([])
const filterStatus = ref('all')

const dialogVisible = ref(false)
const questionDialogVisible = ref(false)
const addQuestionDialogVisible = ref(false)
const rankingDialogVisible = ref(false)

const isEdit = ref(false)
const currentChallenge = ref(null)

const formRef = ref(null)
const questionFormRef = ref(null)

const stats = ref({
  totalChallenges: 0,
  activeChallenges: 0,
  totalParticipants: 0,
  totalQuestions: 0
})

const challengeForm = ref({
  challengeName: '',
  description: '',
  challengeType: 0,
  timeRange: [],
  totalPoints: 1000
})

const questionForm = ref({
  questionType: 0,
  questionText: '',
  options: ['', '', '', ''],
  correctAnswer: '',
  points: 10,
  difficulty: 1
})

const rules = {
  challengeName: [{ required: true, message: '请输入挑战赛名称', trigger: 'blur' }],
  description: [{ required: true, message: '请输入挑战赛描述', trigger: 'blur' }],
  challengeType: [{ required: true, message: '请选择挑战赛类型', trigger: 'change' }],
  timeRange: [{ required: true, message: '请选择时间范围', trigger: 'change' }],
  totalPoints: [{ required: true, message: '请输入积分池', trigger: 'blur' }]
}

const questionRules = {
  questionType: [{ required: true, message: '请选择题目类型', trigger: 'change' }],
  questionText: [{ required: true, message: '请输入题目内容', trigger: 'blur' }],
  correctAnswer: [{ required: true, message: '请输入正确答案', trigger: 'blur' }],
  points: [{ required: true, message: '请输入分值', trigger: 'blur' }],
  difficulty: [{ required: true, message: '请选择难度', trigger: 'change' }]
}

const filteredChallenges = computed(() => {
  if (filterStatus.value === 'all') return challenges.value
  const statusMap = { pending: 0, active: 1, ended: 2 }
  return challenges.value.filter(c => c.status === statusMap[filterStatus.value])
})

onMounted(() => {
  loadChallenges()
  loadStats()
})

const loadChallenges = async () => {
  loading.value = true
  try {
    const res = await challengeAPI.getAllChallenges()
    if (res.data.success) {
      challenges.value = res.data.data || []
    }
  } catch (error) {
    console.error('加载挑战赛失败', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const loadStats = async () => {
  try {
    const res = await challengeAPI.getAllChallenges()
    if (res.data.success) {
      const list = res.data.data || []
      stats.value.totalChallenges = list.length
      stats.value.activeChallenges = list.filter(c => c.status === 1).length
      stats.value.totalParticipants = list.reduce((sum, c) => sum + (c.participantCount || 0), 0)
      stats.value.totalQuestions = list.reduce((sum, c) => sum + (c.questionCount || 0), 0)
    }
  } catch (error) {
    console.error('加载统计失败', error)
  }
}

const openCreateDialog = () => {
  isEdit.value = false
  challengeForm.value = {
    challengeName: '',
    description: '',
    challengeType: 0,
    timeRange: [],
    totalPoints: 1000
  }
  dialogVisible.value = true
}

const saveChallenge = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    const challengeData = {
      challengeName: challengeForm.value.challengeName,
      description: challengeForm.value.description,
      challengeType: challengeForm.value.challengeType,
      startTime: challengeForm.value.timeRange[0],
      endTime: challengeForm.value.timeRange[1],
      totalPoints: challengeForm.value.totalPoints,
      status: 0
    }

    const res = await challengeAPI.createChallenge(challengeData)
    if (res.data.success) {
      ElMessage.success('发布成功')
      dialogVisible.value = false
      loadChallenges()
      loadStats()
    } else {
      ElMessage.error(res.data.message || '发布失败')
    }
  } catch (error) {
    console.error('保存挑战赛失败', error)
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

const manageQuestions = async (challenge) => {
  currentChallenge.value = challenge
  questionDialogVisible.value = true
  await loadQuestions(challenge.id)
}

const loadQuestions = async (challengeId) => {
  questionLoading.value = true
  try {
    const res = await challengeAPI.getChallengeQuestions(challengeId)
    if (res.data.success) {
      questions.value = res.data.data || []
    }
  } catch (error) {
    console.error('加载题目失败', error)
    ElMessage.error('加载题目失败')
  } finally {
    questionLoading.value = false
  }
}

const openAddQuestionDialog = () => {
  questionForm.value = {
    questionType: 0,
    questionText: '',
    options: ['', '', '', ''],
    correctAnswer: '',
    points: 10,
    difficulty: 1
  }
  addQuestionDialogVisible.value = true
}

const saveQuestion = async () => {
  const valid = await questionFormRef.value?.validate().catch(() => false)
  if (!valid) return

  savingQuestion.value = true
  try {
    const questionData = {
      challengeId: currentChallenge.value.id,
      questionType: questionForm.value.questionType,
      questionText: questionForm.value.questionText,
      options: questionForm.value.questionType === 0 ? JSON.stringify(questionForm.value.options) : null,
      correctAnswer: questionForm.value.correctAnswer,
      points: questionForm.value.points,
      difficulty: questionForm.value.difficulty
    }

    const res = await challengeAPI.addQuestion(currentChallenge.value.id, questionData)
    if (res.data.success) {
      ElMessage.success('添加成功')
      addQuestionDialogVisible.value = false
      loadQuestions(currentChallenge.value.id)
      loadStats()
    } else {
      ElMessage.error(res.data.message || '添加失败')
    }
  } catch (error) {
    console.error('添加题目失败', error)
    ElMessage.error('添加失败')
  } finally {
    savingQuestion.value = false
  }
}

const deleteQuestion = async (question) => {
  try {
    await ElMessageBox.confirm('确定要删除这道题目吗？', '提示', { type: 'warning' })
    ElMessage.success('删除成功')
    loadQuestions(currentChallenge.value.id)
    loadStats()
  } catch {}
}

const viewRanking = async (challenge) => {
  currentChallenge.value = challenge
  rankingDialogVisible.value = true
  rankingLoading.value = true
  try {
    let res
    if (challenge.challengeType === 0) {
      res = await challengeAPI.getChallengeRanking(challenge.id, 20)
    } else {
      res = await challengeAPI.getCommunityRanking(challenge.id)
    }
    if (res.data.success) {
      rankings.value = res.data.data || []
    }
  } catch (error) {
    console.error('加载排名失败', error)
    ElMessage.error('加载排名失败')
  } finally {
    rankingLoading.value = false
  }
}

const endChallenge = async (challenge) => {
  try {
    await ElMessageBox.confirm('确定要结束该挑战赛并发放奖励吗？', '提示', { type: 'warning' })
    const res = await challengeAPI.endChallenge(challenge.id)
    if (res.data.success) {
      ElMessage.success('挑战赛已结束，奖励已发放')
      loadChallenges()
      loadStats()
    } else {
      ElMessage.error(res.data.message || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('结束挑战赛失败', error)
      ElMessage.error('操作失败')
    }
  }
}

const deleteChallenge = async (challenge) => {
  try {
    await ElMessageBox.confirm('确定要删除该挑战赛吗？删除后不可恢复！', '警告', { type: 'danger' })
    ElMessage.success('删除成功')
    loadChallenges()
    loadStats()
  } catch {}
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const getStatusText = (status) => {
  const map = { 0: '未开始', 1: '进行中', 2: '已结束' }
  return map[status] || '未知'
}

const getStatusTagType = (status) => {
  const map = { 0: 'info', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}

const getTypeTagType = (type) => {
  return type === 0 ? 'primary' : 'warning'
}

const getQuestionTypeText = (type) => {
  const map = { 0: '选择题', 1: '图片题', 2: '判断题' }
  return map[type] || '未知'
}

const getQuestionTypeTag = (type) => {
  const map = { 0: 'primary', 1: 'success', 2: 'warning' }
  return map[type] || 'info'
}

const getDifficultyText = (difficulty) => {
  const map = { 1: '简单', 2: '中等', 3: '困难' }
  return map[difficulty] || '未知'
}

const getDifficultyTag = (difficulty) => {
  const map = { 1: 'success', 2: 'warning', 3: 'danger' }
  return map[difficulty] || 'info'
}

const getAccuracyColor = (rate) => {
  if (rate >= 80) return '#67c23a'
  if (rate >= 60) return '#e6a23c'
  return '#f56c6c'
}
</script>

<style scoped>
/* 基础变量定义 */
.admin-challenge-manage {
  padding: 24px;
  min-height: 100vh;
  background: linear-gradient(135deg, #f0f9f4 0%, #e8f5e9 50%, #dcedc8 100%);
}

/* 页面头部样式 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 28px;
  padding: 28px 32px;
  background: linear-gradient(135deg, #2d5a3d 0%, #4caf50 50%, #81c784 100%);
  border-radius: 20px;
  box-shadow: 0 8px 32px rgba(45, 90, 61, 0.3);
  position: relative;
  overflow: hidden;
}

.page-header::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -10%;
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, rgba(255,255,255,0.15) 0%, transparent 70%);
  border-radius: 50%;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 16px;
  position: relative;
  z-index: 1;
}

.header-decoration {
  position: relative;
  width: 60px;
  height: 60px;
}

.leaf-icon {
  font-size: 32px;
  position: absolute;
  animation: float 3s ease-in-out infinite;
}

.leaf-1 {
  top: 15px;
  left: 20px;
  animation-delay: 1.5s;
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-8px); }
}

.header-text h2 {
  margin: 0 0 8px 0;
  font-size: 26px;
  font-weight: 700;
  color: #fff;
  text-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.subtitle {
  margin: 0;
  color: rgba(255,255,255,0.85);
  font-size: 14px;
  letter-spacing: 0.5px;
}

.create-btn {
  background: linear-gradient(135deg, #fff 0%, #f5f5f5 100%);
  border: none;
  color: #2d5a3d;
  font-weight: 600;
  padding: 12px 28px;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.15);
  transition: all 0.3s ease;
  position: relative;
  z-index: 1;
}

.create-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0,0,0,0.2);
}

/* 统计卡片区域 */
.stats-section {
  margin-bottom: 28px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.stat-card {
  position: relative;
  overflow: hidden;
  border-radius: 16px;
  border: none;
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(45, 90, 61, 0.15);
}

.stat-decoration {
  position: absolute;
  top: -20px;
  right: -20px;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  opacity: 0.1;
}

.stat-decoration-1 { background: #4caf50; }
.stat-decoration-2 { background: #2e7d32; }
.stat-decoration-3 { background: #ff9800; }
.stat-decoration-4 { background: #9c27b0; }

.stat-icon-wrapper {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  margin-bottom: 14px;
}

.green-gradient {
  background: linear-gradient(135deg, #4caf50 0%, #81c784 100%);
  color: #fff;
}

.emerald-gradient {
  background: linear-gradient(135deg, #2e7d32 0%, #66bb6a 100%);
  color: #fff;
}

.orange-gradient {
  background: linear-gradient(135deg, #ff9800 0%, #ffb74d 100%);
  color: #fff;
}

.purple-gradient {
  background: linear-gradient(135deg, #9c27b0 0%, #ba68c8 100%);
  color: #fff;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #1b5e20;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  color: #558b2f;
  margin-top: 4px;
  font-weight: 500;
}

/* 挑战赛列表卡片 */
.challenge-list-card {
  border-radius: 16px;
  border: none;
  background: rgba(255,255,255,0.9);
  backdrop-filter: blur(10px);
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-icon {
  font-size: 20px;
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  color: #2d5a3d;
  font-weight: 600;
}

.filter-tabs {
  background: #f0f9f4;
  border-radius: 10px;
  padding: 4px;
}

.filter-tabs :deep(.el-radio-button__inner) {
  background: transparent;
  border: none;
  color: #558b2f;
  border-radius: 8px;
}

.filter-tabs :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: linear-gradient(135deg, #4caf50 0%, #66bb6a 100%);
  color: #fff;
  box-shadow: none;
}

/* 表格样式 */
.table-container {
  border-radius: 12px;
  overflow: hidden;
}

.challenge-name-cell {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.challenge-title {
  font-weight: 600;
  color: #2d5a3d;
  font-size: 15px;
}

.time-range {
  display: flex;
  align-items: center;
  gap: 10px;
}

.time-item {
  display: flex;
  flex-direction: column;
}

.time-label {
  font-size: 11px;
  color: #9e9e9e;
}

.time-value {
  font-size: 13px;
  color: #424242;
}

.time-arrow {
  color: #4caf50;
  font-weight: 600;
}

.status-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.status-dot.status-0 { background: #9e9e9e; }
.status-dot.status-1 { background: #4caf50; animation: pulse 2s infinite; }
.status-dot.status-2 { background: #f44336; }

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.data-value {
  color: #558b2f;
  font-weight: 600;
  font-size: 15px;
}

.data-value small {
  font-size: 12px;
  color: #9e9e9e;
  font-weight: 400;
}

.points-value {
  color: #ff9800;
  font-weight: 700;
  font-size: 16px;
}

.action-buttons {
  display: flex;
  gap: 8px;
  justify-content: center;
  flex-wrap: wrap;
}

.action-btn {
  font-size: 12px;
  padding: 6px 10px;
}

/* 对话框样式 */
:deep(.custom-dialog) {
  border-radius: 20px;
  overflow: hidden;
}

:deep(.custom-dialog .el-dialog__header) {
  background: linear-gradient(135deg, #2d5a3d 0%, #4caf50 100%);
  padding: 20px 24px;
  margin: 0;
}

:deep(.custom-dialog .el-dialog__title) {
  color: #fff;
  font-weight: 600;
  font-size: 18px;
}

:deep(.custom-dialog .el-dialog__headerbtn .el-dialog__close) {
  color: #fff;
}

:deep(.custom-dialog .el-dialog__body) {
  padding: 28px;
  background: #fafafa;
}

:deep(.custom-dialog .el-dialog__footer) {
  padding: 16px 24px;
  background: #fff;
  border-top: 1px solid #eee;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.submit-btn {
  background: linear-gradient(135deg, #4caf50 0%, #66bb6a 100%);
  border: none;
  min-width: 100px;
}

.submit-btn:hover {
  background: linear-gradient(135deg, #43a047 0%, #4caf50 100%);
}

/* 表单样式 */
.challenge-form :deep(.el-form-item__label) {
  color: #2d5a3d;
  font-weight: 500;
}

.input-icon {
  font-size: 16px;
}

.type-radio-group {
  display: flex;
  gap: 16px;
}

.type-radio {
  padding: 12px 24px;
  border-radius: 12px;
  border: 2px solid #e0e0e0;
  transition: all 0.3s ease;
}

.type-radio:hover {
  border-color: #4caf50;
}

.type-icon {
  font-size: 20px;
  margin-right: 8px;
}

.type-text {
  font-weight: 500;
}

.date-picker {
  width: 100%;
}

.points-input-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
}

.form-tip {
  color: #9e9e9e;
  font-size: 13px;
}

/* 题目管理样式 */
.question-manage-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 16px;
  background: linear-gradient(135deg, #f0f9f4 0%, #e8f5e9 100%);
  border-radius: 12px;
}

.question-header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.question-header-left h4 {
  margin: 0;
  font-size: 16px;
  color: #2d5a3d;
}

.add-question-btn {
  background: linear-gradient(135deg, #4caf50 0%, #66bb6a 100%);
  border: none;
}

.index-cell {
  width: 28px;
  height: 28px;
  background: linear-gradient(135deg, #4caf50 0%, #81c784 100%);
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 13px;
}

.question-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.question-text {
  color: #424242;
  line-height: 1.6;
}

.correct-answer {
  color: #4caf50;
  font-weight: 600;
  font-size: 15px;
}

.points-badge {
  display: inline-block;
  padding: 4px 12px;
  background: linear-gradient(135deg, #fff3e0 0%, #ffe0b2 100%);
  color: #e65100;
  border-radius: 20px;
  font-weight: 600;
  font-size: 13px;
}

.empty-questions, .empty-rankings {
  text-align: center;
  padding: 60px 20px;
  color: #9e9e9e;
}

.empty-icon {
  font-size: 48px;
  display: block;
  margin-bottom: 16px;
}

/* 添加题目表单 */
.question-type-group {
  display: flex;
  gap: 12px;
}

.options-input {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.option-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.option-label {
  width: 28px;
  height: 28px;
  background: linear-gradient(135deg, #4caf50 0%, #81c784 100%);
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 13px;
}

.option-icon {
  color: #4caf50;
  font-weight: 600;
}

.true-false-input {
  width: 100%;
}

.tf-option {
  flex: 1;
  padding: 12px 20px;
}

.true-option {
  border-color: #4caf50;
}

.false-option {
  border-color: #f44336;
}

.points-input {
  display: flex;
  align-items: center;
  gap: 8px;
}

.points-unit {
  color: #ff9800;
  font-weight: 600;
  font-size: 16px;
}

.difficulty-group {
  display: flex;
  gap: 12px;
}

.diff-icon {
  font-size: 16px;
  margin-right: 4px;
}

/* 排名对话框 */
.ranking-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
  padding: 20px;
  background: linear-gradient(135deg, #fff8e1 0%, #ffecb3 100%);
  border-radius: 12px;
}

.ranking-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.trophy-icon {
  font-size: 28px;
}

.ranking-title h4 {
  margin: 0;
  font-size: 18px;
  color: #f57f17;
}

.rank-cell {
  display: flex;
  align-items: center;
  justify-content: center;
}

.rank-medal {
  font-size: 24px;
}

.rank-number {
  width: 28px;
  height: 28px;
  background: #f5f5f5;
  color: #757575;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 13px;
}

.rank-name-cell {
  display: flex;
  flex-direction: column;
}

.rank-name {
  font-weight: 600;
  color: #2d5a3d;
  font-size: 15px;
}

.rank-community {
  font-size: 12px;
  color: #9e9e9e;
  margin-top: 4px;
}

.community-icon {
  font-size: 12px;
}

.rank-score {
  color: #f57f17;
  font-weight: 700;
  font-size: 18px;
}

.accuracy-bar {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.accuracy-value {
  font-weight: 600;
  color: #558b2f;
  font-size: 14px;
}

.accuracy-progress {
  width: 80px;
}

.participant-count {
  color: #2d5a3d;
  font-weight: 600;
}

.participant-count small {
  font-weight: 400;
  color: #9e9e9e;
}

/* 响应式设计 */
@media (max-width: 1400px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 20px;
    padding: 24px;
  }
  
  .header-content {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .card-header {
    flex-direction: column;
    gap: 16px;
    align-items: flex-start;
  }
  
  .action-buttons {
    flex-direction: column;
  }
}
</style>
