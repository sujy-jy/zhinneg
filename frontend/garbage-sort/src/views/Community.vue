<template>
  <div class="community">
    <el-page-header @back="goBack" content="社区环保统计" />
    
    <el-card class="community-info-card" v-if="communityInfo">
      <template #header>
        <h3>{{ communityInfo.communityName }}环保统计</h3>
      </template>
      <div class="community-content">
        <el-row :gutter="20">
          <el-col :span="8">
            <div class="stat-item">
              <div class="stat-label">分类准确率</div>
              <div class="stat-value">{{ communityInfo.currentMonthStats?.classificationAccuracy || 0 }}%</div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="stat-item">
              <div class="stat-label">垃圾减量</div>
              <div class="stat-value">{{ communityInfo.currentMonthStats?.wasteReduction || 0 }}kg</div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="stat-item">
              <div class="stat-label">碳减排量</div>
              <div class="stat-value">{{ communityInfo.currentMonthStats?.carbonReduction || 0 }}kg</div>
            </div>
          </el-col>
        </el-row>
        
        <div class="contact-info" v-if="communityInfo.contactInfo">
          <p><strong>联系方式：</strong>{{ communityInfo.contactInfo }}</p>
        </div>
      </div>
    </el-card>
    
    <el-card class="ranking-card">
      <template #header>
        <h3>社区环保排名</h3>
      </template>
      <div class="ranking-content">
        <el-table :data="communityRanking" style="width: 100%">
          <el-table-column type="index" label="排名" width="80" />
          <el-table-column prop="communityName" label="社区名称" />
          <el-table-column prop="classificationAccuracy" label="分类准确率">
            <template #default="scope">
              {{ scope.row.classificationAccuracy }}%
            </template>
          </el-table-column>
          <el-table-column prop="wasteReduction" label="垃圾减量(kg)" />
          <el-table-column prop="carbonReduction" label="碳减排量(kg)" />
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
          <el-table-column prop="ranking" label="排名" />
        </el-table>
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue';
import { communityAPI } from '@/api/garbage';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';

export default {
  name: 'Community',
  setup() {
    const router = useRouter();
    
    // 响应式数据
    const communityInfo = ref({
      communityName: '',
      address: '',
      contactInfo: '',
      communityStats: [],
      currentMonthStats: null
    });
    
    const communityRanking = ref([]);
    
    // 页面加载时获取社区信息
    onMounted(() => {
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
        // 获取当前月份
        const currentDate = new Date();
        const month = `${currentDate.getFullYear()}-${String(currentDate.getMonth() + 1).padStart(2, '0')}`;
        const response = await communityAPI.getCommunityRanking(month);
        // 这里需要根据实际返回的数据结构处理
        if (response.data) {
          communityRanking.value = response.data || [];
        }
      } catch (error) {
        console.error('获取社区排名失败:', error);
        ElMessage.error('获取社区排名失败');
      }
    };
    
    // 返回上一页
    const goBack = () => {
      router.go(-1);
    };
    
    return {
      communityInfo,
      communityRanking,
      goBack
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
}

.stat-item {
  text-align: center;
  padding: 20px;
  background: linear-gradient(135deg, #ecf5ff 0%, #d9ecff 100%);
  border-radius: 8px;
  margin-bottom: 15px;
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
</style>