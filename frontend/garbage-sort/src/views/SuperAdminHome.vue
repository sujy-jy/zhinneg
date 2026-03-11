<template>
  <el-container class="layout-container">
    <!-- 左侧侧边栏 -->
    <el-aside width="240px" class="aside-menu">
      <div class="logo-area">
        <div class="logo-icon">
          <el-icon :size="28" color="#fff"><Coordinate /></el-icon>
        </div>
        <h2 class="app-title">智能垃圾分类</h2>
      </div>
      
      <el-menu
        :default-active="activeTab"
        class="menu-vertical"
        background-color="#2E7D32"
        text-color="#E8F5E9"
        active-text-color="#FFFFFF"
        @select="handleMenuSelect"
      >
        <el-menu-item index="dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>工作台</span>
        </el-menu-item>
        <el-menu-item index="community">
          <el-icon><OfficeBuilding /></el-icon>
          <span>社区管理</span>
        </el-menu-item>
        <el-menu-item index="region-policy">
          <el-icon><MapLocation /></el-icon>
          <span>区域政策</span>
        </el-menu-item>
        <el-menu-item index="disposal-points">
          <el-icon><Location /></el-icon>
          <span>投放点管理</span>
        </el-menu-item>
        <el-menu-item index="stats">
          <el-icon><TrendCharts /></el-icon>
          <span>全局统计</span>
        </el-menu-item>
        <el-menu-item index="config">
          <el-icon><Tools /></el-icon>
          <span>基础配置</span>
        </el-menu-item>
      </el-menu>
      
      <div class="menu-footer">
        <div class="version-info">Ver 1.0.0</div>
      </div>
    </el-aside>

    <el-container class="main-container">
      <!-- 顶部导航栏 -->
      <el-header class="header-bar">
        <div class="header-left">
          <h2 class="page-title">{{ getPageTitle() }}</h2>
        </div>
        <div class="header-right">
          <div class="top-action-group">
            <el-button 
              v-if="activeTab === 'community'" 
              type="primary" 
              @click="openAddCommunityDialog" 
              :icon="Plus"
              class="add-btn-header"
            >新增社区</el-button>
            <el-tag type="success" effect="dark" round class="role-tag">
              <el-icon><StarFilled /></el-icon> <span>超级管理员</span>
            </el-tag>
          </div>
          <div class="user-action-group">
            <el-tooltip content="退出登录" placement="bottom">
              <el-button type="danger" circle plain class="logout-btn" @click="logout">
                <el-icon><SwitchButton /></el-icon>
              </el-button>
            </el-tooltip>
          </div>
        </div>
      </el-header>

      <!-- 主内容区域 -->
      <el-main class="main-content">
        <!-- 装饰背景 -->
        <div class="bg-decoration leaf-1"></div>
        <div class="bg-decoration leaf-2"></div>

        <!-- 1. 工作台 Dashboard -->
        <div v-if="activeTab === 'dashboard'" class="dashboard-view animate__animated animate__fadeIn">
          <!-- 数据概览卡片 -->
          <el-row :gutter="20" class="stats-row">
            <el-col :xs="24" :sm="12" :md="6">
              <div class="stat-card" @click="activeTab = 'community'">
                <div class="stat-icon community-icon">
                  <el-icon><OfficeBuilding /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ globalStats.occupiedCommunities || 0 }}</div>
                  <div class="stat-label">入驻社区 (已入住)</div>
                </div>
                <div class="stat-trend up">
                  <el-icon><ArrowUp /></el-icon> +3
                </div>
              </div>
            </el-col>
            <el-col :xs="24" :sm="12" :md="6">
              <div class="stat-card" @click="activeTab = 'stats'">
                <div class="stat-icon user-icon">
                  <el-icon><UserFilled /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ formatNumber(globalStats.registeredUsers) || 0 }}</div>
                  <div class="stat-label">注册用户 (居民)</div>
                </div>
                <div class="stat-trend up">
                  <el-icon><ArrowUp /></el-icon> +128
                </div>
              </div>
            </el-col>
            <el-col :xs="24" :sm="12" :md="6">
              <div class="stat-card" @click="activeTab = 'stats'">
                <div class="stat-icon record-icon">
                  <el-icon><DocumentChecked /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ formatNumber(globalStats.completedRecords) || 0 }}</div>
                  <div class="stat-label">投放记录 (已完成)</div>
                </div>
                <div class="stat-trend up">
                  <el-icon><ArrowUp /></el-icon> +2.5k
                </div>
              </div>
            </el-col>
            <el-col :xs="24" :sm="12" :md="6">
              <div class="stat-card" @click="activeTab = 'stats'">
                <div class="stat-icon carbon-icon">
                  <el-icon><Coordinate /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ globalStats.totalCarbonReduction || 0 }}</div>
                  <div class="stat-label">累计减碳 (kgCO₂)</div>
                </div>
                <div class="stat-trend up">
                  <el-icon><ArrowUp /></el-icon> +856
                </div>
              </div>
            </el-col>
          </el-row>

          <!-- 图表区域 -->
          <el-row :gutter="20" style="margin-top: 24px;">
            <el-col :span="16">
              <el-card class="chart-card" shadow="hover">
                <template #header>
                  <div class="card-header">
                    <span>📊 投放记录趋势</span>
                    <el-radio-group v-model="chartPeriod" size="small" fill="#2E7D32" @change="loadChartData">
                      <el-radio-button label="day">按日</el-radio-button>
                      <el-radio-button label="week">按周</el-radio-button>
                      <el-radio-button label="month">按月</el-radio-button>
                    </el-radio-group>
                  </div>
                </template>
                <div id="dashboard-chart" style="height: 300px;"></div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card class="welcome-card" shadow="hover" style="height: 100%">
                <div class="welcome-content">
                  <h3>🌿 欢迎回来，超级管理员</h3>
                  <p>今天是 {{ new Date().toLocaleDateString() }}，系统运行平稳。</p>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>

        <!-- 2. 社区管理 -->
        <div v-if="activeTab === 'community'" class="view-container animate__animated animate__fadeIn">
          <el-card class="main-card" shadow="never">
            <template #header>
              <div class="card-header-actions">
                <div class="left">
                </div>
                <div class="right">
                  <el-input
                    v-model="communitySearch"
                    placeholder="搜索社区名称/地址"
                    style="width: 300px"
                    clearable
                    :prefix-icon="Search"
                  />
                </div>
              </div>
            </template>
            
            <el-table :data="filteredCommunities" stripe style="width: 100%" v-loading="loading">
              <el-table-column type="index" label="序号" width="60" align="center" />
              <el-table-column prop="communityName" label="社区名称" min-width="150" sortable />
              <el-table-column prop="address" label="地址" min-width="200" show-overflow-tooltip />
              <el-table-column prop="managerName" label="负责人" width="100" />
              <el-table-column prop="managerPhone" label="联系电话" width="120" />
              <el-table-column prop="adminUsername" label="管理员账号" width="120">
                 <template #default="scope">
                    <el-tag v-if="scope.row.adminUsername" type="info" effect="plain">{{ scope.row.adminUsername }}</el-tag>
                    <span v-else style="color: #999; font-size: 12px;">未分配</span>
                 </template>
              </el-table-column>
              <el-table-column prop="adminPassword" label="明文密码" width="120">
                 <template #default="scope">
                    <span v-if="scope.row.adminPassword" style="font-family: monospace; color: #666;">{{ scope.row.adminPassword }}</span>
                    <span v-else style="color: #999; font-size: 12px;">-</span>
                 </template>
              </el-table-column>
              <el-table-column prop="maxHouseholds" label="最大户数" width="100" sortable />
              <el-table-column prop="status" label="状态" width="100">
                 <template #default="scope">
                    <el-tag :type="scope.row.status === '已入住' ? 'success' : 'info'">{{ scope.row.status }}</el-tag>
                 </template>
              </el-table-column>
              <el-table-column label="操作" width="100" fixed="right" align="center">
                <template #default="scope">
                  <el-button type="primary" link @click="editCommunity(scope.row)">
                    <el-icon><Edit /></el-icon> 编辑
                  </el-button>
                </template>
              </el-table-column>
            </el-table>

            <div class="pagination-wrapper">
              <el-pagination
                background
                layout="total, prev, pager, next"
                :total="totalCommunities"
                :page-size="pageSize"
                @current-change="handlePageChange"
              />
            </div>
          </el-card>
        </div>

        <!-- 3. 区域政策管理 -->
        <div v-if="activeTab === 'region-policy'" class="view-container animate__animated animate__fadeIn">
          <AdminRegionPolicy />
        </div>

        <!-- 4. 投放点管理 -->
        <div v-if="activeTab === 'disposal-points'" class="view-container animate__animated animate__fadeIn">
          <SuperAdminDisposalPoints />
        </div>

        <!-- 5. 全局统计 -->
        <div v-if="activeTab === 'stats'" class="view-container animate__animated animate__fadeIn">
             <el-empty description="更多统计功能开发中..." />
        </div>

        <!-- 4. 基础配置 -->
        <div v-if="activeTab === 'config'" class="view-container animate__animated animate__fadeIn">
          <el-card shadow="never" class="config-tabs-card">
             <el-tabs tab-position="left" style="height: 600px;">
                <el-tab-pane label="AI模型配置">
                   <div class="config-panel">
                      <h3>AI 识别参数配置</h3>
                      <el-form label-position="top" style="max-width: 500px; margin-top: 20px;">
                         <el-form-item label="识别置信度阈值">
                            <el-slider v-model="aiConfig.threshold" :min="0" :max="1" :step="0.01" show-input />
                         </el-form-item>
                         <el-form-item>
                            <el-button type="primary" @click="saveAiConfig">保存配置</el-button>
                         </el-form-item>
                      </el-form>
                   </div>
                </el-tab-pane>
             </el-tabs>
          </el-card>
        </div>

      </el-main>
    </el-container>

    <!-- 弹窗部分 -->
    <!-- 新增/编辑社区弹窗 -->
    <el-dialog :title="formTitle" v-model="showCommunityDialog" width="500px" destroy-on-close class="custom-dialog">
      <el-form :model="communityForm" label-width="100px">
        <el-form-item label="社区名称" required>
          <el-input v-model="communityForm.communityName" placeholder="请输入社区名称"></el-input>
        </el-form-item>
        <el-form-item label="详细地址" required>
          <el-input v-model="communityForm.address" placeholder="请输入详细地址"></el-input>
        </el-form-item>
        <el-form-item label="负责人" required>
          <el-input v-model="communityForm.managerName" placeholder="请输入负责人姓名"></el-input>
        </el-form-item>
        <el-form-item label="联系电话" required>
          <el-input v-model="communityForm.managerPhone" placeholder="请输入联系电话"></el-input>
        </el-form-item>
        <el-form-item label="最大户数" required>
          <el-input-number v-model="communityForm.maxHouseholds" :min="1"></el-input-number>
        </el-form-item>
        <el-form-item label="状态" required>
           <el-select v-model="communityForm.status">
              <el-option label="已入住" value="已入住" />
              <el-option label="建设中" value="建设中" />
              <el-option label="规划中" value="规划中" />
           </el-select>
        </el-form-item>
        <el-divider content-position="left">管理员账号配置</el-divider>
        <el-form-item label="管理员账号" required>
          <el-input v-model="communityForm.adminUsername" placeholder="请输入管理员用户名"></el-input>
        </el-form-item>
        <el-form-item label="管理员密码" required>
          <el-input v-model="communityForm.adminPassword" placeholder="请输入明文密码" show-password></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showCommunityDialog = false">取消</el-button>
          <el-button type="primary" @click="submitCommunity">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 分配管理员弹窗 -->
    <el-dialog title="分配社区管理员" v-model="showAssignAdminDialog" width="500px" destroy-on-close>
      <el-form :model="adminForm" label-width="80px">
        <el-form-item label="用户名" required>
          <el-input v-model="adminForm.username"></el-input>
        </el-form-item>
        <el-form-item label="密码" required>
          <el-input v-model="adminForm.password" type="password" show-password></el-input>
        </el-form-item>
        <el-form-item label="手机号" required>
          <el-input v-model="adminForm.phone"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showAssignAdminDialog = false">取消</el-button>
          <el-button type="primary" @click="submitAssignAdmin">确认分配</el-button>
        </span>
      </template>
    </el-dialog>

  </el-container>
</template>

<script>
import { ref, markRaw } from 'vue'
import { superAdminAPI, communityAPI, userAPI } from '@/api/garbage'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import {
  Setting, StarFilled, HomeFilled, SwitchButton, DataAnalysis,
  OfficeBuilding, UserFilled, DocumentChecked, Coordinate, TrendCharts,
  Tools, Plus, Search, Edit, User, ArrowUp, Location,
  Goods, Delete, Check, View, Timer, ArrowDown, MapLocation
} from '@element-plus/icons-vue'
import AdminRegionPolicy from '@/views/AdminRegionPolicy.vue'
import SuperAdminDisposalPoints from '@/views/SuperAdminDisposalPoints.vue'

export default {
  name: 'SuperAdminHome',
  components: {
    Setting, StarFilled, HomeFilled, SwitchButton, DataAnalysis,
    OfficeBuilding, UserFilled, DocumentChecked, Coordinate, TrendCharts,
    Tools, Plus, Search, Edit, User, ArrowUp, Location,
    Goods, Delete, Check, View, Timer, ArrowDown, MapLocation,
    AdminRegionPolicy, SuperAdminDisposalPoints
  },
  data() {
    return {
      // Icons
      Plus: markRaw(Plus),
      Search: markRaw(Search),
      User: markRaw(User),
      
      activeTab: 'dashboard',
      globalStats: {},
      communities: [], // This will be reactive
      loading: false,
      totalCommunities: 0,
      pageSize: 10,
      communitySearch: '',
      
      showCommunityDialog: false,
      communityForm: {
        id: null,
        communityName: '',
        address: '',
        managerName: '',
        managerPhone: '',
        maxHouseholds: 100,
        status: '已入住',
        contactInfo: '',
        adminUsername: '',
        adminPassword: ''
      },

      showAssignAdminDialog: false,
      currentAssignCommunityId: null,
      adminForm: { username: '', password: '', phone: '' },

      chartPeriod: 'day',
      chartInstance: null,

      aiConfig: { threshold: 0.8, maxResults: 5, autoModelSelection: true }
    }
  },
  computed: {
    formTitle() { return this.communityForm.id ? '编辑社区' : '新增社区' },
    filteredCommunities() {
      // 调试日志：检查计算属性是否被触发及数据源
      const list = Array.isArray(this.communities) ? this.communities : []
      console.log('[filteredCommunities] Current communities list:', list);
      
      const kw = (this.communitySearch || '').trim().toLowerCase()
      if (!kw) return list
      
      return list.filter(c => 
        (c.communityName && c.communityName.toLowerCase().includes(kw)) ||
        (c.address && c.address.toLowerCase().includes(kw))
      )
    }
  },
  mounted() {
    this.loadStats()
    this.loadCommunities()
    this.initChart()
    this.loadAiConfig()
  },
  watch: {
    activeTab(val) {
      if (val === 'dashboard') {
        this.$nextTick(() => {
          this.initChart()
        })
      } else if (val === 'community') {
        this.$nextTick(() => {
          this.loadCommunities()
        })
      }
    }
  },
  methods: {
    handleMenuSelect(index) { this.activeTab = index },
    getPageTitle() {
      const titles = { 'dashboard': '工作台', 'community': '社区管理', 'region-policy': '区域政策', 'disposal-points': '投放点管理', 'stats': '全局统计', 'config': '基础配置' }
      return titles[this.activeTab] || '系统管理'
    },
    formatNumber(num) { return num ? num.toLocaleString() : 0 },
    
    async loadStats() {
      try {
        const res = await superAdminAPI.getGlobalStats()
        this.globalStats = res.data || {}
      } catch (error) { console.error(error) }
    },
    
    async initChart() {
      const chartDom = document.getElementById('dashboard-chart')
      if (!chartDom) return
      this.chartInstance = echarts.init(chartDom)
      await this.loadChartData()
    },

    async loadChartData() {
      if (!this.chartInstance) return
      this.chartInstance.showLoading()
      try {
        const res = await superAdminAPI.getChartData(this.chartPeriod)
        const option = {
          tooltip: { trigger: 'axis' },
          xAxis: { type: 'category', data: res.data.dates },
          yAxis: { type: 'value' },
          series: [{ data: res.data.counts, type: 'line', smooth: true, itemStyle: { color: '#2E7D32' } }]
        }
        this.chartInstance.setOption(option)
      } catch (e) { console.error(e) }
      this.chartInstance.hideLoading()
    },

    async loadCommunities(page = 0) {
      this.loading = true
      try {
        console.log('[loadCommunities] Starting data fetch. Page:', page);
        
        // 并行尝试调用两个接口
        const trySuperAdminAPI = async () => {
           try {
              console.log('[loadCommunities] Attempting SUPER_ADMIN API...');
              const res = await superAdminAPI.getCommunities(page, this.pageSize)
              console.log('[loadCommunities] SUPER_ADMIN API Raw response:', res);
              
              if (res?.data && typeof res.data === 'object' && 'code' in res.data && res.data.code === 401) {
                throw new Error('Unauthorized')
              }
              
              // 检查分页数据结构
              const data = res.data || res
              const list = data.content || data.list || []
              const total = data.totalElements || data.total || list.length
              
              console.log('[loadCommunities] SUPER_ADMIN API success, count:', list.length, 'Total:', total);
              return { success: true, list, total }
           } catch (e) {
              console.warn('[loadCommunities] SUPER_ADMIN API failed:', e);
              return { success: false, error: e }
           }
        }

        const tryPublicAPI = async () => {
           try {
              console.log('[loadCommunities] Attempting Public API...');
              const res = await communityAPI.getAllCommunities()
              console.log('[loadCommunities] Public API Raw response:', res);
              
              // 兼容可能的返回结构
              let list = []
              const data = res.data || res
              if (Array.isArray(data)) list = data
              else if (data && Array.isArray(data.data)) list = data.data
              else if (data && Array.isArray(data.content)) list = data.content
              
              console.log('[loadCommunities] Public API success, count:', list.length);
              return { success: true, list, total: list.length }
           } catch (e) {
              console.warn('[loadCommunities] Public API failed:', e);
              return { success: false, error: e }
           }
        }

        // 优先尝试超级管理员接口
        let result = await trySuperAdminAPI()
        
        // 关键逻辑：如果结果失败，或者结果虽然成功但返回空数组，则降级
        if (!result.success || !result.list || result.list.length === 0) {
           console.log('[loadCommunities] Result empty or failed, trying Public API fallback...');
           const fallbackResult = await tryPublicAPI()
           if (fallbackResult.success && fallbackResult.list && fallbackResult.list.length > 0) {
             console.log('[loadCommunities] Using fallback data.');
             result = fallbackResult
             ElMessage.info('已自动切换至公开数据视图')
           }
        }

        if (result.success && result.list) {
           console.log('[loadCommunities] Final data update. Count:', result.list.length);
           // 确保触发 Vue 响应式更新
           this.communities = [] // 先置空触发一次响应
           this.$nextTick(() => {
              this.communities = [...result.list]
              this.totalCommunities = result.total
           })
        } else {
           throw new Error('All APIs failed or returned no data')
        }

      } catch (error) { 
        console.error('[loadCommunities] Fatal error:', error)
        ElMessage.error('加载社区列表失败，请检查网络或后端服务') 
      }
      finally { this.loading = false }
    },
    
    openAddCommunityDialog() {
       this.communityForm = { 
         id: null, 
         communityName: '', 
         address: '', 
         managerName: '', 
         managerPhone: '', 
         maxHouseholds: 100, 
         status: '已入住', 
         contactInfo: '',
         adminUsername: '',
         adminPassword: ''
       }
       this.showCommunityDialog = true
    },
    
    editCommunity(row) {
      this.communityForm = { ...row }
      this.showCommunityDialog = true
    },
    
    async submitCommunity() {
      if (!this.communityForm.communityName) return ElMessage.warning('请输入社区名称')
      const isUpdate = !!this.communityForm.id
      
      try {
        console.log('[submitCommunity] Sending data:', this.communityForm);
        // 同步联系信息
        this.communityForm.contactInfo = this.communityForm.managerPhone;
        
        const res = await superAdminAPI.saveCommunity(this.communityForm)
        console.log('[submitCommunity] Server response:', res);
        
        const savedCommunity = res.data || res;
        
        ElMessage.success(isUpdate ? '修改成功' : '新增成功')
        this.showCommunityDialog = false
        
        // 仅在新增且后端返回了密码时显示提示框
        if (!isUpdate && savedCommunity && savedCommunity.adminPassword) {
            ElMessageBox.alert(
                `社区已创建。<br/>管理员账号: <strong>${savedCommunity.adminUsername}</strong><br/>初始密码: <strong>${savedCommunity.adminPassword}</strong>`, 
                '管理员账号已生成', 
                { 
                  dangerouslyUseHTMLString: true,
                  confirmButtonText: '复制并关闭',
                  callback: () => {
                     if (navigator.clipboard && navigator.clipboard.writeText) {
                        navigator.clipboard.writeText(`账号: ${savedCommunity.adminUsername}\n密码: ${savedCommunity.adminPassword}`)
                           .then(() => ElMessage.success('已复制到剪贴板'))
                           .catch(err => console.warn('Clipboard write failed:', err))
                     } else {
                        console.warn('Clipboard API not available');
                     }
                  }
                }
            )
        }
        
        // 延迟刷新列表，避免并发冲突
        setTimeout(() => {
          this.loadCommunities()
          this.loadStats()
        }, 300)
        
      } catch (error) { 
        console.error('[submitCommunity] Error:', error)
        const errorMsg = error.response?.data?.message || error.message || '操作失败'
        ElMessage.error(errorMsg) 
      }
    },

    openAssignAdminDialog(row) {
      this.currentAssignCommunityId = row.id
      this.adminForm = { username: '', password: '', phone: '' }
      this.showAssignAdminDialog = true
    },

    async submitAssignAdmin() {
      try {
        await superAdminAPI.assignAdmin({ ...this.adminForm, communityId: this.currentAssignCommunityId })
        ElMessage.success('分配成功')
        this.showAssignAdminDialog = false
      } catch (error) { ElMessage.error(error.response?.data?.message || '分配失败') }
    },

    async loadAiConfig() {
      try {
        const res = await superAdminAPI.getGlobalStats() // Placeholder
      } catch (error) {}
    },
    async saveAiConfig() {},
    
    handlePageChange(page) { this.loadCommunities(page - 1) },
    
    logout() {
      userAPI.logout().then(() => {
        localStorage.clear()
        this.$router.push('/login')
      })
    }
  }
}
</script>

<style scoped>
.header-right { display: flex; align-items: center; gap: 20px; }
.top-action-group { display: flex; align-items: center; gap: 12px; }
.user-action-group { display: flex; align-items: center; padding-left: 20px; border-left: 1px solid #f0f0f0; }
.add-btn-header { box-shadow: 0 2px 6px rgba(64,158,255,0.3); transition: all 0.3s; }
.add-btn-header:hover { transform: translateY(-1px); box-shadow: 0 4px 12px rgba(64,158,255,0.4); }
.logout-btn { transition: all 0.3s; }
.logout-btn:hover { transform: rotate(90deg); }
.role-tag { display: flex; align-items: center; gap: 6px; padding: 0 16px; height: 34px; border: none; background: linear-gradient(135deg, #2E7D32 0%, #43A047 100%); color: white; font-weight: 500; box-shadow: 0 2px 8px rgba(46,125,50,0.2); }
.layout-container { height: 100vh; background-color: #F1F8E9; }
.aside-menu { background-color: #2E7D32; color: white; display: flex; flex-direction: column; }
.logo-area { height: 64px; display: flex; align-items: center; justify-content: center; gap: 12px; background-color: #1B5E20; }
.logo-icon { width: 36px; height: 36px; background: rgba(255,255,255,0.2); border-radius: 8px; display: flex; align-items: center; justify-content: center; }
.app-title { font-size: 18px; margin: 0; font-weight: 600; }
.menu-vertical { border-right: none; flex: 1; }
.main-container { display: flex; flex-direction: column; height: 100vh; overflow: hidden; }
.header-bar { background-color: white; height: 64px; display: flex; align-items: center; justify-content: space-between; padding: 0 24px; box-shadow: 0 1px 4px rgba(0,0,0,0.05); }
.main-content { padding: 24px; position: relative; overflow-y: auto; }
.stat-card { background: white; border-radius: 12px; padding: 24px; display: flex; align-items: center; gap: 20px; cursor: pointer; transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1); box-shadow: 0 4px 12px rgba(0,0,0,0.03); border: 1px solid #f0f0f0; position: relative; overflow: hidden; }
.stat-card:hover { transform: translateY(-6px); box-shadow: 0 12px 24px rgba(0,0,0,0.08); border-color: #2E7D32; }
.stat-card::after { content: ''; position: absolute; top: 0; right: 0; width: 60px; height: 60px; background: linear-gradient(135deg, transparent 50%, rgba(46,125,50,0.03) 50%); border-radius: 0 0 0 100%; }
.stat-icon { width: 56px; height: 56px; border-radius: 16px; display: flex; align-items: center; justify-content: center; font-size: 28px; transition: all 0.3s; }
.stat-card:hover .stat-icon { transform: scale(1.1); }
.community-icon { background: #E8F5E9; color: #2E7D32; }
.user-icon { background: #E3F2FD; color: #1976D2; }
.record-icon { background: #FFF3E0; color: #F57C00; }
.carbon-icon { background: #F3E5F5; color: #7B1FA2; }
.stat-info { flex: 1; }
.stat-value { font-size: 24px; font-weight: bold; color: #333; }
.stat-label { font-size: 14px; color: #666; margin-top: 4px; }
.stat-trend { font-size: 13px; display: flex; align-items: center; gap: 2px; font-weight: 600; padding: 4px 8px; border-radius: 20px; background: rgba(244, 67, 54, 0.05); }
.stat-trend.up { color: #F44336; }
.welcome-card { background: linear-gradient(135deg, #A5D6A7 0%, #66BB6A 100%); color: white; border: none; }
.welcome-content h3 { margin: 0 0 10px 0; }
.quick-actions { margin-top: 20px; display: flex; gap: 10px; }
.el-dropdown-link { cursor: pointer; color: #409EFF; }
</style>
