<template>
  <div class="super-admin">
    <div class="header">
      <div class="header-left">
        <h2 class="page-title">系统管理后台</h2>
        <el-tag type="danger">超级管理员</el-tag>
      </div>
      <div class="actions">
        <el-button @click="goToHome">返回首页</el-button>
        <el-button type="danger" plain @click="logout">退出登录</el-button>
      </div>
    </div>
    
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-value">{{ globalStats.totalCommunities || 0 }}</div>
          <div class="stat-label">入驻社区</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-value">{{ globalStats.totalUsers || 0 }}</div>
          <div class="stat-label">注册用户</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-value">{{ globalStats.totalRecords || 0 }}</div>
          <div class="stat-label">投放记录</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-value">{{ globalStats.totalCarbonReduction || 0 }} kg</div>
          <div class="stat-label">累计减碳</div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-card class="main-card">
      <el-tabs v-model="activeTab">
        <!-- 社区管理 Tab -->
        <el-tab-pane label="社区管理" name="community">
          <div class="tab-toolbar">
            <el-button type="primary" @click="showCommunityDialog = true">新增社区</el-button>
          </div>
          
          <el-table :data="communities" stripe style="width: 100%" v-loading="loading">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="communityName" label="社区名称" />
            <el-table-column prop="address" label="地址" />
            <el-table-column prop="contactInfo" label="联系电话" />
            <el-table-column prop="createdAt" label="入驻时间" width="180">
              <template #default="scope">
                {{ formatDateTime(scope.row.createdAt) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="220">
              <template #default="scope">
                <el-button type="primary" link @click="editCommunity(scope.row)">编辑</el-button>
                <el-button type="success" link @click="openAssignAdminDialog(scope.row)">分配管理员</el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <el-pagination
            background
            layout="prev, pager, next"
            :total="totalCommunities"
            :page-size="pageSize"
            @current-change="handlePageChange"
            style="margin-top: 20px; text-align: center;"
          />
        </el-tab-pane>

        <!-- 全局统计 Tab -->
        <el-tab-pane label="全局统计" name="stats">
          <div class="charts-container">
            <h3>社区环保排名 (横向对比)</h3>
            <el-table :data="communityRankings" stripe style="width: 100%; margin-bottom: 30px;">
              <el-table-column type="index" label="排名" width="80" />
              <el-table-column prop="communityName" label="社区名称" />
              <el-table-column prop="participationRate" label="参与率">
                 <template #default="scope">{{ scope.row.participationRate || 0 }}%</template>
              </el-table-column>
              <el-table-column prop="wasteReduction" label="减量(kg)" />
              <el-table-column prop="carbonReduction" label="减碳(kg)" />
            </el-table>

            <h3>区域热力概览 (模拟)</h3>
            <div class="heatmap-placeholder">
              <div v-for="(count, region) in regionStats" :key="region" class="region-box">
                <div class="region-name">{{ region }}</div>
                <div class="region-value">{{ count }} 个社区</div>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <!-- 基础配置 Tab -->
        <el-tab-pane label="基础配置" name="config">
          <el-tabs tab-position="left">
            <el-tab-pane label="垃圾分类标准">
              <div class="tab-toolbar">
                <el-button type="primary" @click="openStandardDialog()">新增标准</el-button>
              </div>
              <el-table :data="garbageStandards" stripe style="width: 100%">
                <el-table-column prop="name" label="物品名称" />
                <el-table-column prop="category" label="分类" width="120">
                  <template #default="scope">
                    <el-tag :type="getCategoryType(scope.row.category)">{{ scope.row.category }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="unit" label="单位" width="80" />
                <el-table-column prop="carbonReductionCoefficient" label="减碳系数" width="100" />
                <el-table-column prop="processingMethod" label="处理方式" />
                <el-table-column label="操作" width="150">
                  <template #default="scope">
                    <el-button type="text" @click="openStandardDialog(scope.row)">编辑</el-button>
                    <el-button type="text" style="color: #F56C6C" @click="deleteStandard(scope.row)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
              <el-pagination
                layout="prev, pager, next"
                :total="totalStandards"
                @current-change="loadStandards"
              />
            </el-tab-pane>

            <el-tab-pane label="AI模型配置">
              <el-form label-width="120px" style="max-width: 500px; margin-top: 20px;">
                <el-form-item label="识别置信度阈值">
                  <el-slider v-model="aiConfig.threshold" :min="0" :max="1" :step="0.01" show-input />
                  <div class="tip">低于此阈值的识别结果将被标记为"不确定"</div>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="saveAiConfig">保存配置</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </el-tab-pane>
      </el-tabs>
    </el-card>
    
    <!-- 新增/编辑社区弹窗 -->
    <el-dialog :title="formTitle" v-model="showCommunityDialog" width="500px">
      <el-form :model="communityForm" label-width="80px">
        <el-form-item label="社区名称">
          <el-input v-model="communityForm.communityName"></el-input>
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="communityForm.address"></el-input>
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="communityForm.contactInfo"></el-input>
        </el-form-item>
        <el-form-item label="区域ID">
          <el-input-number v-model="communityForm.regionId" :min="1"></el-input-number>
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
    <el-dialog title="分配社区管理员" v-model="showAssignAdminDialog" width="500px">
      <el-form :model="adminForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="adminForm.username"></el-input>
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="adminForm.password" type="password" show-password></el-input>
        </el-form-item>
        <el-form-item label="手机号">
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

    <!-- 垃圾标准弹窗 -->
    <el-dialog :title="standardForm.id ? '编辑标准' : '新增标准'" v-model="showStandardDialog" width="600px">
      <el-form :model="standardForm" label-width="100px">
        <el-form-item label="物品名称">
          <el-input v-model="standardForm.name"></el-input>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="standardForm.category">
            <el-option label="可回收物" value="可回收物" />
            <el-option label="有害垃圾" value="有害垃圾" />
            <el-option label="厨余垃圾" value="厨余垃圾" />
            <el-option label="其他垃圾" value="其他垃圾" />
          </el-select>
        </el-form-item>
        <el-form-item label="单位">
          <el-input v-model="standardForm.unit" placeholder="如: kg, 个"></el-input>
        </el-form-item>
        <el-form-item label="减碳系数">
          <el-input-number v-model="standardForm.carbonReductionCoefficient" :precision="2" :step="0.1" />
        </el-form-item>
        <el-form-item label="处理方式">
          <el-input type="textarea" v-model="standardForm.processingMethod"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showStandardDialog = false">取消</el-button>
          <el-button type="primary" @click="submitStandard">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { superAdminAPI, userAPI, communityAPI, systemAPI } from '@/api/garbage'
import { ElMessage } from 'element-plus'

export default {
  name: 'SuperAdminHome',
  data() {
    return {
      activeTab: 'community',
      globalStats: {},
      communities: [],
      loading: false,
      totalCommunities: 0,
      pageSize: 10,
      
      showCommunityDialog: false,
      communityForm: {
        id: null,
        communityName: '',
        address: '',
        contactInfo: '',
        regionId: 1
      },

      // 管理员分配
      showAssignAdminDialog: false,
      currentAssignCommunityId: null,
      adminForm: {
        username: '',
        password: '',
        phone: ''
      },

      // 全局统计
      communityRankings: [],
      regionStats: { '朝阳区': 12, '海淀区': 8, '西城区': 5, '东城区': 6 }, // 模拟数据

      // 垃圾分类标准
      garbageStandards: [],
      totalStandards: 0,
      showStandardDialog: false,
      standardForm: {
        id: null,
        name: '',
        category: '',
        unit: '',
        carbonReductionCoefficient: 0,
        processingMethod: ''
      },

      // AI配置
      aiConfig: {
        threshold: 0.8
      }
    }
  },
  computed: {
    formTitle() {
      return this.communityForm.id ? '编辑社区' : '新增社区'
    }
  },
  mounted() {
    this.loadStats()
    this.loadCommunities()
    this.loadRankings()
    this.loadStandards()
    this.loadAiConfig()
  },
  methods: {
    async loadStats() {
      try {
        const res = await superAdminAPI.getGlobalStats()
        this.globalStats = res.data || {}
      } catch (error) {
        console.error('加载统计失败', error)
      }
    },
    
    async loadCommunities(page = 0) {
      this.loading = true
      try {
        const res = await superAdminAPI.getCommunities(page, this.pageSize)
        this.communities = res.data.content || []
        this.totalCommunities = res.data.totalElements || 0
      } catch (error) {
        ElMessage.error('加载社区列表失败')
      } finally {
        this.loading = false
      }
    },
    
    handlePageChange(page) {
      this.loadCommunities(page - 1)
    },
    
    editCommunity(row) {
      this.communityForm = { ...row }
      this.showCommunityDialog = true
    },
    
    async submitCommunity() {
      if (!this.communityForm.communityName) {
        ElMessage.warning('请输入社区名称')
        return
      }
      try {
        await superAdminAPI.saveCommunity(this.communityForm)
        ElMessage.success('保存成功')
        this.showCommunityDialog = false
        this.communityForm = { id: null, communityName: '', address: '', contactInfo: '', regionId: 1 }
        this.loadCommunities()
        this.loadStats() // 刷新统计
      } catch (error) {
        ElMessage.error('保存失败')
      }
    },

    // --- 管理员分配 ---
    openAssignAdminDialog(row) {
      this.currentAssignCommunityId = row.id
      this.adminForm = { username: '', password: '', phone: '' }
      this.showAssignAdminDialog = true
    },

    async submitAssignAdmin() {
      if (!this.adminForm.username || !this.adminForm.password) {
        ElMessage.warning('请填写完整信息')
        return
      }
      try {
        await superAdminAPI.assignCommunityAdmin(
          this.currentAssignCommunityId, 
          this.adminForm.username, 
          this.adminForm.password, 
          this.adminForm.phone
        )
        ElMessage.success('分配成功')
        this.showAssignAdminDialog = false
      } catch (error) {
        ElMessage.error(error.response?.data?.message || '分配失败')
      }
    },

    // --- 全局统计 ---
    async loadRankings() {
      try {
        // 使用现有API获取排名
        const res = await communityAPI.getCommunityRanking(null) // null for all-time
        this.communityRankings = res.data || []
      } catch (error) {
        console.error(error)
      }
    },

    // --- 垃圾分类标准 ---
    async loadStandards(page = 1) {
      try {
        const res = await superAdminAPI.getGarbageStandards(page - 1, 10)
        this.garbageStandards = res.data.content || []
        this.totalStandards = res.data.totalElements || 0
      } catch (error) {
        console.error(error)
      }
    },

    openStandardDialog(row = null) {
      if (row) {
        this.standardForm = { ...row }
      } else {
        this.standardForm = { id: null, name: '', category: '', unit: '', carbonReductionCoefficient: 0, processingMethod: '' }
      }
      this.showStandardDialog = true
    },

    async submitStandard() {
      try {
        await superAdminAPI.saveGarbageStandard(this.standardForm)
        ElMessage.success('保存成功')
        this.showStandardDialog = false
        this.loadStandards()
      } catch (error) {
        ElMessage.error('保存失败')
      }
    },

    async deleteStandard(row) {
      try {
        await superAdminAPI.deleteGarbageStandard(row.id)
        ElMessage.success('删除成功')
        this.loadStandards()
      } catch (error) {
        ElMessage.error('删除失败')
      }
    },

    // --- AI配置 ---
    async loadAiConfig() {
      try {
        const res = await systemAPI.getConfig()
        if (res.data) {
          // 假设后端返回结构包含 threshold
          this.aiConfig.threshold = res.data.confidenceThreshold || 0.8
        }
      } catch (error) {
        console.error(error)
      }
    },

    async saveAiConfig() {
      try {
        await systemAPI.updateThreshold(this.aiConfig.threshold)
        ElMessage.success('配置已保存')
      } catch (error) {
        ElMessage.error('保存失败')
      }
    },

    // --- 辅助 ---
    formatDateTime(dt) {
      if (!dt) return ''
      return new Date(dt).toLocaleDateString()
    },
    
    getCategoryType(category) {
      const map = {
        '可回收物': 'success',
        '有害垃圾': 'danger',
        '厨余垃圾': 'warning',
        '其他垃圾': 'info'
      }
      return map[category] || ''
    },

    goToHome() {
      this.$router.push('/')
    },
    
    logout() {
      userAPI.logout().then(() => {
        localStorage.removeItem('isLoggedIn')
        localStorage.removeItem('username')
        localStorage.removeItem('role')
        this.$router.push('/login')
      })
    }
  }
}
</script>

<style scoped>
.super-admin {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  background: white;
  padding: 15px 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
}

.page-title {
  margin: 0;
  color: #303133;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;
  padding: 20px 0;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 10px;
}

.stat-label {
  color: #909399;
  font-size: 14px;
}

.main-card {
  min-height: 500px;
}

.tab-toolbar {
  margin-bottom: 20px;
}

.charts-container {
  padding: 20px 0;
}

.heatmap-placeholder {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}

.region-box {
  width: 120px;
  height: 100px;
  background-color: #ecf5ff;
  border: 1px solid #d9ecff;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}

.region-name {
  font-weight: bold;
  color: #409EFF;
}

.region-value {
  color: #606266;
  font-size: 14px;
}

.tip {
  color: #909399;
  font-size: 12px;
  line-height: 1.5;
}
</style>
