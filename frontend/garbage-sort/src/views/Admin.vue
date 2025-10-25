<template>
  <div class="admin">
    <el-page-header @back="goBack" content="管理后台" />
    
    <el-card class="main-card">
      <el-tabs v-model="activeTab">
        <!-- 未知垃圾统计 Tab -->
        <el-tab-pane label="未知垃圾统计" name="unknown">
          <div class="unknown-statistics">
            <h3>最常见的未知垃圾</h3>
            <el-table :data="unknownStatistics" style="width: 100%">
              <el-table-column prop="name" label="垃圾名称" />
              <el-table-column prop="count" label="识别次数" />
            </el-table>
            
            <div style="margin-top: 20px; text-align: center;">
              <el-button @click="loadUnknownStatistics" type="primary">刷新统计</el-button>
            </div>
          </div>
        </el-tab-pane>
        
        <!-- 碳减排系数估算 Tab -->
        <el-tab-pane label="碳减排系数估算" name="carbonEstimate">
          <div class="carbon-estimate">
            <h3>未知垃圾碳减排系数估算</h3>
            <el-form :model="estimateForm" label-width="120px">
              <el-form-item label="垃圾名称">
                <el-input v-model="estimateForm.garbageName" placeholder="请输入垃圾名称"></el-input>
              </el-form-item>
              <el-form-item label="估算结果">
                <el-input v-model="estimateResult" :disabled="true" placeholder="点击估算按钮查看结果"></el-input>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="estimateCarbonReduction">估算碳减排系数</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { garbageAPI } from '@/api/garbage'
import { useRouter } from 'vue-router'

export default {
  name: 'Admin',
  setup() {
    const activeTab = ref('unknown')
    const unknownStatistics = ref([])
    const estimateForm = ref({
      garbageName: ''
    })
    const estimateResult = ref('')
    const router = useRouter()
    
    const loadUnknownStatistics = async () => {
      try {
        const response = await garbageAPI.getUnknownGarbageStatistics(20)
        // 将Map转换为数组格式以供表格显示
        unknownStatistics.value = Object.entries(response.data).map(([name, count]) => ({
          name,
          count
        }))
      } catch (error) {
        console.error('加载未知垃圾统计失败:', error)
      }
    }
    
    const estimateCarbonReduction = async () => {
      if (!estimateForm.value.garbageName) {
        estimateResult.value = '请输入垃圾名称'
        return
      }
      
      try {
        const response = await garbageAPI.estimateCarbonReduction(estimateForm.value.garbageName)
        if (response.data.success) {
          const coefficient = response.data.carbonReductionCoefficient
          estimateResult.value = coefficient > 0 ? `估算碳减排系数: ${coefficient} kg CO₂/个` : '无法估算碳减排系数'
        } else {
          estimateResult.value = response.data.errorMsg
        }
      } catch (error) {
        console.error('估算碳减排系数失败:', error)
        estimateResult.value = '估算失败: ' + error.message
      }
    }
    
    const goBack = () => {
      router.go(-1)
    }
    
    onMounted(() => {
      loadUnknownStatistics()
    })
    
    return {
      activeTab,
      unknownStatistics,
      estimateForm,
      estimateResult,
      loadUnknownStatistics,
      estimateCarbonReduction,
      goBack
    }
  }
}
</script>

<style scoped>
.admin {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: 100vh;
}

.main-card {
  margin-top: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.unknown-statistics, .carbon-estimate {
  padding: 20px;
}
</style>