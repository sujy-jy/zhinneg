<template>
  <div class="admin-home">
    <!-- 装饰性元素 -->
    <div class="decoration-element leaf" style="top: 10%; left: 5%;"></div>
    <div class="decoration-element leaf" style="top: 20%; right: 10%;"></div>
    <div class="decoration-element recycle" style="bottom: 10%; left: 15%;"></div>
    <div class="decoration-element leaf" style="bottom: 20%; right: 5%;"></div>
    
    <!-- 顶部栏 -->
    <div class="top-bar">
      <div class="header-left">
        <div class="logo">
          <el-icon :size="28" color="#4CAF50"><OfficeBuilding /></el-icon>
        </div>
        <div class="title-section">
          <h2 class="page-title">社区管理员后台</h2>
          <span class="community-name" v-if="communityInfo">
            <el-icon><Location /></el-icon>
            {{ communityInfo.communityName }}
          </span>
        </div>
      </div>
      <div class="actions">
        <el-tooltip content="返回前台首页" placement="bottom">
          <el-button type="primary" circle @click="goToHome">
            <el-icon><HomeFilled /></el-icon>
          </el-button>
        </el-tooltip>
        <el-tooltip content="退出登录" placement="bottom">
          <el-button type="danger" plain circle @click="logout">
            <el-icon><SwitchButton /></el-icon>
          </el-button>
        </el-tooltip>
      </div>
    </div>

    <!-- 数据概览区 -->
    <div class="section stats-section">
      <h2 class="section-title">
        <el-icon><DataAnalysis /></el-icon>
        数据概览
      </h2>
      <el-row :gutter="20">
        <el-col :xs="24" :sm="8" :md="8">
          <el-card class="stat-card stat-participation" @click="activeTab = 'dashboard'">
            <div class="stat-icon">
              <el-icon :size="32" color="#409EFF"><UserFilled /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ communityInfo ? communityInfo.communityStats?.[0]?.participationRate || 0 : 0 }}%</div>
              <div class="stat-label">居民参与率</div>
            </div>
            <div class="stat-trend up">
              <el-icon><ArrowUp /></el-icon>
              <span>+5.2%</span>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="8" :md="8">
          <el-card class="stat-card stat-reduction" @click="activeTab = 'dashboard'">
            <div class="stat-icon">
              <el-icon :size="32" color="#67C23A"><DeleteFilled /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ communityInfo ? communityInfo.communityStats?.[0]?.wasteReduction || 0 : 0 }}</div>
              <div class="stat-label">累计减量 (kg)</div>
            </div>
            <div class="stat-trend up">
              <el-icon><ArrowUp /></el-icon>
              <span>+12.8%</span>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="8" :md="8">
          <el-card class="stat-card stat-carbon" @click="activeTab = 'dashboard'">
            <div class="stat-icon">
              <el-icon :size="32" color="#E6A23C"><Coordinate /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ communityInfo ? communityInfo.communityStats?.[0]?.carbonReduction || 0 : 0 }}</div>
              <div class="stat-label">累计减碳 (kg)</div>
            </div>
            <div class="stat-trend up">
              <el-icon><ArrowUp /></el-icon>
              <span>+8.5%</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 快捷操作区 -->
    <div class="section quick-actions-section">
      <h2 class="section-title">
        <el-icon><Grid /></el-icon>
        快捷操作
      </h2>
      <div class="quick-actions-grid">
        <div class="quick-action-item primary" @click="activeTab = 'audit'">
          <div class="action-icon">
            <el-icon :size="28"><Check /></el-icon>
            <div class="badge" v-if="totalPending > 0">{{ totalPending }}</div>
          </div>
          <div class="action-info">
            <h3>审核投放</h3>
            <p>待审核 {{ totalPending }} 条</p>
          </div>
        </div>
        
        <div class="quick-action-item success" @click="activeTab = 'operation'">
          <div class="action-icon">
            <el-icon :size="28"><Bell /></el-icon>
          </div>
          <div class="action-info">
            <h3>发布公告</h3>
            <p>已发布 {{ announcements.length }} 条</p>
          </div>
        </div>
        
        <div class="quick-action-item warning" @click="activeTab = 'operation'">
          <div class="action-icon">
            <el-icon :size="28"><Flag /></el-icon>
          </div>
          <div class="action-info">
            <h3>创建活动</h3>
            <p>进行中 {{ activeActivitiesCount }} 个</p>
          </div>
        </div>
        
        <div class="quick-action-item info" @click="activeTab = 'device'">
          <div class="action-icon">
            <el-icon :size="28"><Monitor /></el-icon>
          </div>
          <div class="action-info">
            <h3>设备管理</h3>
            <p>共 {{ devices.length }} 个点位</p>
          </div>
        </div>
        
        <div class="quick-action-item purple" @click="goToUpcycleAdmin">
          <div class="action-icon">
            <el-icon :size="28"><Tickets /></el-icon>
          </div>
          <div class="action-info">
            <h3>再生工坊</h3>
            <p>作品审核管理</p>
          </div>
        </div>
        
        <div class="quick-action-item danger" @click="goToAppointmentAdmin">
          <div class="action-icon">
            <el-icon :size="28"><Calendar /></el-icon>
          </div>
          <div class="action-info">
            <h3>预约管理</h3>
            <p>上门回收预约</p>
          </div>
        </div>
        
        <div class="quick-action-item cyan" @click="goToGovDashboard">
          <div class="action-icon">
            <el-icon :size="28"><DataAnalysis /></el-icon>
          </div>
          <div class="action-info">
            <h3>城市驾驶舱</h3>
            <p>数据可视化大屏</p>
          </div>
        </div>
        
        <div class="quick-action-item teal" @click="goToCommunity">
          <div class="action-icon">
            <el-icon :size="28"><TrendCharts /></el-icon>
          </div>
          <div class="action-info">
            <h3>环保统计</h3>
            <p>社区环保数据</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 管理功能区 -->
    <div class="section management-section">
      <el-tabs v-model="activeTab" type="border-card" class="admin-tabs">
        <!-- 数据看板 -->
        <el-tab-pane label="📊 数据看板" name="dashboard">
          <div class="tab-content dashboard-content">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-card class="chart-card">
                  <template #header>
                    <div class="card-header">
                      <span>近7天投放趋势</span>
                      <el-tag type="success">实时</el-tag>
                    </div>
                  </template>
                  <div class="chart-placeholder">
                    <div class="mock-chart">
                      <div class="bar" style="height: 60%"></div>
                      <div class="bar" style="height: 80%"></div>
                      <div class="bar" style="height: 45%"></div>
                      <div class="bar" style="height: 90%"></div>
                      <div class="bar" style="height: 70%"></div>
                      <div class="bar" style="height: 85%"></div>
                      <div class="bar active" style="height: 75%"></div>
                    </div>
                    <div class="chart-labels">
                      <span>周一</span>
                      <span>周二</span>
                      <span>周三</span>
                      <span>周四</span>
                      <span>周五</span>
                      <span>周六</span>
                      <span>周日</span>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="12">
                <el-card class="chart-card">
                  <template #header>
                    <div class="card-header">
                      <span>垃圾分类占比</span>
                      <el-tag type="primary">本周</el-tag>
                    </div>
                  </template>
                  <div class="category-distribution">
                    <div class="category-item">
                      <div class="category-color recyclable"></div>
                      <span class="category-name">可回收物</span>
                      <el-progress :percentage="35" :color="'#67C23A'" :stroke-width="8"></el-progress>
                      <span class="category-value">35%</span>
                    </div>
                    <div class="category-item">
                      <div class="category-color hazardous"></div>
                      <span class="category-name">有害垃圾</span>
                      <el-progress :percentage="10" :color="'#F56C6C'" :stroke-width="8"></el-progress>
                      <span class="category-value">10%</span>
                    </div>
                    <div class="category-item">
                      <div class="category-color kitchen"></div>
                      <span class="category-name">厨余垃圾</span>
                      <el-progress :percentage="40" :color="'#E6A23C'" :stroke-width="8"></el-progress>
                      <span class="category-value">40%</span>
                    </div>
                    <div class="category-item">
                      <div class="category-color other"></div>
                      <span class="category-name">其他垃圾</span>
                      <el-progress :percentage="15" :color="'#909399'" :stroke-width="8"></el-progress>
                      <span class="category-value">15%</span>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
            
            <!-- 最近动态 -->
            <el-card class="recent-activity" style="margin-top: 20px;">
              <template #header>
                <div class="card-header">
                  <span>最近动态</span>
                  <el-button type="primary" link @click="refreshData">
                    <el-icon><Refresh /></el-icon>
                    刷新
                  </el-button>
                </div>
              </template>
              <el-timeline>
                <el-timeline-item
                  v-for="(activity, index) in recentActivities"
                  :key="index"
                  :type="activity.type"
                  :icon="activity.icon"
                  :timestamp="activity.time"
                >
                  {{ activity.content }}
                </el-timeline-item>
              </el-timeline>
            </el-card>
          </div>
        </el-tab-pane>

        <!-- 审核工作台 -->
        <el-tab-pane label="✅ 审核管理" name="audit">
          <div class="tab-content">
            <div class="toolbar">
              <el-button type="primary" @click="loadPendingRecords" :loading="loading" :icon="Refresh">
                刷新列表
              </el-button>
              <el-tag type="warning" v-if="totalPending > 0" effect="dark">
                待审核: {{ totalPending }} 条
              </el-tag>
            </div>
            
            <el-table :data="pendingRecords" stripe style="width: 100%" v-loading="loading" class="data-table">
              <el-table-column prop="createTime" label="提交时间" width="180">
                <template #default="scope">
                  <el-icon><Clock /></el-icon>
                  {{ formatDateTime(scope.row.createTime) }}
                </template>
              </el-table-column>
              <el-table-column prop="userId" label="用户ID" width="120" />
              <el-table-column prop="garbageName" label="物品名称">
                <template #default="scope">
                  <el-tag size="small" effect="plain">{{ scope.row.garbageName }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="category" label="分类" width="120">
                <template #default="scope">
                  <el-tag :type="getCategoryType(scope.row.category)" effect="dark">
                    {{ scope.row.category }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="凭证" width="120">
                <template #default="scope">
                  <el-image 
                    v-if="scope.row.imageUrl" 
                    :src="scope.row.imageUrl" 
                    :preview-src-list="[scope.row.imageUrl]"
                    style="width: 50px; height: 50px; border-radius: 4px;"
                    fit="cover"
                  >
                    <template #error>
                      <div class="image-slot">
                        <el-icon><Picture /></el-icon>
                      </div>
                    </template>
                  </el-image>
                  <el-tag v-else type="info" size="small">无图片</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="280" fixed="right">
                <template #default="scope">
                  <el-button type="success" size="small" @click="auditRecord(scope.row, true)" :icon="Check">
                    通过
                  </el-button>
                  <el-button type="warning" size="small" @click="openAuditDialog(scope.row)" :icon="Edit">
                    修正
                  </el-button>
                  <el-button type="danger" size="small" @click="openRejectDialog(scope.row)" :icon="Close">
                    拒绝
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            
            <el-pagination
              background
              layout="total, prev, pager, next, jumper"
              :total="totalPending"
              :page-size="pageSize"
              @current-change="handlePendingPageChange"
              style="margin-top: 20px; justify-content: center;"
            />
          </div>
        </el-tab-pane>
        
        <!-- 运营管理 -->
        <el-tab-pane label="📢 运营管理" name="operation">
          <el-tabs tab-position="top" type="card" style="min-height: 500px;">
            <el-tab-pane label="公告管理">
              <div class="tab-content">
                <div class="toolbar">
                  <el-button type="primary" @click="showAnnouncementDialog = true" :icon="Plus">
                    发布公告
                  </el-button>
                </div>
                
                <el-table :data="announcements" stripe style="width: 100%" class="data-table">
                  <el-table-column prop="title" label="标题" min-width="200">
                    <template #default="scope">
                      <div class="announcement-title-cell">
                        <el-icon><Document /></el-icon>
                        <span>{{ scope.row.title }}</span>
                        <el-tag v-if="scope.row.isTop" type="danger" size="small" effect="dark">置顶</el-tag>
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column prop="publishTime" label="发布时间" width="180">
                    <template #default="scope">
                      <el-icon><Clock /></el-icon>
                      {{ formatDateTime(scope.row.publishTime) }}
                    </template>
                  </el-table-column>
                  <el-table-column label="内容摘要" min-width="250">
                    <template #default="scope">
                      <el-text line-clamp="1">{{ scope.row.content }}</el-text>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="150" fixed="right">
                    <template #default="scope">
                      <el-button type="primary" link @click="viewAnnouncement(scope.row)">查看</el-button>
                      <el-button type="danger" link @click="deleteAnnouncement(scope.row)">删除</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </el-tab-pane>

            <el-tab-pane label="活动管理">
              <div class="tab-content">
                <div class="toolbar">
                  <el-button type="primary" @click="showActivityDialog = true" :icon="Plus">
                    发布活动
                  </el-button>
                </div>
                
                <el-table :data="activities" stripe style="width: 100%" class="data-table">
                  <el-table-column prop="title" label="活动名称" min-width="200">
                    <template #default="scope">
                      <div class="activity-title-cell">
                        <el-icon><Flag /></el-icon>
                        <span>{{ scope.row.title }}</span>
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column prop="startTime" label="开始时间" width="180">
                    <template #default="scope">
                      <el-icon><Clock /></el-icon>
                      {{ formatDateTime(scope.row.startTime) }}
                    </template>
                  </el-table-column>
                  <el-table-column prop="location" label="地点" min-width="150">
                    <template #default="scope">
                      <el-icon><Location /></el-icon>
                      {{ scope.row.location }}
                    </template>
                  </el-table-column>
                  <el-table-column prop="status" label="状态" width="100">
                    <template #default="scope">
                      <el-tag :type="getActivityStatusType(scope.row.status)" effect="dark">
                        {{ getActivityStatusText(scope.row.status) }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="150" fixed="right">
                    <template #default="scope">
                      <el-button type="primary" link @click="viewActivity(scope.row)">查看</el-button>
                      <el-button type="danger" link @click="deleteActivity(scope.row)">删除</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </el-tab-pane>

            <el-tab-pane label="积分商品">
              <div class="tab-content">
                <div class="toolbar">
                  <el-button type="primary" @click="openProductDialog()" :icon="Plus">
                    新增商品
                  </el-button>
                </div>
                <el-table :data="products" stripe style="width: 100%" class="data-table">
                  <el-table-column label="图片" width="100">
                    <template #default="scope">
                      <el-image :src="scope.row.imageUrl" style="width: 50px; height: 50px; border-radius: 4px;" fit="cover">
                        <template #error>
                          <div class="image-slot">
                            <el-icon><Picture /></el-icon>
                          </div>
                        </template>
                      </el-image>
                    </template>
                  </el-table-column>
                  <el-table-column prop="name" label="商品名称" min-width="200">
                    <template #default="scope">
                      <el-icon><Goods /></el-icon>
                      {{ scope.row.name }}
                    </template>
                  </el-table-column>
                  <el-table-column prop="price" label="价格" width="120">
                    <template #default="scope">
                      <el-tag type="warning" effect="plain">
                        <el-icon><Coin /></el-icon>
                        {{ scope.row.price }} 环保币
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="carbonReduction" label="减碳量" width="120">
                    <template #default="scope">
                      <el-tag type="success" effect="plain">{{ scope.row.carbonReduction }} kg</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="180" fixed="right">
                    <template #default="scope">
                      <el-button type="primary" size="small" @click="openProductDialog(scope.row)" :icon="Edit">编辑</el-button>
                      <el-button type="danger" size="small" @click="deleteProduct(scope.row)" :icon="Delete">删除</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-tab-pane>

        <!-- 设备管理 -->
        <el-tab-pane label="🔧 设备管理" name="device">
          <div class="tab-content">
            <div class="toolbar">
              <el-button type="primary" @click="openDeviceDialog()" :icon="Plus">
                新增设备
              </el-button>
            </div>
            <el-row :gutter="20">
              <el-col :xs="24" :sm="12" :md="8" v-for="device in devices" :key="device.id">
                <el-card class="device-card" shadow="hover">
                  <div class="device-header">
                    <div class="device-icon">
                      <el-icon :size="24"><Monitor /></el-icon>
                    </div>
                    <div class="device-title">{{ device.pointName }}</div>
                    <el-dropdown @command="handleDeviceCommand($event, device)">
                      <el-button type="text">
                        <el-icon><More /></el-icon>
                      </el-button>
                      <template #dropdown>
                        <el-dropdown-menu>
                          <el-dropdown-item :command="'edit'">编辑</el-dropdown-item>
                          <el-dropdown-item :command="'delete'" divided style="color: #F56C6C">删除</el-dropdown-item>
                        </el-dropdown-menu>
                      </template>
                    </el-dropdown>
                  </div>
                  <div class="device-info">
                    <div class="info-item">
                      <el-icon><Location /></el-icon>
                      <span>{{ device.address }}</span>
                    </div>
                    <div class="info-item">
                      <el-icon><Clock /></el-icon>
                      <span>运营时间: {{ device.operatingHours || '08:00-20:00' }}</span>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
            <el-empty v-if="devices.length === 0" description="暂无设备数据" />
          </div>
        </el-tab-pane>

        <!-- 成员管理 -->
        <el-tab-pane label="👥 成员管理" name="member">
          <div class="tab-content">
            <el-tabs tab-position="top" type="card" v-model="memberTab">
              <!-- 待审核成员 -->
              <el-tab-pane name="pending">
                <template #label>
                  <span>
                    <el-icon><Bell /></el-icon>
                    待审核
                    <el-tag v-if="pendingMembers.length > 0" type="danger" size="small" effect="dark" style="margin-left: 5px;">
                      {{ pendingMembers.length }}
                    </el-tag>
                  </span>
                </template>
                <div class="toolbar">
                  <el-button type="primary" @click="loadPendingMembers" :icon="Refresh">
                    刷新列表
                  </el-button>
                </div>
                <el-table :data="pendingMembers" stripe style="width: 100%" v-loading="memberLoading" class="data-table">
                  <el-table-column type="index" label="序号" width="80" align="center" />
                  <el-table-column prop="username" label="用户名" min-width="150">
                    <template #default="scope">
                      <div class="member-name-cell">
                        <el-icon><User /></el-icon>
                        <span>{{ scope.row.username }}</span>
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column prop="phoneNumber" label="手机号" width="150">
                    <template #default="scope">
                      <el-icon><Phone /></el-icon>
                      {{ scope.row.phoneNumber || '未填写' }}
                    </template>
                  </el-table-column>
                  <el-table-column prop="applyTime" label="申请时间" width="180">
                    <template #default="scope">
                      <el-icon><Clock /></el-icon>
                      {{ formatDateTime(scope.row.applyTime) }}
                    </template>
                  </el-table-column>
                  <el-table-column prop="statusText" label="状态" width="100">
                    <template #default="scope">
                      <el-tag type="warning" effect="dark">{{ scope.row.statusText }}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="220" fixed="right">
                    <template #default="scope">
                      <el-button type="success" size="small" @click="auditMember(scope.row, true)" :icon="Check">
                        通过
                      </el-button>
                      <el-button type="danger" size="small" @click="openRejectMemberDialog(scope.row)" :icon="Close">
                        拒绝
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
                <el-empty v-if="pendingMembers.length === 0 && !memberLoading" description="暂无待审核成员" />
              </el-tab-pane>

              <!-- 所有成员 -->
              <el-tab-pane name="all">
                <template #label>
                  <span>
                    <el-icon><UserFilled /></el-icon>
                    所有成员
                  </span>
                </template>
                <div class="toolbar">
                  <el-button type="primary" @click="loadCommunityMembers" :icon="Refresh">
                    刷新列表
                  </el-button>
                  <el-input
                    v-model="memberSearch"
                    placeholder="搜索用户名或手机号"
                    style="width: 250px"
                    clearable
                    :prefix-icon="Search"
                    @input="filterMembers"
                  />
                </div>
                <el-table :data="filteredMembers" stripe style="width: 100%" v-loading="memberLoading" class="data-table">
                  <el-table-column type="index" label="序号" width="80" align="center" />
                  <el-table-column prop="username" label="用户名" min-width="150">
                    <template #default="scope">
                      <div class="member-name-cell">
                        <el-icon><User /></el-icon>
                        <span>{{ scope.row.username }}</span>
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column prop="phoneNumber" label="手机号" width="150">
                    <template #default="scope">
                      <el-icon><Phone /></el-icon>
                      {{ scope.row.phoneNumber || '未填写' }}
                    </template>
                  </el-table-column>
                  <el-table-column prop="applyTime" label="申请时间" width="180">
                    <template #default="scope">
                      <el-icon><Clock /></el-icon>
                      {{ formatDateTime(scope.row.applyTime) }}
                    </template>
                  </el-table-column>
                  <el-table-column prop="auditTime" label="审核时间" width="180">
                    <template #default="scope">
                      <el-icon><Timer /></el-icon>
                      {{ scope.row.auditTime ? formatDateTime(scope.row.auditTime) : '-' }}
                    </template>
                  </el-table-column>
                  <el-table-column prop="statusText" label="状态" width="100">
                    <template #default="scope">
                      <el-tag :type="getMemberStatusType(scope.row.status)" effect="dark">
                        {{ scope.row.statusText }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="150" fixed="right">
                    <template #default="scope">
                      <el-button 
                        v-if="scope.row.status === 1" 
                        type="danger" 
                        link 
                        @click="removeMember(scope.row)"
                        :icon="Delete"
                      >
                        移除
                      </el-button>
                      <el-tag v-else-if="scope.row.status === 2" type="info" size="small">已拒绝</el-tag>
                    </template>
                  </el-table-column>
                </el-table>
                <el-pagination
                  background
                  layout="total, prev, pager, next, jumper"
                  :total="totalMembers"
                  :page-size="memberPageSize"
                  @current-change="handleMemberPageChange"
                  style="margin-top: 20px; justify-content: center;"
                />
              </el-tab-pane>
            </el-tabs>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
    
    <!-- 修正审核弹窗 -->
    <el-dialog title="修正并审核" v-model="auditDialogVisible" width="500px" destroy-on-close>
      <el-form :model="auditForm" label-width="80px">
        <el-form-item label="物品名称">
          <el-input v-model="auditForm.garbageName" placeholder="请输入物品名称"></el-input>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="auditForm.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="可回收物" value="可回收物">
              <el-tag type="success">可回收物</el-tag>
            </el-option>
            <el-option label="有害垃圾" value="有害垃圾">
              <el-tag type="danger">有害垃圾</el-tag>
            </el-option>
            <el-option label="厨余垃圾" value="厨余垃圾">
              <el-tag type="warning">厨余垃圾</el-tag>
            </el-option>
            <el-option label="其他垃圾" value="其他垃圾">
              <el-tag type="info">其他垃圾</el-tag>
            </el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="auditDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmAuditFix" :icon="Check">确认修正并通过</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 商品弹窗 -->
    <el-dialog :title="currentProductId ? '编辑商品' : '新增商品'" v-model="showProductDialog" width="500px" destroy-on-close>
      <el-form :model="productForm" label-width="100px">
        <el-form-item label="商品名称">
          <el-input v-model="productForm.name" placeholder="请输入商品名称"></el-input>
        </el-form-item>
        <el-form-item label="描述">
          <el-input type="textarea" v-model="productForm.description" :rows="3" placeholder="请输入商品描述"></el-input>
        </el-form-item>
        <el-form-item label="价格(积分)">
          <el-input-number v-model="productForm.price" :min="0" style="width: 200px;"></el-input-number>
        </el-form-item>
        <el-form-item label="减碳量(kg)">
          <el-input-number v-model="productForm.carbonReduction" :min="0" :precision="2" style="width: 200px;"></el-input-number>
        </el-form-item>
        <el-form-item label="图片URL">
          <el-input v-model="productForm.imageUrl" placeholder="请输入图片URL"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showProductDialog = false">取消</el-button>
          <el-button type="primary" @click="submitProduct" :icon="Check">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 设备弹窗 -->
    <el-dialog :title="currentDeviceId ? '编辑设备' : '新增设备'" v-model="showDeviceDialog" width="500px" destroy-on-close>
      <el-form :model="deviceForm" label-width="100px">
        <el-form-item label="点位名称">
          <el-input v-model="deviceForm.pointName" placeholder="请输入点位名称"></el-input>
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="deviceForm.address" placeholder="请输入详细地址"></el-input>
        </el-form-item>
        <el-form-item label="运营时间">
          <el-input v-model="deviceForm.operatingHours" placeholder="例如: 08:00-20:00"></el-input>
        </el-form-item>
        <el-form-item label="经度">
          <el-input-number v-model="deviceForm.longitude" :precision="6" style="width: 200px;"></el-input-number>
        </el-form-item>
        <el-form-item label="纬度">
          <el-input-number v-model="deviceForm.latitude" :precision="6" style="width: 200px;"></el-input-number>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showDeviceDialog = false">取消</el-button>
          <el-button type="primary" @click="submitDevice" :icon="Check">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 拒绝理由弹窗 -->
    <el-dialog title="拒绝理由" v-model="rejectDialogVisible" width="400px" destroy-on-close>
      <el-input
        type="textarea"
        v-model="rejectReason"
        placeholder="请输入拒绝理由，将通知给用户"
        :rows="4"
      ></el-input>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="rejectDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmReject" :icon="Check">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 发布公告弹窗 -->
    <el-dialog title="发布公告" v-model="showAnnouncementDialog" width="500px" destroy-on-close>
      <el-form :model="announcementForm" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="announcementForm.title" placeholder="请输入公告标题"></el-input>
        </el-form-item>
        <el-form-item label="内容">
          <el-input type="textarea" v-model="announcementForm.content" :rows="5" placeholder="请输入公告内容"></el-input>
        </el-form-item>
        <el-form-item label="置顶">
          <el-switch v-model="announcementForm.isTop" active-text="置顶显示"></el-switch>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showAnnouncementDialog = false">取消</el-button>
          <el-button type="primary" @click="submitAnnouncement" :icon="Promotion">发布</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 发布活动弹窗 -->
    <el-dialog title="发布活动" v-model="showActivityDialog" width="600px" destroy-on-close>
      <el-form :model="activityForm" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="activityForm.title" placeholder="请输入活动名称"></el-input>
        </el-form-item>
        <el-form-item label="时间">
          <el-date-picker
            v-model="activityForm.timeRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            style="width: 100%"
          ></el-date-picker>
        </el-form-item>
        <el-form-item label="地点">
          <el-input v-model="activityForm.location" placeholder="请输入活动地点"></el-input>
        </el-form-item>
        <el-form-item label="详情">
          <el-input type="textarea" v-model="activityForm.description" :rows="4" placeholder="请输入活动详情"></el-input>
        </el-form-item>
        <el-form-item label="人数限制">
          <el-input-number v-model="activityForm.maxParticipants" :min="0" style="width: 150px;"></el-input-number>
          <span class="tip">0表示不限</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showActivityDialog = false">取消</el-button>
          <el-button type="primary" @click="submitActivity" :icon="Promotion">发布</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 查看公告弹窗 -->
    <el-dialog title="公告详情" v-model="showAnnouncementDetailDialog" width="600px">
      <div class="announcement-detail">
        <h3>{{ currentAnnouncement.title }}</h3>
        <div class="announcement-meta">
          <el-tag v-if="currentAnnouncement.isTop" type="danger" size="small">置顶</el-tag>
          <span>{{ formatDateTime(currentAnnouncement.publishTime) }}</span>
        </div>
        <div class="announcement-content">{{ currentAnnouncement.content }}</div>
      </div>
    </el-dialog>

    <!-- 查看活动弹窗 -->
    <el-dialog title="活动详情" v-model="showActivityDetailDialog" width="600px">
      <div class="activity-detail">
        <h3>{{ currentActivity.title }}</h3>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="状态">
            <el-tag :type="getActivityStatusType(currentActivity.status)">
              {{ getActivityStatusText(currentActivity.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ formatDateTime(currentActivity.startTime) }}</el-descriptions-item>
          <el-descriptions-item label="结束时间">{{ formatDateTime(currentActivity.endTime) }}</el-descriptions-item>
          <el-descriptions-item label="地点">{{ currentActivity.location }}</el-descriptions-item>
          <el-descriptions-item label="人数限制">{{ currentActivity.maxParticipants || '不限' }}</el-descriptions-item>
          <el-descriptions-item label="活动详情">{{ currentActivity.description }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>

    <!-- 拒绝成员弹窗 -->
    <el-dialog title="拒绝理由" v-model="rejectMemberDialogVisible" width="400px" destroy-on-close>
      <el-input
        type="textarea"
        v-model="rejectMemberReason"
        placeholder="请输入拒绝理由，将通知给用户"
        :rows="4"
      ></el-input>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="rejectMemberDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmRejectMember" :icon="Check">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { communityAdminAPI, communityAPI, userAPI } from '@/api/garbage'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Check, Bell, Flag, Tickets, Monitor, Calendar, DataAnalysis, TrendCharts,
  OfficeBuilding, Location, HomeFilled, SwitchButton, UserFilled, DeleteFilled,
  Coordinate, Grid, ArrowUp, Refresh, Clock, Picture, Plus, Edit, Close,
  Document, Goods, Coin, Delete, More, Promotion, User, Phone, Timer, Search
} from '@element-plus/icons-vue'

export default {
  name: 'AdminHome',
  components: {
    Check, Bell, Flag, Tickets, Monitor, Calendar, DataAnalysis, TrendCharts,
    OfficeBuilding, Location, HomeFilled, SwitchButton, UserFilled, DeleteFilled,
    Coordinate, Grid, ArrowUp, Refresh, Clock, Picture, Plus, Edit, Close,
    Document, Goods, Coin, Delete, More, Promotion, User, Phone, Timer, Search
  },
  setup() {
    return {
      Check, Bell, Flag, Tickets, Monitor, Calendar, DataAnalysis, TrendCharts,
      OfficeBuilding, Location, HomeFilled, SwitchButton, UserFilled, DeleteFilled,
      Coordinate, Grid, ArrowUp, Refresh, Clock, Picture, Plus, Edit, Close,
      Document, Goods, Coin, Delete, More, Promotion, User, Phone, Timer, Search
    }
  },
  data() {
    return {
      activeTab: 'dashboard',
      loading: false,
      communityInfo: null,
      
      // 审核相关
      pendingRecords: [],
      totalPending: 0,
      pageSize: 10,
      rejectDialogVisible: false,
      rejectReason: '',
      currentRejectRecord: null,
      auditDialogVisible: false,
      currentAuditRecord: null,
      auditForm: {
        category: '',
        garbageName: ''
      },
      
      // 公告相关
      announcements: [],
      showAnnouncementDialog: false,
      showAnnouncementDetailDialog: false,
      currentAnnouncement: {},
      announcementForm: {
        title: '',
        content: '',
        isTop: false
      },
      
      // 活动相关
      activities: [],
      showActivityDialog: false,
      showActivityDetailDialog: false,
      currentActivity: {},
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
      currentDeviceId: null,

      // 最近动态
      recentActivities: [
        { content: '有新的投放记录待审核', time: '10分钟前', type: 'warning', icon: 'Bell' },
        { content: '发布了新公告《垃圾分类宣传周活动通知》', time: '2小时前', type: 'primary', icon: 'Document' },
        { content: '社区参与率达到 85%，超过上周同期', time: '5小时前', type: 'success', icon: 'TrendCharts' },
        { content: '新增设备点位：东门回收站', time: '1天前', type: 'info', icon: 'Monitor' }
      ],

      // 成员管理
      memberTab: 'pending',
      memberLoading: false,
      pendingMembers: [],
      allMembers: [],
      filteredMembers: [],
      totalMembers: 0,
      memberPageSize: 10,
      memberSearch: '',
      rejectMemberDialogVisible: false,
      rejectMemberReason: '',
      currentRejectMember: null
    }
  },
  computed: {
    activeActivitiesCount() {
      return this.activities.filter(a => a.status === 0 || a.status === 1).length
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
          this.loadPendingMembers()
          this.loadCommunityMembers()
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
        this.pendingRecords = Array.isArray(data.content) ? data.content : []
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
        this.announcements = Array.isArray(res.data.content) ? res.data.content : []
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

    viewAnnouncement(row) {
      this.currentAnnouncement = row
      this.showAnnouncementDetailDialog = true
    },

    async deleteAnnouncement(row) {
      try {
        await ElMessageBox.confirm('确定要删除这条公告吗？', '删除确认', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        // 这里需要添加删除API调用
        ElMessage.success('删除成功')
        this.loadAnnouncements()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除失败')
        }
      }
    },
    
    // --- 活动相关 ---
    async loadActivities() {
      if (!this.communityInfo) return
      try {
        const res = await communityAdminAPI.getActivities(this.communityInfo.id)
        this.activities = Array.isArray(res.data.content) ? res.data.content : []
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

    viewActivity(row) {
      this.currentActivity = row
      this.showActivityDetailDialog = true
    },

    async deleteActivity(row) {
      try {
        await ElMessageBox.confirm('确定要删除这个活动吗？', '删除确认', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        // 这里需要添加删除API调用
        ElMessage.success('删除成功')
        this.loadActivities()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除失败')
        }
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
        await ElMessageBox.confirm('确定要删除这个商品吗？', '删除确认', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await communityAdminAPI.deleteProduct(product.id)
        ElMessage.success('删除成功')
        this.loadProducts()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除失败')
        }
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

    // --- 成员管理 ---
    async loadPendingMembers() {
      if (!this.communityInfo) return
      this.memberLoading = true
      try {
        const res = await communityAdminAPI.getPendingMembers(this.communityInfo.id)
        this.pendingMembers = res.data || []
      } catch (error) {
        ElMessage.error('加载待审核成员失败')
      } finally {
        this.memberLoading = false
      }
    },

    async loadCommunityMembers(page = 0) {
      if (!this.communityInfo) return
      this.memberLoading = true
      try {
        const res = await communityAdminAPI.getCommunityMembers(this.communityInfo.id, page, this.memberPageSize)
        this.allMembers = res.data.content || []
        this.filteredMembers = [...this.allMembers]
        this.totalMembers = res.data.totalElements || 0
      } catch (error) {
        ElMessage.error('加载成员列表失败')
      } finally {
        this.memberLoading = false
      }
    },

    filterMembers() {
      if (!this.memberSearch) {
        this.filteredMembers = [...this.allMembers]
        return
      }
      const search = this.memberSearch.toLowerCase()
      this.filteredMembers = this.allMembers.filter(m =>
        (m.username && m.username.toLowerCase().includes(search)) ||
        (m.phoneNumber && m.phoneNumber.includes(search))
      )
    },

    handleMemberPageChange(page) {
      this.loadCommunityMembers(page - 1)
    },

    async auditMember(member, approved) {
      try {
        await communityAdminAPI.auditMember(member.id, approved, approved ? '' : this.rejectMemberReason)
        ElMessage.success(approved ? '已通过' : '已拒绝')
        this.loadPendingMembers()
        this.loadCommunityMembers()
      } catch (error) {
        ElMessage.error('操作失败')
      }
    },

    openRejectMemberDialog(member) {
      this.currentRejectMember = member
      this.rejectMemberReason = ''
      this.rejectMemberDialogVisible = true
    },

    async confirmRejectMember() {
      if (!this.rejectMemberReason.trim()) {
        ElMessage.warning('请输入拒绝理由')
        return
      }
      await this.auditMember(this.currentRejectMember, false)
      this.rejectMemberDialogVisible = false
    },

    async removeMember(member) {
      try {
        await ElMessageBox.confirm(`确定要移除成员 "${member.username}" 吗？`, '移除确认', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await communityAdminAPI.removeMember(this.communityInfo.id, member.userId)
        ElMessage.success('移除成功')
        this.loadCommunityMembers()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('移除失败')
        }
      }
    },

    getMemberStatusType(status) {
      const map = { 0: 'warning', 1: 'success', 2: 'danger' }
      return map[status] || 'info'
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

    handleDeviceCommand(command, device) {
      if (command === 'edit') {
        this.openDeviceDialog(device)
      } else if (command === 'delete') {
        this.deleteDevice(device)
      }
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
        await ElMessageBox.confirm('确定要删除这个设备吗？', '删除确认', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await communityAdminAPI.deleteDevice(device.id)
        ElMessage.success('删除成功')
        this.loadDevices()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除失败')
        }
      }
    },

    // --- 辅助 ---
    refreshData() {
      this.loadCommunityInfo()
      ElMessage.success('数据已刷新')
    },
    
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
  background: linear-gradient(180deg, #E0F7FA 0%, #E8F5E9 100%);
  min-height: 100vh;
  position: relative;
  overflow-x: hidden;
}

/* 装饰性元素 */
.decoration-element {
  position: absolute;
  opacity: 0.05;
  z-index: 0;
  pointer-events: none;
  background-repeat: no-repeat;
  background-size: contain;
}

.decoration-element.leaf {
  width: 100px;
  height: 100px;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%234CAF50' d='M17,8C8,10 5.9,16.17 3.82,21.34L5.71,22L6.66,19.7C7.14,19.87 7.64,20 8,20C19,20 22,3 22,3C21,5 14,5.25 9,6.25C4,7.25 2,11.5 2,13.5C2,15.5 3.75,17.25 3.75,17.25C7,8 17,8 17,8Z'/%3E%3C/svg%3E");
}

.decoration-element.recycle {
  width: 80px;
  height: 80px;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%232196F3' d='M15.5,5.67L13.41,3.59L14.83,2.17L17.66,5L14.83,7.83L13.41,6.41L15.5,4.33C14.5,3.33 13.09,2.92 12,3.21L10.05,1.25L12,0.5C13.5,0 15.5,0.5 16.89,1.89C19.28,4.28 18.64,8.21 15.5,9.67L15.5,5.67M8.5,18.33L10.59,20.41L9.17,21.83L6.34,19L9.17,16.17L10.59,17.59L8.5,19.67C9.5,20.67 10.91,21.08 12,20.79L13.95,22.75L12,23.5C10.5,24 8.5,23.5 7.11,22.11C4.72,19.72 5.36,15.79 8.5,14.33L8.5,18.33M7.5,9.5A1,1 0 0,1 8.5,8.5A1,1 0 0,1 9.5,9.5A1,1 0 0,1 8.5,10.5A1,1 0 0,1 7.5,9.5M15.5,14.5A1,1 0 0,1 16.5,13.5A1,1 0 0,1 17.5,14.5A1,1 0 0,1 16.5,15.5A1,1 0 0,1 15.5,14.5Z'/%3E%3C/svg%3E");
}

/* 顶部栏 */
.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 15px 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  position: relative;
  z-index: 1;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
}

.logo {
  width: 50px;
  height: 50px;
  background: linear-gradient(135deg, #4CAF50, #81C784);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.title-section {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.page-title {
  margin: 0;
  color: #303133;
  font-size: 20px;
  font-weight: 600;
}

.community-name {
  color: #67C23A;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 5px;
}

.actions {
  display: flex;
  gap: 10px;
}

/* 分区样式 */
.section {
  margin-bottom: 25px;
  position: relative;
  z-index: 1;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #2c5234;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 10px;
}

/* 统计卡片 */
.stats-section {
  margin-top: 10px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
  position: relative;
  overflow: hidden;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
}

.stat-participation::before {
  background: linear-gradient(90deg, #409EFF, #64B5F6);
}

.stat-reduction::before {
  background: linear-gradient(90deg, #67C23A, #81C784);
}

.stat-carbon::before {
  background: linear-gradient(90deg, #E6A23C, #FFD54F);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.8);
  margin-right: 15px;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.stat-label {
  color: #909399;
  font-size: 14px;
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 12px;
}

.stat-trend.up {
  color: #67C23A;
  background: rgba(103, 194, 58, 0.1);
}

/* 快捷操作区 */
.quick-actions-section {
  background: white;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.quick-actions-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.quick-action-item {
  display: flex;
  align-items: center;
  padding: 20px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #f5f7fa;
  border: 2px solid transparent;
}

.quick-action-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
}

.quick-action-item.primary {
  background: linear-gradient(135deg, #ecf5ff, #ffffff);
  border-color: #b3d8ff;
}

.quick-action-item.primary .action-icon {
  background: #409EFF;
}

.quick-action-item.success {
  background: linear-gradient(135deg, #f0f9eb, #ffffff);
  border-color: #c2e7b0;
}

.quick-action-item.success .action-icon {
  background: #67C23A;
}

.quick-action-item.warning {
  background: linear-gradient(135deg, #fdf6ec, #ffffff);
  border-color: #f5dab1;
}

.quick-action-item.warning .action-icon {
  background: #E6A23C;
}

.quick-action-item.info {
  background: linear-gradient(135deg, #f4f4f5, #ffffff);
  border-color: #d3d4d6;
}

.quick-action-item.info .action-icon {
  background: #909399;
}

.quick-action-item.purple {
  background: linear-gradient(135deg, #f0f0ff, #ffffff);
  border-color: #d4d4ff;
}

.quick-action-item.purple .action-icon {
  background: #626aef;
}

.quick-action-item.danger {
  background: linear-gradient(135deg, #fef0f0, #ffffff);
  border-color: #fbc4c4;
}

.quick-action-item.danger .action-icon {
  background: #F56C6C;
}

.quick-action-item.cyan {
  background: linear-gradient(135deg, #ecfeff, #ffffff);
  border-color: #a5f3fc;
}

.quick-action-item.cyan .action-icon {
  background: #38BDF8;
}

.quick-action-item.teal {
  background: linear-gradient(135deg, #f0fdfa, #ffffff);
  border-color: #99f6e4;
}

.quick-action-item.teal .action-icon {
  background: #14B8A6;
}

.action-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  margin-right: 15px;
  position: relative;
}

.action-icon .badge {
  position: absolute;
  top: -5px;
  right: -5px;
  background: #F56C6C;
  color: white;
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 10px;
  min-width: 18px;
  text-align: center;
}

.action-info h3 {
  margin: 0 0 5px 0;
  color: #303133;
  font-size: 16px;
  font-weight: 600;
}

.action-info p {
  margin: 0;
  color: #909399;
  font-size: 13px;
}

/* 管理功能区 */
.management-section {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.admin-tabs :deep(.el-tabs__header) {
  margin: 0;
  background: #f5f7fa;
  padding: 10px 10px 0;
}

.admin-tabs :deep(.el-tabs__nav-wrap) {
  background: transparent;
}

.admin-tabs :deep(.el-tabs__item) {
  font-size: 14px;
  padding: 0 20px;
  height: 40px;
  line-height: 40px;
}

.tab-content {
  padding: 20px;
  min-height: 400px;
}

.toolbar {
  margin-bottom: 20px;
  display: flex;
  gap: 15px;
  align-items: center;
}

/* 图表卡片 */
.chart-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-placeholder {
  padding: 20px 0;
}

.mock-chart {
  display: flex;
  align-items: flex-end;
  justify-content: space-around;
  height: 150px;
  padding: 0 20px;
  gap: 15px;
}

.mock-chart .bar {
  flex: 1;
  background: linear-gradient(to top, #409EFF, #64B5F6);
  border-radius: 4px 4px 0 0;
  min-height: 20px;
  transition: all 0.3s ease;
  opacity: 0.7;
}

.mock-chart .bar:hover,
.mock-chart .bar.active {
  opacity: 1;
  box-shadow: 0 0 10px rgba(64, 158, 255, 0.5);
}

.chart-labels {
  display: flex;
  justify-content: space-around;
  margin-top: 10px;
  color: #909399;
  font-size: 12px;
}

/* 分类占比 */
.category-distribution {
  padding: 10px 0;
}

.category-item {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
  gap: 10px;
}

.category-color {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  flex-shrink: 0;
}

.category-color.recyclable { background: #67C23A; }
.category-color.hazardous { background: #F56C6C; }
.category-color.kitchen { background: #E6A23C; }
.category-color.other { background: #909399; }

.category-name {
  width: 80px;
  font-size: 14px;
  color: #606266;
  flex-shrink: 0;
}

.category-item .el-progress {
  flex: 1;
}

.category-value {
  width: 50px;
  text-align: right;
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

/* 数据表格 */
.data-table {
  border-radius: 8px;
  overflow: hidden;
}

.data-table :deep(.el-table__header) {
  background: #f5f7fa;
}

.announcement-title-cell,
.activity-title-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 设备卡片 */
.device-card {
  margin-bottom: 20px;
  transition: all 0.3s ease;
}

.device-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
}

.device-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 15px;
}

.device-icon {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #409EFF, #64B5F6);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.device-title {
  flex: 1;
  font-weight: 600;
  color: #303133;
  font-size: 16px;
}

.device-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
  font-size: 13px;
}

/* 图片占位 */
.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
  border-radius: 4px;
}

/* 提示文字 */
.tip {
  margin-left: 10px;
  color: #909399;
  font-size: 12px;
}

/* 公告详情 */
.announcement-detail {
  padding: 10px;
}

.announcement-detail h3 {
  margin: 0 0 15px 0;
  color: #303133;
  font-size: 18px;
}

.announcement-meta {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
  color: #909399;
  font-size: 14px;
}

.announcement-content {
  line-height: 1.8;
  color: #606266;
  white-space: pre-wrap;
}

/* 弹窗底部 */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

/* 成员管理样式 */
.member-name-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .quick-actions-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .admin-home {
    padding: 10px;
  }
  
  .top-bar {
    flex-direction: column;
    gap: 15px;
    padding: 15px;
  }
  
  .header-left {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .quick-actions-grid {
    grid-template-columns: 1fr;
  }
  
  .quick-action-item {
    padding: 15px;
  }
  
  .stat-card {
    flex-direction: column;
    text-align: center;
    margin-bottom: 15px;
  }
  
  .stat-icon {
    margin-right: 0;
    margin-bottom: 10px;
  }
  
  .tab-content {
    padding: 15px;
  }
  
  .toolbar {
    flex-wrap: wrap;
  }
}
</style>
