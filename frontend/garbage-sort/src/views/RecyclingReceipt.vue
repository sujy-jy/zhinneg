<template>
  <div class="recycling-receipt">
    <el-page-header @back="goBack" content="回收凭证提交" />
    
    <!-- 回收信息展示 -->
    <el-card class="info-card" v-if="selectedGarbage">
      <template #header>
        <div class="card-header">
          <span>回收信息</span>
        </div>
      </template>
      <div class="info-content">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="垃圾名称">{{ selectedGarbage.name }}</el-descriptions-item>
          <el-descriptions-item label="分类">{{ selectedGarbage.category }}</el-descriptions-item>
          <el-descriptions-item label="回收价值" v-if="selectedGarbage.recyclingValue">
            约 {{ selectedGarbage.recyclingValue }} 元/{{ selectedGarbage.unit }}
          </el-descriptions-item>
          <el-descriptions-item label="碳减排系数" v-if="selectedGarbage.carbonReductionCoefficient">
            {{ selectedGarbage.carbonReductionCoefficient }} kg CO₂/{{ selectedGarbage.unit }}
          </el-descriptions-item>
          <el-descriptions-item label="降解时间" v-if="selectedGarbage.degradationTime">
            {{ selectedGarbage.degradationTime }} 年
          </el-descriptions-item>
          <el-descriptions-item label="环保提示" v-if="selectedGarbage.environmentalTip">
            {{ selectedGarbage.environmentalTip }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-card>
    
    <!-- 凭证提交表单 -->
    <el-card class="form-card">
      <template #header>
        <div class="card-header">
          <span>提交回收凭证</span>
        </div>
      </template>
      <el-form :model="receiptForm" :rules="receiptRules" ref="receiptFormRef" label-width="100px">
        <el-form-item label="垃圾名称" prop="garbageName">
          <el-select 
            v-model="receiptForm.garbageName" 
            filterable 
            placeholder="请选择垃圾名称"
            @change="onGarbageChange"
          >
            <el-option
              v-for="item in garbageList"
              :key="item.name"
              :label="item.name"
              :value="item.name">
            </el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="重量" prop="weight">
          <el-input-number 
            v-model="receiptForm.weight" 
            :min="0" 
            :precision="2" 
            :step="0.1" 
            controls-position="right"
          />
          <span class="unit">kg</span>
        </el-form-item>
        
        <el-form-item label="回收类型" prop="recyclingType">
          <el-select v-model="receiptForm.recyclingType" placeholder="请选择回收类型">
            <el-option label="废品站回收" value="废品站回收"></el-option>
            <el-option label="捐赠" value="捐赠"></el-option>
            <el-option label="社区回收点" value="社区回收点"></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="凭证图片" prop="receiptImageUrl">
          <el-upload
            class="upload-demo"
            action="/api/upload"
            :auto-upload="false"
            :on-change="handleFileChange"
            :limit="1"
          >
            <el-button size="small" type="primary">点击上传</el-button>
            <template #tip>
              <div class="el-upload__tip">
                请上传回收凭证截图，jpg/png 文件，大小不超过 2MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="submitReceipt">提交凭证</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 积分预览 -->
    <el-card class="points-preview-card" v-if="receiptForm.weight > 0">
      <template #header>
        <div class="card-header">
          <span>积分预览</span>
        </div>
      </template>
      <div class="points-preview-content">
        <p>根据您提交的信息，预计可获得：</p>
        <div class="points-info">
          <div class="points-item">
            <span class="label">环保积分：</span>
            <span class="value">{{ Math.round(receiptForm.weight * 5) }} 积分</span>
          </div>
          <div class="points-item">
            <span class="label">碳减排量：</span>
            <span class="value">{{ (receiptForm.weight * 0.2).toFixed(2) }} kg CO₂</span>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { recyclingAPI } from '@/api/garbage'

export default {
  name: 'RecyclingReceipt',
  setup() {
    const router = useRouter()
    const receiptFormRef = ref(null)
    
    const receiptForm = reactive({
      garbageName: '',
      weight: 0,
      recyclingType: '',
      receiptImageUrl: ''
    })
    
    const receiptRules = {
      garbageName: [
        { required: true, message: '请选择垃圾名称', trigger: 'change' }
      ],
      weight: [
        { required: true, message: '请输入重量', trigger: 'blur' }
      ],
      recyclingType: [
        { required: true, message: '请选择回收类型', trigger: 'change' }
      ]
    }
    
    const garbageList = ref([])
    const selectedGarbage = ref(null)
    
    // 获取垃圾列表
    const loadGarbageList = async () => {
      try {
        const response = await recyclingAPI.getAllGarbageItems()
        garbageList.value = response.data || []
      } catch (error) {
        console.error('获取垃圾列表失败:', error)
        ElMessage.error('获取垃圾列表失败')
      }
    }
    
    // 垃圾选择变化
    const onGarbageChange = async (garbageName) => {
      try {
        const response = await recyclingAPI.getGarbageRecyclingInfo(garbageName)
        if (response.data) {
          selectedGarbage.value = response.data
        } else {
          ElMessage.error(response.errorMsg || '获取垃圾信息失败')
        }
      } catch (error) {
        console.error('获取垃圾信息失败:', error)
        ElMessage.error('获取垃圾信息失败')
      }
    }
    
    // 文件上传处理
    const handleFileChange = (file) => {
      // 这里应该实现实际的文件上传逻辑
      receiptForm.receiptImageUrl = file.name
    }
    
    // 提交凭证
    const submitReceipt = async () => {
      if (!receiptFormRef.value) return
      
      await receiptFormRef.value.validate(async (valid) => {
        if (valid) {
          try {
            // 创建一个包含所有必要字段的完整对象
            const receiptData = {
              garbageName: receiptForm.garbageName,
              weight: receiptForm.weight,
              recyclingType: receiptForm.recyclingType,
              receiptImageUrl: receiptForm.receiptImageUrl || '', // 确保字段存在
              status: '待审核' // 明确设置状态
            }
            
            console.log('准备提交的回收凭证数据:', receiptData)
            const response = await recyclingAPI.submitRecyclingReceipt(receiptData)
            console.log('提交回收凭证响应:', response)
            if (response.success) {
              ElMessage.success('凭证提交成功，等待审核')
              resetForm()
            } else {
              ElMessage.error(response.errorMsg || '凭证提交失败')
            }
          } catch (error) {
            console.error('提交凭证失败:', error)
            ElMessage.error('提交凭证失败: ' + (error.message || '未知错误'))
          }
        } else {
          ElMessage.warning('请填写完整信息')
        }
      })
    }
    
    // 重置表单
    const resetForm = () => {
      receiptForm.garbageName = ''
      receiptForm.weight = 0
      receiptForm.recyclingType = ''
      receiptForm.receiptImageUrl = ''
      selectedGarbage.value = null
    }
    
    // 返回上一页
    const goBack = () => {
      router.go(-1)
    }
    
    onMounted(() => {
      loadGarbageList()
    })
    
    return {
      receiptForm,
      receiptRules,
      receiptFormRef,
      garbageList,
      selectedGarbage,
      loadGarbageList,
      onGarbageChange,
      handleFileChange,
      submitReceipt,
      resetForm,
      goBack
    }
  }
}
</script>

<style scoped>
.recycling-receipt {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: 100vh;
}

.info-card,
.form-card,
.points-preview-card {
  margin-bottom: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.info-content {
  padding: 20px 0;
}

.unit {
  margin-left: 10px;
  color: #909399;
}

.points-preview-content {
  padding: 20px 0;
}

.points-info {
  margin-top: 15px;
}

.points-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  font-size: 16px;
}

.points-item .label {
  font-weight: bold;
  color: #606266;
}

.points-item .value {
  color: #409eff;
  font-weight: bold;
}
</style>