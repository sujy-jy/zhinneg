<template>
  <div class="super-admin-disposal-points">
    <div class="page-header">
      <div class="header-content">
        <div class="header-decoration">
          <span class="leaf-icon">🌿</span>
          <span class="leaf-icon leaf-1">🍃</span>
        </div>
        <div class="header-text">
          <h2>投放点管理</h2>
          <p class="subtitle">管理垃圾分类投放点，优化资源回收网络</p>
        </div>
      </div>
      <div class="header-actions">
        <el-button type="default" size="large" class="back-btn" @click="goToHome">
          <el-icon><Back /></el-icon>
          返回首页
        </el-button>
        <el-button type="primary" size="large" class="create-btn" @click="showCreateDialog">
          <el-icon><Plus /></el-icon>
          新增投放点
        </el-button>
      </div>
    </div>

    <el-card class="main-card" shadow="never">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-tag type="info">共 {{ total }} 个投放点</el-tag>
          </div>
          <div class="header-right">
            <el-select v-model="regionFilter" placeholder="筛选区域" clearable @change="loadDisposalPoints">
              <el-option v-for="region in regions" :key="region.id" :label="region.regionName" :value="region.id" />
            </el-select>
          </div>
        </div>
      </template>

      <el-table :data="disposalPoints" stripe style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="name" label="投放点名称" min-width="150" />
        <el-table-column prop="regionName" label="所属区域" width="120">
          <template #default="scope">
            <el-tag size="small">{{ scope.row.regionName || '未分配' }}</el-tag>
          </template>
        </el-table-column>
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

      <div class="pagination-wrapper">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="pageSize"
          @current-change="handlePageChange"
        />
      </div>

      <el-empty v-if="!loading && disposalPoints.length === 0" description="暂无投放点数据" />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑投放点' : '新增投放点'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="所属区域" required>
          <el-select v-model="form.regionId" placeholder="选择所属区域" style="width: 100%">
            <el-option v-for="region in regions" :key="region.id" :label="region.regionName" :value="region.id" />
          </el-select>
        </el-form-item>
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
import { Plus, Back } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { adminDisposalPointAPI, adminRegionAPI } from '@/api/garbage'

export default {
  name: 'SuperAdminDisposalPoints',
  components: { Plus, Back },
  setup() {
    const router = useRouter()
    const loading = ref(false)
    const disposalPoints = ref([])
    const regions = ref([])
    const total = ref(0)
    const pageSize = ref(10)
    const currentPage = ref(1)
    const regionFilter = ref('')

    const dialogVisible = ref(false)
    const isEdit = ref(false)

    const form = reactive({
      id: null,
      regionId: null,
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

    const loadRegions = async () => {
      try {
        const res = await adminRegionAPI.getAllRegions()
        if (res.data.success) {
          regions.value = res.data.data || []
        }
      } catch (error) {
        console.error('加载区域失败', error)
      }
    }

    const loadDisposalPoints = async (page = 1) => {
      loading.value = true
      currentPage.value = page
      try {
        let res
        if (regionFilter.value) {
          res = await adminDisposalPointAPI.getDisposalPointsByRegion(regionFilter.value)
        } else {
          res = await adminDisposalPointAPI.getAllDisposalPoints(page - 1, pageSize.value)
        }
        
        if (res.data.success) {
          const data = res.data.data
          if (regionFilter.value) {
            disposalPoints.value = data || []
            total.value = data ? data.length : 0
          } else {
            disposalPoints.value = data.content || []
            total.value = data.totalElements || 0
          }
        } else {
          ElMessage.error(res.data.message || '加载失败')
        }
      } catch (error) {
        console.error('加载投放点失败', error)
        ElMessage.error('加载投放点失败')
      } finally {
        loading.value = false
      }
    }

    const handlePageChange = (page) => {
      loadDisposalPoints(page)
    }

    const showCreateDialog = () => {
      isEdit.value = false
      form.id = null
      form.regionId = null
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
      if (!form.name || !form.address || !form.regionId) {
        ElMessage.warning('请填写完整信息')
        return
      }

      const data = {
        ...form,
        supportedTypes: JSON.stringify(form.supportedTypes)
      }

      try {
        let res
        if (isEdit.value) {
          res = await adminDisposalPointAPI.updateDisposalPoint(form.id, data)
        } else {
          res = await adminDisposalPointAPI.createDisposalPoint(data)
        }
        
        if (res.data.success) {
          ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
          dialogVisible.value = false
          loadDisposalPoints(currentPage.value)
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
        
        const res = await adminDisposalPointAPI.updateDisposalPointStatus(row.id, newStatus)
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

    const goToHome = () => {
      router.push('/admin-home')
    }

    onMounted(() => {
      loadRegions()
      loadDisposalPoints()
    })

    return {
      loading,
      disposalPoints,
      regions,
      total,
      pageSize,
      regionFilter,
      dialogVisible,
      isEdit,
      form,
      loadDisposalPoints,
      handlePageChange,
      showCreateDialog,
      editPoint,
      savePoint,
      toggleStatus,
      parseTypes,
      goToHome
    }
  }
}
</script>

<style scoped>
.super-admin-disposal-points {
  padding: 20px;
  background: linear-gradient(135deg, #f6fff8 0%, #e8f5e8 100%);
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding: 20px 30px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  border-left: 4px solid #4caf50;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-decoration {
  position: relative;
  width: 60px;
  height: 60px;
  background: linear-gradient(45deg, #4caf50, #81c784);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 10px rgba(76, 175, 80, 0.3);
}

.leaf-icon {
  font-size: 24px;
  position: relative;
  z-index: 2;
}

.leaf-1 {
  position: absolute;
  top: -10px;
  right: -10px;
  font-size: 16px;
  z-index: 1;
  animation: float 3s ease-in-out infinite;
}

.header-text h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #333;
}

.subtitle {
  margin: 5px 0 0;
  color: #666;
  font-size: 14px;
}

.header-actions {
  display: flex;
  gap: 15px;
}

.back-btn {
  border-color: #4caf50 !important;
  color: #4caf50 !important;
  transition: all 0.3s ease;
}

.back-btn:hover {
  background: #f1f8e9 !important;
  border-color: #388e3c !important;
}

.create-btn {
  background: linear-gradient(45deg, #4caf50, #66bb6a) !important;
  border: none !important;
  box-shadow: 0 4px 10px rgba(76, 175, 80, 0.3);
  transition: all 0.3s ease;
}

.create-btn:hover {
  background: linear-gradient(45deg, #388e3c, #4caf50) !important;
  transform: translateY(-2px);
  box-shadow: 0 6px 14px rgba(76, 175, 80, 0.4);
}

.main-card {
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.type-tag {
  margin-right: 4px;
  margin-bottom: 4px;
  background: #e8f5e8 !important;
  color: #2e7d32 !important;
  border-color: #c8e6c9 !important;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.el-table {
  border-radius: 8px;
  overflow: hidden;
}

.el-table th {
  background: #f1f8e9 !important;
  color: #2e7d32 !important;
  font-weight: 600;
}

.el-table tr:hover {
  background: #f6fff8 !important;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-5px) rotate(10deg);
  }
}
</style>
