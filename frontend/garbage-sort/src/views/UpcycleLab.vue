
<template>
  <div class="upcycle-lab">
    <div class="header">
      <el-page-header @back="goBack">
        <template #content>
          <span class="header-title">再生工坊</span>
        </template>
      </el-page-header>
      <h1>把垃圾变成好物</h1>
      <p>浏览创意方案，实践打卡赢生态币</p>
    </div>
    <el-card class="filters">
      <el-row :gutter="12">
        <el-col :span="6">
          <el-select v-model="filters.category" placeholder="分类" clearable>
            <el-option label="全部" value="" />
            <el-option label="纸类" value="paper" />
            <el-option label="塑料" value="plastic" />
            <el-option label="金属" value="metal" />
            <el-option label="玻璃" value="glass" />
            <el-option label="纺织" value="textile" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-select v-model="filters.difficulty" placeholder="难度" clearable>
            <el-option label="全部" value="" />
            <el-option v-for="d in [1,2,3,4,5]" :key="d" :label="`难度${d}`" :value="d" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-input v-model="filters.q" placeholder="搜索标题或标签" clearable />
        </el-col>
        <el-col :span="6">
          <el-select v-model="filters.sort" placeholder="排序">
            <el-option label="最新" value="latest" />
            <el-option label="趋势" value="trending" />
          </el-select>
        </el-col>
      </el-row>
      <div class="actions">
        <el-button type="primary" @click="load">筛选</el-button>
        <el-button @click="reset">重置</el-button>
        <el-button type="primary" @click="goCreate">创建方案</el-button>
      </div>
    </el-card>
    <el-row :gutter="16">
      <el-col :span="12" v-for="item in items" :key="item.id">
        <el-card class="project-card" @click="openDetail(item)">
          <div class="card-body">
            <el-image :src="item.coverImageUrl" fit="cover" class="cover" />
            <div class="info">
              <h3>{{ item.title }}</h3>
              <div class="meta">
                <el-tag type="success">{{ item.category }}</el-tag>
                <el-tag type="warning">难度{{ item.difficulty }}</el-tag>
                <el-tag v-if="item.estimatedCarbonSave">预估减碳 {{ item.estimatedCarbonSave }}kg</el-tag>
              </div>
              <div class="stats">
                <span>👍 {{ item.likeCount }}</span>
                <span>📦 {{ item.collectCount }}</span>
                <span>✅ {{ item.completedCount }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <div class="pager">
      <el-pagination
        background
        layout="prev, pager, next"
        :page-size="page.size"
        :total="page.total"
        :current-page="page.index + 1"
        @current-change="changePage"
      />
    </div>
    <el-drawer v-model="detailVisible" :with-header="false" size="50%">
      <div v-if="detail">
        <el-image :src="detail.project.coverImageUrl" fit="cover" class="detail-cover" />
        <div class="detail-info">
          <h2>{{ detail.project.title }}</h2>
          <div class="detail-meta">
            <el-tag type="success">{{ detail.project.category }}</el-tag>
            <el-tag type="warning">难度{{ detail.project.difficulty }}</el-tag>
          </div>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="工具">{{ detail.project.requiredTools }}</el-descriptions-item>
            <el-descriptions-item label="标签">{{ detail.project.tags }}</el-descriptions-item>
            <el-descriptions-item label="预估减碳">{{ detail.project.estimatedCarbonSave }}kg</el-descriptions-item>
          </el-descriptions>
          <h3>步骤</h3>
          <el-steps direction="vertical" :active="detail.steps.length">
            <el-step v-for="s in detail.steps" :key="s.id" :title="`步骤${s.stepOrder}`" :description="s.description" />
          </el-steps>
        <div class="detail-actions">
            <el-button type="primary" @click="like(detail.project)">点赞</el-button>
            <el-button type="success" @click="openSubmit(detail.project)">完成打卡</el-button>
            <el-button type="warning" @click="toggleCollect(detail.project)">收藏</el-button>
            <el-button v-if="canSubmit(detail.project)" type="primary" @click="submitProject(detail.project)">提交审核</el-button>
          </div>
          <el-divider>评论</el-divider>
          <div class="comments">
            <div v-for="c in comments" :key="c.id" class="comment-item">
              <div class="comment-content">{{ c.content }}</div>
            </div>
            <div class="comment-input">
              <el-input v-model="commentText" placeholder="发表你的看法" />
              <el-button type="primary" @click="addComment(detail.project)">发表</el-button>
            </div>
          </div>
        </div>
      </div>
    </el-drawer>
    <el-dialog v-model="submitVisible" title="完成打卡" width="480px">
      <el-form label-width="120px">
        <el-form-item label="实际减碳(kg)">
          <el-input v-model.number="submitForm.measuredCarbonSave" placeholder="例如 0.8" />
        </el-form-item>
        <el-form-item label="前照片URL">
          <el-input v-model="submitForm.beforeImageUrl" placeholder="可选" />
          <div class="img-preview" v-if="submitForm.beforeImageUrl">
            <el-image :src="submitForm.beforeImageUrl" fit="cover" style="width:100%;height:160px;border-radius:8px;margin-top:8px" />
          </div>
        </el-form-item>
        <el-form-item label="后照片URL">
          <el-input v-model="submitForm.afterImageUrl" placeholder="可选" />
          <div class="img-preview" v-if="submitForm.afterImageUrl">
            <el-image :src="submitForm.afterImageUrl" fit="cover" style="width:100%;height:160px;border-radius:8px;margin-top:8px" />
          </div>
        </el-form-item>
        <el-form-item label="心得备注">
          <el-input type="textarea" v-model="submitForm.note" placeholder="可选" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="submitVisible = false">取消</el-button>
          <el-button type="primary" @click="submitCompletion">提交</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { upcycleAPI, userAPI } from '@/api/garbage'
import { ElMessage } from 'element-plus'

export default {
  name: 'UpcycleLab',
  setup() {
    const router = useRouter()
    const filters = reactive({ category: '', difficulty: '', q: '', sort: 'latest', minCarbon: null })
    const items = ref([])
    const page = reactive({ index: 0, size: 8, total: 0 })
    const detailVisible = ref(false)
    const detail = ref(null)
    const submitVisible = ref(false)
    const submitForm = ref({ projectId: null, measuredCarbonSave: null, beforeImageUrl: '', afterImageUrl: '', note: '' })
    const comments = ref([])
    const commentText = ref('')

    const load = () => {
      const params = { category: filters.category, q: filters.q, sort: filters.sort, page: page.index, size: page.size }
      if (filters.difficulty !== '') params.difficulty = filters.difficulty
      upcycleAPI.list(params)
        .then(res => {
          items.value = res.data.content
          page.total = res.data.totalElements
          items.value = (items.value || []).map(it => {
            if (it.title === '废纸卷笔筒') it.coverImageUrl = '/images/cy/fzjbt.png'
            if (it.title === '塑料瓶自滴灌花盆') it.coverImageUrl = '/images/cy/slhp.png'
            return it
          })
        })
    }
    const reset = () => { filters.category = ''; filters.difficulty = ''; filters.q = ''; filters.sort = 'latest'; page.index = 0; load() }
    const changePage = (p) => { page.index = p - 1; load() }
    const goBack = () => {
      const role = localStorage.getItem('role')
      if (role === 'COMMUNITY_ADMIN') {
        router.push('/admin-home')
      } else {
        router.go(-1)
      }
    }
    const openDetail = (item) => {
      upcycleAPI.detail(item.id).then(res => {
        const d = res.data || res
        if (d && d.project) {
          if (d.project.title === '废纸卷笔筒') d.project.coverImageUrl = '/images/cy/fzjbt.png'
          if (d.project.title === '塑料瓶自滴灌花盆') d.project.coverImageUrl = '/images/cy/slhp.png'
        }
        detail.value = d
        detailVisible.value = true
        loadComments(item.id)
      })
    }
    const loadComments = (id) => { upcycleAPI.getComments(id).then(res => { comments.value = res.data || res }) }
    const openSubmit = (project) => {
      submitForm.value = { projectId: project.id, measuredCarbonSave: null, beforeImageUrl: '', afterImageUrl: '', note: '' }
      submitVisible.value = true
    }
    const submitCompletion = () => {
      const payload = { projectId: submitForm.value.projectId }
      if (submitForm.value.measuredCarbonSave != null) payload.measuredCarbonSave = submitForm.value.measuredCarbonSave
      if (submitForm.value.beforeImageUrl) payload.beforeImageUrl = submitForm.value.beforeImageUrl
      if (submitForm.value.afterImageUrl) payload.afterImageUrl = submitForm.value.afterImageUrl
      if (submitForm.value.note) payload.note = submitForm.value.note
      upcycleAPI.submitCompletion(payload)
        .then(() => {
          submitVisible.value = false
          ElMessage.success('打卡成功，已发放奖励')
          window.dispatchEvent(new Event('ecoCoinUpdate'))
        })
        .catch(err => {
          ElMessage.error('打卡失败：' + (err?.response?.data?.errorMsg || err?.message || '未知错误'))
        })
    }
    const like = async (project) => {
      try {
        const status = await userAPI.status()
        const s = status.data || status
        if (!s || !s.success) {
          ElMessage.warning('请先登录再点赞')
          router.push('/login')
          return
        }
        await upcycleAPI.like(project.id)
        project.likeCount += 1
        ElMessage.success('点赞成功')
      } catch (e) {
        ElMessage.error('点赞失败')
      }
    }
    const toggleCollect = async (project) => {
      try {
        const status = await userAPI.status(); const s = status.data || status; if (!s || !s.success) { ElMessage.warning('请先登录'); router.push('/login'); return }
        await upcycleAPI.collect(project.id)
        project.collectCount += 1
        ElMessage.success('已收藏')
      } catch (e) {
        try {
          await upcycleAPI.uncollect(project.id)
          project.collectCount = Math.max(0, (project.collectCount || 0) - 1)
          ElMessage.success('已取消收藏')
        } catch (err) { ElMessage.error('操作失败') }
      }
    }
    const canSubmit = (project) => { const uid = localStorage.getItem('userId'); return project && String(project.userId) === String(uid) && project.status !== 'APPROVED' }
    const submitProject = async (project) => { try { await upcycleAPI.submitProject(project.id); ElMessage.success('已提交审核'); detailVisible.value = false } catch (e) { ElMessage.error('提交失败') } }
    const addComment = async (project) => { if (!commentText.value.trim()) return; try { const status = await userAPI.status(); const s = status.data || status; if (!s || !s.success) { ElMessage.warning('请先登录'); router.push('/login'); return } await upcycleAPI.addComment(project.id, commentText.value.trim()); commentText.value=''; loadComments(project.id) } catch (e) { ElMessage.error('发表评论失败') } }
    const goCreate = () => { router.push('/upcycle/editor') }

    onMounted(load)
    return { filters, items, page, detailVisible, detail, submitVisible, submitForm, comments, commentText, load, reset, changePage, goBack, openDetail, openSubmit, submitCompletion, like, toggleCollect, canSubmit, submitProject, addComment, goCreate }
  }
}
</script>

<style scoped>
.upcycle-lab { padding: 20px; background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%); min-height: 100vh; }
.header { text-align: center; margin-bottom: 20px; }
.header h1 { font-size: 18px; margin: 6px 0; }
.header p { font-size: 13px; color: #606266; }
.header-title { font-size: 20px; font-weight: bold; }
.filters { margin-bottom: 16px; border-radius: 12px; }
.actions { margin-top: 12px; display: flex; gap: 8px; }
.project-card { margin-bottom: 16px; border-radius: 12px; cursor: pointer; }
.card-body { display: flex; gap: 12px; }
.cover { width: 160px; height: 120px; border-radius: 8px; }
.info { flex: 1; }
.meta { display: flex; gap: 8px; margin: 6px 0; }
.stats { display: flex; gap: 12px; color: #606266; font-size: 13px; }
.pager { display: flex; justify-content: center; margin: 12px 0; }
.detail-cover { width: 100%; height: 240px; object-fit: cover; border-radius: 8px; }
.detail-info { padding: 12px; }
.detail-meta { display: flex; gap: 8px; margin: 8px 0; }
.detail-actions { margin-top: 10px; }
.create-row { margin-top: 8px; }
.comments { margin-top: 12px; }
.comment-item { padding: 8px 0; border-bottom: 1px solid #ebeef5; }
.comment-input { display: flex; gap: 8px; margin-top: 8px; }
</style>