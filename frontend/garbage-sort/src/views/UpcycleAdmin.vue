<template>
  <div class="upcycle-admin">
    <div class="page-header">
      <div class="header-content">
        <div class="header-decoration">
          <span class="leaf-icon">🌿</span>
          <span class="leaf-icon leaf-1">🍃</span>
        </div>
        <div class="header-text">
          <h2>再生工坊审核</h2>
          <p class="subtitle">审核用户提交的再生工坊项目，促进环保创意</p>
        </div>
      </div>
      <div class="header-actions">
        <el-button type="default" size="large" class="back-btn" @click="goToHome">
          <el-icon><Back /></el-icon>
          返回首页
        </el-button>
      </div>
    </div>

    <el-card class="main-card" shadow="never">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="待审核草稿" name="pending">
      <el-form :inline="true" class="filters">
        <el-form-item label="分类">
          <el-select v-model="filters.category" clearable placeholder="全部">
            <el-option label="全部" value="" />
            <el-option label="纸类" value="paper" />
            <el-option label="塑料" value="plastic" />
            <el-option label="金属" value="metal" />
            <el-option label="玻璃" value="glass" />
            <el-option label="纺织" value="textile" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="filters.difficulty" clearable placeholder="全部">
            <el-option label="全部" value="" />
            <el-option v-for="d in [1,2,3,4,5]" :key="d" :label="`难度${d}`" :value="d" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-input v-model="filters.q" placeholder="搜索标题或标签" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="load">筛选</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="items" stripe style="width: 100%">
        <el-table-column prop="title" label="标题" min-width="180" />
        <el-table-column prop="category" label="分类" width="120" />
        <el-table-column prop="difficulty" label="难度" width="100" />
        <el-table-column prop="estimatedCarbonSave" label="预估减碳(kg)" width="140" />
        <el-table-column prop="userId" label="作者ID" width="120" />
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="220">
          <template #default="scope">
            <el-button size="small" @click="openDetail(scope.row)">详情</el-button>
            <el-popconfirm title="确认通过该草稿？" @confirm="approve(scope.row)">
              <template #reference><el-button type="success" size="small">通过</el-button></template>
            </el-popconfirm>
            <el-popconfirm title="确认驳回该草稿？" @confirm="reject(scope.row)">
              <template #reference><el-button type="danger" size="small">驳回</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination background layout="prev, pager, next" :page-size="page.size" :total="page.total" :current-page="page.index + 1" @current-change="changePage" />
      </div>
        </el-tab-pane>
        <el-tab-pane label="完成打卡记录" name="submissions">
          <el-form :inline="true" class="filters">
            <el-form-item label="项目ID">
              <el-input v-model="submissionFilters.projectId" placeholder="可选" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadSubmissions">查询</el-button>
              <el-button @click="resetSubmissions">重置</el-button>
            </el-form-item>
          </el-form>
          <el-table :data="submissions" stripe style="width: 100%">
            <el-table-column prop="projectTitle" label="项目" min-width="180">
              <template #default="scope">{{ scope.row.projectTitle }} <el-tag type="info" size="small">{{ scope.row.projectCategory }}</el-tag></template>
            </el-table-column>
            <el-table-column prop="userId" label="用户ID" width="120" />
            <el-table-column prop="measuredCarbonSave" label="实际减碳(kg)" width="140" />
            <el-table-column label="前照片" width="160">
              <template #default="scope">
                <el-image v-if="scope.row.beforeImageUrl" :src="scope.row.beforeImageUrl" fit="cover" style="width:140px;height:90px;border-radius:6px" />
                <span v-else>无</span>
              </template>
            </el-table-column>
            <el-table-column label="后照片" width="160">
              <template #default="scope">
                <el-image v-if="scope.row.afterImageUrl" :src="scope.row.afterImageUrl" fit="cover" style="width:140px;height:90px;border-radius:6px" />
                <span v-else>无</span>
              </template>
            </el-table-column>
            <el-table-column prop="completedAt" label="完成时间" width="180" />
          </el-table>
          <div class="pager">
            <el-pagination background layout="prev, pager, next" :page-size="submissionPage.size" :total="submissionPage.total" :current-page="submissionPage.index + 1" @current-change="changeSubmissionPage" />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-drawer v-model="detailVisible" title="草稿详情" size="40%">
      <div v-if="detail">
        <el-image :src="detail.project.coverImageUrl" fit="cover" style="width:100%;height:200px;border-radius:8px" />
        <el-descriptions :column="1" border style="margin-top:12px">
          <el-descriptions-item label="标题">{{ detail.project.title }}</el-descriptions-item>
          <el-descriptions-item label="分类">{{ detail.project.category }}</el-descriptions-item>
          <el-descriptions-item label="难度">{{ detail.project.difficulty }}</el-descriptions-item>
          <el-descriptions-item label="预估减碳">{{ detail.project.estimatedCarbonSave }}kg</el-descriptions-item>
          <el-descriptions-item label="工具">{{ detail.project.requiredTools }}</el-descriptions-item>
          <el-descriptions-item label="标签">{{ detail.project.tags }}</el-descriptions-item>
        </el-descriptions>
        <h4>步骤</h4>
        <el-steps direction="vertical" :active="detail.steps.length">
          <el-step v-for="s in detail.steps" :key="s.id" :title="`步骤${s.stepOrder}`" :description="s.description" />
        </el-steps>
      </div>
    </el-drawer>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { upcycleAPI } from '@/api/garbage'
import { ElMessage } from 'element-plus'
import { Back } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'

export default {
  name: 'UpcycleAdmin',
  components: { Back },
  setup() {
    const router = useRouter()
    const activeTab = ref('pending')
    const filters = reactive({ category: '', difficulty: '', q: '', sort: 'latest' })
    const items = ref([])
    const page = reactive({ index: 0, size: 10, total: 0 })
    const submissions = ref([])
    const submissionFilters = reactive({ projectId: '' })
    const submissionPage = reactive({ index: 0, size: 10, total: 0 })
    const detailVisible = ref(false)
    const detail = ref(null)

    const load = () => {
      const params = { category: filters.category, q: filters.q, sort: filters.sort, page: page.index, size: page.size }
      if (filters.difficulty !== '') params.difficulty = filters.difficulty
      upcycleAPI.adminPending(params)
        .then(res => { items.value = res.data.content || []; page.total = res.data.totalElements || 0 })
    }
    const reset = () => { filters.category=''; filters.difficulty=''; filters.q=''; filters.sort='latest'; page.index=0; load() }
    const changePage = (p) => { page.index = p - 1; load() }
    const openDetail = (row) => { upcycleAPI.detail(row.id).then(res => { detail.value = res.data; detailVisible.value = true }) }
    const approve = (row) => { upcycleAPI.approve(row.id).then(() => { ElMessage.success('已通过'); load(); }) }
    const reject = (row) => { upcycleAPI.reject(row.id).then(() => { ElMessage.success('已驳回'); load(); }) }
    const loadSubmissions = () => {
      const params = { page: submissionPage.index, size: submissionPage.size }
      if (submissionFilters.projectId) params.projectId = Number(submissionFilters.projectId)
      upcycleAPI.adminSubmissions(params).then(res => {
        const data = res.data || res
        submissions.value = data.content || []
        submissionPage.total = data.totalElements || 0
      })
    }
    const resetSubmissions = () => { submissionFilters.projectId = ''; submissionPage.index = 0; loadSubmissions() }
    const changeSubmissionPage = (p) => { submissionPage.index = p - 1; loadSubmissions() }

    const goToHome = () => {
      router.push('/admin-home')
    }

    onMounted(() => { load(); loadSubmissions() })
    return { activeTab, filters, items, page, submissions, submissionFilters, submissionPage, detailVisible, detail, load, reset, changePage, openDetail, approve, reject, loadSubmissions, resetSubmissions, changeSubmissionPage, goToHome }
  }
}
</script>

<style scoped>
.upcycle-admin {
  padding: 20px;
  background: linear-gradient(135deg, #f6fff8 0%, #e8f5e8 100%);
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding: 20px 30px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  border-left: 4px solid #4caf50;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-decoration {
  position: relative;
  width: 60px;
  height: 60px;
  background: linear-gradient(45deg, #4caf50, #81c784);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 10px rgba(76, 175, 80, 0.3);
}

.leaf-icon {
  font-size: 24px;
  position: relative;
  z-index: 2;
}

.leaf-1 {
  position: absolute;
  top: -10px;
  right: -10px;
  font-size: 16px;
  z-index: 1;
  animation: float 3s ease-in-out infinite;
}

.header-text h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #333;
}

.subtitle {
  margin: 5px 0 0;
  color: #666;
  font-size: 14px;
}

.header-actions {
  display: flex;
  gap: 15px;
}

.back-btn {
  border-color: #4caf50 !important;
  color: #4caf50 !important;
  transition: all 0.3s ease;
}

.back-btn:hover {
  background: #f1f8e9 !important;
  border-color: #388e3c !important;
}

.main-card {
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.filters {
  margin-bottom: 20px;
  padding: 15px 0;
  border-bottom: 1px solid #e8f5e8;
}

.el-tabs {
  .el-tabs__header {
    margin-bottom: 0;
    border-bottom: 1px solid #e8f5e8;
    .el-tabs__active-bar {
      background-color: #4caf50;
    }
    .el-tabs__item {
      color: #666;
      font-weight: 500;
      &.is-active {
        color: #4caf50;
        font-weight: 600;
      }
      &:hover {
        color: #388e3c;
      }
    }
  }
}

.el-table {
  border-radius: 8px;
  overflow: hidden;
  margin-top: 0;
  th {
    background: #f1f8e9 !important;
    color: #2e7d32 !important;
    font-weight: 600;
  }
  tr:hover {
    background: #f6fff8 !important;
  }
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 20px;
  padding: 15px 0;
  border-top: 1px solid #e8f5e8;
}

.el-button {
  &.el-button--primary {
    background: linear-gradient(45deg, #4caf50, #66bb6a) !important;
    border: none !important;
    box-shadow: 0 4px 10px rgba(76, 175, 80, 0.3);
    transition: all 0.3s ease;
    &:hover {
      background: linear-gradient(45deg, #388e3c, #4caf50) !important;
      transform: translateY(-2px);
      box-shadow: 0 6px 14px rgba(76, 175, 80, 0.4);
    }
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-5px) rotate(10deg);
  }
}
</style>
