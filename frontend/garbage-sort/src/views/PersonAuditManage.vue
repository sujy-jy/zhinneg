<template>
  <div class="person-audit-manage">
    <div class="page-header">
      <div class="header-content">
        <div class="header-decoration">
          <span class="leaf-icon">🌿</span>
          <span class="leaf-icon leaf-1">🍃</span>
        </div>
        <div class="header-text">
          <h2>人员审核和管理</h2>
          <p class="subtitle">管理社区住户信息，审核入住申请</p>
        </div>
      </div>

    </div>

    <el-card shadow="never" class="main-card">
      <el-tabs v-model="activeTab" class="custom-tabs" @tab-click="handleTabClick">
        <!-- 1. 新入住用户审核 -->
        <el-tab-pane label="入住审核" name="audit">
          <div class="filter-bar">
            <el-input v-model="auditKeyword" placeholder="搜索姓名/手机号" style="width: 200px" clearable @clear="fetchAuditList">
              <template #append><el-button @click="fetchAuditList"><el-icon><Search /></el-icon></el-button></template>
            </el-input>
            <el-button @click="fetchAuditList" :loading="loading">
              <el-icon><Refresh /></el-icon> 刷新
            </el-button>
          </div>
          
          <AuditTable 
            :data="pendingList" 
            :loading="loading" 
            @audit-pass="handlePass" 
            @audit-reject="handleReject"
            @batch-pass="handleBatchPass"
            @batch-reject="handleBatchReject"
          />
        </el-tab-pane>

        <!-- 2. 已入住用户管理 -->
        <el-tab-pane label="住户管理" name="manage">
          <div class="filter-bar">
            <el-input v-model="manageKeyword" placeholder="搜索姓名/手机号/房间" style="width: 200px" clearable @keyup.enter="fetchManageList">
            </el-input>
            <el-select v-model="manageStatus" placeholder="状态" clearable style="width: 120px; margin-left: 10px">
              <el-option label="已入住" :value="1" />
              <el-option label="已退房" :value="3" />
            </el-select>
            <el-button type="primary" @click="fetchManageList" style="margin-left: 10px">
              <el-icon><Search /></el-icon> 查询
            </el-button>
            <el-button type="success" @click="exportData">
              <el-icon><Download /></el-icon> 导出Excel
            </el-button>
          </div>

          <el-table :data="memberList" v-loading="loading" stripe style="width: 100%">
            <el-table-column prop="username" label="姓名" width="100" />
            <el-table-column prop="phoneNumber" label="手机号" width="120" />
            <el-table-column prop="roomInfo" label="房间信息" width="150" />
            <el-table-column prop="emergencyContact" label="紧急联系人" width="120" />
            <el-table-column prop="checkInDate" label="入住时间" width="180">
              <template #default="{row}">{{ formatDate(row.checkInDate) }}</template>
            </el-table-column>
            <el-table-column prop="tags" label="标签">
              <template #default="{row}">
                <el-tag v-for="tag in (row.tags ? row.tags.split(',') : [])" :key="tag" size="small" style="margin-right: 5px">{{ tag }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
               <template #default="{row}">
                 <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '已入住' : '已退房' }}</el-tag>
                 <el-tag v-if="row.isFrozen" type="danger" size="small">冻结</el-tag>
               </template>
            </el-table-column>
            <el-table-column label="操作" width="300" fixed="right">
              <template #default="{row}">
                <el-button size="small" @click="openEdit(row)">编辑</el-button>
                <el-button size="small" type="warning" plain @click="openChangeRoom(row)">换房</el-button>
                <el-button size="small" type="danger" plain @click="confirmCheckOut(row)">退住</el-button>
                <el-button size="small" :type="row.isFrozen ? 'success' : 'info'" plain @click="toggleFreeze(row)">
                  {{ row.isFrozen ? '解冻' : '冻结' }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-container">
            <el-pagination
              background
              layout="prev, pager, next"
              :total="pagination.total"
              :page-size="pagination.size"
              :current-page="pagination.page"
              @current-change="handlePageChange"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 组件与弹窗 -->
    <ResidentEditDrawer 
      v-model="editVisible" 
      :resident="currentResident" 
      :loading="loading"
      @save="handleSaveEdit"
    />

    <!-- 审核通过弹窗 -->
    <el-dialog v-model="passDialogVisible" title="审核通过" width="400px">
      <el-form :model="passForm">
        <el-form-item label="备注">
          <el-input v-model="passForm.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPass">确认通过</el-button>
      </template>
    </el-dialog>

    <!-- 驳回弹窗 -->
    <el-dialog v-model="rejectDialogVisible" title="审核驳回" width="400px">
      <el-form :model="rejectForm">
        <el-form-item label="驳回原因" required>
          <el-input v-model="rejectForm.remark" type="textarea" rows="3" placeholder="请输入驳回原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="submitReject">确认驳回</el-button>
      </template>
    </el-dialog>
    
    <!-- 换房弹窗 -->
    <el-dialog v-model="changeRoomVisible" title="办理换房" width="400px">
       <p>当前住户：{{ currentResident?.username }}</p>
       <p>当前房间：{{ currentResident?.roomInfo }}</p>
       <el-form>
         <el-form-item label="新房间" required>
           <el-select v-model="newRoomId" placeholder="选择新房间" filterable>
              <el-option v-for="room in availableRooms" :key="room.id" :label="`${room.building}-${room.unit}-${room.roomNumber}`" :value="room.id" />
           </el-select>
         </el-form-item>
       </el-form>
       <template #footer>
         <el-button @click="changeRoomVisible = false">取消</el-button>
         <el-button type="primary" @click="submitChangeRoom">确认换房</el-button>
       </template>
    </el-dialog>
  </div>
</template>

<script>
import { computed, ref, onMounted, reactive } from 'vue'
import { useStore } from 'vuex'
import { Search, Refresh, Download } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import AuditTable from '@/components/person/AuditTable.vue'
import ResidentEditDrawer from '@/components/person/ResidentEditDrawer.vue'
import * as XLSX from 'xlsx'

export default {
  name: 'PersonAuditManage',
  components: { AuditTable, ResidentEditDrawer, Search, Refresh, Download },
  setup() {
    const store = useStore()
    const router = useRouter()
    const activeTab = ref('audit')
    const communityId = localStorage.getItem('communityId')

    // State
    const pendingList = computed(() => store.state.personAudit.pendingList || [])
    const memberList = computed(() => store.state.personAudit.memberList || [])
    const loading = computed(() => store.state.personAudit.loading)
    const pagination = computed(() => store.state.personAudit.pagination)
    const availableRooms = computed(() => store.state.personAudit.rooms || [])

    // Filters
    const auditKeyword = ref('')
    const manageKeyword = ref('')
    const manageStatus = ref(1)

    // Dialogs
    const passDialogVisible = ref(false)
    const rejectDialogVisible = ref(false)
    const editVisible = ref(false)
    const changeRoomVisible = ref(false)
    
    const currentResident = ref(null)
    const passForm = reactive({ memberId: null, roomId: null, remark: '欢迎入住' })
    const rejectForm = reactive({ memberId: null, remark: '' })
    const newRoomId = ref(null)

    // Actions
    const fetchAuditList = () => {
      store.dispatch('personAudit/fetchPendingList', communityId)
    }

    const fetchManageList = () => {
      store.dispatch('personAudit/fetchMembers', { 
        communityId, 
        params: { keyword: manageKeyword.value, status: manageStatus.value }
      })
    }

    const fetchRooms = () => {
        store.dispatch('personAudit/fetchRooms', { communityId, status: 0 }) // 0=Empty
    }

    onMounted(() => {
      fetchAuditList()
      fetchManageList()
      fetchRooms()
    })

    const handleTabClick = (tab) => {
        if (tab.props.name === 'manage') {
            fetchManageList()
        } else {
            fetchAuditList()
        }
    }
    
    const handlePageChange = (page) => {
        store.commit('personAudit/SET_PAGE', page)
        fetchManageList()
    }

    // Audit Handlers
    const handlePass = (row) => {
      currentResident.value = row
      passForm.memberId = row.id
      passDialogVisible.value = true
    }

    const submitLimit = reactive({ count: 0, lastTime: 0 })

    const checkRateLimit = () => {
        const now = Date.now()
        if (now - submitLimit.lastTime > 60000) {
            submitLimit.count = 0
            submitLimit.lastTime = now
        }
        if (submitLimit.count >= 10) {
            ElMessage.warning('操作过于频繁，请稍后再试')
            return false
        }
        submitLimit.count++
        return true
    }

    const submitPass = async () => {
      if (!checkRateLimit()) return
      await store.dispatch('personAudit/auditMember', { data: { memberId: passForm.memberId, approved: true, remark: passForm.remark }, communityId })
      passDialogVisible.value = false
      fetchManageList() // Update manage list too
    }

    const handleReject = (row) => {
      rejectForm.memberId = row.id
      rejectForm.remark = ''
      rejectDialogVisible.value = true
    }
    
    const submitReject = async () => {
        if (!checkRateLimit()) return
        if (!rejectForm.remark) {
            ElMessage.warning('请填写驳回原因')
            return
        }
        await store.dispatch('personAudit/auditMember', {
            data: { memberId: rejectForm.memberId, approved: false, remark: rejectForm.remark },
            communityId
        })
        rejectDialogVisible.value = false
    }

    const handleBatchPass = async (rows) => {
        if (!checkRateLimit()) return
        ElMessageBox.confirm(`确定要批量通过 ${rows.length} 个申请吗？`, '提示', {
            type: 'warning'
        }).then(async () => {
            store.commit('personAudit/SET_LOADING', true)
            try {
                // 并行处理，但这可能会给后端造成压力，这里为了简单起见
                const promises = rows.map(row => store.dispatch('personAudit/auditMember', {
                    data: { memberId: row.id, approved: true, remark: '批量通过' }, // 批量通过不分配房间，需后续手动
                    communityId
                }))
                await Promise.all(promises)
                ElMessage.success('批量通过成功')
                fetchAuditList()
            } catch (e) {
                console.error(e)
            } finally {
                store.commit('personAudit/SET_LOADING', false)
            }
        })
    }

    const handleBatchReject = async (rows) => {
        if (!checkRateLimit()) return
        ElMessageBox.prompt('请输入驳回原因', '批量驳回', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
        }).then(async ({ value }) => {
            if (!value) {
                ElMessage.warning('请输入原因')
                return
            }
            store.commit('personAudit/SET_LOADING', true)
            try {
                const promises = rows.map(row => store.dispatch('personAudit/auditMember', {
                    data: { memberId: row.id, approved: false, remark: value },
                    communityId
                }))
                await Promise.all(promises)
                ElMessage.success('批量驳回成功')
                fetchAuditList()
            } catch (e) {
                console.error(e)
            } finally {
                store.commit('personAudit/SET_LOADING', false)
            }
        })
    }

    // Manage Handlers
    const openEdit = (row) => {
        currentResident.value = { ...row }
        editVisible.value = true
    }
    
    const handleSaveEdit = async (formData) => {
        await store.dispatch('personAudit/updateMember', {
            data: formData,
            communityId,
            params: { keyword: manageKeyword.value, status: manageStatus.value }
        })
        editVisible.value = false
    }
    
    const openChangeRoom = (row) => {
        currentResident.value = row
        newRoomId.value = null
        changeRoomVisible.value = true
        fetchRooms()
    }
    
    const submitChangeRoom = async () => {
        if (!newRoomId.value) return
        await store.dispatch('personAudit/changeRoom', {
            data: { memberId: currentResident.value.id, newRoomId: newRoomId.value },
            communityId,
            params: { keyword: manageKeyword.value, status: manageStatus.value }
        })
        changeRoomVisible.value = false
    }
    
    const confirmCheckOut = (row) => {
        ElMessageBox.confirm(`确定要为 ${row.username} 办理退住吗？`, '警告', {
            type: 'warning',
            confirmButtonText: '确定退住',
            cancelButtonText: '取消'
        }).then(async () => {
            await store.dispatch('personAudit/checkOut', {
                data: { memberId: row.id },
                communityId,
                params: { keyword: manageKeyword.value, status: manageStatus.value }
            })
        })
    }
    
    const toggleFreeze = (row) => {
        const action = row.isFrozen ? '解冻' : '冻结'
        ElMessageBox.confirm(`确定要${action}该用户吗？${action === '冻结' ? '冻结后无法使用门禁。' : ''}`, '提示', {
            type: 'warning'
        }).then(async () => {
            await store.dispatch('personAudit/freezeMember', {
                data: { memberId: row.id, freeze: !row.isFrozen },
                communityId,
                params: { keyword: manageKeyword.value, status: manageStatus.value }
            })
        })
    }
    
    const formatDate = (date) => {
        if (!date) return '-'
        return new Date(date).toLocaleDateString()
    }
    
    const exportData = () => {
        // Export memberList to Excel
        const data = memberList.value.map(m => ({
            '姓名': m.username,
            '手机号': m.phoneNumber,
            '房间': m.roomInfo,
            '入住时间': formatDate(m.checkInDate),
            '状态': m.status === 1 ? '已入住' : '已退房'
        }))
        const ws = XLSX.utils.json_to_sheet(data)
        const wb = XLSX.utils.book_new()
        XLSX.utils.book_append_sheet(wb, ws, "住户列表")
        XLSX.writeFile(wb, "住户列表.xlsx")
    }

    return {
      activeTab,
      pendingList,
      memberList,
      loading,
      pagination,
      availableRooms,
      auditKeyword,
      manageKeyword,
      manageStatus,
      passDialogVisible,
      rejectDialogVisible,
      editVisible,
      changeRoomVisible,
      currentResident,
      passForm,
      rejectForm,
      newRoomId,
      fetchAuditList,
      fetchManageList,
      handleTabClick,
      handlePageChange,
      handlePass,
      submitPass,
      handleReject,
      submitReject,
      handleBatchPass,
      handleBatchReject,
      openEdit,
      handleSaveEdit,
      openChangeRoom,
      submitChangeRoom,
      confirmCheckOut,
      toggleFreeze,
      formatDate,
      exportData
    }
  }
}
</script>

<style scoped>
.person-audit-manage {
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

.main-card {
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  min-height: 600px;
}

.filter-bar {
  display: flex;
  margin-bottom: 20px;
  gap: 10px;
  padding: 15px 0;
  border-bottom: 1px solid #e8f5e8;
}

.custom-tabs {
  .el-tabs__header {
    margin-bottom: 0;
    border-bottom: 1px solid #e8f5e8;
    .el-tabs__active-bar {
      background-color: #4caf50;
    }
    .el-tabs__item {
      color: #666;
      font-weight: 500;
      &.is-active {
        color: #4caf50;
        font-weight: 600;
      }
      &:hover {
        color: #388e3c;
      }
    }
  }
}

.el-table {
  border-radius: 8px;
  overflow: hidden;
  margin-top: 0;
  th {
    background: #f1f8e9 !important;
    color: #2e7d32 !important;
    font-weight: 600;
  }
  tr:hover {
    background: #f6fff8 !important;
  }
  .el-table__row.row-highlight {
    background: rgba(76, 175, 80, 0.1) !important;
  }
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
  padding: 15px 0;
  border-top: 1px solid #e8f5e8;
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
