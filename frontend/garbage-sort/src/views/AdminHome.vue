<template>
  <div class="admin-home">
    <div class="header">
      <div class="header-left">
        <h2 class="page-title">社区管理员后台</h2>
        <span class="community-name" v-if="communityInfo">{{ communityInfo.communityName }}</span>
      </div>
      <div class="actions">
        <el-button @click="goToHome">返回前台首页</el-button>
        <el-button type="danger" plain @click="logout">退出登录</el-button>
      </div>
    </div>
    
    <el-tabs v-model="activeTab" type="card" class="admin-tabs">
      <!-- 数据看板 -->
      <el-tab-pane label="数据看板" name="dashboard">
        <div class="tab-content dashboard-content">
          <el-row :gutter="20">
            <el-col :span="8">
              <el-card class="stat-card">
                <div class="stat-value">{{ communityInfo ? communityInfo.communityStats?.[0]?.participationRate || 0 : 0 }}%</div>
                <div class="stat-label">参与率</div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card class="stat-card">
                <div class="stat-value">{{ communityInfo ? communityInfo.communityStats?.[0]?.wasteReduction || 0 : 0 }} kg</div>
                <div class="stat-label">累计减量</div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card class="stat-card">
                <div class="stat-value">{{ communityInfo ? communityInfo.communityStats?.[0]?.carbonReduction || 0 : 0 }} kg</div>
                <div class="stat-label">累计减碳</div>
              </el-card>
            </el-col>
          </el-row>
          
          <div class="dashboard-actions">
            <h3>核心功能</h3>
            <el-row :gutter="20">
              <el-col :span="6">
                <el-button type="primary" class="action-btn" @click="activeTab = 'audit'">
                  <el-icon><Check /></el-icon> 审核投放
                </el-button>
              </el-col>
              <el-col :span="6">
                <el-button type="success" class="action-btn" @click="activeTab = 'announcement'">
                  <el-icon><Bell /></el-icon> 发布公告
                </el-button>
              </el-col>
              <el-col :span="6">
                <el-button type="warning" class="action-btn" @click="activeTab = 'activity'">
                  <el-icon><Flag /></el-icon> 创建活动
                </el-button>
              </el-col>
              <el-col :span="6">
                <el-button type="info" class="action-btn" @click="activeTab = 'device'">
                  <el-icon><Monitor /></el-icon> 设备管理
                </el-button>
              </el-col>
            </el-row>

            <h3 style="margin-top: 20px;">其他管理</h3>
            <el-row :gutter="20">
              <el-col :span="6">
                <el-button color="#626aef" class="action-btn" @click="goToUpcycleAdmin">
                  <el-icon><Tickets /></el-icon> 再生工坊审核
                </el-button>
              </el-col>
              <el-col :span="6">
                <el-button color="#F56C6C" class="action-btn" @click="goToAppointmentAdmin">
                  <el-icon><Calendar /></el-icon> 预约管理
                </el-button>
              </el-col>
              <el-col :span="6">
                <el-button color="#38BDF8" class="action-btn" @click="goToGovDashboard">
                  <el-icon><DataAnalysis /></el-icon> 城市驾驶舱
                </el-button>
              </el-col>
              <el-col :span="6">
                <el-button color="#409EFF" class="action-btn" @click="goToCommunity">
                  <el-icon><TrendCharts /></el-icon> 环保统计
                </el-button>
              </el-col>
            </el-row>
          </div>
        </div>
      </el-tab-pane>

      <!-- 审核工作台 -->
      <el-tab-pane label="审核管理" name="audit">
        <div class="tab-content">
          <div class="toolbar">
            <el-button type="primary" @click="loadPendingRecords" :loading="loading">刷新列表</el-button>
          </div>
          
          <el-table :data="pendingRecords" stripe style="width: 100%" v-loading="loading">
            <el-table-column prop="createTime" label="提交时间" width="180">
              <template #default="scope">
                {{ formatDateTime(scope.row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="userId" label="用户ID" width="120" />
            <el-table-column prop="garbageName" label="物品名称" />
            <el-table-column prop="category" label="分类" width="120">
              <template #default="scope">
                <el-tag :type="getCategoryType(scope.row.category)">{{ scope.row.category }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="凭证" width="120">
              <template #default="scope">
                <el-image 
                  v-if="scope.row.imageUrl" 
                  :src="scope.row.imageUrl" 
                  :preview-src-list="[scope.row.imageUrl]"
                  style="width: 50px; height: 50px"
                >
                  <template #error>
                    <div class="image-slot">无图</div>
                  </template>
                </el-image>
                <span v-else>无</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="280">
              <template #default="scope">
                <el-button type="success" size="small" @click="auditRecord(scope.row, true)">通过</el-button>
                <el-button type="warning" size="small" @click="openAuditDialog(scope.row)">修正</el-button>
                <el-button type="danger" size="small" @click="openRejectDialog(scope.row)">拒绝</el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <el-pagination
            background
            layout="prev, pager, next"
            :total="totalPending"
            :page-size="pageSize"
            @current-change="handlePendingPageChange"
            style="margin-top: 20px; text-align: center;"
          />
        </div>
      </el-tab-pane>
      
      <!-- 运营管理 -->
      <el-tab-pane label="运营管理" name="operation">
        <el-tabs tab-position="top" style="min-height: 500px;">
          <el-tab-pane label="公告管理">
            <div class="tab-content">
              <div class="toolbar">
                <el-button type="primary" @click="showAnnouncementDialog = true">发布公告</el-button>
              </div>
              
              <el-table :data="announcements" stripe style="width: 100%">
                <el-table-column prop="title" label="标题" />
                <el-table-column prop="publishTime" label="发布时间" width="180">
                  <template #default="scope">
                    {{ formatDateTime(scope.row.publishTime) }}
                  </template>
                </el-table-column>
                <el-table-column prop="isTop" label="置顶" width="100">
                  <template #default="scope">
                    <el-tag v-if="scope.row.isTop" type="danger">置顶</el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="内容摘要">
                  <template #default="scope">
                    {{ scope.row.content.substring(0, 50) }}...
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </el-tab-pane>

          <el-tab-pane label="活动管理">
            <div class="tab-content">
              <div class="toolbar">
                <el-button type="primary" @click="showActivityDialog = true">发布活动</el-button>
              </div>
              
              <el-table :data="activities" stripe style="width: 100%">
                <el-table-column prop="title" label="活动名称" />
                <el-table-column prop="startTime" label="开始时间" width="180">
                  <template #default="scope">
                    {{ formatDateTime(scope.row.startTime) }}
                  </template>
                </el-table-column>
                <el-table-column prop="location" label="地点" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getActivityStatusType(scope.row.status)">
                      {{ getActivityStatusText(scope.row.status) }}
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </el-tab-pane>

          <el-tab-pane label="积分商品">
            <div class="tab-content">
              <div class="toolbar">
                <el-button type="primary" @click="openProductDialog()">新增商品</el-button>
              </div>
              <el-table :data="products" stripe style="width: 100%">
                <el-table-column label="图片" width="100">
                  <template #default="scope">
                    <el-image :src="scope.row.imageUrl" style="width: 50px; height: 50px" fit="cover">
                      <template #error><div class="image-slot"><el-icon><Picture /></el-icon></div></template>
                    </el-image>
                  </template>
                </el-table-column>
                <el-table-column prop="name" label="商品名称" />
                <el-table-column prop="price" label="价格(环保币)" width="120" />
                <el-table-column prop="carbonReduction" label="减碳量(kg)" width="120" />
                <el-table-column label="操作" width="180">
                  <template #default="scope">
                    <el-button type="primary" size="small" @click="openProductDialog(scope.row)">编辑</el-button>
                    <el-button type="danger" size="small" @click="deleteProduct(scope.row)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </el-tab-pane>
        </el-tabs>
      </el-tab-pane>

      <!-- 设备管理 -->
      <el-tab-pane label="设备管理" name="device">
        <div class="tab-content">
          <div class="toolbar">
            <el-button type="primary" @click="openDeviceDialog()">新增设备</el-button>
          </div>
          <el-table :data="devices" stripe style="width: 100%">
            <el-table-column prop="pointName" label="点位名称" />
            <el-table-column prop="address" label="地址" />
            <el-table-column prop="operatingHours" label="运营时间" />
            <el-table-column label="操作" width="180">
              <template #default="scope">
                <el-button type="primary" size="small" @click="openDeviceDialog(scope.row)">编辑</el-button>
                <el-button type="danger" size="small" @click="deleteDevice(scope.row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>
    </el-tabs>
    
    <!-- 修正审核弹窗 -->
    <el-dialog title="修正并审核" v-model="auditDialogVisible" width="500px">
      <el-form :model="auditForm" label-width="80px">
        <el-form-item label="物品名称">
          <el-input v-model="auditForm.garbageName"></el-input>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="auditForm.category" placeholder="请选择分类">
            <el-option label="可回收物" value="可回收物"></el-option>
            <el-option label="有害垃圾" value="有害垃圾"></el-option>
            <el-option label="厨余垃圾" value="厨余垃圾"></el-option>
            <el-option label="其他垃圾" value="其他垃圾"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="auditDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmAuditFix">确认修正并通过</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 商品弹窗 -->
    <el-dialog :title="currentProductId ? '编辑商品' : '新增商品'" v-model="showProductDialog" width="500px">
      <el-form :model="productForm" label-width="100px">
        <el-form-item label="商品名称">
          <el-input v-model="productForm.name"></el-input>
        </el-form-item>
        <el-form-item label="描述">
          <el-input type="textarea" v-model="productForm.description"></el-input>
        </el-form-item>
        <el-form-item label="价格(积分)">
          <el-input-number v-model="productForm.price" :min="0"></el-input-number>
        </el-form-item>
        <el-form-item label="减碳量(kg)">
          <el-input-number v-model="productForm.carbonReduction" :min="0" :precision="2"></el-input-number>
        </el-form-item>
        <el-form-item label="图片URL">
          <el-input v-model="productForm.imageUrl"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showProductDialog = false">取消</el-button>
          <el-button type="primary" @click="submitProduct">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 设备弹窗 -->
    <el-dialog :title="currentDeviceId ? '编辑设备' : '新增设备'" v-model="showDeviceDialog" width="500px">
      <el-form :model="deviceForm" label-width="100px">
        <el-form-item label="点位名称">
          <el-input v-model="deviceForm.pointName"></el-input>
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="deviceForm.address"></el-input>
        </el-form-item>
        <el-form-item label="运营时间">
          <el-input v-model="deviceForm.operatingHours" placeholder="例如: 08:00-20:00"></el-input>
        </el-form-item>
        <el-form-item label="经度">
          <el-input-number v-model="deviceForm.longitude" :precision="6"></el-input-number>
        </el-form-item>
        <el-form-item label="纬度">
          <el-input-number v-model="deviceForm.latitude" :precision="6"></el-input-number>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showDeviceDialog = false">取消</el-button>
          <el-button type="primary" @click="submitDevice">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 拒绝理由弹窗 -->
    <el-dialog title="拒绝理由" v-model="rejectDialogVisible" width="400px">
      <el-input
        type="textarea"
        v-model="rejectReason"
        placeholder="请输入拒绝理由"
        :rows="3"
      ></el-input>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="rejectDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmReject">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 发布公告弹窗 -->
    <el-dialog title="发布公告" v-model="showAnnouncementDialog" width="500px">
      <el-form :model="announcementForm" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="announcementForm.title"></el-input>
        </el-form-item>
        <el-form-item label="内容">
          <el-input type="textarea" v-model="announcementForm.content" :rows="5"></el-input>
        </el-form-item>
        <el-form-item label="置顶">
          <el-switch v-model="announcementForm.isTop"></el-switch>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showAnnouncementDialog = false">取消</el-button>
          <el-button type="primary" @click="submitAnnouncement">发布</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 发布活动弹窗 -->
    <el-dialog title="发布活动" v-model="showActivityDialog" width="600px">
      <el-form :model="activityForm" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="activityForm.title"></el-input>
        </el-form-item>
        <el-form-item label="时间">
          <el-date-picker
            v-model="activityForm.timeRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
          ></el-date-picker>
        </el-form-item>
        <el-form-item label="地点">
          <el-input v-model="activityForm.location"></el-input>
        </el-form-item>
        <el-form-item label="详情">
          <el-input type="textarea" v-model="activityForm.description" :rows="4"></el-input>
        </el-form-item>
        <el-form-item label="人数限制">
          <el-input-number v-model="activityForm.maxParticipants" :min="0"></el-input-number>
          <span class="tip">0表示不限</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showActivityDialog = false">取消</el-button>
          <el-button type="primary" @click="submitActivity">发布</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { communityAdminAPI, communityAPI, userAPI } from '@/api/garbage'
import { ElMessage } from 'element-plus'
import { Check, Bell, Flag, Tickets, Monitor, Calendar, DataAnalysis, TrendCharts } from '@element-plus/icons-vue'

export default {
  name: 'AdminHome',
  components: { Check, Bell, Flag, Tickets, Monitor, Calendar, DataAnalysis, TrendCharts },
  data() {
    return {
      activeTab: 'dashboard', // 默认显示数据看板
      loading: false,
      communityInfo: null,
      
      // 审核相关
      pendingRecords: [],
      totalPending: 0,
      pageSize: 10,
      rejectDialogVisible: false,
      rejectReason: '',
      currentRejectRecord: null,
      auditDialogVisible: false, // 修正弹窗
      currentAuditRecord: null,
      auditForm: {
        category: '',
        garbageName: ''
      },
      
      // 公告相关
      announcements: [],
      showAnnouncementDialog: false,
      announcementForm: {
        title: '',
        content: '',
        isTop: false
      },
      
      // 活动相关
      activities: [],
      showActivityDialog: false,
      activityForm: {
        title: '',
        timeRange: [],
        location: '',
        description: '',
        maxParticipants: 0
      },

      // 商品管理
      products: [],
      showProductDialog: false,
      productForm: {
        name: '',
        description: '',
        price: 0,
        carbonReduction: 0,
        pointsRatio: 3,
        imageUrl: ''
      },
      currentProductId: null,

      // 设备管理
      devices: [],
      showDeviceDialog: false,
      deviceForm: {
        pointName: '',
        address: '',
        latitude: 0,
        longitude: 0,
        operatingHours: ''
      },
      currentDeviceId: null
    }
  },
  mounted() {
    this.loadCommunityInfo()
  },
  methods: {
    async loadCommunityInfo() {
      try {
        const res = await communityAPI.getMyCommunity()
        if (res.data && res.data.success) {
          this.communityInfo = res.data
          // 加载初始数据
          this.loadPendingRecords()
          this.loadAnnouncements()
          this.loadActivities()
          this.loadProducts()
          this.loadDevices()
        }
      } catch (error) {
        console.error('加载社区信息失败', error)
      }
    },
    
    // --- 审核相关 ---
    async loadPendingRecords(page = 0) {
      if (!this.communityInfo) return
      this.loading = true
      try {
        const res = await communityAdminAPI.getPendingRecords(this.communityInfo.id, page, this.pageSize)
        const data = res.data
        this.pendingRecords = data.content || []
        this.totalPending = data.totalElements || 0
      } catch (error) {
        ElMessage.error('加载待审核记录失败')
      } finally {
        this.loading = false
      }
    },
    
    async auditRecord(record, approved) {
      try {
        await communityAdminAPI.auditRecord(record.id, approved)
        ElMessage.success(approved ? '审核通过' : '已拒绝')
        this.loadPendingRecords()
      } catch (error) {
        ElMessage.error('操作失败')
      }
    },

    openAuditDialog(record) {
      this.currentAuditRecord = record
      this.auditForm.category = record.category
      this.auditForm.garbageName = record.garbageName
      this.auditDialogVisible = true
    },

    async confirmAuditFix() {
      try {
        await communityAdminAPI.auditRecord(
          this.currentAuditRecord.id, 
          true, 
          '', 
          this.auditForm.category, 
          this.auditForm.garbageName
        )
        ElMessage.success('修正并通过成功')
        this.auditDialogVisible = false
        this.loadPendingRecords()
      } catch (error) {
        ElMessage.error('操作失败')
      }
    },
    
    openRejectDialog(record) {
      this.currentRejectRecord = record
      this.rejectReason = ''
      this.rejectDialogVisible = true
    },
    
    async confirmReject() {
      if (!this.rejectReason.trim()) {
        ElMessage.warning('请输入拒绝理由')
        return
      }
      try {
        await communityAdminAPI.auditRecord(this.currentRejectRecord.id, false, this.rejectReason)
        ElMessage.success('已拒绝')
        this.rejectDialogVisible = false
        this.loadPendingRecords()
      } catch (error) {
        ElMessage.error('操作失败')
      }
    },
    
    handlePendingPageChange(page) {
      this.loadPendingRecords(page - 1)
    },
    
    // --- 公告相关 ---
    async loadAnnouncements() {
      if (!this.communityInfo) return
      try {
        const res = await communityAdminAPI.getAnnouncements(this.communityInfo.id)
        this.announcements = res.data.content || []
      } catch (error) {
        console.error(error)
      }
    },
    
    async submitAnnouncement() {
      if (!this.announcementForm.title || !this.announcementForm.content) {
        ElMessage.warning('请填写完整信息')
        return
      }
      try {
        await communityAdminAPI.createAnnouncement(
          this.communityInfo.id,
          this.announcementForm.title,
          this.announcementForm.content,
          this.announcementForm.isTop
        )
        ElMessage.success('发布成功')
        this.showAnnouncementDialog = false
        this.announcementForm = { title: '', content: '', isTop: false }
        this.loadAnnouncements()
      } catch (error) {
        ElMessage.error('发布失败')
      }
    },
    
    // --- 活动相关 ---
    async loadActivities() {
      if (!this.communityInfo) return
      try {
        const res = await communityAdminAPI.getActivities(this.communityInfo.id)
        this.activities = res.data.content || []
      } catch (error) {
        console.error(error)
      }
    },
    
    async submitActivity() {
      if (!this.activityForm.title || !this.activityForm.timeRange || this.activityForm.timeRange.length !== 2) {
        ElMessage.warning('请填写完整信息')
        return
      }
      try {
        const activity = {
          communityId: this.communityInfo.id,
          title: this.activityForm.title,
          description: this.activityForm.description,
          location: this.activityForm.location,
          startTime: this.activityForm.timeRange[0],
          endTime: this.activityForm.timeRange[1],
          maxParticipants: this.activityForm.maxParticipants
        }
        await communityAdminAPI.createActivity(activity)
        ElMessage.success('发布成功')
        this.showActivityDialog = false
        this.loadActivities()
      } catch (error) {
        ElMessage.error('发布失败')
      }
    },
    
    // --- 商品管理 ---
    async loadProducts() {
      try {
        const res = await communityAdminAPI.getProducts()
        this.products = res.data.content || []
      } catch (error) {
        console.error(error)
      }
    },
    
    openProductDialog(product = null) {
      if (product) {
        this.currentProductId = product.id
        this.productForm = { ...product }
      } else {
        this.currentProductId = null
        this.productForm = { name: '', description: '', price: 0, carbonReduction: 0, pointsRatio: 3, imageUrl: '' }
      }
      this.showProductDialog = true
    },
    
    async submitProduct() {
      try {
        if (this.currentProductId) {
          await communityAdminAPI.updateProduct(this.currentProductId, this.productForm)
          ElMessage.success('更新成功')
        } else {
          await communityAdminAPI.createProduct(this.productForm)
          ElMessage.success('创建成功')
        }
        this.showProductDialog = false
        this.loadProducts()
      } catch (error) {
        ElMessage.error('操作失败')
      }
    },
    
    async deleteProduct(product) {
      try {
        await communityAdminAPI.deleteProduct(product.id)
        ElMessage.success('删除成功')
        this.loadProducts()
      } catch (error) {
        ElMessage.error('删除失败')
      }
    },

    // --- 设备管理 ---
    async loadDevices() {
      if (!this.communityInfo) return
      try {
        const res = await communityAdminAPI.getDevices(this.communityInfo.id)
        this.devices = res.data || []
      } catch (error) {
        console.error(error)
      }
    },
    
    openDeviceDialog(device = null) {
      if (device) {
        this.currentDeviceId = device.id
        this.deviceForm = { ...device }
      } else {
        this.currentDeviceId = null
        this.deviceForm = { pointName: '', address: '', latitude: 0, longitude: 0, operatingHours: '' }
      }
      this.showDeviceDialog = true
    },
    
    async submitDevice() {
      try {
        const device = { ...this.deviceForm, communityId: this.communityInfo.id }
        if (this.currentDeviceId) {
          await communityAdminAPI.updateDevice(this.currentDeviceId, device)
          ElMessage.success('更新成功')
        } else {
          await communityAdminAPI.createDevice(device)
          ElMessage.success('创建成功')
        }
        this.showDeviceDialog = false
        this.loadDevices()
      } catch (error) {
        ElMessage.error('操作失败')
      }
    },
    
    async deleteDevice(device) {
      try {
        await communityAdminAPI.deleteDevice(device.id)
        ElMessage.success('删除成功')
        this.loadDevices()
      } catch (error) {
        ElMessage.error('删除失败')
      }
    },

    // --- 辅助方法 ---
    formatDateTime(dt) {
      if (!dt) return ''
      return new Date(dt).toLocaleString()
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
    
    getActivityStatusText(status) {
      const map = { 0: '报名中', 1: '进行中', 2: '已结束' }
      return map[status] || '未知'
    },
    
    getActivityStatusType(status) {
      const map = { 0: 'success', 1: 'warning', 2: 'info' }
      return map[status] || ''
    },
    
    goToHome() {
      this.$router.push('/')
    },
    
    goToUpcycleAdmin() {
      this.$router.push('/admin/upcycle')
    },

    goToAppointmentAdmin() {
      this.$router.push('/admin/appointments')
    },

    goToGovDashboard() {
      this.$router.push('/gov-dashboard')
    },

    goToCommunity() {
      this.$router.push('/community')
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
.admin-home {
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
  align-items: baseline;
  gap: 15px;
}

.page-title {
  margin: 0;
  color: #303133;
}

.community-name {
  color: #909399;
  font-size: 14px;
}

.admin-tabs {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05);
}

.tab-content {
  min-height: 400px;
}

.toolbar {
  margin-bottom: 15px;
}

.tip {
  margin-left: 10px;
  color: #909399;
  font-size: 12px;
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
}

.stat-card {
  text-align: center;
  padding: 20px 0;
  margin-bottom: 20px;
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

.dashboard-actions {
  margin-top: 30px;
}

.action-btn {
  width: 100%;
  height: 80px;
  font-size: 16px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
}
</style>
