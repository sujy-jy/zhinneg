
<template>
  <div class="upcycle-lab">
    <div class="page-header">
      <div class="header-content">
        <el-button class="back-btn" circle @click="goBack">
          <el-icon><Back /></el-icon>
        </el-button>
        <div class="header-text">
          <h1>再生工坊</h1>
          <p>把垃圾变成好物 • 浏览创意方案，实践打卡赢生态币</p>
        </div>
        <div class="header-decoration">
          <div class="leaf leaf-1">♻️</div>
          <div class="leaf leaf-2">🌱</div>
          <div class="leaf leaf-3">🌿</div>
        </div>
      </div>
    </div>
    
    <div class="page-content">
      <el-card class="filters-card" shadow="hover">
        <div class="filters-header">
          <el-icon><Filter /></el-icon>
          <span>筛选方案</span>
        </div>
        <el-row :gutter="16">
          <el-col :xs="24" :sm="12" :md="6">
            <div class="filter-item">
              <span class="filter-label">分类</span>
              <el-select v-model="filters.category" placeholder="全部分类" clearable>
                <el-option label="全部" value="" />
                <el-option label="纸类" value="paper" />
                <el-option label="塑料" value="plastic" />
                <el-option label="金属" value="metal" />
                <el-option label="玻璃" value="glass" />
                <el-option label="纺织" value="textile" />
                <el-option label="其他" value="other" />
              </el-select>
            </div>
          </el-col>
          <el-col :xs="24" :sm="12" :md="6">
            <div class="filter-item">
              <span class="filter-label">难度</span>
              <el-select v-model="filters.difficulty" placeholder="全部难度" clearable>
                <el-option label="全部" value="" />
                <el-option v-for="d in [1,2,3,4,5]" :key="d" :label="`难度${d}`" :value="d" />
              </el-select>
            </div>
          </el-col>
          <el-col :xs="24" :sm="12" :md="6">
            <div class="filter-item">
              <span class="filter-label">搜索</span>
              <el-input v-model="filters.q" placeholder="标题或标签" clearable />
            </div>
          </el-col>
          <el-col :xs="24" :sm="12" :md="6">
            <div class="filter-item">
              <span class="filter-label">排序</span>
              <el-select v-model="filters.sort" placeholder="排序方式">
                <el-option label="最新" value="latest" />
                <el-option label="趋势" value="trending" />
              </el-select>
            </div>
          </el-col>
        </el-row>
        <div class="actions">
          <el-button type="success" @click="load">
            <el-icon><Search /></el-icon>
            筛选
          </el-button>
          <el-button @click="reset">重置</el-button>
          <el-button type="primary" @click="goCreate">
            <el-icon><Plus /></el-icon>
            创建方案
          </el-button>
        </div>
      </el-card>
      
      <div class="projects-grid">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :lg="8" :xl="6" v-for="item in items" :key="item.id">
            <el-card class="project-card" shadow="hover" @click="openDetail(item)">
              <div class="card-cover">
                <el-image :src="item.coverImageUrl" fit="cover" class="cover" />
                <div class="card-badge" v-if="item.estimatedCarbonSave">
                  <span class="carbon-badge">🌍 减碳 {{ item.estimatedCarbonSave }}kg</span>
                </div>
              </div>
              <div class="card-body">
                <h3 class="project-title">{{ item.title }}</h3>
                <div class="meta-tags">
                  <el-tag size="small" type="success" effect="dark">{{ getCategoryText(item.category) }}</el-tag>
                  <el-tag size="small" type="warning" effect="dark">难度{{ item.difficulty }}</el-tag>
                </div>
                <div class="stats-row">
                  <span class="stat-item">
                    <span class="stat-icon">👍</span>
                    <span class="stat-num">{{ item.likeCount }}</span>
                  </span>
                  <span class="stat-item">
                    <span class="stat-icon">�</span>
                    <span class="stat-num">{{ item.collectCount }}</span>
                  </span>
                  <span class="stat-item">
                    <span class="stat-icon">✅</span>
                    <span class="stat-num">{{ item.completedCount }}</span>
                  </span>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        
        <el-empty v-if="!items.length" description="暂无再生方案" :image-size="100">
          <template #image>
            <div class="empty-icon">♻️</div>
          </template>
        </el-empty>
      </div>
      
      <div class="pager" v-if="page.total > 0">
        <el-pagination
          background
          layout="prev, pager, next, total"
          :page-size="page.size"
          :total="page.total"
          :current-page="page.index + 1"
          @current-change="changePage"
        />
      </div>
    </div>
    
    <el-drawer v-model="detailVisible" :with-header="false" size="60%" class="detail-drawer">
      <div v-if="detail" class="detail-container">
        <div class="detail-header">
          <el-image :src="detail.project.coverImageUrl" fit="cover" class="detail-cover" />
          <div class="detail-header-info">
            <h2>{{ detail.project.title }}</h2>
            <div class="detail-tags">
              <el-tag type="success" effect="dark">{{ getCategoryText(detail.project.category) }}</el-tag>
              <el-tag type="warning" effect="dark">难度{{ detail.project.difficulty }}</el-tag>
              <el-tag type="info" effect="plain" v-if="detail.project.estimatedCarbonSave">
                🌍 预估减碳 {{ detail.project.estimatedCarbonSave }}kg
              </el-tag>
            </div>
          </div>
        </div>
        
        <el-divider />
        
        <div class="detail-content">
          <el-descriptions :column="1" border class="detail-descriptions">
            <el-descriptions-item label="所需工具">
              <el-tag type="info">{{ detail.project.requiredTools || '暂无' }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="标签">
              <el-tag v-for="tag in (detail.project.tags || '').split(',')" :key="tag" size="small" class="tag-item">
                {{ tag }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>
          
          <h3 class="section-title">
            <el-icon><List /></el-icon>
            制作步骤
          </h3>
          <el-steps direction="vertical" :active="detail.steps.length" class="steps-container">
            <el-step v-for="s in detail.steps" :key="s.id" :title="`步骤${s.stepOrder}`" :description="s.description" />
          </el-steps>
        </div>
        
        <div class="detail-actions">
          <el-button type="success" @click="like(detail.project)">
            <el-icon><Pointer /></el-icon>
            点赞 {{ detail.project.likeCount }}
          </el-button>
          <el-button type="primary" @click="openSubmit(detail.project)">
            <el-icon><CircleCheckFilled /></el-icon>
            完成打卡
          </el-button>
          <el-button type="warning" @click="toggleCollect(detail.project)">
            <el-icon><Star /></el-icon>
            收藏 {{ detail.project.collectCount }}
          </el-button>
          <el-button v-if="canSubmit(detail.project)" type="primary" @click="submitProject(detail.project)">
            <el-icon><UploadFilled /></el-icon>
            提交审核
          </el-button>
        </div>
        
        <el-divider>
          <span class="divider-text">评论区</span>
        </el-divider>
        
        <div class="comments-section">
          <div v-if="comments.length" class="comments-list">
            <div v-for="c in comments" :key="c.id" class="comment-item">
              <div class="comment-content">{{ c.content }}</div>
            </div>
          </div>
          <div v-else class="no-comments">
            <span>暂无评论，快来发表看法吧</span>
          </div>
          <div class="comment-input">
            <el-input v-model="commentText" placeholder="发表你的看法" />
            <el-button type="success" @click="addComment(detail.project)">发表</el-button>
          </div>
        </div>
      </div>
    </el-drawer>
    
    <el-dialog v-model="submitVisible" title="完成打卡" width="500px" class="submit-dialog">
      <div class="dialog-header-decoration">
        <span class="deco-icon">🌱</span>
        <span class="deco-text">打卡记录</span>
        <span class="deco-icon">🌿</span>
      </div>
      <el-form label-width="100px" class="submit-form">
        <el-form-item label="实际减碳(kg)">
          <el-input v-model.number="submitForm.measuredCarbonSave" placeholder="例如 0.8">
            <template #prefix>⚖️</template>
          </el-input>
        </el-form-item>
        <el-form-item label="前照片">
          <div style="display:flex;flex-direction:column;gap:8px;width:100%">
            <div style="display:flex;gap:8px;align-items:center">
              <el-upload :show-file-list="false" accept="image/*" :http-request="uploadBefore">
                <el-button><el-icon><UploadFilled /></el-icon> 上传</el-button>
              </el-upload>
              <el-input v-model="submitForm.beforeImageUrl" placeholder="也可粘贴图片URL（可选）" />
            </div>
            <el-image v-if="submitForm.beforeImageUrl" :src="submitForm.beforeImageUrl" fit="cover" style="width:100%;height:120px;border-radius:8px" />
          </div>
        </el-form-item>
        <el-form-item label="后照片">
          <div style="display:flex;flex-direction:column;gap:8px;width:100%">
            <div style="display:flex;gap:8px;align-items:center">
              <el-upload :show-file-list="false" accept="image/*" :http-request="uploadAfter">
                <el-button><el-icon><UploadFilled /></el-icon> 上传</el-button>
              </el-upload>
              <el-input v-model="submitForm.afterImageUrl" placeholder="也可粘贴图片URL（可选）" />
            </div>
            <el-image v-if="submitForm.afterImageUrl" :src="submitForm.afterImageUrl" fit="cover" style="width:100%;height:120px;border-radius:8px" />
          </div>
        </el-form-item>
        <el-form-item label="心得备注">
          <el-input type="textarea" v-model="submitForm.note" placeholder="分享你的制作心得" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="submitVisible = false">取消</el-button>
          <el-button type="success" @click="submitCompletion" class="submit-btn">提交打卡</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { upcycleAPI, userAPI } from '@/api/garbage'
import { ElMessage } from 'element-plus'
import { Back, Filter, Search, Plus, List, Pointer, CircleCheckFilled, Star, UploadFilled } from '@element-plus/icons-vue'

const categoryMap = {
  paper: '纸类',
  plastic: '塑料',
  metal: '金属',
  glass: '玻璃',
  textile: '纺织',
  other: '其他'
}

const getCategoryText = (category) => categoryMap[category] || category

export default {
  name: 'UpcycleLab',
  components: {
    Back,
    Filter,
    Search,
    Plus,
    List,
    Pointer,
    CircleCheckFilled,
    Star,
    UploadFilled
  },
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

    const uploadBefore = async ({ file, onSuccess, onError }) => {
      try {
        const res = await upcycleAPI.uploadImage(file)
        const data = res.data || res
        if (!data || !data.url) throw new Error('上传失败')
        submitForm.value.beforeImageUrl = data.url
        onSuccess && onSuccess(data)
      } catch (e) {
        ElMessage.error(e?.response?.data?.errorMsg || e?.message || '上传失败')
        onError && onError(e)
      }
    }

    const uploadAfter = async ({ file, onSuccess, onError }) => {
      try {
        const res = await upcycleAPI.uploadImage(file)
        const data = res.data || res
        if (!data || !data.url) throw new Error('上传失败')
        submitForm.value.afterImageUrl = data.url
        onSuccess && onSuccess(data)
      } catch (e) {
        ElMessage.error(e?.response?.data?.errorMsg || e?.message || '上传失败')
        onError && onError(e)
      }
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
    return { filters, items, page, detailVisible, detail, submitVisible, submitForm, comments, commentText, load, reset, changePage, goBack, openDetail, openSubmit, uploadBefore, uploadAfter, submitCompletion, like, toggleCollect, canSubmit, submitProject, addComment, goCreate, getCategoryText }
  }
}
</script>

<style scoped>
.upcycle-lab {
  min-height: 100vh;
  background: linear-gradient(180deg, #f0f9f4 0%, #e8f5e9 50%, #c8e6c9 100%);
}

.page-header {
  background: linear-gradient(135deg, #2e7d32 0%, #43a047 50%, #66bb6a 100%);
  padding: 30px 20px;
  position: relative;
  overflow: hidden;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  gap: 20px;
  position: relative;
  z-index: 2;
}

.back-btn {
  background: rgba(255, 255, 255, 0.2);
  border: 2px solid rgba(255, 255, 255, 0.5);
  color: white;
  backdrop-filter: blur(10px);
}

.back-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  border-color: white;
}

.header-text h1 {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  color: white;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-text p {
  margin: 5px 0 0;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
}

.header-decoration {
  position: absolute;
  right: 40px;
  top: 50%;
  transform: translateY(-50%);
}

.leaf {
  position: absolute;
  font-size: 36px;
  opacity: 0.3;
  animation: float 3s ease-in-out infinite;
}

.leaf-1 {
  right: 120px;
  top: -20px;
  animation-delay: 0s;
}

.leaf-2 {
  right: 80px;
  top: 10px;
  animation-delay: 0.5s;
}

.leaf-3 {
  right: 40px;
  top: -10px;
  animation-delay: 1s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-10px) rotate(10deg);
  }
}

.page-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px;
}

.filters-card {
  margin-bottom: 24px;
  border-radius: 16px;
  border: none;
  box-shadow: 0 8px 24px rgba(46, 125, 50, 0.15);
}

.filters-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
  font-size: 16px;
  font-weight: 600;
  color: #2e7d32;
}

.filter-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.filter-label {
  font-size: 13px;
  color: #757575;
}

.actions {
  margin-top: 16px;
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.projects-grid {
  margin-bottom: 24px;
}

.project-card {
  margin-bottom: 20px;
  border-radius: 16px;
  border: none;
  box-shadow: 0 4px 16px rgba(46, 125, 50, 0.12);
  cursor: pointer;
  transition: all 0.3s ease;
}

.project-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(46, 125, 50, 0.2);
}

.card-cover {
  position: relative;
  overflow: hidden;
  border-radius: 16px 16px 0 0;
}

.cover {
  width: 100%;
  height: 160px;
  display: block;
}

.card-badge {
  position: absolute;
  top: 10px;
  right: 10px;
}

.carbon-badge {
  background: rgba(46, 125, 50, 0.9);
  color: white;
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.card-body {
  padding: 16px;
}

.project-title {
  margin: 0 0 10px;
  font-size: 16px;
  font-weight: 600;
  color: #1b5e20;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.meta-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.stats-row {
  display: flex;
  gap: 16px;
  padding-top: 12px;
  border-top: 1px dashed #a5d6a7;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.stat-icon {
  font-size: 14px;
}

.stat-num {
  font-size: 13px;
  color: #757575;
}

.empty-icon {
  font-size: 80px;
  opacity: 0.5;
}

.pager {
  display: flex;
  justify-content: center;
  margin: 24px 0;
}

.detail-drawer :deep(.el-drawer__body) {
  padding: 0;
  overflow-y: auto;
}

.detail-container {
  padding: 24px;
}

.detail-header {
  display: flex;
  gap: 20px;
  align-items: flex-start;
}

.detail-cover {
  width: 300px;
  height: 220px;
  object-fit: cover;
  border-radius: 12px;
}

.detail-header-info {
  flex: 1;
}

.detail-header-info h2 {
  margin: 0 0 12px;
  font-size: 24px;
  color: #1b5e20;
}

.detail-tags {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.detail-content {
  margin-top: 20px;
}

.detail-descriptions {
  margin-bottom: 24px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  color: #2e7d32;
  margin: 20px 0;
}

.steps-container {
  padding: 10px 0;
}

.detail-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  margin: 20px 0;
  padding: 16px;
  background: #f5f9f5;
  border-radius: 12px;
}

.divider-text {
  color: #2e7d32;
  font-weight: 500;
}

.comments-section {
  margin-top: 16px;
}

.comments-list {
  max-height: 300px;
  overflow-y: auto;
}

.comment-item {
  padding: 12px 0;
  border-bottom: 1px solid #e8f5e9;
}

.comment-content {
  color: #424242;
  line-height: 1.6;
}

.no-comments {
  text-align: center;
  padding: 30px;
  color: #9e9e9e;
}

.comment-input {
  display: flex;
  gap: 12px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #e8f5e9;
}

.submit-dialog :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
}

.submit-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #2e7d32, #43a047);
  padding: 20px;
  margin: 0;
}

.submit-dialog :deep(.el-dialog__title) {
  color: white;
  font-weight: 600;
}

.dialog-header-decoration {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 20px;
}

.deco-icon {
  font-size: 24px;
}

.deco-text {
  font-size: 18px;
  font-weight: 600;
  color: #2e7d32;
}

.submit-form {
  padding: 0 20px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 15px 20px;
  background: #f5f5f5;
}

.submit-btn {
  background: linear-gradient(135deg, #43a047, #66bb6a);
  border: none;
}

.submit-btn:hover {
  background: linear-gradient(135deg, #388e3c, #43a047);
}

:deep(.el-button--success) {
  background: linear-gradient(135deg, #43a047, #66bb6a);
  border: none;
}

:deep(.el-button--success:hover) {
  background: linear-gradient(135deg, #388e3c, #43a047);
}

:deep(.el-button--primary) {
  background: linear-gradient(135deg, #2e7d32, #43a047);
  border: none;
}

:deep(.el-button--primary:hover) {
  background: linear-gradient(135deg, #1b5e20, #2e7d32);
}

:deep(.el-button--warning) {
  background: linear-gradient(135deg, #f57c00, #ff9800);
  border: none;
}

@media (max-width: 768px) {
  .header-text h1 {
    font-size: 22px;
  }
  
  .header-decoration {
    display: none;
  }
  
  .page-content {
    padding: 20px 12px;
  }
  
  .detail-header {
    flex-direction: column;
  }
  
  .detail-cover {
    width: 100%;
    height: 200px;
  }
  
  .detail-actions {
    flex-direction: column;
  }
  
  .detail-actions .el-button {
    width: 100%;
  }
}
</style>
