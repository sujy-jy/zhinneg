<template>
  <div class="carbon-footprint-page">
    <div class="page-container">
      <!-- 顶部导航 -->
      <div class="header-section">
        <el-page-header @back="goBack" class="custom-header">
          <template #content>
            <div class="header-title">
              <span class="main-text">碳足迹档案</span>
              <el-tag type="success" effect="dark" size="small" round>低碳生活</el-tag>
            </div>
          </template>
          <template #extra>
            <div class="header-actions">
              <el-button type="primary" round @click="shareCarbonFootprint">
                <el-icon><Share /></el-icon> 分享成就
              </el-button>
              <el-button type="success" plain round @click="goToLoyaltyProgram">
                <el-icon><Coin /></el-icon> 积分兑换
              </el-button>
            </div>
          </template>
        </el-page-header>
      </div>

      <!-- 核心指标卡片 -->
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-icon icon-today">
            <el-icon><Timer /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">今日减排</div>
            <div class="stat-value">
              <span class="num">{{ formatNumber(carbonData.todayCarbonReduction) }}</span>
              <span class="unit">kg</span>
            </div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon icon-week">
            <el-icon><Calendar /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">本周减排</div>
            <div class="stat-value">
              <span class="num">{{ formatNumber(carbonData.weekCarbonReduction) }}</span>
              <span class="unit">kg</span>
            </div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon icon-month">
            <el-icon><DataLine /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">本月减排</div>
            <div class="stat-value">
              <span class="num">{{ formatNumber(carbonData.monthCarbonReduction) }}</span>
              <span class="unit">kg</span>
            </div>
          </div>
        </div>
        <div class="stat-card highlight-card">
          <div class="stat-icon icon-tree">
            <el-icon><Grape /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">相当于植树</div>
            <div class="stat-value">
              <span class="num">{{ formatNumber(carbonData.treesEquivalent) }}</span>
              <span class="unit">棵</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 主内容区 -->
      <div class="main-layout">
        <!-- 左侧：图表与分析 -->
        <div class="left-column">
          <!-- 趋势图表 -->
          <el-card class="chart-section" shadow="hover">
            <template #header>
              <div class="section-header">
                <h3><el-icon><TrendCharts /></el-icon> 减排趋势分析</h3>
                <el-radio-group v-model="chartPeriod" size="small" @change="updateChart">
                  <el-radio-button label="week">近7天</el-radio-button>
                  <el-radio-button label="month">近30天</el-radio-button>
                </el-radio-group>
              </div>
            </template>
            <div class="chart-wrapper">
              <div ref="chart" style="width: 100%; height: 350px;"></div>
            </div>
          </el-card>

          <!-- 场景化对比 -->
          <div class="scenario-grid">
            <el-card class="scenario-card car" shadow="hover">
              <div class="scenario-icon"><el-icon><Van /></el-icon></div>
              <div class="scenario-text">
                <div class="label">少开汽车</div>
                <div class="value">{{ Math.round(carbonData.weekCarbonReduction / 0.2) }} <span class="unit">km</span></div>
              </div>
            </el-card>
            <el-card class="scenario-card bag" shadow="hover">
              <div class="scenario-icon"><el-icon><ShoppingBag /></el-icon></div>
              <div class="scenario-text">
                <div class="label">节省塑料袋</div>
                <div class="value">{{ Math.round(carbonData.weekCarbonReduction / 0.05) }} <span class="unit">个</span></div>
              </div>
            </el-card>
            <el-card class="scenario-card power" shadow="hover">
              <div class="scenario-icon"><el-icon><Lightning /></el-icon></div>
              <div class="scenario-text">
                <div class="label">节约用电</div>
                <div class="value">{{ Math.round(carbonData.weekCarbonReduction / 0.15) }} <span class="unit">度</span></div>
              </div>
            </el-card>
          </div>

          <!-- 投放频次分析 -->
          <el-card class="frequency-section" shadow="hover">
            <template #header>
              <div class="section-header">
                <h3><el-icon><PieChart /></el-icon> 垃圾投放分类占比</h3>
              </div>
            </template>
            <div class="frequency-content">
              <div ref="freqChart" style="width: 100%; height: 300px;"></div>
              <div class="frequency-stats">
                <div class="stats-row">
                  <div class="stat-item">
                    <div class="stat-label">总投放次数</div>
                    <div class="stat-value">{{ getTotalFrequency() }}次</div>
                  </div>
                  <div class="stat-item">
                    <div class="stat-label">最常见类型</div>
                    <div class="stat-value">{{ getMostFrequentType() }}</div>
                  </div>
                  <div class="stat-item">
                    <div class="stat-label">平均每天</div>
                    <div class="stat-value">{{ getAverageDaily() }}次</div>
                  </div>
                </div>
                <div class="eco-tip">
                  <el-icon class="tip-icon"><Sunny /></el-icon>
                  <span>垃圾分类不仅减少污染，还能节约资源，让我们一起坚持！</span>
                </div>
              </div>
            </div>
          </el-card>
        </div>

        <!-- 右侧：目标与操作 -->
        <div class="right-column">
          <!-- 本月目标 -->
          <el-card class="goal-card" shadow="hover">
            <div class="goal-wrapper">
              <div class="goal-header">
                <span class="title">本月减碳目标</span>
                <span class="target-val">目标 {{ carbonData.monthlyGoal?.target }}kg</span>
              </div>
              <div class="goal-progress-circle">
                <el-progress 
                  type="dashboard" 
                  :percentage="goalPercent" 
                  :color="customColors"
                  :width="150"
                  :stroke-width="12"
                >
                  <template #default="{ percentage }">
                    <span class="progress-percent">{{ percentage }}%</span>
                    <span class="progress-label">已达成</span>
                  </template>
                </el-progress>
              </div>
              <div class="goal-stats">
                <div class="gs-item">
                  <span class="gs-label">当前完成</span>
                  <span class="gs-val">{{ formatNumber(carbonData.monthCarbonReduction) }}</span>
                </div>
                <div class="gs-divider"></div>
                <div class="gs-item">
                  <span class="gs-label">剩余需减</span>
                  <span class="gs-val warning">{{ formatNumber(Math.max(0, 50 - carbonData.monthCarbonReduction)) }}</span>
                </div>
              </div>
            </div>
          </el-card>

          <!-- 家庭账户 -->
          <el-card class="family-card" shadow="hover">
            <template #header>
              <div class="section-header">
                <h3><el-icon><HomeFilled /></el-icon> 家庭碳账户</h3>
                <el-button type="text" @click="showFamilyDialog = true">管理</el-button>
              </div>
            </template>
            <div class="family-info" v-if="carbonData.familyName">
              <div class="family-badge">
                <el-avatar :size="50" style="background: #e1f3d8; color: #67c23a">{{ carbonData.familyName.charAt(0) }}</el-avatar>
                <div class="family-text">
                  <div class="fname">{{ carbonData.familyName }}</div>
                  <div class="fstatus">已认证家庭</div>
                </div>
              </div>
              <div class="family-data">
                <div class="fd-row">
                  <span>家庭总减排</span>
                  <span class="fd-val">{{ formatNumber(carbonData.familyTotalCarbonReduction) }} kg</span>
                </div>
                <div class="fd-row">
                  <span>共植树</span>
                  <span class="fd-val">{{ Math.ceil(carbonData.familyTreesEquivalent) }} 棵</span>
                </div>
              </div>
            </div>
            <div class="no-family" v-else>
              <el-empty description="暂未加入家庭" :image-size="80" />
              <el-button type="primary" plain size="small" @click="showFamilyDialog = true">立即加入</el-button>
            </div>
          </el-card>

          <!-- 快捷记账 -->
          <el-card class="quick-add-card" shadow="hover">
            <template #header>
              <div class="section-header">
                <h3><el-icon><EditPen /></el-icon> 手动记账</h3>
              </div>
            </template>
            <el-form :model="manualForm" label-position="top" size="small">
              <el-form-item label="垃圾类型">
                <el-select v-model="manualForm.garbageName" filterable allow-create placeholder="选择/输入名称" style="width: 100%">
                  <el-option v-for="item in commonGarbageOptions" :key="item" :label="item" :value="item" />
                </el-select>
              </el-form-item>
              <el-form-item label="预估重量 (kg)">
                <el-input-number v-model="manualForm.weight" :min="0.1" :step="0.1" style="width: 100%" />
              </el-form-item>
              <el-button type="primary" class="submit-btn" @click="addManualRecord" round>
                <el-icon><Check /></el-icon> 确认记录
              </el-button>
            </el-form>
          </el-card>

          <!-- 环保建议 -->
          <el-card class="tips-card" shadow="hover" v-if="carbonData.suggestions && carbonData.suggestions.length">
            <template #header>
              <div class="section-header">
                <h3><el-icon><Sunny /></el-icon> 减碳建议</h3>
              </div>
            </template>
            <div class="tips-list">
              <div class="tip-item" v-for="(tip, idx) in carbonData.suggestions.slice(0, 3)" :key="idx">
                <el-icon class="tip-icon"><Opportunity /></el-icon>
                <div class="tip-content">
                  <div class="tip-title">{{ tip.recommendation }}</div>
                  <div class="tip-desc">预计减排 {{ formatNumber(tip.potentialReduction) }}kg</div>
                </div>
              </div>
            </div>
          </el-card>
        </div>
      </div>
    </div>

    <!-- 家庭弹窗 -->
    <el-dialog :title="carbonData.familyName ? '我的家庭' : '家庭账户管理'" v-model="showFamilyDialog" width="420px" align-center class="custom-dialog family-dialog">
      <!-- 已加入家庭：显示家庭详情 -->
      <div v-if="carbonData.familyName" class="family-detail">
        <div class="family-header">
          <el-avatar :size="60" style="background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%); color: white; font-size: 24px;">
            {{ carbonData.familyName.charAt(0) }}
          </el-avatar>
          <div class="family-title">
            <div class="family-name">{{ carbonData.familyName }}</div>
            <div class="family-id">家庭ID: {{ carbonData.familyId }}</div>
          </div>
        </div>
        
        <div class="family-stats-row">
          <div class="family-stat-box">
            <div class="fs-value">{{ formatNumber(carbonData.familyTotalCarbonReduction) }}</div>
            <div class="fs-label">家庭总减排(kg)</div>
          </div>
          <div class="family-stat-box">
            <div class="fs-value">{{ Math.ceil(carbonData.familyTreesEquivalent) }}</div>
            <div class="fs-label">共植树(棵)</div>
          </div>
        </div>
        
        <div class="family-actions">
          <el-button type="primary" plain round @click="shareFamilyInvite">
            <el-icon><Share /></el-icon> 邀请家人
          </el-button>
          <el-button type="danger" plain round @click="confirmLeaveFamily">
            <el-icon><CircleClose /></el-icon> 退出家庭
          </el-button>
        </div>
      </div>
      
      <!-- 未加入家庭：显示创建/加入选项 -->
      <el-tabs v-else v-model="familyForm.action" class="family-tabs">
        <el-tab-pane label="创建新家庭" name="create">
          <el-form label-position="top">
            <el-form-item label="给家庭起个名字">
              <el-input v-model="familyForm.familyName" placeholder="例如：快乐一家人" prefix-icon="HomeFilled" />
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="加入已有家庭" name="join">
          <el-form label-position="top">
            <el-form-item label="输入家庭ID">
              <el-input v-model="familyForm.familyId" placeholder="向家人索要ID" prefix-icon="Key" />
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
      
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showFamilyDialog = false" round>关闭</el-button>
          <el-button v-if="!carbonData.familyName" type="primary" @click="handleFamilyAction" round>立即执行</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 分享弹窗 -->
    <el-dialog v-model="showShareDialog" title="分享我的碳足迹" width="400px" align-center class="share-dialog">
      <div class="share-content" ref="shareCardRef">
        <div class="share-card-bg">
          <div class="sc-header">
            <div class="sc-title">绿源智分</div>
            <div class="sc-subtitle">低碳生活 绿色未来</div>
          </div>
          <div class="sc-user">
            <el-avatar :size="60" icon="UserFilled" style="background: #e1f3d8; color: #67c23a; font-size: 30px;">
              {{ carbonData.familyName ? carbonData.familyName.charAt(0) : '我' }}
            </el-avatar>
            <div class="sc-username">{{ carbonData.familyName || '环保达人' }}</div>
          </div>
          <div class="sc-stats">
            <div class="sc-stat-item">
              <div class="sc-val">{{ formatNumber(carbonData.monthCarbonReduction) }}<span class="sc-unit">kg</span></div>
              <div class="sc-label">本月减排</div>
            </div>
            <div class="sc-divider"></div>
            <div class="sc-stat-item">
              <div class="sc-val">{{ formatNumber(carbonData.treesEquivalent) }}<span class="sc-unit">棵</span></div>
              <div class="sc-label">累计植树</div>
            </div>
          </div>
          <div class="sc-footer">
            <div class="sc-slogan">
              <p>我正在参与低碳生活计划</p>
              <p>邀请你也来加入！</p>
            </div>
            <div class="sc-qrcode">
              <div class="qr-placeholder" v-if="!qrCodeUrl">
                 <el-icon :size="40" color="#67c23a"><Share /></el-icon>
              </div>
              <img v-else :src="qrCodeUrl" class="qr-image" />
              <span>{{ carbonData.familyId ? '扫码加入我的家庭' : '扫码开启低碳生活' }}</span>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer share-footer">
          <el-button @click="showShareDialog = false" round>取消</el-button>
          <el-button type="primary" @click="generateShareImage" round>
            <el-icon><Download /></el-icon> 保存图片分享
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted, reactive, watch, computed, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import QRCode from 'qrcode'
import html2canvas from 'html2canvas'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Coin, TrendCharts, User, EditPen, PieChart, Document, Lightning, 
  Timer, Calendar, DataLine, Grape, Share, Van, ShoppingBag, 
  HomeFilled, Check, Sunny, Opportunity, Key, Download, CircleClose
} from '@element-plus/icons-vue'
import { carbonAPI, userAPI, virtualWalletAPI } from '@/api/garbage'

export default {
  name: 'CarbonFootprint',
  components: {
    Coin, TrendCharts, User, EditPen, PieChart, Document, Lightning,
    Timer, Calendar, DataLine, Grape, Share, Van, ShoppingBag,
    HomeFilled, Check, Sunny, Opportunity, Key, Download, CircleClose
  },
  setup() {
    const router = useRouter()
    const chart = ref(null)
    const freqChart = ref(null)
    const showFamilyDialog = ref(false)
    const showShareDialog = ref(false)
    const shareCardRef = ref(null)
    const chartPeriod = ref('week')
    const qrCodeUrl = ref('')
    
    const carbonData = reactive({
      todayCarbonReduction: 0,
      weekCarbonReduction: 0,
      monthCarbonReduction: 0,
      treesEquivalent: 0,
      dailyCarbonData: [],
      garbageFrequencyStats: { weekly: {}, monthly: {} },
      familyName: '',
      familyId: null,
      familyTotalCarbonReduction: 0,
      familyTreesEquivalent: 0,
      suggestions: [],
      monthlyGoal: { target: 50 }
    })
    
    const manualForm = reactive({
      garbageName: '',
      weight: 1.0
    })
    
    const familyForm = reactive({
      action: 'create',
      familyName: '',
      familyId: ''
    })
    
    let myChart = null
    let myFreqChart = null
    
    const customColors = [
      { color: '#f56c6c', percentage: 20 },
      { color: '#e6a23c', percentage: 40 },
      { color: '#5cb87a', percentage: 60 },
      { color: '#1989fa', percentage: 80 },
      { color: '#6f7ad3', percentage: 100 },
    ]
    
    const commonGarbageOptions = ['饮料瓶','果皮','纸盒','电池','塑料袋','厨余垃圾','玻璃瓶','旧衣物','废纸','金属罐']
    
    const formatNumber = (num) => {
      const n = Number(num)
      return Number.isFinite(n) ? n.toFixed(2) : '0.00'
    }

    const goalPercent = computed(() => {
      const cur = Number(carbonData.monthCarbonReduction) || 0
      const tgt = Number(carbonData.monthlyGoal?.target) || 50
      return Math.min(100, Math.round((cur / tgt) * 100))
    })
    
    const getCategoryClass = (type) => {
      if (type.includes('可回收')) return 'recyclable'
      if (type.includes('有害')) return 'hazardous'
      if (type.includes('厨余')) return 'kitchen'
      return 'other'
    }

    const getFrequencyData = () => {
      const entries = Object.entries(carbonData.garbageFrequencyStats.weekly || {})
      // 直接返回真实数据，不使用默认数据
      return entries
    }

    const getTotalFrequency = () => {
      const data = getFrequencyData()
      return data.reduce((total, [, value]) => total + value, 0)
    }

    const getMostFrequentType = () => {
      const data = getFrequencyData()
      if (data.length === 0) return '无'
      const max = data.reduce((max, [key, value]) => value > max.value ? { key, value } : max, { key: '无', value: 0 })
      return max.key
    }

    const getAverageDaily = () => {
      const total = getTotalFrequency()
      return (total / 7).toFixed(1)
    }

    const drawChart = () => {
      if (!chart.value) return
      if (!myChart) myChart = echarts.init(chart.value)
      
      const dates = []
      const values = []
      
      // 简单模拟数据展示
      const now = new Date()
      for (let i = 6; i >= 0; i--) {
        const d = new Date(now)
        d.setDate(d.getDate() - i)
        dates.push(`${d.getMonth() + 1}/${d.getDate()}`)
        values.push((Math.random() * 3).toFixed(1))
      }
      
      const option = {
        grid: { top: 30, right: 20, bottom: 20, left: 30, containLabel: true },
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: dates, boundaryGap: false },
        yAxis: { type: 'value' },
        series: [{
          data: values,
          type: 'line',
          smooth: true,
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(103, 194, 58, 0.5)' },
              { offset: 1, color: 'rgba(103, 194, 58, 0.0)' }
            ])
          },
          itemStyle: { color: '#67c23a' },
          lineStyle: { width: 3 }
        }]
      }
      myChart.setOption(option)
      myChart.resize()
    }
    
    const drawFreqChart = () => {
      if (!freqChart.value) return
      if (!myFreqChart) myFreqChart = echarts.init(freqChart.value)
      
      const entries = getFrequencyData()
      
      const categories = entries.map(([k]) => k)
      const values = entries.map(([, v]) => v)

      let option = {}
      
      if (entries.length === 0) {
        // 没有数据时显示空状态
        option = {
          title: {
            text: '暂无投放记录',
            left: 'center',
            top: 'center',
            textStyle: {
              color: '#909399',
              fontSize: 16
            }
          }
        }
      } else {
        // 有数据时显示折线图
        option = {
          grid: { top: 40, right: 20, bottom: 60, left: 60, containLabel: true },
          tooltip: { trigger: 'axis' },
          xAxis: { 
            type: 'category', 
            data: categories,
            axisLabel: { 
              rotate: 45,
              interval: 0
            }
          },
          yAxis: { 
            type: 'value',
            name: '投放次数',
            minInterval: 1,
            nameTextStyle: {
              padding: [0, 0, 0, 40]
            }
          },
          series: [{
            data: values,
            type: 'line',
            smooth: true,
            symbol: 'circle',
            symbolSize: 8,
            itemStyle: { color: '#67c23a' },
            lineStyle: { width: 3 },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(103, 194, 58, 0.5)' },
                { offset: 1, color: 'rgba(103, 194, 58, 0.0)' }
              ])
            },
            label: {
              show: true,
              position: 'top',
              color: '#67c23a'
            }
          }]
        }
      }
      
      myFreqChart.setOption(option)
      myFreqChart.resize()
    }
    
    const loadCarbonData = async () => {
      try {
        const userId = localStorage.getItem('userId') || 'anonymous'
        const response = await carbonAPI.getCarbonFootprint(userId)
        const data = response.data || {}
        
        Object.assign(carbonData, {
          todayCarbonReduction: data.todayCarbonReduction || 0,
          weekCarbonReduction: data.weekCarbonReduction || 0,
          monthCarbonReduction: data.monthCarbonReduction || 0,
          treesEquivalent: data.treesEquivalent || 0,
          garbageFrequencyStats: data.garbageFrequencyStats || { weekly: {}, monthly: {} },
          familyName: data.familyName || '',
          familyId: data.familyId || (data.familyName ? 1001 : null), // 模拟家庭ID
          familyTotalCarbonReduction: data.familyTotalCarbonReduction || 0,
          familyTreesEquivalent: data.familyTreesEquivalent || 0,
          suggestions: data.suggestions || []
        })
        
        // 模拟建议数据
        if (carbonData.suggestions.length === 0) {
          carbonData.suggestions = [
            { recommendation: '尝试步行代替短途驾车', potentialReduction: 1.2 },
            { recommendation: '减少一次性餐具使用', potentialReduction: 0.5 },
            { recommendation: '做好垃圾分类回收', potentialReduction: 0.8 }
          ]
        }
        
        await nextTick()
        drawChart()
        drawFreqChart()
      } catch (e) {
        console.error('加载失败', e)
        // 模拟数据防止页面空白
        carbonData.todayCarbonReduction = 1.2
        carbonData.weekCarbonReduction = 8.5
        carbonData.monthCarbonReduction = 32.4
        carbonData.treesEquivalent = 2.5
        carbonData.garbageFrequencyStats = {
          weekly: {
            '可回收物': 5,
            '厨余垃圾': 3,
            '其他垃圾': 2
          },
          monthly: {
            '可回收物': 20,
            '厨余垃圾': 15,
            '其他垃圾': 8
          }
        }
        await nextTick()
        drawChart()
        drawFreqChart()
      }
    }

    const addManualRecord = async () => {
      if (!manualForm.garbageName) return ElMessage.warning('请输入名称')
      try {
        const userId = localStorage.getItem('userId') || 'anonymous'
        await carbonAPI.addCarbonRecord(userId, manualForm.garbageName, manualForm.weight)
        ElMessage.success('记录成功')
        loadCarbonData()
        manualForm.garbageName = ''
      } catch (e) {
        ElMessage.error('记录失败')
      }
    }

    const handleFamilyAction = async () => {
      try {
        if (familyForm.action === 'create') {
          if (!familyForm.familyName) return ElMessage.warning('请输入名称')
          await userAPI.createFamily({ familyName: familyForm.familyName })
          ElMessage.success('创建成功')
        } else {
          if (!familyForm.familyId) return ElMessage.warning('请输入ID')
          await userAPI.joinFamily({ familyId: parseInt(familyForm.familyId) })
          ElMessage.success('加入成功')
        }
        showFamilyDialog.value = false
        loadCarbonData()
      } catch (e) {
        ElMessage.error('操作失败')
      }
    }

    const shareFamilyInvite = async () => {
      if (!carbonData.familyId) {
        ElMessage.warning('家庭ID不存在')
        return
      }
      try {
        const inviteLink = `${window.location.origin}/join-family?familyId=${carbonData.familyId}`
        await navigator.clipboard.writeText(`邀请你加入我的家庭「${carbonData.familyName}」，点击链接加入：${inviteLink}`)
        ElMessage.success('邀请链接已复制到剪贴板')
      } catch (e) {
        ElMessage.error('复制失败，请手动复制家庭ID: ' + carbonData.familyId)
      }
    }

    const confirmLeaveFamily = () => {
      ElMessageBox.confirm(
        `确定要退出家庭「${carbonData.familyName}」吗？退出后将无法查看家庭碳账户数据。`,
        '确认退出',
        {
          confirmButtonText: '确认退出',
          cancelButtonText: '取消',
          type: 'warning'
        }
      ).then(async () => {
        try {
          await userAPI.leaveFamily()
          ElMessage.success('已退出家庭')
          showFamilyDialog.value = false
          loadCarbonData()
        } catch (e) {
          ElMessage.error('退出失败')
        }
      }).catch(() => {})
    }

    const shareCarbonFootprint = async () => {
      // 生成二维码
      try {
        console.log('开始生成二维码...')
        const baseUrl = window.location.origin + window.location.pathname
        let inviteLink = baseUrl
        if (carbonData.familyId) {
          inviteLink += `?inviteType=family&familyId=${carbonData.familyId}`
        } else {
          inviteLink += `?inviteType=app`
        }
        
        console.log('邀请链接:', inviteLink)
        
        // 确保QRCode库已加载
        if (!QRCode) {
          throw new Error('QRCode库未加载')
        }

        // 使用 toDataURL 生成
        qrCodeUrl.value = await QRCode.toDataURL(inviteLink, {
          width: 200,
          margin: 1,
          color: {
            dark: '#67c23a',
            light: '#ffffff'
          },
          errorCorrectionLevel: 'H'
        })
        console.log('二维码生成成功', qrCodeUrl.value ? '有数据' : '无数据')
      } catch (e) {
        console.error('二维码生成失败', e)
        ElMessage.error('二维码生成失败: ' + (e.message || '未知错误'))
      }
      showShareDialog.value = true
    }

    const generateShareImage = async () => {
      if (!shareCardRef.value) return
      try {
        const canvas = await html2canvas(shareCardRef.value, {
          useCORS: true,
          backgroundColor: '#fff',
          scale: 2
        })
        const imgData = canvas.toDataURL('image/png')
        
        const link = document.createElement('a')
        link.href = imgData
        link.download = `my-carbon-footprint-${Date.now()}.png`
        link.click()
        
        ElMessage.success('成就海报已保存！分享可获得20环保币')
      } catch (e) {
        console.error(e)
        ElMessage.error('生成海报失败')
      }
    }
    
    const goBack = () => router.go(-1)
    const goToLoyaltyProgram = () => router.push('/virtual-wallet')
    
    const updateChart = () => {
      // 这里可以根据 chartPeriod 切换数据
      drawChart()
    }

    onMounted(() => {
      loadCarbonData()
      window.addEventListener('resize', () => {
        myChart && myChart.resize()
        myFreqChart && myFreqChart.resize()
      })
    })

    return {
      chart, freqChart, showFamilyDialog, chartPeriod,
      carbonData, manualForm, familyForm,
      formatNumber, goalPercent, customColors, commonGarbageOptions,
      goBack, shareCarbonFootprint, goToLoyaltyProgram,
      addManualRecord, handleFamilyAction, updateChart, getCategoryClass,
      showShareDialog, shareCardRef, generateShareImage, qrCodeUrl,
      shareFamilyInvite, confirmLeaveFamily,
      getTotalFrequency, getMostFrequentType, getAverageDaily
    }
  }
}
</script>

<style scoped>
.carbon-footprint-page {
  min-height: 100vh;
  background: #f2f7f2;
  padding: 20px;
  color: #333;
}

.page-container {
  max-width: 1400px;
  margin: 0 auto;
}

/* 顶部导航 */
.header-section {
  background: white;
  padding: 15px 20px;
  border-radius: 16px;
  margin-bottom: 20px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

.custom-header :deep(.el-page-header__content) {
  width: 100%;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 10px;
}

.main-text {
  font-size: 18px;
  font-weight: bold;
  color: #2c3e50;
}

/* 核心指标卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  background: white;
  padding: 20px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  gap: 15px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
  transition: transform 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-card.highlight-card {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
}

.stat-card.highlight-card .stat-label,
.stat-card.highlight-card .stat-value {
  color: white;
}

.stat-card.highlight-card .stat-icon {
  background: rgba(255,255,255,0.2);
  color: white;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.icon-today { background: #ecf5ff; color: #409eff; }
.icon-week { background: #fdf6ec; color: #e6a23c; }
.icon-month { background: #fef0f0; color: #f56c6c; }
.icon-tree { background: #f0f9eb; color: #67c23a; }

.stat-info {
  flex: 1;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 5px;
}

.stat-value .num {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stat-value .unit {
  font-size: 12px;
  color: #909399;
  margin-left: 4px;
}

/* 主内容布局 */
.main-layout {
  display: flex;
  gap: 20px;
}

.left-column {
  flex: 2;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.right-column {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 图表区域 */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.section-header h3 {
  margin: 0;
  font-size: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.chart-section {
  border-radius: 16px;
}

/* 场景化对比 */
.scenario-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
}

.scenario-card {
  background: white;
  padding: 15px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  gap: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.03);
}

.scenario-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: white;
}

.scenario-card.car .scenario-icon { background: #409eff; }
.scenario-card.bag .scenario-icon { background: #e6a23c; }
.scenario-card.power .scenario-icon { background: #f56c6c; }

.scenario-text .label {
  font-size: 12px;
  color: #666;
}

.scenario-text .value {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.scenario-text .unit {
  font-size: 12px;
  font-weight: normal;
}

/* 频次分析 */
.frequency-section {
  border-radius: 16px;
  flex: 1;
}

.frequency-content {
  flex: 1;
}

.frequency-legend {
  display: none;
}

.frequency-stats {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.stats-row {
  display: flex;
  justify-content: space-around;
  margin-bottom: 15px;
}

.stat-item {
  text-align: center;
  flex: 1;
}

.stat-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 5px;
}

.stat-value {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}

.eco-tip {
  background: #f0f9eb;
  padding: 12px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
  color: #67c23a;
  border: 1px solid #e1f3d8;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
  font-size: 13px;
}

.legend-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.legend-dot.recyclable { background: #409eff; }
.legend-dot.hazardous { background: #f56c6c; }
.legend-dot.kitchen { background: #e6a23c; }
.legend-dot.other { background: #909399; }

/* 右侧卡片 */
.goal-card, .family-card, .quick-add-card, .tips-card {
  border-radius: 16px;
}

.goal-wrapper {
  text-align: center;
  padding: 10px;
}

.goal-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
  font-size: 14px;
}

.target-val {
  color: #909399;
}

.progress-percent {
  display: block;
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.progress-label {
  font-size: 12px;
  color: #909399;
}

.goal-stats {
  display: flex;
  justify-content: space-around;
  margin-top: 20px;
  align-items: center;
}

.gs-item {
  display: flex;
  flex-direction: column;
}

.gs-label {
  font-size: 12px;
  color: #999;
}

.gs-val {
  font-size: 16px;
  font-weight: bold;
}

.gs-val.warning { color: #f56c6c; }
.gs-divider { width: 1px; height: 30px; background: #eee; }

/* 家庭账户 */
.family-info {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.family-badge {
  display: flex;
  align-items: center;
  gap: 15px;
}

.family-text .fname {
  font-weight: bold;
  font-size: 16px;
}

.family-text .fstatus {
  font-size: 12px;
  color: #67c23a;
  background: #f0f9eb;
  padding: 2px 6px;
  border-radius: 4px;
  margin-top: 4px;
  display: inline-block;
}

.family-data {
  background: #f8f8f8;
  padding: 10px;
  border-radius: 8px;
}

.fd-row {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  margin-bottom: 5px;
  color: #666;
}

.fd-row .fd-val {
  font-weight: bold;
  color: #333;
}

.no-family {
  text-align: center;
  padding: 10px 0;
}

/* 手动记账 */
.submit-btn {
  width: 100%;
  margin-top: 10px;
}

/* 建议列表 */
.tips-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.tip-item {
  display: flex;
  gap: 10px;
  background: #fff8e1;
  padding: 10px;
  border-radius: 8px;
  border: 1px solid #faecd8;
}

.tip-icon {
  color: #e6a23c;
  font-size: 18px;
  margin-top: 2px;
}

.tip-title {
  font-size: 13px;
  color: #333;
  margin-bottom: 2px;
}

.tip-desc {
  font-size: 12px;
  color: #999;
}

/* 分享卡片样式 */
.share-content {
  background: #fff;
  padding: 10px;
}

.share-card-bg {
  background: linear-gradient(135deg, #f0f9eb 0%, #e1f3d8 100%);
  border-radius: 16px;
  padding: 30px 20px;
  text-align: center;
  position: relative;
  overflow: hidden;
  border: 1px solid #d1edc4;
}

.share-card-bg::before {
  content: "";
  position: absolute;
  top: -20px;
  right: -20px;
  width: 100px;
  height: 100px;
  background: rgba(103, 194, 58, 0.1);
  border-radius: 50%;
}

.share-card-bg::after {
  content: "";
  position: absolute;
  bottom: -30px;
  left: -30px;
  width: 150px;
  height: 150px;
  background: rgba(103, 194, 58, 0.1);
  border-radius: 50%;
}

.sc-header {
  margin-bottom: 20px;
}

.sc-title {
  font-size: 20px;
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 5px;
}

.sc-subtitle {
  font-size: 12px;
  color: #67c23a;
  letter-spacing: 2px;
}

.sc-user {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  margin-bottom: 25px;
}

.sc-username {
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.sc-stats {
  display: flex;
  justify-content: center;
  align-items: center;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 12px;
  padding: 15px;
  margin-bottom: 25px;
  backdrop-filter: blur(5px);
}

.sc-stat-item {
  flex: 1;
}

.sc-val {
  font-size: 24px;
  font-weight: bold;
  color: #67c23a;
}

.sc-unit {
  font-size: 12px;
  color: #909399;
  margin-left: 2px;
}

.sc-label {
  font-size: 12px;
  color: #666;
  margin-top: 5px;
}

.sc-divider {
  width: 1px;
  height: 30px;
  background: #dcdfe6;
  margin: 0 15px;
}

.sc-footer {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  text-align: left;
  border-top: 1px dashed #d1edc4;
  padding-top: 20px;
}

.sc-slogan p {
  margin: 0;
  font-size: 13px;
  color: #666;
  line-height: 1.5;
}

.sc-qrcode {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
  font-size: 10px;
  color: #999;
}

.qr-placeholder {
  width: 100px;
  height: 100px;
  background: white;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.qr-image {
  width: 100px;
  height: 100px;
  border-radius: 8px;
  display: block;
}

/* 家庭弹窗详情样式 */
.family-detail {
  padding: 10px 0;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.family-header {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: linear-gradient(135deg, #f0f9eb 0%, #e1f3d8 100%);
  border-radius: 12px;
  margin-bottom: 20px;
}

.family-title {
  flex: 1;
}

.family-name {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.family-id {
  font-size: 13px;
  color: #67c23a;
  font-family: monospace;
  background: rgba(103, 194, 58, 0.1);
  padding: 2px 8px;
  border-radius: 4px;
  display: inline-block;
}

.family-stats-row {
  display: flex;
  gap: 15px;
  margin-bottom: 25px;
}

.family-stat-box {
  flex: 1;
  text-align: center;
  padding: 15px;
  background: #f8f8f8;
  border-radius: 10px;
  transition: all 0.3s ease;
}

.family-stat-box:hover {
  background: #f0f9eb;
  transform: translateY(-2px);
}

.fs-value {
  font-size: 24px;
  font-weight: bold;
  color: #67c23a;
  margin-bottom: 5px;
}

.fs-label {
  font-size: 12px;
  color: #909399;
}

.family-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
}

.family-actions .el-button {
  flex: 1;
}

/* 响应式 */
@media (max-width: 992px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .main-layout {
    flex-direction: column;
  }
}

@media (max-width: 600px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
  .scenario-grid {
    grid-template-columns: 1fr;
  }
}
</style>
