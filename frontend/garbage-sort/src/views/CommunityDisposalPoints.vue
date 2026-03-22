<template>
  <div class="disposal-points-page">
    <div class="page-header">
      <div class="header-content">
        <div class="header-decoration">
          <span class="leaf-icon">🌿</span>
          <span class="leaf-icon leaf-1">🍃</span>
        </div>
        <div class="header-text">
          <h2>投放点管理</h2>
          <p class="subtitle">管理社区垃圾分类投放点，确保垃圾及时收集</p>
        </div>
      </div>
      <el-button type="primary" @click="showCreateDialog" class="add-btn">
        <el-icon><Plus /></el-icon>
        新增投放点
      </el-button>
    </div>

    <el-card class="main-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <span class="header-title">
              <el-icon><Location /></el-icon>
              投放点管理
            </span>
            <el-tag type="info" effect="light" class="count-tag">共 {{ disposalPoints.length }} 个投放点</el-tag>
          </div>
        </div>
      </template>

      <el-table 
        :data="disposalPoints" 
        stripe 
        style="width: 100%" 
        v-loading="loading"
        :row-class-name="tableRowClassName"
        class="disposal-table"
      >
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="name" label="投放点名称" min-width="150">
          <template #header>
            <span class="table-header">
              <el-icon><HomeFilled /></el-icon>
              投放点名称
            </span>
          </template>
          <template #default="scope">
            <div class="point-name">{{ scope.row.name }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="address" label="详细地址" min-width="200" show-overflow-tooltip>
          <template #header>
            <span class="table-header">
              <el-icon><Position /></el-icon>
              详细地址
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="latitude" label="纬度" width="100" />
        <el-table-column prop="longitude" label="经度" width="100" />
        <el-table-column prop="capacity" label="容量(kg)" width="100">
          <template #header>
            <span class="table-header">
              <el-icon><Timer /></el-icon>
              容量(kg)
            </span>
          </template>
          <template #default="scope">
            <div class="capacity-wrapper">
              <span class="capacity-text">{{ scope.row.capacity }}</span>
              <div class="capacity-bar">
                <div class="capacity-fill" :style="{ width: Math.min(100, (scope.row.currentWeight || 0) / scope.row.capacity * 100) + '%' }"></div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #header>
            <span class="table-header">
              <el-icon><Timer /></el-icon>
              状态
            </span>
          </template>
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" effect="dark">
              {{ scope.row.status === 1 ? '正常' : '维护中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="支持类型" min-width="150">
          <template #header>
            <span class="table-header">
              <el-icon><CollectionTag /></el-icon>
              支持类型
            </span>
          </template>
          <template #default="scope">
            <div class="type-tags">
              <el-tag 
                v-for="type in parseTypes(scope.row.supportedTypes)" 
                :key="type"
                size="small"
                class="type-tag"
                :type="getTypeColor(type)"
                effect="plain"
              >
                {{ getTypeText(type) }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #header>
            <span class="table-header">
              <el-icon><Operation /></el-icon>
              操作
            </span>
          </template>
          <template #default="scope">
            <div class="operation-buttons">
              <el-button 
                size="small" 
                type="primary" 
                @click="editPoint(scope.row)"
                class="operation-btn primary-btn"
              >
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
              <el-button 
                size="small" 
                :type="scope.row.status === 1 ? 'danger' : 'success'" 
                @click="toggleStatus(scope.row)"
                class="operation-btn"
              >
                <el-icon><Switch /></el-icon>
                {{ scope.row.status === 1 ? '停用' : '启用' }}
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="!loading && disposalPoints.length === 0" class="empty-state">
        <el-empty 
          description="暂无投放点数据" 
          :image-size="200"
        >
          <template #description>
            <span class="empty-text">暂无投放点数据</span>
          </template>
          <el-button type="primary" @click="showCreateDialog">
            <el-icon><Plus /></el-icon>
            创建投放点
          </el-button>
        </el-empty>
      </div>
    </el-card>

    <el-dialog 
      v-model="dialogVisible" 
      :title="isEdit ? '编辑投放点' : '新增投放点'" 
      width="600px"
      center
      :close-on-click-modal="false"
    >
      <el-form :model="form" label-width="100px" class="disposal-form">
        <el-form-item label="投放点名称" required>
          <el-input v-model="form.name" placeholder="请输入投放点名称" prefix-icon="HomeFilled" />
        </el-form-item>
        <el-form-item label="详细地址" required>
          <el-input v-model="form.address" placeholder="请输入详细地址" prefix-icon="Position" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="经度" required>
              <el-input-number v-model="form.longitude" :precision="6" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="纬度" required>
              <el-input-number v-model="form.latitude" :precision="6" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="容量(kg)">
          <el-input-number v-model="form.capacity" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="支持类型">
          <el-checkbox-group v-model="form.supportedTypes" class="checkbox-group">
            <el-checkbox label="recyclable" class="type-checkbox">
              <span class="type-color recyclable"></span>
              可回收物
            </el-checkbox>
            <el-checkbox label="hazardous" class="type-checkbox">
              <span class="type-color hazardous"></span>
              有害垃圾
            </el-checkbox>
            <el-checkbox label="wet" class="type-checkbox">
              <span class="type-color wet"></span>
              厨余垃圾
            </el-checkbox>
            <el-checkbox label="dry" class="type-checkbox">
              <span class="type-color dry"></span>
              其他垃圾
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="开放时间">
          <el-input v-model="form.openTime" placeholder="如：06:00-22:00" prefix-icon="Timer" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.contactPhone" placeholder="投放点联系电话" prefix-icon="Phone" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.notes" type="textarea" :rows="2" placeholder="其他备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false" class="dialog-btn">取消</el-button>
        <el-button type="primary" @click="savePoint" class="dialog-btn primary">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Location, HomeFilled, Position, Timer, Phone, Edit, Switch, CollectionTag, Operation } from '@element-plus/icons-vue'
import { communityAdminAPI2 } from '@/api/garbage'

export default {
  name: 'CommunityDisposalPoints',
  components: { 
    Plus, 
    Location, 
    HomeFilled, 
    Position, 
    CollectionTag, 
    Operation, 
    Edit, 
    Switch, 
    Timer, 
    Phone 
  },
  setup() {
    const loading = ref(false)
    const disposalPoints = ref([])
    const dialogVisible = ref(false)
    const isEdit = ref(false)

    const form = reactive({
      id: null,
      name: '',
      address: '',
      latitude: null,
      longitude: null,
      capacity: 1000,
      supportedTypes: [],
      openTime: '06:00-22:00',
      contactPhone: '',
      notes: ''
    })

    const loadDisposalPoints = async () => {
      loading.value = true
      try {
        const res = await communityAdminAPI2.getDisposalPoints()
        if (res.data.success) {
          const payload = res.data.data
          if (Array.isArray(payload)) {
            disposalPoints.value = payload
          } else if (payload && Array.isArray(payload.content)) {
            disposalPoints.value = payload.content
          } else {
            disposalPoints.value = []
          }
        } else {
          ElMessage.error(res.data.message || '加载失败')
          disposalPoints.value = []
        }
      } catch (error) {
        console.error('加载投放点失败', error)
        ElMessage.error('加载投放点失败')
        disposalPoints.value = []
      } finally {
        loading.value = false
      }
    }

    const showCreateDialog = () => {
      isEdit.value = false
      form.id = null
      form.name = ''
      form.address = ''
      form.latitude = null
      form.longitude = null
      form.capacity = 1000
      form.supportedTypes = []
      form.openTime = '06:00-22:00'
      form.contactPhone = ''
      form.notes = ''
      dialogVisible.value = true
    }

    const editPoint = (row) => {
      isEdit.value = true
      Object.assign(form, row)
      form.supportedTypes = parseTypes(row.supportedTypes)
      dialogVisible.value = true
    }

    const savePoint = async () => {
      if (!form.name || !form.address) {
        ElMessage.warning('请填写完整信息')
        return
      }

      const data = {
        ...form,
        supportedTypes: JSON.stringify(form.supportedTypes),
        status: 1
      }

      try {
        const res = await communityAdminAPI2.createDisposalPoint(data)
        if (res.data.success) {
          ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
          dialogVisible.value = false
          loadDisposalPoints()
        } else {
          ElMessage.error(res.data.message || '保存失败')
        }
      } catch (error) {
        console.error('保存投放点失败', error)
        ElMessage.error('保存失败')
      }
    }

    const toggleStatus = async (row) => {
      const newStatus = row.status === 1 ? 0 : 1
      const action = newStatus === 0 ? '停用' : '启用'
      
      try {
        await ElMessageBox.confirm(`确定要${action}该投放点吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        // 调用API更新状态
        const res = await communityAdminAPI2.updateDisposalPointStatus(row.id, newStatus)
        if (res.data.success) {
          ElMessage.success(`${action}成功`)
          row.status = newStatus
        }
      } catch (e) {
        if (e !== 'cancel') {
          ElMessage.error('操作失败')
        }
      }
    }

    const parseTypes = (typesStr) => {
      if (!typesStr) return []
      try {
        return JSON.parse(typesStr)
      } catch {
        return typesStr.split(',').filter(t => t.trim())
      }
    }

    const getTypeText = (type) => {
      const typeMap = {
        'recyclable': '可回收物',
        'hazardous': '有害垃圾',
        'wet': '厨余垃圾',
        'dry': '其他垃圾'
      }
      return typeMap[type] || type
    }

    const getTypeColor = (type) => {
      const colorMap = {
        'recyclable': 'success',
        'hazardous': 'danger',
        'wet': 'warning',
        'dry': 'info'
      }
      return colorMap[type] || 'info'
    }

    const tableRowClassName = ({ row }) => {
      return row.status === 1 ? 'row-active' : 'row-inactive'
    }

    onMounted(() => {
      loadDisposalPoints()
    })

    return {
      loading,
      disposalPoints,
      dialogVisible,
      isEdit,
      form,
      loadDisposalPoints,
      showCreateDialog,
      editPoint,
      savePoint,
      toggleStatus,
      parseTypes,
      getTypeText,
      getTypeColor,
      tableRowClassName
    }
  }
}
</script>

<style scoped>
.disposal-points-page {
  padding: 20px;
  background: linear-gradient(180deg, #f0fdf4 0%, #dcfce7 100%);
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding: 20px;
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  border-radius: 12px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  color: white;
  animation: slideIn 0.5s ease-out;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 20px;
  flex: 1;
}

.header-decoration {
  position: relative;
}

.leaf-icon {
  font-size: 32px;
  animation: float 3s ease-in-out infinite;
}

.leaf-icon.leaf-1 {
  position: absolute;
  top: -10px;
  left: 20px;
  animation-delay: 1s;
}

.header-text h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
}

.header-text .subtitle {
  margin: 5px 0 0 0;
  font-size: 14px;
  opacity: 0.9;
}

.add-btn {
  border-radius: 8px;
  padding: 10px 20px;
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: white;
}

.add-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateY(-2px);
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.main-card {
  border-radius: 12px;
  overflow: hidden;
  animation: fadeIn 0.5s ease-out;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 16px;
  color: #374151;
}

.count-tag {
  border-radius: 16px;
  padding: 2px 12px;
}

.disposal-table {
  border-radius: 8px;
  overflow: hidden;
}

.disposal-table th {
  background-color: #f8fafc !important;
  font-weight: 600;
  color: #374151;
}

.table-header {
  display: flex;
  align-items: center;
  gap: 5px;
  font-weight: 600;
  color: #374151;
}

.table-header .el-icon {
  font-size: 14px;
}

.point-name {
  font-weight: 500;
  color: #1f2937;
}

.capacity-wrapper {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.capacity-text {
  font-size: 14px;
  font-weight: 500;
  color: #10b981;
}

.capacity-bar {
  width: 100%;
  height: 6px;
  background: #e5e7eb;
  border-radius: 3px;
  overflow: hidden;
}

.capacity-fill {
  height: 100%;
  background: linear-gradient(90deg, #10b981 0%, #059669 100%);
  border-radius: 3px;
  transition: width 0.3s ease;
}

.type-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.type-tag {
  border-radius: 12px;
  padding: 2px 10px;
  font-size: 12px;
  transition: all 0.2s ease;
}

.type-tag:hover {
  transform: scale(1.05);
}

.operation-buttons {
  display: flex;
  gap: 8px;
  align-items: center;
}

.operation-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  border-radius: 6px;
  transition: all 0.3s ease;
  padding: 4px 12px;
}

.operation-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.operation-btn .el-icon {
  font-size: 12px;
}

.empty-state {
  padding: 60px 0;
  display: flex;
  justify-content: center;
  align-items: center;
}

.empty-text {
  font-size: 16px;
  color: #6b7280;
}

.disposal-form {
  padding: 20px 0;
}

.checkbox-group {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.type-checkbox {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 8px;
  transition: all 0.2s ease;
}

.type-checkbox:hover {
  background: #f3f4f6;
}

.type-color {
  width: 16px;
  height: 16px;
  border-radius: 50%;
}

.type-color.recyclable {
  background: #10b981;
}

.type-color.hazardous {
  background: #ef4444;
}

.type-color.wet {
  background: #f59e0b;
}

.type-color.dry {
  background: #6b7280;
}

.dialog-btn {
  border-radius: 6px;
  padding: 8px 24px;
  transition: all 0.3s ease;
}

.dialog-btn:hover {
  transform: translateY(-1px);
}

.dialog-btn.primary {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  border: none;
}

/* 行样式 */
.row-active {
  background-color: rgba(16, 185, 129, 0.05) !important;
}

.row-inactive {
  background-color: rgba(239, 68, 68, 0.05) !important;
}

/* 动画效果 */
@keyframes slideIn {
  from {
    transform: translateY(-20px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .add-btn {
    align-self: flex-end;
  }
  
  .main-card {
    overflow-x: auto;
  }
  
  .disposal-table {
    min-width: 800px;
  }
  
  .checkbox-group {
    flex-direction: column;
    gap: 8px;
  }
  
  .type-checkbox {
    width: 100%;
  }
}
</style>