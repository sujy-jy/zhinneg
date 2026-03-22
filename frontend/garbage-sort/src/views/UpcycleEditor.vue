<template>
  <div class="upcycle-editor">
    <div class="header">
      <el-page-header @back="goBack">
        <template #content>
          <span class="header-title">创建再生方案</span>
        </template>
      </el-page-header>
    </div>
    <el-card class="editor-card">
      <el-form :model="form" label-width="100px">
        <el-form-item label="标题">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.category">
            <el-option label="纸类" value="paper" />
            <el-option label="塑料" value="plastic" />
            <el-option label="金属" value="metal" />
            <el-option label="玻璃" value="glass" />
            <el-option label="纺织" value="textile" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="form.difficulty">
            <el-option v-for="d in [1,2,3,4,5]" :key="d" :label="`难度${d}`" :value="d" />
          </el-select>
        </el-form-item>
        <el-form-item label="预估减碳">
          <el-input v-model.number="form.estimatedCarbonSave" />
        </el-form-item>
        <el-form-item label="工具">
          <el-input v-model="form.requiredTools" />
        </el-form-item>
        <el-form-item label="标签">
          <el-input v-model="form.tags" />
        </el-form-item>
        <el-form-item label="封面图">
          <div style="display:flex;flex-direction:column;gap:8px;width:100%">
            <div style="display:flex;gap:8px;align-items:center">
              <el-upload :show-file-list="false" accept="image/*" :http-request="uploadCover">
                <el-button type="primary">上传封面</el-button>
              </el-upload>
              <el-input v-model="form.coverImageUrl" placeholder="也可粘贴图片URL" />
            </div>
            <el-image v-if="form.coverImageUrl" :src="form.coverImageUrl" fit="cover" style="width:100%;max-width:520px;height:220px;border-radius:8px" />
          </div>
        </el-form-item>
        <el-divider>步骤</el-divider>
        <div v-for="(s, idx) in steps" :key="idx" class="step-item">
          <el-card class="step-card">
            <el-form-item label="步骤序号">
              <el-input v-model.number="s.stepOrder" />
            </el-form-item>
            <el-form-item label="描述">
              <el-input type="textarea" v-model="s.description" />
            </el-form-item>
            <el-form-item label="图片">
              <div style="display:flex;flex-direction:column;gap:8px;width:100%">
                <div style="display:flex;gap:8px;align-items:center">
                  <el-upload :show-file-list="false" accept="image/*" :http-request="uploadStep(idx)">
                    <el-button>上传图片</el-button>
                  </el-upload>
                  <el-input v-model="s.imageUrl" placeholder="也可粘贴图片URL" />
                </div>
                <el-image v-if="s.imageUrl" :src="s.imageUrl" fit="cover" style="width:100%;max-width:520px;height:200px;border-radius:8px" />
              </div>
            </el-form-item>
            <div class="step-actions">
              <el-button size="small" type="danger" @click="removeStep(idx)">删除</el-button>
            </div>
          </el-card>
        </div>
        <el-button type="primary" @click="addStep">添加步骤</el-button>
        <div class="form-actions">
          <el-button type="primary" @click="save">保存草稿</el-button>
          <el-button type="success" @click="submit">提交审核</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { upcycleAPI } from '@/api/garbage'
import { ElMessage } from 'element-plus'
export default {
  name: 'UpcycleEditor',
  setup() {
    const router = useRouter()
    const route = useRoute()
    const goBack = () => { router.go(-1) }
    const form = ref({ title: '', category: 'other', difficulty: 2, estimatedCarbonSave: 0, requiredTools: '', tags: '', coverImageUrl: '' })
    const steps = ref([])
    const projectId = ref(null)
    const addStep = () => { steps.value.push({ stepOrder: steps.value.length + 1, description: '', imageUrl: '' }) }
    const removeStep = (idx) => {
      steps.value.splice(idx, 1)
      steps.value.forEach((s, i) => { s.stepOrder = i + 1 })
    }

    const normalizeSteps = () => {
      steps.value = (steps.value || []).map((s, idx) => ({
        stepOrder: s.stepOrder == null ? idx + 1 : Number(s.stepOrder),
        description: (s.description || '').trim(),
        imageUrl: (s.imageUrl || '').trim()
      })).sort((a, b) => (a.stepOrder || 0) - (b.stepOrder || 0))
    }

    const validateDraft = () => {
      if (!String(form.value.title || '').trim()) return '请填写标题'
      if (!form.value.category) return '请选择分类'
      if (!form.value.difficulty) return '请选择难度'
      normalizeSteps()
      if (!steps.value.length) return '请至少添加 1 个步骤'
      if (steps.value.some(s => !s.description)) return '请完善每个步骤的描述'
      return null
    }

    const uploadCover = async ({ file, onSuccess, onError }) => {
      try {
        const res = await upcycleAPI.uploadImage(file)
        const data = res.data || res
        if (!data || !data.url) throw new Error('上传失败')
        form.value.coverImageUrl = data.url
        onSuccess && onSuccess(data)
      } catch (e) {
        ElMessage.error(e?.response?.data?.errorMsg || e?.message || '上传失败')
        onError && onError(e)
      }
    }

    const uploadStep = (idx) => async ({ file, onSuccess, onError }) => {
      try {
        const res = await upcycleAPI.uploadImage(file)
        const data = res.data || res
        if (!data || !data.url) throw new Error('上传失败')
        if (steps.value[idx]) steps.value[idx].imageUrl = data.url
        onSuccess && onSuccess(data)
      } catch (e) {
        ElMessage.error(e?.response?.data?.errorMsg || e?.message || '上传失败')
        onError && onError(e)
      }
    }

    const loadDraft = async (id) => {
      try {
        const res = await upcycleAPI.detail(id)
        const data = res.data || res
        if (!data || !data.project) return
        form.value = {
          title: data.project.title || '',
          category: data.project.category || 'other',
          difficulty: data.project.difficulty || 2,
          estimatedCarbonSave: data.project.estimatedCarbonSave || 0,
          requiredTools: data.project.requiredTools || '',
          tags: data.project.tags || '',
          coverImageUrl: data.project.coverImageUrl || ''
        }
        steps.value = Array.isArray(data.steps) ? data.steps.map(s => ({
          stepOrder: s.stepOrder,
          description: s.description || '',
          imageUrl: s.imageUrl || ''
        })) : []
        projectId.value = data.project.id
      } catch (e) {
        ElMessage.error(e?.response?.data?.errorMsg || e?.message || '加载草稿失败')
      }
    }

    const save = async () => {
      try {
        const msg = validateDraft()
        if (msg) { ElMessage.warning(msg); return }
        const payload = { ...form.value, steps: steps.value }
        const res = projectId.value ? await upcycleAPI.updateProject(projectId.value, payload) : await upcycleAPI.createProject(payload)
        const data = res.data || res
        projectId.value = data.id || projectId.value
        localStorage.setItem('upcycleDraftId', String(projectId.value))
        router.replace({ path: '/upcycle/editor', query: { id: String(projectId.value) } })
        ElMessage.success('草稿已保存')
      } catch (e) { ElMessage.error('保存失败') }
    }
    const submit = async () => {
      try {
        if (!projectId.value) {
          await save()
        }
        await upcycleAPI.submitProject(projectId.value)
        ElMessage.success('已提交审核')
        localStorage.removeItem('upcycleDraftId')
        router.push('/upcycle')
      } catch (e) { ElMessage.error('提交失败') }
    }

    onMounted(() => {
      const id = route.query.id || localStorage.getItem('upcycleDraftId')
      if (id) loadDraft(Number(id))
      if (!steps.value.length) addStep()
    })

    return { form, steps, projectId, addStep, removeStep, save, submit, goBack, uploadCover, uploadStep }
  }
}
</script>

<style scoped>
.upcycle-editor { padding: 20px; }
.editor-card { border-radius: 12px; }
.step-item { margin-bottom: 12px; }
.step-card { border-radius: 8px; }
.step-actions { display: flex; justify-content: flex-end; }
.form-actions { margin-top: 16px; display: flex; gap: 8px; }
</style>
