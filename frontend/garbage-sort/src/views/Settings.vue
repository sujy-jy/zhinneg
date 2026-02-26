<template>
  <div class="settings">
    <el-page-header content="系统设置" @back="goBack" />
    <el-card class="card">
      <template #header>
        <div class="card-header">系统配置</div>
      </template>
      <el-form label-width="120px">
        <el-form-item label="当前配置">
          <el-button @click="loadConfig">获取配置</el-button>
          <div class="config" v-if="config">
            <div>图片最大值：{{ config.recognition?.imageMaxSize }} bytes</div>
          </div>
        </el-form-item>
        <el-form-item label="置信度阈值">
          <el-input-number v-model="threshold" :min="0.5" :max="0.9" :step="0.05" />
          <el-button type="primary" @click="updateThreshold" style="margin-left:12px">更新阈值</el-button>
        </el-form-item>
        <el-form-item label="缓存管理">
          <el-button type="warning" @click="cleanCache">清理缓存</el-button>
        </el-form-item>
        <el-form-item label="版本信息">
          <el-button @click="checkVersion">检查版本</el-button>
          <div class="version" v-if="version">{{ version }}</div>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
  
</template>

<script>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { systemAPI } from '@/api/garbage'
import { ElMessage } from 'element-plus'

export default {
  name: 'Settings',
  setup() {
    const router = useRouter()
    const config = ref(null)
    const threshold = ref(0.8)
    const version = ref('')
    
    const goBack = () => {
      router.back()
    }
    
    const loadConfig = async () => {
      try {
        const res = await systemAPI.getConfig()
        config.value = res.data || res
        ElMessage.success('配置加载成功')
      } catch (e) {
        ElMessage.error('配置加载失败')
      }
    }
    
    const updateThreshold = async () => {
      try {
        const res = await systemAPI.updateThreshold(threshold.value)
        ElMessage.success((res.data || res))
      } catch (e) {
        ElMessage.error('阈值更新失败')
      }
    }
    
    const cleanCache = async () => {
      try {
        const res = await systemAPI.cleanCache()
        ElMessage.success((res.data || res))
      } catch (e) {
        ElMessage.error('清理缓存失败')
      }
    }
    
    const checkVersion = async () => {
      try {
        const res = await systemAPI.checkVersion()
        version.value = res.data || res
        ElMessage.success('版本信息已获取')
      } catch (e) {
        ElMessage.error('检查版本失败')
      }
    }
    
    return { config, threshold, version, loadConfig, updateThreshold, cleanCache, checkVersion, goBack }
  }
}
</script>

<style scoped>
.settings {
  padding: 20px;
}
.card {
  max-width: 800px;
}
.card-header {
  font-weight: 600;
}
.config, .version {
  margin-top: 10px;
  color: #606266;
}
</style>