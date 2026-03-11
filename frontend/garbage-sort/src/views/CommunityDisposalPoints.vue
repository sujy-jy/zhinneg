<template>
  <div class="disposal-points-page">
    <el-card class="main-card" shadow="never">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <h3>投放点管理</h3>
            <el-tag type="info">共 {{ disposalPoints.length }} 个投放点</el-tag>
          </div>
          <el-button type="primary" @click="showCreateDialog">
            <el-icon><Plus /></el-icon> 新增投放点
          </el-button>
        </div>
      </template>

      <el-table :data="disposalPoints" stripe style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="name" label="投放点名称" min-width="150" />
        <el-table-column prop="address" label="详细地址" min-width="200" show-overflow-tooltip />
        <el-table-column prop="latitude" label="纬度" width="100" />
        <el-table-column prop="longitude" label="经度" width="100" />
        <el-table-column prop="capacity" label="容量(kg)" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '正常' : '维护中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="支持类型" min-width="150">
          <template #default="scope">
            <el-tag 
              v-for="type in parseTypes(scope.row.supportedTypes)" 
              :key="type"
              size="small"
              class="type-tag"
            >
              {{ type }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" plain @click="editPoint(scope.row)">编辑</el-button>
            <el-button 
              size="small" 
              :type="scope.row.status === 1 ? 'danger' : 'success'" 
              plain
              @click="toggleStatus(scope.row)"
            >
              {{ scope.row.status === 1 ? '停用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && disposalPoints.length === 0" description="暂无投放点数据" />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑投放点' : '新增投放点'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="投放点名称" required>
          <el-input v-model="form.name" placeholder="请输入投放点名称" />
        </el-form-item>
        <el-form-item label="详细地址" required>
          <el-input v-model="form.address" placeholder="请输入详细地址" />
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
          <el-checkbox-group v-model="form.supportedTypes">
            <el-checkbox label="recyclable">可回收物</el-checkbox>
            <el-checkbox label="hazardous">有害垃圾</el-checkbox>
            <el-checkbox label="wet">厨余垃圾</el-checkbox>
            <el-checkbox label="dry">其他垃圾</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="开放时间">
          <el-input v-model="form.openTime" placeholder="如：06:00-22:00" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.contactPhone" placeholder="投放点联系电话" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.notes" type="textarea" :rows="2" placeholder="其他备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="savePoint">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { communityAdminAPI2 } from '@/api/garbage'

export default {
  name: 'CommunityDisposalPoints',
  components: { Plus },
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
      parseTypes
    }
  }
}
</script>

<style scoped>
.disposal-points-page {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-left h3 {
  margin: 0;
}

.type-tag {
  margin-right: 4px;
  margin-bottom: 4px;
}
</style>
