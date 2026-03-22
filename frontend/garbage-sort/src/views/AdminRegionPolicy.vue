<template>
  <div class="admin-region-page">
    <div class="page-header">
      <div class="header-content">
        <div class="header-decoration">
          <span class="leaf-icon">🌿</span>
          <span class="leaf-icon leaf-1">🍃</span>
        </div>
        <div class="header-text">
          <h1>区域政策管理</h1>
          <p class="subtitle">管理各区域的垃圾分类政策与分类标准，推动绿色环保</p>
        </div>

      </div>
    </div>
    
    <div class="page-content">
      <el-row :gutter="24">
        <el-col :span="8">
          <el-card class="region-list-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <span class="header-title">
                  <el-icon><MapLocation /></el-icon>
                  区域列表
                </span>
                <el-button type="primary" size="small" @click="showCreateDialog" class="add-btn">
                  <el-icon><Plus /></el-icon>
                  新增区域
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
                  <div class="region-name-wrapper">
                    <span class="region-icon">🏘️</span>
                    <span class="region-name">{{ region.regionName }}</span>
                  </div>
                  <el-tag :type="region.status === 1 ? 'success' : 'danger'" size="small" effect="dark">
                    {{ region.status === 1 ? '启用' : '禁用' }}
                  </el-tag>
                </div>
                <div class="region-meta">
                  <span class="version-tag">
                    <el-icon><Document /></el-icon>
                    版本: {{ region.policyVersion || '未设置' }}
                  </span>
                </div>
              </div>
              <el-empty v-if="regions.length === 0" description="暂无区域数据">
                <el-button type="primary" @click="showCreateDialog">
                  <el-icon><Plus /></el-icon>
                  创建区域
                </el-button>
              </el-empty>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="16">
          <el-card v-if="selectedRegion" class="policy-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <span class="header-title">
                  <el-icon><Collection /></el-icon>
                  {{ selectedRegion.regionName }} - 分类政策
                </span>
                <div class="header-actions">
                  <el-button type="primary" size="small" @click="showPolicyDialog" class="action-btn">
                    <el-icon><Edit /></el-icon>
                    编辑政策
                  </el-button>
                  <el-button 
                    :type="selectedRegion.status === 1 ? 'danger' : 'success'" 
                    size="small"
                    @click="toggleRegionStatus"
                    class="action-btn"
                  >
                    <el-icon><Switch /></el-icon>
                    {{ selectedRegion.status === 1 ? '禁用' : '启用' }}
                  </el-button>
                </div>
              </div>
            </template>
            
            <div class="policy-content">
              <div class="policy-header">
                <div class="section-title">
                  <span class="section-icon">📋</span>
                  <h3>分类规则</h3>
                </div>
                <p class="rule-text">{{ selectedRegion.classificationRule || '暂无分类规则描述' }}</p>
              </div>
              
              <el-divider class="custom-divider" />
              
              <div class="policy-categories">
                <div class="section-title">
                  <span class="section-icon">♻️</span>
                  <h3>分类详情</h3>
                </div>
                <el-row :gutter="20" v-if="policies.length > 0">
                  <el-col :span="12" v-for="(policy, index) in policies" :key="policy.id">
                    <div class="category-card" :style="{ borderLeftColor: policy.categoryColor }">
                      <div class="category-header">
                        <div class="category-icon-wrapper" :style="{ backgroundColor: policy.categoryColor + '20' }">
                          <span class="category-number">{{ index + 1 }}</span>
                        </div>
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
                          effect="plain"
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
                <el-empty v-else description="暂无分类政策，请点击编辑政策添加">
                  <el-button type="primary" @click="showPolicyDialog">
                    <el-icon><Edit /></el-icon>
                    添加政策
                  </el-button>
                </el-empty>
              </div>
            </div>
          </el-card>
          
          <el-empty v-else description="请从左侧选择一个区域" :image-size="200">
            <template #description>
              <span class="empty-text">请从左侧选择一个区域查看详情</span>
            </template>
          </el-empty>
        </el-col>
      </el-row>
    </div>
    
    <el-dialog 
      v-model="regionDialogVisible" 
      :title="isEdit ? '编辑区域' : '新增区域'" 
      width="500px"
      center
      :close-on-click-modal="false"
    >
      <el-form :model="regionForm" label-width="80px" class="region-form">
        <el-form-item label="区域名称">
          <el-input v-model="regionForm.regionName" placeholder="请输入区域名称" prefix-icon="MapLocation" />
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
        <el-button @click="regionDialogVisible = false" class="dialog-btn">取消</el-button>
        <el-button type="primary" @click="saveRegion" class="dialog-btn primary">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog 
      v-model="policyDialogVisible" 
      title="编辑分类政策" 
      width="800px"
      center
      :close-on-click-modal="false"
    >
      <div class="policy-editor">
        <div class="policy-item" v-for="(policy, index) in editPolicies" :key="index">
          <el-card shadow="never" class="policy-item-card">
            <div class="policy-item-header">
              <span class="item-number">分类 {{ index + 1 }}</span>
              <el-button type="danger" size="small" text @click="removePolicy(index)">
                <el-icon><Delete /></el-icon>
                删除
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
                    <el-color-picker v-model="policy.categoryColor" show-alpha />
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
          <el-icon><Plus /></el-icon>
          添加分类
        </el-button>
      </div>
      <template #footer>
        <el-button @click="policyDialogVisible = false" class="dialog-btn">取消</el-button>
        <el-button type="primary" @click="savePolicies" class="dialog-btn primary">保存政策</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, InfoFilled, MapLocation, Document, Collection, Switch } from '@element-plus/icons-vue'
import { communityAdminAPI2 } from '@/api/garbage'

export default {
  name: 'AdminRegionPolicy',
  components: { 
    Plus, 
    Edit, 
    Delete, 
    InfoFilled, 
    MapLocation, 
    Document, 
    Collection, 
    Switch 
  },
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
        categoryColor: '#10b981',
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
      parseItems
    }
  }
}
</script>

<style scoped>
.admin-region-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #f0fdf4 0%, #dcfce7 100%);
  padding-bottom: 40px;
}

.page-header {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  padding: 30px 20px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
  animation: slideIn 0.5s ease-out;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
}

.header-decoration {
  position: relative;
  display: flex;
  align-items: center;
}

.leaf-icon {
  font-size: 36px;
  animation: float 3s ease-in-out infinite;
}

.leaf-icon.leaf-1 {
  position: absolute;
  top: -10px;
  left: 25px;
  animation-delay: 1s;
}

.header-text {
  flex: 1;
}

.header-text h1 {
  margin: 0;
  font-size: 28px;
  color: white;
  font-weight: 600;
}

.header-text .subtitle {
  margin: 8px 0 0;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
}

.back-btn {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: white;
  padding: 10px 20px;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.back-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateY(-2px);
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
  border-radius: 12px;
  animation: fadeIn 0.5s ease-out;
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

.header-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 16px;
  color: #374151;
}

.add-btn {
  border-radius: 6px;
  transition: all 0.3s ease;
}

.add-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 6px rgba(16, 185, 129, 0.3);
}

.region-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.region-item {
  padding: 16px;
  border-radius: 10px;
  border: 2px solid #e5e7eb;
  cursor: pointer;
  transition: all 0.3s ease;
  background: white;
}

.region-item:hover {
  border-color: #10b981;
  background: #f0fdf4;
  transform: translateY(-2px);
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.05);
}

.region-item.active {
  border-color: #10b981;
  background: #ecfdf5;
  box-shadow: 0 4px 12px rgba(16, 185, 129, 0.15);
}

.region-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.region-name-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
}

.region-icon {
  font-size: 20px;
}

.region-name {
  font-weight: 600;
  font-size: 16px;
  color: #1f2937;
}

.region-meta {
  display: flex;
  align-items: center;
  gap: 8px;
}

.version-tag {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #6b7280;
}

.policy-card {
  min-height: calc(100vh - 180px);
  border-radius: 12px;
  animation: fadeIn 0.5s ease-out;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.action-btn {
  border-radius: 6px;
  transition: all 0.3s ease;
}

.action-btn:hover {
  transform: translateY(-2px);
}

.policy-content {
  padding: 10px;
}

.policy-header {
  margin-bottom: 24px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.section-icon {
  font-size: 24px;
}

.section-title h3 {
  margin: 0;
  font-size: 18px;
  color: #1f2937;
  font-weight: 600;
}

.rule-text {
  margin: 0;
  color: #4b5563;
  line-height: 1.8;
  padding: 16px;
  background: #f9fafb;
  border-radius: 8px;
  border-left: 4px solid #10b981;
}

.custom-divider {
  margin: 24px 0;
}

.policy-categories {
  margin-top: 24px;
}

.category-card {
  padding: 20px;
  border-radius: 12px;
  border-left: 4px solid;
  background: white;
  margin-bottom: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.category-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.category-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.category-icon-wrapper {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.category-number {
  font-weight: 600;
  font-size: 14px;
}

.category-name {
  font-size: 18px;
  font-weight: 600;
}

.category-desc {
  margin: 0 0 16px;
  font-size: 14px;
  color: #6b7280;
  line-height: 1.6;
}

.category-items {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 16px;
}

.item-tag {
  background: #f3f4f6;
  border: none;
  color: #374151;
  transition: all 0.2s ease;
}

.item-tag:hover {
  background: #e5e7eb;
  transform: scale(1.05);
}

.category-tips {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 12px 16px;
  background: #fef3c7;
  border-radius: 8px;
  font-size: 13px;
  color: #92400e;
  border-left: 3px solid #f59e0b;
}

.category-tips .el-icon {
  font-size: 16px;
  color: #f59e0b;
  margin-top: 2px;
}

.policy-editor {
  max-height: 60vh;
  overflow-y: auto;
  padding-right: 10px;
}

.policy-item {
  margin-bottom: 20px;
}

.policy-item-card {
  border-radius: 10px;
  border: 1px solid #e5e7eb;
}

.policy-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #e5e7eb;
}

.item-number {
  font-weight: 600;
  color: #10b981;
  font-size: 14px;
}

.add-policy-btn {
  width: 100%;
  margin-top: 20px;
  padding: 12px;
  border-radius: 8px;
  border: 2px dashed #10b981;
  color: #10b981;
  transition: all 0.3s ease;
}

.add-policy-btn:hover {
  background: #f0fdf4;
  border-style: solid;
}

.region-form {
  padding: 20px 0;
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

.empty-text {
  font-size: 16px;
  color: #6b7280;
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
  .header-content {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .back-btn {
    align-self: flex-end;
  }
  
  .page-content .el-row {
    flex-direction: column;
  }
  
  .page-content .el-col {
    width: 100%;
    margin-bottom: 20px;
  }
  
  .region-list-card,
  .policy-card {
    height: auto;
    min-height: 400px;
  }
  
  .header-actions {
    flex-wrap: wrap;
  }
  
  .category-card {
    margin-bottom: 16px;
  }
}
</style>