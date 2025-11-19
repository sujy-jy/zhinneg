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
        <el-form-item label="封面图URL">
          <el-input v-model="form.coverImageUrl" />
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
            <el-form-item label="图片URL">
              <el-input v-model="s.imageUrl" />
            </el-form-item>
            <div class="step-actions">
              <el-button size="small" type="danger" @click="removeStep(idx)">删除</el-button>
            </div>
          </el-card>
        </div>
        <el-button type="primary" @click="addStep">添加步骤</el-button>
        <div class="form-actions">
          <el-button type="primary" @click="save">保存草稿</el-button>
          <el-button type="success" :disabled="!projectId" @click="submit">提交审核</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { upcycleAPI } from '@/api/garbage'
import { ElMessage } from 'element-plus'
export default {
  name: 'UpcycleEditor',
  setup() {
    const router = useRouter()
    const goBack = () => { router.go(-1) }
    const form = ref({ title: '', category: 'other', difficulty: 2, estimatedCarbonSave: 0, requiredTools: '', tags: '', coverImageUrl: '' })
    const steps = ref([])
    const projectId = ref(null)
    const addStep = () => { steps.value.push({ stepOrder: steps.value.length + 1, description: '', imageUrl: '' }) }
    const removeStep = (idx) => { steps.value.splice(idx, 1) }
    const save = async () => {
      try {
        const payload = { ...form.value, steps: steps.value }
        const res = await upcycleAPI.createProject(payload)
        const data = res.data || res
        projectId.value = data.id
        ElMessage.success('草稿已保存')
      } catch (e) { ElMessage.error('保存失败') }
    }
    const submit = async () => {
      try {
        await upcycleAPI.submitProject(projectId.value)
        ElMessage.success('已提交审核')
        router.push('/upcycle')
      } catch (e) { ElMessage.error('提交失败') }
    }
    return { form, steps, projectId, addStep, removeStep, save, submit, goBack }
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