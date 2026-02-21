<template>
  <div class="super-admin">
    <!-- 装饰性元素 -->
    <div class="decoration-element leaf" style="top: 5%; left: 3%;"></div>
    <div class="decoration-element leaf" style="top: 15%; right: 8%;"></div>
    <div class="decoration-element recycle" style="bottom: 15%; left: 10%;"></div>
    <div class="decoration-element leaf" style="bottom: 25%; right: 5%;"></div>
    
    <!-- 顶部栏 -->
    <div class="top-bar">
      <div class="header-left">
        <div class="logo">
          <el-icon :size="28" color="#fff"><Setting /></el-icon>
        </div>
        <div class="title-section">
          <h2 class="page-title">系统管理后台</h2>
          <div class="admin-badge">
            <el-tag type="danger" effect="dark" size="small">
              <el-icon><StarFilled /></el-icon>
              超级管理员
            </el-tag>
          </div>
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

    <!-- 全局数据看板 -->
    <div class="section stats-section">
      <h2 class="section-title">
        <el-icon><DataAnalysis /></el-icon>
        平台数据概览
      </h2>
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stat-card stat-communities" @click="activeTab = 'community'">
            <div class="stat-icon">
              <el-icon :size="32" color="#409EFF"><OfficeBuilding /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ globalStats.totalCommunities || 0 }}</div>
              <div class="stat-label">入驻社区</div>
            </div>
            <div class="stat-trend up">
              <el-icon><ArrowUp /></el-icon>
              <span>+3</span>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stat-card stat-users" @click="activeTab = 'stats'">
            <div class="stat-icon">
              <el-icon :size="32" color="#67C23A"><UserFilled /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ formatNumber(globalStats.totalUsers) || 0 }}</div>
              <div class="stat-label">注册用户</div>
            </div>
            <div class="stat-trend up">
              <el-icon><ArrowUp /></el-icon>
              <span>+128</span>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stat-card stat-records" @click="activeTab = 'stats'">
            <div class="stat-icon">
              <el-icon :size="32" color="#E6A23C"><DocumentChecked /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ formatNumber(globalStats.totalRecords) || 0 }}</div>
              <div class="stat-label">投放记录</div>
            </div>
            <div class="stat-trend up">
              <el-icon><ArrowUp /></el-icon>
              <span>+2.5k</span>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stat-card stat-carbon" @click="activeTab = 'stats'">
            <div class="stat-icon">
              <el-icon :size="32" color="#F56C6C"><Coordinate /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ globalStats.totalCarbonReduction || 0 }}</div>
              <div class="stat-label">累计减碳 (kg)</div>
            </div>
            <div class="stat-trend up">
              <el-icon><ArrowUp /></el-icon>
              <span>+856</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 快捷导航区 -->
    <div class="section quick-nav-section">
      <h2 class="section-title">
        <el-icon><Grid /></el-icon>
        功能导航
      </h2>
      <div class="quick-nav-grid">
        <div class="quick-nav-item primary" @click="activeTab = 'community'">
          <div class="nav-icon">
            <el-icon :size="32"><OfficeBuilding /></el-icon>
          </div>
          <div class="nav-info">
            <h3>社区管理</h3>
            <p>管理入驻社区</p>
          </div>
          <div class="nav-arrow">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
        
        <div class="quick-nav-item success" @click="activeTab = 'stats'">
          <div class="nav-icon">
            <el-icon :size="32"><TrendCharts /></el-icon>
          </div>
          <div class="nav-info">
            <h3>全局统计</h3>
            <p>数据可视化分析</p>
          </div>
          <div class="nav-arrow">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
        
        <div class="quick-nav-item warning" @click="activeTab = 'config'">
          <div class="nav-icon">
            <el-icon :size="32"><Tools /></el-icon>
          </div>
          <div class="nav-info">
            <h3>基础配置</h3>
            <p>系统参数设置</p>
          </div>
          <div class="nav-arrow">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
      </div>
    </div>

    <!-- 管理内容区 -->
    <div class="section management-section">
      <el-tabs v-model="activeTab" type="border-card" class="admin-tabs">
        <!-- 社区管理 -->
        <el-tab-pane label="🏢 社区管理" name="community">
          <div class="tab-content">
            <div class="toolbar">
              <el-button type="primary" @click="showCommunityDialog = true" :icon="Plus">
                新增社区
              </el-button>
              <el-input
                v-model="communitySearch"
                placeholder="搜索社区名称"
                style="width: 250px"
                clearable
                :prefix-icon="Search"
              />
            </div>
            
            <el-table :data="filteredCommunities" stripe style="width: 100%" v-loading="loading" class="data-table">
              <el-table-column type="index" label="序号" width="80" align="center" />
              <el-table-column prop="communityName" label="社区名称" min-width="200">
                <template #default="scope">
                  <div class="community-name-cell">
                    <el-icon><OfficeBuilding /></el-icon>
                    <span>{{ scope.row.communityName }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="address" label="地址" min-width="250">
                <template #default="scope">
                  <el-icon><Location /></el-icon>
                  {{ scope.row.address }}
                </template>
              </el-table-column>
              <el-table-column prop="contactInfo" label="联系电话" width="150">
                <template #default="scope">
                  <el-icon><Phone /></el-icon>
                  {{ scope.row.contactInfo }}
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="入驻时间" width="180">
                <template #default="scope">
                  <el-icon><Clock /></el-icon>
                  {{ formatDateTime(scope.row.createdAt) }}
                </template>
              </el-table-column>
              <el-table-column label="成员统计" width="200">
                <template #default="scope">
                  <div class="member-stats">
                    <el-tooltip content="总成员数">
                      <el-tag type="info" size="small" effect="plain">
                        <el-icon><UserFilled /></el-icon>
                        {{ getCommunityMemberStats(scope.row.id).totalMembers || 0 }}
                      </el-tag>
                    </el-tooltip>
                    <el-tooltip content="待审核">
                      <el-tag v-if="getCommunityMemberStats(scope.row.id).pendingCount > 0" type="warning" size="small" effect="dark">
                        <el-icon><Timer /></el-icon>
                        {{ getCommunityMemberStats(scope.row.id).pendingCount }}
                      </el-tag>
                    </el-tooltip>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="280" fixed="right">
                <template #default="scope">
                  <el-button type="primary" link @click="editCommunity(scope.row)" :icon="Edit">
                    编辑
                  </el-button>
                  <el-button type="success" link @click="openAssignAdminDialog(scope.row)" :icon="User">
                    分配管理员
                  </el-button>
                  <el-button type="info" link @click="viewCommunityMembers(scope.row)" :icon="View">
                    查看成员
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            
            <el-pagination
              background
              layout="total, prev, pager, next, jumper"
              :total="totalCommunities"
              :page-size="pageSize"
              @current-change="handlePageChange"
              style="margin-top: 20px; justify-content: center;"
            />
          </div>
        </el-tab-pane>

        <!-- 全局统计 -->
        <el-tab-pane label="📊 全局统计" name="stats">
          <div class="tab-content stats-content">
            <el-row :gutter="20">
              <el-col :span="16">
                <el-card class="chart-card">
                  <template #header>
                    <div class="card-header">
                      <span>社区环保排名 TOP10</span>
                      <el-radio-group v-model="rankingPeriod" size="small">
                        <el-radio-button label="week">本周</el-radio-button>
                        <el-radio-button label="month">本月</el-radio-button>
                        <el-radio-button label="year">本年</el-radio-button>
                      </el-radio-group>
                    </div>
                  </template>
                  <el-table :data="communityRankings.slice(0, 10)" stripe style="width: 100%">
                    <el-table-column type="index" label="排名" width="80" align="center">
                      <template #default="scope">
                        <div class="rank-badge" :class="`rank-${scope.$index + 1}`">
                          {{ scope.$index + 1 }}
                        </div>
                      </template>
                    </el-table-column>
                    <el-table-column prop="communityName" label="社区名称" />
                    <el-table-column prop="participationRate" label="参与率" width="120">
                      <template #default="scope">
                        <el-progress :percentage="scope.row.participationRate || 0" :color="getRankColor(scope.$index)" />
                      </template>
                    </el-table-column>
                    <el-table-column prop="wasteReduction" label="减量(kg)" width="120">
                      <template #default="scope">
                        <el-tag type="success" effect="plain">{{ scope.row.wasteReduction || 0 }}</el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column prop="carbonReduction" label="减碳(kg)" width="120">
                      <template #default="scope">
                        <el-tag type="warning" effect="plain">{{ scope.row.carbonReduction || 0 }}</el-tag>
                      </template>
                    </el-table-column>
                  </el-table>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card class="chart-card">
                  <template #header>
                    <div class="card-header">
                      <span>区域分布</span>
                      <el-tag type="info" size="small">实时</el-tag>
                    </div>
                  </template>
                  <div v-loading="heatmapLoading" class="region-distribution">
                    <div v-for="(count, region) in regionStats" :key="region" class="region-item">
                      <div class="region-info">
                        <span class="region-name">{{ region }}</span>
                        <span class="region-count">{{ count }} 个社区</span>
                      </div>
                      <el-progress 
                        :percentage="getRegionPercentage(count)" 
                        :color="getRegionColor(region)"
                        :stroke-width="12"
                        :show-text="false"
                      />
                    </div>
                    <el-empty v-if="Object.keys(regionStats).length === 0 && !heatmapLoading" description="暂无数据" />
                  </div>
                </el-card>
                
                <el-card class="chart-card" style="margin-top: 20px;">
                  <template #header>
                    <div class="card-header">
                      <span>平台增长趋势</span>
                    </div>
                  </template>
                  <div class="growth-chart">
                    <div class="growth-item">
                      <div class="growth-label">本月新增社区</div>
                      <div class="growth-value">+3</div>
                    </div>
                    <div class="growth-item">
                      <div class="growth-label">本月新增用户</div>
                      <div class="growth-value">+1,286</div>
                    </div>
                    <div class="growth-item">
                      <div class="growth-label">本月减碳量</div>
                      <div class="growth-value">+8,560 kg</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>
        </el-tab-pane>

        <!-- 基础配置 -->
        <el-tab-pane label="⚙️ 基础配置" name="config">
          <div class="tab-content config-content">
            <el-tabs tab-position="left" type="card">
              <el-tab-pane label="🗂️ 垃圾分类标准">
                <div class="config-panel">
                  <div class="toolbar">
                    <el-button type="primary" @click="openStandardDialog()" :icon="Plus">
                      新增标准
                    </el-button>
                    <el-input
                      v-model="standardSearch"
                      placeholder="搜索物品名称"
                      style="width: 250px"
                      clearable
                      :prefix-icon="Search"
                    />
                  </div>
                  <el-table :data="filteredStandards" stripe style="width: 100%" class="data-table">
                    <el-table-column prop="name" label="物品名称" min-width="150">
                      <template #default="scope">
                        <el-icon><Goods /></el-icon>
                        {{ scope.row.name }}
                      </template>
                    </el-table-column>
                    <el-table-column prop="category" label="分类" width="120">
                      <template #default="scope">
                        <el-tag :type="getCategoryType(scope.row.category)" effect="dark">
                          {{ scope.row.category }}
                        </el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column prop="unit" label="单位" width="80" align="center" />
                    <el-table-column prop="carbonReductionCoefficient" label="减碳系数" width="100" align="center">
                      <template #default="scope">
                        <el-tag type="success" effect="plain">{{ scope.row.carbonReductionCoefficient }}</el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column prop="processingMethod" label="处理方式" min-width="200">
                      <template #default="scope">
                        <el-text line-clamp="1">{{ scope.row.processingMethod }}</el-text>
                      </template>
                    </el-table-column>
                    <el-table-column label="操作" width="150" fixed="right">
                      <template #default="scope">
                        <el-button type="primary" link @click="openStandardDialog(scope.row)" :icon="Edit">编辑</el-button>
                        <el-button type="danger" link @click="deleteStandard(scope.row)" :icon="Delete">删除</el-button>
                      </template>
                    </el-table-column>
                  </el-table>
                  <el-pagination
                    background
                    layout="prev, pager, next"
                    :total="totalStandards"
                    @current-change="loadStandards"
                    style="margin-top: 20px; justify-content: center;"
                  />
                </div>
              </el-tab-pane>

              <el-tab-pane label="🤖 AI模型配置">
                <div class="config-panel">
                  <el-card class="config-card">
                    <template #header>
                      <div class="card-header">
                        <span>AI识别参数配置</span>
                        <el-button type="primary" @click="saveAiConfig" :icon="Check">保存配置</el-button>
                      </div>
                    </template>
                    <el-form label-width="150px" style="max-width: 600px;">
                      <el-form-item label="识别置信度阈值">
                        <el-slider v-model="aiConfig.threshold" :min="0" :max="1" :step="0.01" show-input style="width: 400px;" />
                        <div class="form-tip">低于此阈值的识别结果将被标记为"不确定"</div>
                      </el-form-item>
                      <el-form-item label="最大识别结果数">
                        <el-input-number v-model="aiConfig.maxResults" :min="1" :max="10" :step="1" />
                        <div class="form-tip">每个图片最多返回的识别结果数</div>
                      </el-form-item>
                      <el-form-item label="自动模型选择">
                        <el-switch v-model="aiConfig.autoModelSelection" active-text="启用" inactive-text="禁用" />
                        <div class="form-tip">启用后系统将根据不同场景自动选择合适的模型</div>
                      </el-form-item>
                    </el-form>
                  </el-card>
                </div>
              </el-tab-pane>

              <el-tab-pane label="🔔 系统通知">
                <div class="config-panel">
                  <el-card class="config-card">
                    <template #header>
                      <div class="card-header">
                        <span>通知设置</span>
                        <el-button type="primary" :icon="Check">保存设置</el-button>
                      </div>
                    </template>
                    <el-form label-width="150px">
                      <el-form-item label="审核提醒">
                        <el-switch v-model="notificationConfig.auditAlert" active-text="开启" />
                      </el-form-item>
                      <el-form-item label="新用户注册提醒">
                        <el-switch v-model="notificationConfig.newUserAlert" active-text="开启" />
                      </el-form-item>
                      <el-form-item label="异常报警">
                        <el-switch v-model="notificationConfig.errorAlert" active-text="开启" />
                      </el-form-item>
                    </el-form>
                  </el-card>
                </div>
              </el-tab-pane>
            </el-tabs>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
    
    <!-- 新增/编辑社区弹窗 -->
    <el-dialog :title="formTitle" v-model="showCommunityDialog" width="500px" destroy-on-close>
      <el-form :model="communityForm" label-width="100px">
        <el-form-item label="社区名称" required>
          <el-input v-model="communityForm.communityName" placeholder="请输入社区名称"></el-input>
        </el-form-item>
        <el-form-item label="详细地址" required>
          <el-input v-model="communityForm.address" placeholder="请输入详细地址"></el-input>
        </el-form-item>
        <el-form-item label="联系电话" required>
          <el-input v-model="communityForm.contactInfo" placeholder="请输入联系电话"></el-input>
        </el-form-item>
        <el-form-item label="所属区域" required>
          <el-select v-model="communityForm.regionId" placeholder="请选择所属区域" style="width: 100%">
            <el-option label="朝阳区" :value="1" />
            <el-option label="海淀区" :value="2" />
            <el-option label="西城区" :value="3" />
            <el-option label="东城区" :value="4" />
            <el-option label="丰台区" :value="5" />
            <el-option label="石景山区" :value="6" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showCommunityDialog = false">取消</el-button>
          <el-button type="primary" @click="submitCommunity" :icon="Check">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 分配管理员弹窗 -->
    <el-dialog title="分配社区管理员" v-model="showAssignAdminDialog" width="500px" destroy-on-close>
      <el-alert
        title="提示"
        description="分配成功后，该用户将获得社区管理员权限，可以管理该社区的公告、活动、设备等内容。"
        type="info"
        :closable="false"
        style="margin-bottom: 20px;"
      />
      <el-form :model="adminForm" label-width="100px">
        <el-form-item label="用户名" required>
          <el-input v-model="adminForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="密码" required>
          <el-input v-model="adminForm.password" type="password" show-password placeholder="请输入密码"></el-input>
        </el-form-item>
        <el-form-item label="手机号" required>
          <el-input v-model="adminForm.phone" placeholder="请输入手机号"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showAssignAdminDialog = false">取消</el-button>
          <el-button type="primary" @click="submitAssignAdmin" :icon="Check">确认分配</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 垃圾标准弹窗 -->
    <el-dialog :title="standardForm.id ? '编辑标准' : '新增标准'" v-model="showStandardDialog" width="600px" destroy-on-close>
      <el-form :model="standardForm" label-width="100px">
        <el-form-item label="物品名称" required>
          <el-input v-model="standardForm.name" placeholder="请输入物品名称"></el-input>
        </el-form-item>
        <el-form-item label="分类" required>
          <el-select v-model="standardForm.category" placeholder="请选择分类" style="width: 100%">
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
        <el-form-item label="单位" required>
          <el-input v-model="standardForm.unit" placeholder="如: kg, 个, 件"></el-input>
        </el-form-item>
        <el-form-item label="减碳系数" required>
          <el-input-number v-model="standardForm.carbonReductionCoefficient" :precision="2" :step="0.1" style="width: 200px;" />
          <span class="tip">kg CO₂ / 单位</span>
        </el-form-item>
        <el-form-item label="处理方式">
          <el-input type="textarea" v-model="standardForm.processingMethod" :rows="3" placeholder="请输入处理方式说明"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showStandardDialog = false">取消</el-button>
          <el-button type="primary" @click="submitStandard" :icon="Check">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 社区成员详情弹窗 -->
    <el-dialog :title="`社区成员 - ${currentCommunityName}`" v-model="showCommunityMembersDialog" width="800px" destroy-on-close>
      <el-table :data="currentCommunityMembers" stripe style="width: 100%" v-loading="memberLoading">
        <el-table-column type="index" label="序号" width="80" align="center" />
        <el-table-column prop="username" label="用户名" min-width="150">
          <template #default="scope">
            <el-icon><User /></el-icon>
            {{ scope.row.username }}
          </template>
        </el-table-column>
        <el-table-column prop="phoneNumber" label="手机号" width="150">
          <template #default="scope">
            {{ scope.row.phoneNumber || '未填写' }}
          </template>
        </el-table-column>
        <el-table-column prop="statusText" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getMemberStatusType(scope.row.status)" effect="dark">
              {{ scope.row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyTime" label="申请时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.applyTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="auditTime" label="审核时间" width="180">
          <template #default="scope">
            {{ scope.row.auditTime ? formatDateTime(scope.row.auditTime) : '-' }}
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script>
import { superAdminAPI, userAPI, communityAPI, systemAPI } from '@/api/garbage'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Setting, StarFilled, HomeFilled, SwitchButton, DataAnalysis, Grid,
  OfficeBuilding, UserFilled, DocumentChecked, Coordinate, TrendCharts,
  Tools, Plus, Search, Edit, User, ArrowRight, ArrowUp, Clock, Location,
  Phone, Goods, Delete, Check, View, Timer
} from '@element-plus/icons-vue'

export default {
  name: 'SuperAdminHome',
  components: {
    Setting, StarFilled, HomeFilled, SwitchButton, DataAnalysis, Grid,
    OfficeBuilding, UserFilled, DocumentChecked, Coordinate, TrendCharts,
    Tools, Plus, Search, Edit, User, ArrowRight, ArrowUp, Clock, Location,
    Phone, Goods, Delete, Check, View, Timer
  },
  setup() {
    return {
      Setting, StarFilled, HomeFilled, SwitchButton, DataAnalysis, Grid,
      OfficeBuilding, UserFilled, DocumentChecked, Coordinate, TrendCharts,
      Tools, Plus, Search, Edit, User, ArrowRight, ArrowUp, Clock, Location,
      Phone, Goods, Delete, Check, View, Timer
    }
  },
  data() {
    return {
      activeTab: 'community',
      globalStats: {},
      communities: [],
      loading: false,
      totalCommunities: 0,
      pageSize: 10,
      communitySearch: '',
      standardSearch: '',
      rankingPeriod: 'month',
      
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
      regionStats: {},
      heatmapLoading: false,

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
        threshold: 0.8,
        maxResults: 5,
        autoModelSelection: true
      },

      // 通知配置
      notificationConfig: {
        auditAlert: true,
        newUserAlert: false,
        errorAlert: true
      },

      // 社区成员统计
      communityMemberStats: [],
      showCommunityMembersDialog: false,
      currentCommunityMembers: [],
      currentCommunityName: '',
      memberLoading: false
    }
  },
  computed: {
    formTitle() {
      return this.communityForm.id ? '编辑社区' : '新增社区'
    },
    filteredCommunities() {
      if (!this.communitySearch) return this.communities
      const search = this.communitySearch.toLowerCase()
      return this.communities.filter(c => 
        c.communityName.toLowerCase().includes(search) ||
        c.address.toLowerCase().includes(search)
      )
    },
    filteredStandards() {
      if (!this.standardSearch) return this.garbageStandards
      const search = this.standardSearch.toLowerCase()
      return this.garbageStandards.filter(s => 
        s.name.toLowerCase().includes(search)
      )
    }
  },
  mounted() {
    this.loadStats()
    this.loadCommunities()
    this.loadRankings()
    this.loadStandards()
    this.loadAiConfig()
    this.loadHeatmapData()
  },

  methods: {
    // 加载热力图数据
    async loadHeatmapData() {
      this.heatmapLoading = true
      try {
        const res = await superAdminAPI.getHeatmapData()
        if (res.data && res.data.regionStats) {
          const regionMap = {
            1: '朝阳区',
            2: '海淀区',
            3: '西城区',
            4: '东城区',
            5: '丰台区',
            6: '石景山区'
          }
          
          const stats = {}
          for (const [regionId, count] of Object.entries(res.data.regionStats)) {
            const regionName = regionMap[regionId] || `区域${regionId}`
            stats[regionName] = count
          }
          this.regionStats = stats
        }
      } catch (error) {
        console.error('加载热力图数据失败:', error)
        this.regionStats = { '朝阳区': 12, '海淀区': 8, '西城区': 5, '东城区': 6, '丰台区': 4, '石景山区': 3 }
      } finally {
        this.heatmapLoading = false
      }
    },

    getRegionPercentage(count) {
      const max = Math.max(...Object.values(this.regionStats))
      return max > 0 ? Math.round((count / max) * 100) : 0
    },

    getRegionColor(region) {
      const colors = {
        '朝阳区': '#409EFF',
        '海淀区': '#67C23A',
        '西城区': '#E6A23C',
        '东城区': '#F56C6C',
        '丰台区': '#909399',
        '石景山区': '#626aef'
      }
      return colors[region] || '#409EFF'
    },

    getRankColor(index) {
      const colors = ['#F56C6C', '#E6A23C', '#409EFF', '#67C23A', '#909399']
      return colors[index] || '#409EFF'
    },

    formatNumber(num) {
      if (!num) return 0
      if (num >= 10000) {
        return (num / 10000).toFixed(1) + '万'
      }
      return num.toLocaleString()
    },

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
        // 加载成员统计
        await this.loadCommunityMemberStats()
      } catch (error) {
        ElMessage.error('加载社区列表失败')
      } finally {
        this.loading = false
      }
    },

    // 加载社区成员统计
    async loadCommunityMemberStats() {
      try {
        const res = await superAdminAPI.getCommunityMemberStats()
        this.communityMemberStats = res.data || []
      } catch (error) {
        console.error('加载成员统计失败', error)
      }
    },

    // 获取指定社区的成员统计
    getCommunityMemberStats(communityId) {
      return this.communityMemberStats.find(s => s.communityId === communityId) || {}
    },

    // 查看社区成员详情
    async viewCommunityMembers(row) {
      this.currentCommunityName = row.communityName
      this.showCommunityMembersDialog = true
      this.memberLoading = true
      try {
        const res = await superAdminAPI.getCommunityMembers(row.id, 0, 50)
        this.currentCommunityMembers = res.data.content || []
      } catch (error) {
        ElMessage.error('加载成员列表失败')
      } finally {
        this.memberLoading = false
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
      if (!this.communityForm.address) {
        ElMessage.warning('请输入社区地址')
        return
      }
      if (!this.communityForm.contactInfo) {
        ElMessage.warning('请输入联系电话')
        return
      }
      if (!this.communityForm.regionId) {
        ElMessage.warning('请选择所属区域')
        return
      }
      try {
        await superAdminAPI.saveCommunity(this.communityForm)
        ElMessage.success('保存成功')
        this.showCommunityDialog = false
        this.communityForm = { id: null, communityName: '', address: '', contactInfo: '', regionId: 1 }
        this.loadCommunities()
        this.loadStats()
        this.loadHeatmapData()
      } catch (error) {
        console.error('保存社区失败:', error)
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
      if (!this.adminForm.username) {
        ElMessage.warning('请输入用户名')
        return
      }
      if (!this.adminForm.password) {
        ElMessage.warning('请输入密码')
        return
      }
      if (!this.adminForm.phone) {
        ElMessage.warning('请输入联系电话')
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
        this.adminForm = { username: '', password: '', phone: '' }
        this.loadStats()
      } catch (error) {
        console.error('分配管理员失败:', error)
        ElMessage.error(error.response?.data?.message || '分配失败')
      }
    },

    // --- 全局统计 ---
    async loadRankings() {
      try {
        const res = await communityAPI.getCommunityRanking(null)
        this.communityRankings = Array.isArray(res.data) ? res.data : []
      } catch (error) {
        console.error(error)
        this.communityRankings = []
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
      if (!this.standardForm.name) {
        ElMessage.warning('请输入物品名称')
        return
      }
      if (!this.standardForm.category) {
        ElMessage.warning('请选择分类')
        return
      }
      if (!this.standardForm.unit) {
        ElMessage.warning('请输入单位')
        return
      }
      try {
        await superAdminAPI.saveGarbageStandard(this.standardForm)
        ElMessage.success('保存成功')
        this.showStandardDialog = false
        this.standardForm = { id: null, name: '', category: '', unit: '', carbonReductionCoefficient: 0, processingMethod: '' }
        this.loadStandards()
      } catch (error) {
        console.error('保存标准失败:', error)
        ElMessage.error('保存失败')
      }
    },

    async deleteStandard(row) {
      try {
        await ElMessageBox.confirm('确定要删除这个标准吗？此操作不可恢复。', '删除确认', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await superAdminAPI.deleteGarbageStandard(row.id)
        ElMessage.success('删除成功')
        this.loadStandards()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除失败')
        }
      }
    },

    // --- AI配置 ---
    async loadAiConfig() {
      try {
        const res = await superAdminAPI.getAiConfig()
        if (res.data) {
          this.aiConfig.threshold = res.data.confidenceThreshold || 0.8
          this.aiConfig.maxResults = res.data.maxResults || 5
          this.aiConfig.autoModelSelection = res.data.autoModelSelection !== undefined ? res.data.autoModelSelection : true
        }
      } catch (error) {
        console.error('加载AI配置失败:', error)
      }
    },

    async saveAiConfig() {
      try {
        await superAdminAPI.updateAiConfig({
          threshold: this.aiConfig.threshold,
          maxResults: this.aiConfig.maxResults,
          autoModelSelection: this.aiConfig.autoModelSelection
        })
        ElMessage.success('配置已保存')
      } catch (error) {
        console.error('保存AI配置失败:', error)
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

    getMemberStatusType(status) {
      const map = { 0: 'warning', 1: 'success', 2: 'danger' }
      return map[status] || 'info'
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
  background: linear-gradient(135deg, #F56C6C, #ff9e9e);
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

.admin-badge {
  display: flex;
  align-items: center;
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

.stat-communities::before {
  background: linear-gradient(90deg, #409EFF, #64B5F6);
}

.stat-users::before {
  background: linear-gradient(90deg, #67C23A, #81C784);
}

.stat-records::before {
  background: linear-gradient(90deg, #E6A23C, #FFD54F);
}

.stat-carbon::before {
  background: linear-gradient(90deg, #F56C6C, #ff9e9e);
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

/* 快捷导航区 */
.quick-nav-section {
  background: white;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.quick-nav-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.quick-nav-item {
  display: flex;
  align-items: center;
  padding: 25px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #f5f7fa;
  border: 2px solid transparent;
}

.quick-nav-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
}

.quick-nav-item.primary {
  background: linear-gradient(135deg, #ecf5ff, #ffffff);
  border-color: #b3d8ff;
}

.quick-nav-item.primary .nav-icon {
  background: #409EFF;
}

.quick-nav-item.success {
  background: linear-gradient(135deg, #f0f9eb, #ffffff);
  border-color: #c2e7b0;
}

.quick-nav-item.success .nav-icon {
  background: #67C23A;
}

.quick-nav-item.warning {
  background: linear-gradient(135deg, #fdf6ec, #ffffff);
  border-color: #f5dab1;
}

.quick-nav-item.warning .nav-icon {
  background: #E6A23C;
}

.nav-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  margin-right: 20px;
}

.nav-info {
  flex: 1;
}

.nav-info h3 {
  margin: 0 0 8px 0;
  color: #303133;
  font-size: 18px;
  font-weight: 600;
}

.nav-info p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.nav-arrow {
  color: #909399;
  font-size: 20px;
  transition: all 0.3s ease;
}

.quick-nav-item:hover .nav-arrow {
  transform: translateX(5px);
  color: #409EFF;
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

/* 数据表格 */
.data-table {
  border-radius: 8px;
  overflow: hidden;
}

.data-table :deep(.el-table__header) {
  background: #f5f7fa;
}

.community-name-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

/* 排名徽章 */
.rank-badge {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 14px;
  margin: 0 auto;
}

.rank-1 {
  background: linear-gradient(135deg, #FFD700, #FFA500);
  color: white;
}

.rank-2 {
  background: linear-gradient(135deg, #C0C0C0, #A0A0A0);
  color: white;
}

.rank-3 {
  background: linear-gradient(135deg, #CD7F32, #B87333);
  color: white;
}

.rank-badge:not(.rank-1):not(.rank-2):not(.rank-3) {
  background: #f0f0f0;
  color: #666;
}

/* 区域分布 */
.region-distribution {
  padding: 10px 0;
}

.region-item {
  margin-bottom: 20px;
}

.region-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.region-name {
  font-weight: 500;
  color: #303133;
}

.region-count {
  color: #909399;
  font-size: 13px;
}

/* 增长图表 */
.growth-chart {
  padding: 10px 0;
}

.growth-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 0;
  border-bottom: 1px solid #ebeef5;
}

.growth-item:last-child {
  border-bottom: none;
}

.growth-label {
  color: #606266;
  font-size: 14px;
}

.growth-value {
  color: #67C23A;
  font-size: 18px;
  font-weight: bold;
}

/* 配置面板 */
.config-content :deep(.el-tabs--left) {
  height: 100%;
}

.config-content :deep(.el-tabs__header.is-left) {
  margin-right: 0;
  background: #f5f7fa;
  padding: 10px 0;
}

.config-panel {
  padding: 20px;
}

.config-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.form-tip {
  color: #909399;
  font-size: 12px;
  margin-top: 5px;
}

.tip {
  margin-left: 10px;
  color: #909399;
  font-size: 12px;
}

/* 图表卡片 */
.chart-card {
  margin-bottom: 20px;
}

/* 弹窗底部 */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

/* 成员统计样式 */
.member-stats {
  display: flex;
  gap: 8px;
  align-items: center;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .quick-nav-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .super-admin {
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
  
  .quick-nav-item {
    padding: 20px;
  }
  
  .nav-icon {
    width: 50px;
    height: 50px;
    margin-right: 15px;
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
  
  .config-content :deep(.el-tabs--left) {
    flex-direction: column;
  }
  
  .config-content :deep(.el-tabs__header.is-left) {
    width: 100%;
    padding: 0;
  }
}
</style>
