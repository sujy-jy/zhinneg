<template>
  <div class="admin-region-page">
    <div class="page-header">
      <div class="header-content">
        <el-button class="back-btn" circle @click="goBack">
          <el-icon><Back /></el-icon>
        </el-button>
        <div class="header-text">
          <h1>区域政策管理</h1>
          <p>管理各区域的垃圾分类政策与分类标准</p>
        </div>
      </div>
    </div>
    
    <div class="page-content">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card class="region-list-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <span>区域列表</span>
                <el-button type="primary" size="small" @click="showCreateDialog">
                  <el-icon><Plus /></el-icon> 新增区域
                </el-button>
              </div>
            </template>
            <div class="region-list">
              <div 
                v-for="region in regions" 
                :key="region.id" 
                class="region-item"
                :class="{ active: selectedRegion?.id === region.id }"
                @click="selectRegion(region)"
              >
                <div class="region-info">
                  <span class="region-name">{{ region.regionName }}</span>
                  <el-tag :type="region.status === 1 ? 'success' : 'danger'" size="small">
                    {{ region.status === 1 ? '启用' : '禁用' }}
                  </el-tag>
                </div>
                <div class="region-meta">
                  <span>版本: {{ region.policyVersion || '未设置' }}</span>
                </div>
              </div>
              <el-empty v-if="regions.length === 0" description="暂无区域数据" />
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="16">
          <el-card v-if="selectedRegion" class="policy-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <span>{{ selectedRegion.regionName }} - 分类政策</span>
                <div class="header-actions">
                  <el-button type="primary" size="small" @click="showPolicyDialog">
                    <el-icon><Edit /></el-icon> 编辑政策
                  </el-button>
                  <el-button 
                    :type="selectedRegion.status === 1 ? 'danger' : 'success'" 
                    size="small"
                    @click="toggleRegionStatus"
                  >
                    {{ selectedRegion.status === 1 ? '禁用' : '启用' }}
                  </el-button>
                </div>
              </div>
            </template>
            
            <div class="policy-content">
              <div class="policy-header">
                <h3>分类规则</h3>
                <p>{{ selectedRegion.classificationRule || '暂无分类规则描述' }}</p>
              </div>
              
              <el-divider />
              
              <div class="policy-categories">
                <h3>分类详情</h3>
                <el-row :gutter="16" v-if="policies.length > 0">
                  <el-col :span="12" v-for="policy in policies" :key="policy.id">
                    <div class="category-card" :style="{ borderColor: policy.categoryColor }">
                      <div class="category-header">
                        <span class="category-name" :style="{ color: policy.categoryColor }">
                          {{ policy.categoryName }}
                        </span>
                      </div>
                      <p class="category-desc">{{ policy.description }}</p>
                      <div class="category-items" v-if="policy.items">
                        <el-tag 
                          v-for="(item, idx) in parseItems(policy.items)" 
                          :key="idx"
                          size="small"
                          class="item-tag"
                        >
                          {{ item }}
                        </el-tag>
                      </div>
                      <div class="category-tips" v-if="policy.disposalTips">
                        <el-icon><InfoFilled /></el-icon>
                        <span>{{ policy.disposalTips }}</span>
                      </div>
                    </div>
                  </el-col>
                </el-row>
                <el-empty v-else description="暂无分类政策，请点击编辑政策添加" />
              </div>
            </div>
          </el-card>
          
          <el-empty v-else description="请从左侧选择一个区域" />
        </el-col>
      </el-row>
    </div>
    
    <el-dialog v-model="regionDialogVisible" :title="isEdit ? '编辑区域' : '新增区域'" width="500px">
      <el-form :model="regionForm" label-width="80px">
        <el-form-item label="区域名称">
          <el-input v-model="regionForm.regionName" placeholder="请输入区域名称" />
        </el-form-item>
        <el-form-item label="分类规则">
          <el-input 
            v-model="regionForm.classificationRule" 
            type="textarea" 
            :rows="3"
            placeholder="请输入分类规则描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="regionDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveRegion">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="policyDialogVisible" title="编辑分类政策" width="800px">
      <div class="policy-editor">
        <div class="policy-item" v-for="(policy, index) in editPolicies" :key="index">
          <el-card shadow="never">
            <div class="policy-item-header">
              <span>分类 {{ index + 1 }}</span>
              <el-button type="danger" size="small" text @click="removePolicy(index)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
            <el-form label-width="80px">
              <el-row :gutter="16">
                <el-col :span="12">
                  <el-form-item label="分类名称">
                    <el-input v-model="policy.categoryName" placeholder="如：可回收物" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="分类颜色">
                    <el-color-picker v-model="policy.categoryColor" />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-form-item label="描述">
                <el-input v-model="policy.description" placeholder="分类描述" />
              </el-form-item>
              <el-form-item label="包含物品">
                <el-input 
                  v-model="policy.itemsStr" 
                  placeholder="用逗号分隔，如：废纸,塑料,玻璃"
                />
              </el-form-item>
              <el-form-item label="投放提示">
                <el-input v-model="policy.disposalTips" placeholder="投放注意事项" />
              </el-form-item>
            </el-form>
          </el-card>
        </div>
        <el-button type="primary" plain @click="addPolicy" class="add-policy-btn">
          <el-icon><Plus /></el-icon> 添加分类
        </el-button>
      </div>
      <template #footer>
        <el-button @click="policyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="savePolicies">保存政策</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Back, Plus, Edit, Delete, InfoFilled } from '@element-plus/icons-vue'
import { communityAdminAPI2 } from '@/api/garbage'

export default {
  name: 'AdminRegionPolicy',
  components: { Back, Plus, Edit, Delete, InfoFilled },
  setup() {
    const router = useRouter()
    
    const regions = ref([])
    const selectedRegion = ref(null)
    const policies = ref([])
    
    const regionDialogVisible = ref(false)
    const policyDialogVisible = ref(false)
    const isEdit = ref(false)
    
    const regionForm = reactive({
      id: null,
      regionName: '',
      classificationRule: ''
    })
    
    const editPolicies = ref([])
    
    const loadRegions = async () => {
      try {
        const res = await communityAdminAPI2.getRegions()
        if (res.data.success) {
          regions.value = res.data.data || []
          if (regions.value.length > 0 && !selectedRegion.value) {
            selectRegion(regions.value[0])
          }
        }
      } catch (error) {
        console.error('加载区域列表失败', error)
        ElMessage.error('加载区域列表失败')
      }
    }
    
    const selectRegion = async (region) => {
      selectedRegion.value = region
      try {
        const res = await communityAdminAPI2.getRegionPolicies(region.id)
        if (res.data.success) {
          policies.value = res.data.data || []
        }
      } catch (error) {
        console.error('加载政策失败', error)
      }
    }
    
    const showCreateDialog = () => {
      isEdit.value = false
      regionForm.id = null
      regionForm.regionName = ''
      regionForm.classificationRule = ''
      regionDialogVisible.value = true
    }
    
    const saveRegion = async () => {
      if (!regionForm.regionName) {
        ElMessage.warning('请输入区域名称')
        return
      }
      
      try {
        let res
        if (isEdit.value) {
          res = await communityAdminAPI2.updateRegion(regionForm.id, regionForm)
        } else {
          res = await communityAdminAPI2.createRegion(regionForm)
        }
        
        if (res.data.success) {
          ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
          regionDialogVisible.value = false
          loadRegions()
        } else {
          ElMessage.error(res.data.message || '操作失败')
        }
      } catch (error) {
        console.error('保存区域失败', error)
        ElMessage.error('保存失败')
      }
    }
    
    const toggleRegionStatus = async () => {
      const newStatus = selectedRegion.value.status === 1 ? 0 : 1
      const action = newStatus === 0 ? '禁用' : '启用'
      
      try {
        await ElMessageBox.confirm(`确定要${action}该区域吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const res = await communityAdminAPI2.updateRegionStatus(selectedRegion.value.id, newStatus)
        if (res.data.success) {
          ElMessage.success(`${action}成功`)
          selectedRegion.value.status = newStatus
        }
      } catch (e) {
        if (e !== 'cancel') {
          ElMessage.error('操作失败')
        }
      }
    }
    
    const showPolicyDialog = () => {
      editPolicies.value = policies.value.map(p => ({
        ...p,
        itemsStr: parseItems(p.items).join(',')
      }))
      if (editPolicies.value.length === 0) {
        addPolicy()
      }
      policyDialogVisible.value = true
    }
    
    const addPolicy = () => {
      editPolicies.value.push({
        categoryName: '',
        categoryColor: '#409EFF',
        description: '',
        itemsStr: '',
        disposalTips: '',
        sortOrder: editPolicies.value.length + 1
      })
    }
    
    const removePolicy = (index) => {
      editPolicies.value.splice(index, 1)
    }
    
    const savePolicies = async () => {
      const policiesToSave = editPolicies.value.map((p, idx) => ({
        categoryName: p.categoryName,
        categoryColor: p.categoryColor,
        description: p.description,
        items: JSON.stringify(p.itemsStr.split(',').filter(i => i.trim())),
        disposalTips: p.disposalTips,
        sortOrder: idx + 1
      }))
      
      try {
        const res = await communityAdminAPI2.saveRegionPolicies(selectedRegion.value.id, policiesToSave)
        if (res.data.success) {
          ElMessage.success('政策保存成功')
          policyDialogVisible.value = false
          selectRegion(selectedRegion.value)
        } else {
          ElMessage.error(res.data.message || '保存失败')
        }
      } catch (error) {
        console.error('保存政策失败', error)
        ElMessage.error('保存失败')
      }
    }
    
    const parseItems = (itemsStr) => {
      if (!itemsStr) return []
      try {
        return JSON.parse(itemsStr)
      } catch {
        return itemsStr.split(',').filter(i => i.trim())
      }
    }
    
    const goBack = () => {
      router.go(-1)
    }
    
    onMounted(() => {
      loadRegions()
    })
    
    return {
      regions,
      selectedRegion,
      policies,
      regionDialogVisible,
      policyDialogVisible,
      isEdit,
      regionForm,
      editPolicies,
      loadRegions,
      selectRegion,
      showCreateDialog,
      saveRegion,
      toggleRegionStatus,
      showPolicyDialog,
      addPolicy,
      removePolicy,
      savePolicies,
      parseItems,
      goBack
    }
  }
}
</script>

<style scoped>
.admin-region-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #f0f9f4 0%, #e8f5e9 100%);
  padding-bottom: 40px;
}

.page-header {
  background: linear-gradient(135deg, #1e3a5f 0%, #2d5a87 100%);
  padding: 24px 20px;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  gap: 16px;
}

.back-btn {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  color: white;
}

.header-text h1 {
  margin: 0;
  font-size: 24px;
  color: white;
}

.header-text p {
  margin: 4px 0 0;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
}

.page-content {
  max-width: 1400px;
  margin: -20px auto 0;
  padding: 0 20px;
}

.region-list-card {
  height: calc(100vh - 180px);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.region-list-card :deep(.el-card__body) {
  flex: 1;
  overflow-y: auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.region-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.region-item {
  padding: 12px;
  border-radius: 8px;
  border: 1px solid #e4e7ed;
  cursor: pointer;
  transition: all 0.3s;
}

.region-item:hover {
  border-color: #409EFF;
  background: #f5f7fa;
}

.region-item.active {
  border-color: #409EFF;
  background: #ecf5ff;
}

.region-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.region-name {
  font-weight: 600;
  font-size: 15px;
}

.region-meta {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}

.policy-card {
  min-height: calc(100vh - 180px);
}

.policy-content {
  padding: 10px;
}

.policy-header h3 {
  margin: 0 0 8px;
  font-size: 16px;
  color: #303133;
}

.policy-header p {
  margin: 0;
  color: #606266;
  line-height: 1.6;
}

.policy-categories h3 {
  margin: 0 0 16px;
  font-size: 16px;
}

.category-card {
  padding: 16px;
  border-radius: 8px;
  border-left: 4px solid;
  background: #fafafa;
  margin-bottom: 16px;
}

.category-header {
  margin-bottom: 8px;
}

.category-name {
  font-size: 16px;
  font-weight: 600;
}

.category-desc {
  margin: 0 0 12px;
  font-size: 14px;
  color: #606266;
}

.category-items {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}

.item-tag {
  background: #f0f2f5;
  border: none;
  color: #606266;
}

.category-tips {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  padding: 8px 12px;
  background: #fff7e6;
  border-radius: 4px;
  font-size: 13px;
  color: #e6a23c;
}

.policy-editor {
  max-height: 60vh;
  overflow-y: auto;
}

.policy-item {
  margin-bottom: 16px;
}

.policy-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  font-weight: 600;
}

.add-policy-btn {
  width: 100%;
  margin-top: 16px;
}
</style>
