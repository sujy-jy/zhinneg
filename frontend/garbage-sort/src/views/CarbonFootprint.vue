<template>
  <div class="carbon-footprint">
    <el-page-header @back="goBack" title="返回">
      <template #content>
        <span class="font-bold">碳足迹统计</span>
      </template>
    </el-page-header>
    <el-affix :offset="0">
      <el-menu mode="horizontal" class="carbon-nav" @select="scrollTo">
        <el-menu-item index="core">核心数据</el-menu-item>
        <el-menu-item index="trend">趋势</el-menu-item>
        <el-menu-item index="records">记录</el-menu-item>
        <el-menu-item index="actions">操作</el-menu-item>
      </el-menu>
      <div class="compact-kpis">
        <div class="kpi-item">
          <span class="kpi-label">今日</span>
          <span class="kpi-value">{{ formatNumber(carbonData.todayCarbonReduction) }}kg</span>
        </div>
        <div class="kpi-item">
          <span class="kpi-label">本周</span>
          <span class="kpi-value">{{ formatNumber(carbonData.weekCarbonReduction) }}kg</span>
        </div>
        <div class="kpi-item">
          <span class="kpi-label">本月</span>
          <span class="kpi-value">{{ formatNumber(carbonData.monthCarbonReduction) }}kg</span>
        </div>
        <div class="kpi-item">
          <span class="kpi-label">目标</span>
          <span class="kpi-value">{{ goalPercent }}%</span>
        </div>
      </div>
    </el-affix>

    <el-row :gutter="20" style="margin-top: 20px;" id="core">
      <el-col :span="24">
        <el-card class="summary-card">
          <template #header>
            <h3><el-icon><Coin /></el-icon>碳足迹概览</h3>
          </template>
          <div class="summary-content">
            <el-row :gutter="20">
              <el-col :span="5">
                <div class="summary-item">
                  <div class="summary-value">{{ formatNumber(carbonData.todayCarbonReduction) }} kg</div>
                  <div class="summary-label">今日减排</div>
                </div>
              </el-col>
              <el-col :span="5">
                <div class="summary-item">
                  <div class="summary-value">{{ formatNumber(carbonData.weekCarbonReduction) }} kg</div>
                  <div class="summary-label">本周减排</div>
                </div>
              </el-col>
              <el-col :span="5">
                <div class="summary-item">
                  <div class="summary-value">{{ formatNumber(carbonData.monthCarbonReduction) }} kg</div>
                  <div class="summary-label">本月减排</div>
                </div>
              </el-col>
              <el-col :span="5">
                <div class="summary-item">
                  <div class="summary-value">{{ formatNumber(carbonData.treesEquivalent) }} 棵</div>
                  <div class="summary-label">相当于种树</div>
                </div>
              </el-col>
              <el-col :span="4">
                <div class="actions">
                  <el-button type="primary" @click="shareCarbonFootprint">分享碳足迹</el-button>
                  <el-button type="success" @click="goToLoyaltyProgram">查看积分</el-button>
                  <span class="points-tip">积分可兑换环保权益</span>
                </div>
              </el-col>
            </el-row>
            
            <!-- 碳排目标进度条 -->
            <div class="carbon-goal" v-if="carbonData.monthlyGoal">
              <el-row :gutter="20">
                <el-col :span="14">
                  <h4>本月减碳目标</h4>
                  <el-progress 
                    :percentage="animatedPercent" 
                    :status="goalStatus"
                    :stroke-width="20"
                    striped
                    striped-flow
                    :color="goalColor"
                  />
                  <div class="goal-percent-text">{{ goalPercent }}%</div>
                  <div class="goal-details">
                    <span>已达成: {{ formatNumber(carbonData.monthCarbonReduction) }}kg</span>
                    <span>目标: {{ formatNumber(carbonData.monthlyGoal.target) }}kg</span>
                    <span v-if="carbonData.monthlyGoal.remaining > 0">
                      还需减碳: {{ formatNumber(carbonData.monthlyGoal.remaining) }}kg
                    </span>
                  </div>
                  <div class="goal-suggestions" v-if="carbonData.monthlyGoal.suggestions && carbonData.monthlyGoal.suggestions.length > 0">
                    <p><strong>建议行动:</strong></p>
                    <ul>
                      <li v-for="(suggestion, index) in carbonData.monthlyGoal.suggestions" :key="index">
                        {{ suggestion }}
                      </li>
                    </ul>
                  </div>
                </el-col>
                <el-col :span="10" v-if="carbonData.weekCarbonReduction > 0">
                  <div class="scenario-section">
                    <h4>场景化对比</h4>
                    <el-alert type="info" show-icon :closable="false">
                      <template #default>
                        <p>本周减少碳排 {{ formatNumber(carbonData.weekCarbonReduction) }}kg，相当于：</p>
                        <div class="comparison-items">
                          <div class="comparison-item">
                            少开 {{ Math.round(carbonData.weekCarbonReduction / 0.2) }} 公里汽车
                            <span class="comparison-note">(约 0.2kg/公里)</span>
                          </div>
                          <div class="comparison-item">
                            使用 {{ Math.round(carbonData.weekCarbonReduction / 0.05) }} 次可降解袋
                            <span class="comparison-note">(减碳 0.05kg/次)</span>
                          </div>
                          <div class="comparison-item">
                            节约 {{ Math.round(carbonData.weekCarbonReduction / 0.15) }} 度电
                            <span class="comparison-note">(约 0.15kg/度)</span>
                          </div>
                        </div>
                      </template>
                    </el-alert>
                  </div>
                </el-col>
              </el-row>
            </div>
            
            <div class="comparison" v-if="carbonData.comparison">
              <el-alert
                :title="`您本月碳减排量超过 ${carbonData.comparison.toFixed(0)}% 的用户`"
                type="success"
                show-icon
                :closable="false"
              >
              </el-alert>
            </div>
            
            
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;" id="trend">
      <el-col :xs="24" :md="16" :lg="16">
        <el-card class="chart-card">
          <template #header>
            <h3><el-icon><DataAnalysis /></el-icon>碳减排趋势</h3>
          </template>
          <div class="chart-container">
            <el-skeleton :loading="loading" animated>
              <template #template>
                <el-skeleton-item variant="image" style="width:100%;height:400px" />
              </template>
              <template #default>
                <div ref="chart" style="width: 100%; height: 400px;"></div>
              </template>
            </el-skeleton>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :md="8" :lg="8" id="actions">
        <el-card class="actions-card">
          <template #header>
            <h3><el-icon><Edit /></el-icon>操作与管理</h3>
          </template>
          <el-collapse v-model="collapsedPanels">
            <el-collapse-item title="家庭碳账户" name="family">
              <div class="family-content">
                <div v-if="carbonData.familyName">
                  <p><strong>家庭名称:</strong> {{ carbonData.familyName }}</p>
                  <p><strong>家庭总减排:</strong> {{ formatNumber(carbonData.familyTotalCarbonReduction) }} kg</p>
                  <p><strong>相当于:</strong> 种植 {{ Math.ceil(carbonData.familyTreesEquivalent) }} 棵树</p>
                  <el-button type="primary" @click="showFamilyDialog = true" style="margin-top: 15px;">管理家庭账户</el-button>
                </div>
                <div v-else>
                  <p>您尚未加入家庭账户</p>
                  <el-button type="primary" @click="showFamilyDialog = true">创建/加入家庭</el-button>
                </div>
              </div>
            </el-collapse-item>
            <el-collapse-item title="手动添加" name="manual">
              <div class="manual-content">
                <el-form :model="manualForm" label-width="80px" size="small">
                  <el-form-item label="垃圾名称">
                    <el-select v-model="manualForm.garbageName" filterable allow-create default-first-option placeholder="选择或输入垃圾名称">
                      <el-option v-for="item in commonGarbageOptions" :key="item" :label="item" :value="item" />
                    </el-select>
                  </el-form-item>
                  <el-form-item label="重量(kg)">
                    <el-input-number v-model="manualForm.weight" :min="0" :step="0.1"></el-input-number>
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" @click="addManualRecord" size="small">添加记录</el-button>
                  </el-form-item>
                </el-form>
              </div>
            </el-collapse-item>
            <el-collapse-item v-if="carbonData.suggestions && carbonData.suggestions.length > 0" title="环保建议" name="suggestions">
              <div class="suggestions-content">
                <div v-for="(suggestion, index) in carbonData.suggestions" :key="index" class="suggestion-item">
                  <el-alert 
                    :title="`近1个月投放${suggestion.count}个${suggestion.garbageName}`" 
                    type="warning" 
                    show-icon 
                    :closable="false"
                    style="margin-bottom: 10px;"
                  >
                    <template #default>
                      <p>{{ suggestion.recommendation }}</p>
                      <p>预计每月可减少碳排放 {{ formatNumber(suggestion.potentialReduction) }} kg</p>
                    </template>
                  </el-alert>
                </div>
              </div>
            </el-collapse-item>
          </el-collapse>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :xs="24" :md="16" :lg="16">
        <el-card class="frequency-card">
          <template #header>
            <h3><el-icon><Histogram /></el-icon>垃圾投放频次统计</h3>
          </template>
          <div class="frequency-content">
            <el-tabs v-model="frequencyTab">
              <el-tab-pane label="本周统计" name="weekly">
              </el-tab-pane>
              <el-tab-pane label="本月统计" name="monthly">
              </el-tab-pane>
              <el-tab-pane label="最近记录" name="recent">
              </el-tab-pane>
            </el-tabs>
            <div v-show="frequencyTab !== 'recent'">
              <el-skeleton :loading="loading" animated>
                <template #template>
                  <el-skeleton-item variant="image" style="width:100%;height:320px" />
                </template>
                <template #default>
                  <div ref="freqChart" style="width: 100%; height: 320px;"></div>
                </template>
              </el-skeleton>
            </div>
            <div v-show="frequencyTab === 'recent'" class="recent-content">
              <el-table :data="carbonData.recentRecords" style="width: 100%" size="small">
                <el-table-column prop="garbageName" label="垃圾名称" />
                <el-table-column prop="category" label="分类" />
                <el-table-column prop="weight" label="重量(kg)" />
                <el-table-column prop="carbonReduction" label="碳减排(kg)">
                  <template #default="scope">
                    {{ formatNumber(scope.row.carbonReduction) }}
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </el-card>
        
      </el-col>
      
      <el-col :xs="24" :md="8" :lg="8"></el-col>
    </el-row>

    <el-dialog title="家庭账户管理" v-model="showFamilyDialog" width="400px">
      <el-form :model="familyForm">
        <el-form-item label="操作类型">
          <el-radio-group v-model="familyForm.action">
            <el-radio label="create">创建家庭</el-radio>
            <el-radio label="join">加入家庭</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item v-if="familyForm.action === 'create'" label="家庭名称">
          <el-input v-model="familyForm.familyName" placeholder="请输入家庭名称"></el-input>
        </el-form-item>
        
        <el-form-item v-if="familyForm.action === 'join'" label="家庭ID">
          <el-input v-model="familyForm.familyId" placeholder="请输入家庭ID"></el-input>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showFamilyDialog = false">取 消</el-button>
          <el-button type="primary" @click="handleFamilyAction">确 定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted, reactive, watch, computed, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { Coin, DataAnalysis, User, Edit, Histogram, Document, Lightning } from '@element-plus/icons-vue'
import { carbonAPI, userAPI, virtualWalletAPI } from '@/api/garbage'

export default {
  name: 'CarbonFootprint',
  components: {
    Coin,
    DataAnalysis,
    User,
    Edit,
    Histogram,
    Document,
    Lightning
  },
  setup() {
    const router = useRouter()
    const chart = ref(null)
    const freqChart = ref(null)
    const showFamilyDialog = ref(false)
    const frequencyTab = ref('weekly')
    const collapsedPanels = ref([])
    const loading = ref(true)
    
    const carbonData = reactive({
      totalCarbonReduction: 0,
      todayCarbonReduction: 0,
      weekCarbonReduction: 0,
      monthCarbonReduction: 0,
      treesEquivalent: 0,
      comparison: 0,
      dailyCarbonData: [],
      recentRecords: [],
      garbageFrequencyStats: {
        weekly: {},
        monthly: {}
      },
      familyName: '',
      familyTotalCarbonReduction: 0,
      familyTreesEquivalent: 0,
      suggestions: [],
      // 新增碳排目标数据
      monthlyGoal: {
        target: 0,
        current: 0,
        remaining: 0,
        progress: 0,
        suggestions: []
      }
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
    const animatedPercent = ref(0)
    const goalColor = (percentage) => {
      const t = Math.max(0, Math.min(100, Math.round(Number(percentage) || 0)))
      const start = { r: 220, g: 223, b: 230 }
      const end = { r: 103, g: 194, b: 58 }
      const mix = (s, e, f) => Math.round(s + (e - s) * f)
      const f = t / 100
      const r = mix(start.r, end.r, f)
      const g = mix(start.g, end.g, f)
      const b = mix(start.b, end.b, f)
      return `rgb(${r}, ${g}, ${b})`
    }
    const commonGarbageOptions = ['饮料瓶','果皮','纸盒','电池','塑料袋','厨余垃圾','玻璃瓶','旧衣物','废纸','金属罐']
    const toNum = (v) => {
      const n = Number(v)
      return Number.isFinite(n) ? n : 0
    }
    const goalPercent = computed(() => {
      const cur = toNum(carbonData.monthCarbonReduction)
      const tgt = toNum(carbonData.monthlyGoal?.target)
      if (tgt <= 0) return 0
      const p = Math.round((cur / tgt) * 100)
      return Math.max(0, Math.min(100, p))
    })
    const goalStatus = computed(() => {
      const p = goalPercent.value
      if (p >= 100) return 'success'
      if (p >= 75) return 'warning'
      return null
    })
    
    const drawChart = () => {
      if (!chart.value) return
      
      if (!myChart) {
        myChart = echarts.init(chart.value)
      }
      
      // 准备数据
      const dates = []
      const values = []
      
      if (carbonData.dailyCarbonData && carbonData.dailyCarbonData.length > 0) {
        carbonData.dailyCarbonData.forEach(item => {
          dates.push(item.date)
          values.push(item.carbonReduction)
        })
      } else {
        // 模拟数据
        const now = new Date()
        for (let i = 6; i >= 0; i--) {
          const date = new Date(now)
          date.setDate(date.getDate() - i)
          dates.push(`${date.getMonth() + 1}-${date.getDate()}`)
          // 生成随机数据用于演示
          values.push(Math.random() * 5 + i)
        }
      }
      
      const option = {
        title: {
          text: '近7天碳减排趋势'
        },
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'line' },
          formatter: (params) => {
            const p = params[0]
            return `${p.axisValue}<br/>减排量: ${formatNumber(p.data)} kg`
          }
        },
        xAxis: {
          type: 'category',
          data: dates
        },
        yAxis: {
          type: 'value',
          name: '减排量(kg)'
        },
        series: [{
          data: values,
          type: 'line',
          smooth: true,
          areaStyle: {},
          markPoint: {
            data: [{ type: 'max', name: '近7天峰值' }],
            label: { formatter: '近7天峰值' }
          }
        }]
      }
      
      myChart.setOption(option)
    }
    const drawFreqChart = () => {
      if (!freqChart.value) return
      if (!myFreqChart) {
        myFreqChart = echarts.init(freqChart.value)
      }
      const src = frequencyTab.value === 'weekly' ? carbonData.garbageFrequencyStats?.weekly : carbonData.garbageFrequencyStats?.monthly
      const data = []
      if (src) {
        Object.keys(src).forEach(k => {
          data.push({ name: k, value: toNum(src[k]) })
        })
      }
      const option = {
        tooltip: { trigger: 'item', formatter: '{b}: {c} 次 ({d}%)' },
        legend: { orient: 'horizontal', bottom: 0 },
        series: [{
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: true,
          label: { show: true, formatter: '{b}: {c}次 ({d}%)' },
          emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.3)' } },
          data
        }]
      }
      myFreqChart.setOption(option)
      try { myFreqChart.resize() } catch (e) {}
    }
    
    // 获取目标状态
    const getGoalStatus = () => {
      return goalStatus.value
    }
    
    const loadCarbonData = async () => {
      try {
        loading.value = true
        // 获取当前登录用户的ID
        const userId = localStorage.getItem('userId') || 'anonymous';
        console.log('获取用户ID:', userId); // 添加调试日志
        const response = await carbonAPI.getCarbonFootprint(userId)
        console.log('获取碳足迹数据:', response.data); // 添加调试日志
        const data = response.data;
        carbonData.totalCarbonReduction = data.totalCarbonReduction || 0;
        carbonData.todayCarbonReduction = data.todayCarbonReduction || 0;
        carbonData.weekCarbonReduction = data.weekCarbonReduction || 0;
        carbonData.monthCarbonReduction = data.monthCarbonReduction || 0;
        carbonData.treesEquivalent = data.treesEquivalent || 0;
        carbonData.comparison = data.comparison || 0;
        carbonData.recentRecords = data.recentRecords || [];
        carbonData.dailyCarbonData = data.dailyCarbonData || [];
        carbonData.garbageFrequencyStats = data.garbageFrequencyStats || { weekly: {}, monthly: {} };
        carbonData.familyName = data.familyName || '';
        carbonData.familyTotalCarbonReduction = data.familyTotalCarbonReduction || 0;
        carbonData.familyTreesEquivalent = data.familyTreesEquivalent || 0;
        carbonData.suggestions = data.suggestions || [];
        
        // 设置月度目标数据
        carbonData.monthlyGoal = {
          target: 50, // 默认目标50kg
          current: carbonData.monthCarbonReduction,
          remaining: Math.max(0, 50 - carbonData.monthCarbonReduction),
          progress: Math.min(100, (carbonData.monthCarbonReduction / 50) * 100),
          suggestions: [
            '每周少点 1 次外卖（减碳 2kg/次）',
            '步行代替 3 次短途出行（减碳 1.5kg/次）',
            '使用可重复利用购物袋（减碳 0.1kg/次）'
          ]
        }
        
        loading.value = false
        await nextTick()
        drawChart()
        drawFreqChart()
      } catch (error) {
        console.error('加载碳足迹数据失败:', error)
        // 使用默认数据
        carbonData.todayCarbonReduction = 2.5
        carbonData.weekCarbonReduction = 15.2
        carbonData.monthCarbonReduction = 65.8
        carbonData.treesEquivalent = 3.7
        carbonData.comparison = 80
        carbonData.garbageFrequencyStats = {
          weekly: {
            '厨余垃圾': 3,
            '可回收垃圾': 2,
            '有害垃圾': 1
          },
          monthly: {
            '厨余垃圾': 12,
            '可回收垃圾': 8,
            '有害垃圾': 2,
            '其他垃圾': 5
          }
        }
        
        // 设置默认月度目标数据
        carbonData.monthlyGoal = {
          target: 50,
          current: carbonData.monthCarbonReduction,
          remaining: Math.max(0, 50 - carbonData.monthCarbonReduction),
          progress: Math.min(100, (carbonData.monthCarbonReduction / 50) * 100),
          suggestions: [
            '每周少点 1 次外卖（减碳 2kg/次）',
            '步行代替 3 次短途出行（减碳 1.5kg/次）',
            '使用可重复利用购物袋（减碳 0.1kg/次）'
          ]
        }
        
        loading.value = false
        await nextTick()
        drawChart()
        drawFreqChart()
      }
    }
    
    const addManualRecord = async () => {
      if (!manualForm.garbageName) {
        ElMessage.warning('请输入垃圾名称')
        return
      }
      
      try {
        // 获取当前登录用户的ID
        const userId = localStorage.getItem('userId') || 'anonymous';
        console.log('添加记录用户ID:', userId); // 添加调试日志
        await carbonAPI.addCarbonRecord(userId, manualForm.garbageName, manualForm.weight)
        // 重新加载数据
        await loadCarbonData()
        // 重置表单
        manualForm.garbageName = ''
        manualForm.weight = 1.0
        ElMessage.success('添加记录成功')
      } catch (error) {
        console.error('添加记录失败:', error)
        ElMessage.error('添加记录失败: ' + (error.response?.data?.errorMsg || error.message))
      }
    }
    
    const handleFamilyAction = async () => {
      try {
        if (familyForm.action === 'create') {
          if (!familyForm.familyName) {
            ElMessage.warning('请输入家庭名称')
            return
          }
          const response = await userAPI.createFamily({ familyName: familyForm.familyName })
          if (response.data.success) {
            carbonData.familyName = familyForm.familyName
            showFamilyDialog.value = false
            familyForm.familyName = ''
            ElMessage.success('创建家庭成功')
          }
        } else if (familyForm.action === 'join') {
          if (!familyForm.familyId) {
            ElMessage.warning('请输入家庭ID')
            return
          }
          const response = await userAPI.joinFamily({ familyId: parseInt(familyForm.familyId) })
          if (response.data.success) {
            // 更新家庭信息
            showFamilyDialog.value = false
            familyForm.familyId = ''
            ElMessage.success('加入家庭成功')
            // 重新加载数据以获取家庭信息
            await loadCarbonData()
          }
        }
      } catch (error) {
        console.error('家庭账户操作失败:', error)
        ElMessage.error('操作失败: ' + (error.response?.data?.errorMsg || error.message))
      }
    }
    
    const goBack = () => {
      router.go(-1)
    }
    
    const formatNumber = (num) => {
      const n = Number(num)
      return Number.isFinite(n) ? n.toFixed(2) : '0.00'
    }
    
    // 分享碳足迹
    const shareCarbonFootprint = async () => {
      try {
        const userId = localStorage.getItem('userId') || 'anonymous'
        const today = new Date().toISOString().split('T')[0]
        const shareKey = `carbonShareDate:${userId}`
        const lastShare = localStorage.getItem(shareKey)
        if (lastShare === today) {
          ElMessage.warning('今天已分享过碳足迹，请明天再来')
          return
        }
        await virtualWalletAPI.addBalance(20)
        localStorage.setItem(shareKey, today)
        ElMessage.success('分享成功！已发放20环保币')
      } catch (error) {
        ElMessage.error('发放环保币失败：' + (error.response?.data?.errorMsg || error.message))
      }
    }
    
    // 跳转到积分页面
    const goToLoyaltyProgram = () => {
      router.push({ path: '/virtual-wallet', query: { view: 'wallet' } })
    }
    
    // 监听数据变化，重新绘制图表
    watch(() => carbonData.dailyCarbonData, () => {
      drawChart()
    })
    watch(() => frequencyTab.value, async () => {
      await nextTick()
      drawFreqChart()
    })
    watch(() => carbonData.garbageFrequencyStats, () => {
      drawFreqChart()
    }, { deep: true })
    watch(() => goalPercent.value, (nv, ov) => {
      const start = Number(ov) || 0
      const end = Number(nv) || 0
      const duration = 600
      const t0 = performance.now()
      const step = (t) => {
        const p = Math.min(1, (t - t0) / duration)
        animatedPercent.value = Math.round(start + (end - start) * p)
        if (p < 1) requestAnimationFrame(step)
      }
      requestAnimationFrame(step)
    })
    
    onMounted(() => {
      loadCarbonData()
    })
    const scrollTo = (id) => {
      const el = document.getElementById(id)
      if (el) el.scrollIntoView({ behavior: 'smooth', block: 'start' })
    }
    
    return {
      chart,
      freqChart,
      showFamilyDialog,
      frequencyTab,
      collapsedPanels,
      carbonData,
      manualForm,
      familyForm,
      loadCarbonData,
      drawChart,
      drawFreqChart,
      addManualRecord,
      handleFamilyAction,
      goBack,
      formatNumber,
      shareCarbonFootprint,
      goToLoyaltyProgram,
      getGoalStatus,
      animatedPercent,
      goalColor,
      goalStatus,
      goalPercent,
      commonGarbageOptions,
      scrollTo,
      loading
    }
  }
}
</script>

<style scoped>
.carbon-footprint {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: 100vh;
  scroll-behavior: smooth;
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
}

.carbon-nav {
  border-bottom: 1px solid #ebeef5;
}

.compact-kpis {
  display: flex;
  gap: 16px;
  padding: 8px 20px;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  overflow-x: auto;
}

.kpi-item {
  display: flex;
  align-items: baseline;
  gap: 6px;
  white-space: nowrap;
}

.kpi-label {
  color: #909399;
  font-size: 12px;
}

.kpi-value {
  color: #303133;
  font-weight: 600;
}

.summary-card, .chart-card, .family-card, .manual-card, .frequency-card, .recent-card, .suggestions-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.actions-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.summary-card :deep(.el-card__header),
.chart-card :deep(.el-card__header),
.family-card :deep(.el-card__header),
.manual-card :deep(.el-card__header),
.frequency-card :deep(.el-card__header),
.recent-card :deep(.el-card__header),
.suggestions-card :deep(.el-card__header) {
  border-bottom: 1px solid #ebeef5;
  padding: 15px 20px;
}

.summary-card :deep(.el-card__header) h3,
.chart-card :deep(.el-card__header) h3,
.family-card :deep(.el-card__header) h3,
.manual-card :deep(.el-card__header) h3,
.frequency-card :deep(.el-card__header) h3,
.recent-card :deep(.el-card__header) h3,
.suggestions-card :deep(.el-card__header) h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  color: #303133;
}

.summary-content {
  padding: 20px 0;
}

.summary-item {
  text-align: center;
  padding: 20px;
}

.summary-value {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 5px;
}

.summary-label {
  color: #909399;
  font-size: 14px;
}

/* 碳排目标样式 */
.carbon-goal {
  margin: 20px 0;
  padding: 15px;
  background-color: #f0f9eb;
  border-radius: 8px;
  border: 1px solid #e1f3d8;
}

.goal-percent-text {
  margin-top: 8px;
  font-size: 18px;
  font-weight: 700;
  color: #67c23a;
}

.carbon-goal :deep(.el-progress__text) {
  font-size: 16px;
  font-weight: 600;
  color: #67c23a;
}

.carbon-goal h4 {
  margin: 0 0 10px 0;
  color: #67c23a;
}

.goal-details {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
  font-size: 14px;
  color: #606266;
}

.goal-suggestions {
  margin-top: 10px;
  font-size: 14px;
  color: #606266;
}

.scenario-section h4 {
  margin: 0 0 10px 0;
  color: #409eff;
}

.goal-suggestions ul {
  margin: 5px 0 0 0;
  padding-left: 20px;
}

.goal-suggestions li {
  margin-bottom: 3px;
}

/* 场景化碳排对比样式 */
.scenario-comparison {
  margin: 20px 0;
}

.scenario-comparison h4 {
  margin: 0 0 10px 0;
  color: #409eff;
}

.comparison-items {
  margin-top: 10px;
}

.comparison-item {
  margin-bottom: 8px;
  padding: 8px;
  background-color: #ecf5ff;
  border-radius: 4px;
}

.comparison-note {
  font-size: 12px;
  color: #909399;
  margin-left: 5px;
}

.comparison {
  margin-top: 20px;
  padding: 0 20px;
}

.actions {
  display: flex;
  justify-content: flex-end;
  align-items: center;
}

.actions .el-button {
  margin-left: 10px;
}

.points-tip {
  margin-left: 10px;
  font-size: 12px;
  color: #909399;
}

.family-content, .manual-content, .frequency-content, .recent-content {
  padding: 10px 0;
}

.family-content p {
  margin: 10px 0;
}

.dialog-footer {
  text-align: right;
}
</style>