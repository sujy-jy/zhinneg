<template>
  <div class="community">
    <div class="header-row">
      <div class="title">社区环保统计</div>
    </div>
    
    <el-card class="community-info-card" v-if="communityInfo">
      <template #header>
        <h3>{{ communityInfo.communityName }}环保统计</h3>
      </template>
      <div class="community-content">
        <el-row :gutter="20">
          
          <el-col :span="6">
            <div class="stat-item">
              <div class="stat-label">垃圾减量</div>
              <div class="stat-value">{{ communityInfo.currentMonthStats?.wasteReduction || 0 }}kg</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-item">
              <div class="stat-label">碳减排量</div>
              <div class="stat-value">{{ communityInfo.currentMonthStats?.carbonReduction || 0 }}kg</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-item">
              <div class="stat-label">参与率</div>
              <div class="stat-value">{{ communityInfo.currentMonthStats?.participationRate || 0 }}%</div>
            </div>
          </el-col>
        </el-row>
        
        <div class="chart-container">
          <div ref="chartContainer" class="chart-wrapper"></div>
        </div>
        
        <div class="contact-info" v-if="communityInfo.contactInfo">
          <p><strong>联系方式：</strong>{{ communityInfo.contactInfo }}</p>
        </div>
      </div>
    </el-card>
    
    
    
    <el-card class="stats-history-card">
      <template #header>
        <h3>历史统计数据</h3>
      </template>
      <div class="stats-history-content">
        <el-table :data="communityInfo.communityStats" style="width: 100%">
          <el-table-column prop="month" label="月份" />
          <el-table-column prop="wasteReduction" label="垃圾减量(kg)" />
          <el-table-column prop="carbonReduction" label="碳减排量(kg)" />
          <el-table-column prop="participationRate" label="参与率">
            <template #default="scope">
              {{ scope.row.participationRate }}%
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>
    <el-card class="extra-info-card">
      <template #header>
        <h3>社区环保动态</h3>
      </template>
      <el-row :gutter="20">
        <el-col :span="8">
          <div class="extra-block">
            <h4>最新动态</h4>
            <ul>
              <li>本周新增 2 条居民环保打卡</li>
              <li>社区新增投放点维护完成</li>
            </ul>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="extra-block">
            <h4>优秀居民</h4>
            <ul>
              <li>用户A：本月减碳 3.5kg</li>
              <li>用户B：参与 12 次分类</li>
            </ul>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="extra-block">
            <h4>环保提示</h4>
            <ul>
              <li>分类前请清洗可回收物，提升回收质量</li>
              <li>减少一次性用品使用，倡导重复利用</li>
            </ul>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted, nextTick } from 'vue';
import { communityAPI } from '@/api/garbage';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import * as echarts from 'echarts';

export default {
  name: 'Community',
  setup() {
    const router = useRouter();
    const chartContainer = ref(null);
    let chart = null;
    
    // 响应式数据
    const communityInfo = ref({
      communityName: '',
      address: '',
      contactInfo: '',
      communityStats: [],
      currentMonthStats: null
    });
    
    
    
    // 页面加载时获取社区信息
    onMounted(() => {
      loadCommunityInfo();
    });
    
    // 获取社区信息
    const loadCommunityInfo = async () => {
      try {
        const response = await communityAPI.getMyCommunity();
        if (response.data && response.data.success) {
          communityInfo.value = response.data;
          await nextTick();
          drawChart();
        } else {
          ElMessage.error((response.data && response.data.errorMsg) || '获取社区信息失败');
        }
      } catch (error) {
        console.error('获取社区信息失败:', error);
        ElMessage.error('获取社区信息失败');
      }
    };
    
    
    
    // 绘制图表
    const drawChart = () => {
      if (!chartContainer.value || !communityInfo.value.communityStats) return;
      
      // 销毁之前的图表实例
      if (chart) {
        chart.dispose();
      }
      
      // 初始化图表
      chart = echarts.init(chartContainer.value);
      
      // 准备数据
      const stats = communityInfo.value.communityStats;
      const months = stats.map(item => item.month);
      const accuracyData = stats.map(item => item.classificationAccuracy);
      const wasteData = stats.map(item => item.wasteReduction);
      const carbonData = stats.map(item => item.carbonReduction);
      
      // 图表配置
      const option = {
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          data: ['分类准确率', '垃圾减量(kg)', '碳减排量(kg)']
        },
        xAxis: {
          type: 'category',
          data: months
        },
        yAxis: [
          {
            type: 'value',
            name: '准确率(%)'
          },
          {
            type: 'value',
            name: '减量(kg)'
          }
        ],
        series: [
          {
            name: '分类准确率',
            type: 'line',
            data: accuracyData,
            smooth: true
          },
          {
            name: '垃圾减量(kg)',
            type: 'bar',
            yAxisIndex: 1,
            data: wasteData
          },
          {
            name: '碳减排量(kg)',
            type: 'bar',
            yAxisIndex: 1,
            data: carbonData
          }
        ]
      };
      
      // 设置图表配置
      chart.setOption(option);
      
      // 监听窗口大小变化，自适应图表
      window.addEventListener('resize', () => {
        chart.resize();
      });
    };
    
    // 返回上一页
    
    
    
    
    
    
    return {
      communityInfo,
      chartContainer,
      
    };
  }
};
</script>

<style scoped>
.community {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: 100vh;
}

.community-info-card,
.stats-history-card {
  margin-top: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}
.extra-info-card { margin-top: 20px; border-radius: 12px; }
.extra-block { background: #fff; border-radius: 8px; padding: 12px; box-shadow: 0 1px 4px rgba(0,0,0,0.08); }
.header-row { display: flex; justify-content: space-between; align-items: center; }
.title { font-size: 20px; font-weight: 600; }

.community-info-card :deep(.el-card__header),
.stats-history-card :deep(.el-card__header) {
  border-bottom: 1px solid #ebeef5;
  padding: 15px 20px;
}

.community-info-card :deep(.el-card__header) h3,
.stats-history-card :deep(.el-card__header) h3 {
  margin: 0;
  color: #303133;
  display: inline-block;
}

.stat-item {
  text-align: center;
  padding: 20px;
  background: linear-gradient(135deg, #ecf5ff 0%, #d9ecff 100%);
  border-radius: 8px;
  margin-bottom: 15px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s ease;
}

.stat-item:hover {
  transform: translateY(-5px);
}

.stat-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 5px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
}

.contact-info {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.contact-info p {
  font-size: 16px;
  color: #606266;
}

.chart-container {
  margin: 20px 0;
}

.chart-wrapper {
  width: 100%;
  height: 400px;
}

 
</style>