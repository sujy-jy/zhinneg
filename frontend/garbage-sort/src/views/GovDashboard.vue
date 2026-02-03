<template>
  <div class="gov-dashboard">
    <div class="header">
      <h1>城市垃圾分类数据驾驶舱</h1>
      <p>City Waste Management Command Center</p>
    </div>
    
    <div class="dashboard-grid">
      <!-- Row 1: Key Metrics -->
      <div class="metric-card">
        <h3>今日回收总量</h3>
        <div class="value">12,450 <span class="unit">kg</span></div>
        <div class="trend up">+5.2% 较昨日</div>
      </div>
      <div class="metric-card">
        <h3>分类准确率</h3>
        <div class="value">94.8 <span class="unit">%</span></div>
        <div class="trend up">+1.1% 较上周</div>
      </div>
      <div class="metric-card">
        <h3>碳减排贡献</h3>
        <div class="value">8,320 <span class="unit">kg CO₂</span></div>
        <div class="trend up">+12.4% 较昨日</div>
      </div>
      
      <!-- Row 2: Charts -->
      <div class="chart-container large">
        <h3>各区回收量趋势</h3>
        <div ref="lineChart" class="chart"></div>
      </div>
      
      <div class="chart-container small">
        <h3>垃圾成分占比</h3>
        <div ref="pieChart" class="chart"></div>
      </div>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts';
import { onMounted, ref } from 'vue';

export default {
  name: 'GovDashboard',
  setup() {
    const lineChart = ref(null);
    const pieChart = ref(null);

    onMounted(() => {
      initCharts();
    });

    const initCharts = () => {
      // Pie Chart
      const pie = echarts.init(pieChart.value);
      pie.setOption({
        tooltip: { trigger: 'item' },
        legend: { top: '5%', left: 'center', textStyle: { color: '#fff' } },
        series: [
          {
            name: '垃圾成分',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: { borderRadius: 10, borderColor: '#1e293b', borderWidth: 2 },
            label: { show: false, position: 'center' },
            emphasis: { label: { show: true, fontSize: 20, fontWeight: 'bold', color: '#fff' } },
            data: [
              { value: 1048, name: '可回收物', itemStyle: { color: '#4ade80' } },
              { value: 735, name: '厨余垃圾', itemStyle: { color: '#facc15' } },
              { value: 580, name: '其他垃圾', itemStyle: { color: '#94a3b8' } },
              { value: 484, name: '有害垃圾', itemStyle: { color: '#f87171' } }
            ]
          }
        ]
      });

      // Line Chart
      const line = echarts.init(lineChart.value);
      line.setOption({
        tooltip: { trigger: 'axis' },
        legend: { textStyle: { color: '#fff' } },
        xAxis: { 
          type: 'category', 
          data: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'],
          axisLabel: { color: '#94a3b8' }
        },
        yAxis: { 
          type: 'value',
          axisLabel: { color: '#94a3b8' },
          splitLine: { lineStyle: { color: '#334155' } }
        },
        series: [
          { data: [820, 932, 901, 934, 1290, 1330, 1320], type: 'line', smooth: true, name: '朝阳区', itemStyle: { color: '#38bdf8' } },
          { data: [620, 732, 701, 734, 1090, 1130, 1120], type: 'line', smooth: true, name: '海淀区', itemStyle: { color: '#818cf8' } }
        ]
      });
      
      window.addEventListener('resize', () => {
        pie.resize();
        line.resize();
      });
    };

    return { lineChart, pieChart };
  }
}
</script>

<style scoped>
.gov-dashboard {
  background: #0f172a;
  min-height: 100vh;
  padding: 20px;
  color: white;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}
.header { text-align: center; margin-bottom: 30px; }
.header h1 { font-size: 2.5rem; color: #38bdf8; margin: 0; text-shadow: 0 0 10px rgba(56, 189, 248, 0.5); }
.header p { color: #94a3b8; letter-spacing: 2px; text-transform: uppercase; margin-top: 10px; }

.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.metric-card {
  background: #1e293b;
  padding: 25px;
  border-radius: 16px;
  border: 1px solid #334155;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  transition: transform 0.2s;
}
.metric-card:hover { transform: translateY(-5px); }
.metric-card h3 { color: #94a3b8; font-size: 1rem; margin: 0 0 15px 0; }
.metric-card .value { font-size: 2.5rem; font-weight: bold; color: #f8fafc; }
.metric-card .unit { font-size: 1rem; color: #64748b; margin-left: 5px; }
.metric-card .trend { margin-top: 15px; font-size: 0.9rem; display: flex; align-items: center; }
.metric-card .trend.up { color: #4ade80; }

.chart-container {
  background: #1e293b;
  padding: 25px;
  border-radius: 16px;
  border: 1px solid #334155;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
}
.chart-container.large { grid-column: span 2; }
.chart-container h3 { margin: 0 0 20px 0; color: #e2e8f0; font-size: 1.2rem; }
.chart { height: 350px; width: 100%; }

@media (max-width: 992px) {
  .dashboard-grid { grid-template-columns: 1fr; }
  .chart-container.large { grid-column: span 1; }
}
</style>
