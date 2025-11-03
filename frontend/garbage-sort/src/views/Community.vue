<template>
  <div class="community">
    <el-page-header @back="goBack" content="社区环保统计" />
    
    <el-card class="community-info-card" v-if="communityInfo">
      <template #header>
        <h3>{{ communityInfo.communityName }}环保统计</h3>
      </template>
      <div class="community-content">
        <el-row :gutter="20">
          <el-col :span="6">
            <div class="stat-item">
              <div class="stat-label">分类准确率</div>
              <div class="stat-value">{{ communityInfo.currentMonthStats?.classificationAccuracy || 0 }}%</div>
            </div>
          </el-col>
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
    
    <el-card class="ranking-card">
      <template #header>
        <div class="ranking-header">
          <h3>社区环保排名</h3>
          <el-select v-model="selectedMonth" @change="loadCommunityRanking" placeholder="选择月份" style="width: 150px;">
            <el-option
              v-for="item in monthOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value">
            </el-option>
          </el-select>
        </div>
      </template>
      <div class="ranking-content">
        <el-table :data="communityRanking" style="width: 100%" :row-class-name="rankingRowClassName">
          <el-table-column type="index" label="排名" width="80" />
          <el-table-column prop="communityName" label="社区名称" />
          <el-table-column prop="classificationAccuracy" label="分类准确率">
            <template #default="scope">
              {{ scope.row.classificationAccuracy }}%
            </template>
          </el-table-column>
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
    
    <el-card class="stats-history-card">
      <template #header>
        <h3>历史统计数据</h3>
      </template>
      <div class="stats-history-content">
        <el-table :data="communityInfo.communityStats" style="width: 100%">
          <el-table-column prop="month" label="月份" />
          <el-table-column prop="classificationAccuracy" label="分类准确率">
            <template #default="scope">
              {{ scope.row.classificationAccuracy }}%
            </template>
          </el-table-column>
          <el-table-column prop="wasteReduction" label="垃圾减量(kg)" />
          <el-table-column prop="carbonReduction" label="碳减排量(kg)" />
          <el-table-column prop="participationRate" label="参与率">
            <template #default="scope">
              {{ scope.row.participationRate }}%
            </template>
          </el-table-column>
          <el-table-column prop="ranking" label="排名" />
        </el-table>
      </div>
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
    
    const communityRanking = ref([]);
    const selectedMonth = ref('');
    const monthOptions = ref([]);
    
    // 初始化月份选项
    const initMonthOptions = () => {
      const currentDate = new Date();
      const currentYear = currentDate.getFullYear();
      const currentMonth = currentDate.getMonth();
      
      // 生成最近12个月的选项
      for (let i = 0; i < 12; i++) {
        const date = new Date(currentYear, currentMonth - i, 1);
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const value = `${year}-${month}`;
        const label = `${year}年${month}月`;
        
        monthOptions.value.push({
          value,
          label
        });
      }
      
      // 设置默认选中月份为当前月份
      selectedMonth.value = `${currentYear}-${String(currentMonth + 1).padStart(2, '0')}`;
    };
    
    // 页面加载时获取社区信息
    onMounted(() => {
      initMonthOptions();
      loadCommunityInfo();
      loadCommunityRanking();
    });
    
    // 获取社区信息
    const loadCommunityInfo = async () => {
      try {
        // 这里应该根据用户所在社区获取信息，暂时写死为阳光小区
        const communityName = '阳光小区';
        const response = await communityAPI.getCommunityInfo(communityName);
        if (response.data.success) {
          communityInfo.value = response.data;
          // 等待DOM更新后绘制图表
          await nextTick();
          drawChart();
        } else {
          ElMessage.error(response.data.errorMsg || '获取社区信息失败');
        }
      } catch (error) {
        console.error('获取社区信息失败:', error);
        ElMessage.error('获取社区信息失败');
      }
    };
    
    // 获取社区排名
    const loadCommunityRanking = async () => {
      try {
        const response = await communityAPI.getCommunityRanking(selectedMonth.value);
        // 这里需要根据实际返回的数据结构处理
        if (response.data) {
          communityRanking.value = response.data || [];
        }
      } catch (error) {
        console.error('获取社区排名失败:', error);
        ElMessage.error('获取社区排名失败');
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
    const goBack = () => {
      router.go(-1);
    };
    
    // 排名表格行样式
    const rankingRowClassName = ({ row, rowIndex }) => {
      if (rowIndex === 0) {
        return 'first-place';
      } else if (rowIndex === 1) {
        return 'second-place';
      } else if (rowIndex === 2) {
        return 'third-place';
      }
      return '';
    };
    
    return {
      communityInfo,
      communityRanking,
      selectedMonth,
      monthOptions,
      chartContainer,
      goBack,
      rankingRowClassName,
      loadCommunityRanking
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
.ranking-card,
.stats-history-card {
  margin-top: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.community-info-card :deep(.el-card__header),
.ranking-card :deep(.el-card__header),
.stats-history-card :deep(.el-card__header) {
  border-bottom: 1px solid #ebeef5;
  padding: 15px 20px;
}

.community-info-card :deep(.el-card__header) h3,
.ranking-card :deep(.el-card__header) h3,
.stats-history-card :deep(.el-card__header) h3 {
  margin: 0;
  color: #303133;
  display: inline-block;
}

.ranking-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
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

:deep(.first-place) {
  background-color: #fff6f0;
  color: #e6a23c;
  font-weight: bold;
}

:deep(.second-place) {
  background-color: #f4f4f5;
  color: #909399;
  font-weight: bold;
}

:deep(.third-place) {
  background-color: #fdf6ec;
  color: #e6a23c;
  font-weight: bold;
}
</style>