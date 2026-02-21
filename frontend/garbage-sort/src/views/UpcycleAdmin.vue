<template>
  <div class="upcycle-admin">
    <div class="header">
      <el-page-header>
        <template #content>
          <span class="header-title">再生工坊审核</span>
        </template>
      </el-page-header>
    </div>
    <el-card>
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
import { useRouter } from 'vue-router'
import { upcycleAPI } from '@/api/garbage'

export default {
  name: 'UpcycleAdmin',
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

    onMounted(() => { load(); loadSubmissions() })
    return { activeTab, filters, items, page, submissions, submissionFilters, submissionPage, detailVisible, detail, load, reset, changePage, openDetail, approve, reject, loadSubmissions, resetSubmissions, changeSubmissionPage }
  }
}
</script>

<style scoped>
.upcycle-admin { padding: 20px; }
.header { margin-bottom: 12px; }
.filters { margin-bottom: 12px; }
.pager { display: flex; justify-content: center; margin-top: 12px; }
</style>