<template>
  <div class="community-container">
    <!-- 顶部 Banner -->
    <div class="community-header">
      <div class="header-overlay"></div>
      <div class="header-content">
        <h1 class="animate__animated animate__fadeInDown">{{ communityInfo.communityName || '绿色社区' }}</h1>
        <p class="slogan animate__animated animate__fadeInUp">共建绿色家园，共享低碳生活</p>
        
        <div class="header-stats animate__animated animate__fadeInUp" v-if="communityInfo.currentMonthStats">
          <div class="stat-item">
            <div class="stat-num">{{ communityInfo.currentMonthStats.wasteReduction || 0 }}</div>
            <div class="stat-label">本月减排 (kg)</div>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <div class="stat-num">{{ communityInfo.currentMonthStats.carbonReduction || 0 }}</div>
            <div class="stat-label">碳减排量 (kg)</div>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <div class="stat-num">{{ communityInfo.currentMonthStats.participationRate || 0 }}</div>
            <div class="stat-label">参与人数</div>
          </div>
        </div>
      </div>
    </div>

    <div class="main-content">
      <el-row :gutter="24">
        <!-- 活动列表 (全宽) -->
        <el-col :xs="24" :lg="24">
          <div class="section-title">
            <el-icon><Flag /></el-icon> 社区活动
          </div>
          <div v-loading="loadingActivities" class="activity-list">
            <el-empty v-if="activities.length === 0" description="暂无精彩活动" />
            <div v-else class="activity-grid">
              <el-card 
                v-for="item in activities" 
                :key="item.id" 
                class="activity-card animate__animated animate__fadeIn"
                :body-style="{ padding: '0px' }"
                shadow="hover"
              >
                <div class="card-content">
                  <div class="activity-date-badge">
                    <div class="month">{{ getMonth(item.startTime) }}月</div>
                    <div class="day">{{ getDay(item.startTime) }}</div>
                  </div>
                  
                  <div class="activity-main">
                    <div class="activity-header">
                      <h3 class="title">{{ item.title }}</h3>
                      <el-tag :type="getActivityStatusType(item)" size="small" effect="dark">
                        {{ getActivityStatusText(item) }}
                      </el-tag>
                    </div>
                    
                    <div class="activity-info">
                      <p><el-icon><UserFilled /></el-icon> 发布者：社区管理员</p>
                      <p><el-icon><Clock /></el-icon> {{ formatTimeRange(item.startTime, item.endTime) }}</p>
                      <p><el-icon><Location /></el-icon> {{ item.location }}</p>
                      <p class="desc" v-if="item.description">{{ truncate(item.description, 100) }}</p>
                    </div>
                    
                    <div class="activity-footer">
                      <span class="participants">
                         <el-icon><User /></el-icon> 
                         已报名 <span class="highlight">{{ item.signupCount || 0 }}</span> 人
                         <span v-if="item.maxParticipants"> / 限 {{ item.maxParticipants }} 人</span>
                      </span>
                      
                      <div class="action-btn">
                        <!-- 未报名或已取消 -->
                        <el-button 
                          v-if="signupStatus[item.id] === undefined || signupStatus[item.id] === -1 || signupStatus[item.id] === 4" 
                          type="primary" 
                          round
                          :disabled="getActivityStatusText(item) === '已结束'"
                          :loading="actionLoading === item.id"
                          @click="handleSignup(item)"
                        >
                          立即报名
                        </el-button>

                        <!-- 已报名，未打卡 -->
                        <template v-else-if="signupStatus[item.id] === 0">
                            <el-button 
                              v-if="getActivityStatusText(item) === '进行中'"
                              type="warning" 
                              round
                              :loading="actionLoading === item.id"
                              @click="handleCheckIn(item)"
                            >
                              立即打卡
                            </el-button>
                            <el-button 
                              v-else
                              type="success" 
                              plain 
                              round
                              :loading="actionLoading === item.id"
                              @click="handleCancel(item)"
                            >
                              <el-icon><Check /></el-icon> 已报名
                            </el-button>
                        </template>

                        <!-- 已打卡/审核中 -->
                        <el-button 
                          v-else-if="signupStatus[item.id] === 1" 
                          type="warning" 
                          plain 
                          round
                          disabled
                        >
                          审核中
                        </el-button>

                        <!-- 已完成 -->
                         <el-button 
                          v-else-if="signupStatus[item.id] === 2" 
                          type="success" 
                          round
                          disabled
                        >
                          已完成
                        </el-button>
                        
                        <!-- 已拒绝 -->
                         <el-button 
                          v-else-if="signupStatus[item.id] === 3" 
                          type="danger" 
                          plain 
                          round
                          disabled
                        >
                          打卡被拒
                        </el-button>
                      </div>
                    </div>
                  </div>
                </div>
              </el-card>
            </div>
            
            <div class="pagination-wrapper">
               <el-pagination
                  background
                  layout="prev, pager, next"
                  :total="totalActivities"
                  :page-size="pageSize"
                  :current-page="currentPage"
                  @current-change="handlePageChange"
               />
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue';
import { useStore } from 'vuex';
import { communityAPI } from '@/api/garbage';
import { ElMessage, ElMessageBox } from 'element-plus';
import axios from 'axios';
import { 
  Flag, UserFilled, Clock, Location, User, Check
} from '@element-plus/icons-vue';

export default {
  name: 'Community',
  components: { 
    Flag, UserFilled, Clock, Location, User, Check
  },
  setup() {
    const store = useStore();
    
    // 数据状态
    const communityInfo = ref({});
    const activities = ref([]);
    const loadingActivities = ref(false);
    const actionLoading = ref(null);
    
    // 报名状态字典: { activityId: status }
    const signupStatus = ref({});

    // 分页
    const currentPage = ref(1);
    const pageSize = ref(10);
    const totalActivities = ref(0);

    onMounted(() => {
      document.title = '社区活动 - 绿源智分';
      loadCommunityInfo();
    });
    
    const loadCommunityInfo = async () => {
      try {
        const response = await communityAPI.getMyCommunity();
        if (response.data && response.data.success) {
          communityInfo.value = response.data;
          if (communityInfo.value.id) {
            loadActivities(communityInfo.value.id);
          }
        }
      } catch (error) {
        console.error('获取社区信息失败:', error);
      }
    };

    const loadActivities = async (communityId) => {
      loadingActivities.value = true;
      try {
        const res = await communityAPI.getActivities(communityId, currentPage.value - 1, pageSize.value);
        activities.value = res.data.content || [];
        totalActivities.value = res.data.totalElements || 0;
        
        // 并行加载报名状态
        if (activities.value.length > 0) {
          activities.value.forEach(item => checkSignupStatus(item.id));
        }
      } catch (error) {
        console.error('加载活动失败', error);
      } finally {
        loadingActivities.value = false;
      }
    };

    const checkSignupStatus = async (activityId) => {
      try {
        const res = await communityAPI.getSignupStatus(activityId);
        if (res.data && res.data.success) {
          signupStatus.value[activityId] = res.data.status;
        }
      } catch (error) {
        console.error(`获取活动 ${activityId} 状态失败`, error);
      }
    };

    const handleSignup = async (item) => {
      try {
        await ElMessageBox.confirm(`确定要报名参加"${item.title}"吗？`, '报名确认', {
          confirmButtonText: '确定报名',
          cancelButtonText: '再想想',
          type: 'info'
        });
        
        actionLoading.value = item.id;
        // 注意：使用 axios 直接调用，因为 communityAPI 可能没有更新对应的方法（假设）
        // 或者使用之前看到的路径 /api/community/activity/signup
        const res = await axios.post('/api/community/activity/signup', null, {
            params: { activityId: item.id }
        });
        
        if (res.data && res.data.success) {
          ElMessage.success('报名成功！');
          checkSignupStatus(item.id);
          item.signupCount = (item.signupCount || 0) + 1;
        } else {
          ElMessage.error(res.data.message || '报名失败');
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error.message || '操作失败');
        }
      } finally {
        actionLoading.value = null;
      }
    };

    const handleCheckIn = async (item) => {
      try {
        const { value: proof } = await ElMessageBox.prompt('请输入打卡备注或凭证链接（可选）', '活动打卡', {
          confirmButtonText: '提交打卡',
          cancelButtonText: '取消',
        });
        
        actionLoading.value = item.id;
        const res = await axios.post('/api/community/activity/check-in', null, {
            params: { activityId: item.id, proofUrl: proof }
        });

        if (res.data && res.data.success) {
          ElMessage.success('打卡提交成功，请等待审核');
          checkSignupStatus(item.id);
        } else {
          ElMessage.error(res.data.message || '打卡失败');
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error.message || '操作失败');
        }
      } finally {
        actionLoading.value = null;
      }
    };

    const handleCancel = async (item) => {
       try {
        await ElMessageBox.confirm(`确定要取消"${item.title}"的报名吗？`, '取消确认', {
          confirmButtonText: '确定取消',
          cancelButtonText: '保留报名',
          type: 'warning'
        });
        
        actionLoading.value = item.id;
        const res = await axios.delete(`/api/community/activity/signup/${item.id}`);
        
        if (res.data && res.data.success) {
          ElMessage.success('已取消报名');
          checkSignupStatus(item.id);
          item.signupCount = Math.max(0, (item.signupCount || 0) - 1);
        } else {
          ElMessage.error(res.data.message || '取消失败');
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error.message || '操作失败');
        }
      } finally {
        actionLoading.value = null;
      }
    };

    const handlePageChange = (page) => {
      currentPage.value = page;
      if (communityInfo.value.id) {
        loadActivities(communityInfo.value.id);
      }
    };

    // 辅助函数
    const formatTimeRange = (start, end) => {
      if (!start || !end) return '';
      const s = new Date(start);
      const e = new Date(end);
      return `${s.getHours()}:${String(s.getMinutes()).padStart(2, '0')} - ${e.getHours()}:${String(e.getMinutes()).padStart(2, '0')}`;
    };

    const getMonth = (dt) => new Date(dt).getMonth() + 1;
    const getDay = (dt) => new Date(dt).getDate();
    
    const truncate = (str, len) => {
      if (!str) return '';
      return str.length > len ? str.substring(0, len) + '...' : str;
    };

    const getActivityStatus = (activity) => {
      const now = new Date();
      const start = new Date(activity.startTime);
      const end = new Date(activity.endTime);
      if (now < start) return { text: '未开始', type: 'info' };
      if (now > end) return { text: '已结束', type: 'danger' };
      return { text: '进行中', type: 'success' };
    };

    const getActivityStatusText = (item) => getActivityStatus(item).text;
    const getActivityStatusType = (item) => getActivityStatus(item).type;

    return {
      communityInfo,
      activities,
      loadingActivities,
      actionLoading,
      signupStatus,
      currentPage,
      pageSize,
      totalActivities,
      handleSignup,
      handleCheckIn,
      handleCancel,
      handlePageChange,
      formatTimeRange,
      getMonth,
      getDay,
      truncate,
      getActivityStatusText,
      getActivityStatusType
    };
  }
};
</script>

<style scoped>
.community-container {
  min-height: 100vh;
  background-color: #f0f7f4;
  padding-bottom: 40px;
}

/* Header */
.community-header {
  position: relative;
  height: 200px;
  background: linear-gradient(135deg, #4caf50 0%, #81c784 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
  margin-bottom: 30px;
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.2);
}

.header-content {
  position: relative;
  z-index: 2;
  width: 100%;
  max-width: 1200px;
}

.community-header h1 {
  font-size: 2.5rem;
  margin-bottom: 10px;
  font-weight: 600;
  text-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.slogan {
  font-size: 1.1rem;
  opacity: 0.9;
  margin-bottom: 25px;
}

.header-stats {
  display: flex;
  justify-content: center;
  align-items: center;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(5px);
  padding: 15px 30px;
  border-radius: 50px;
  display: inline-flex;
}

.stat-item {
  padding: 0 20px;
}

.stat-num {
  font-size: 1.5rem;
  font-weight: bold;
}

.stat-label {
  font-size: 0.8rem;
  opacity: 0.9;
}

.stat-divider {
  width: 1px;
  height: 30px;
  background: rgba(255, 255, 255, 0.3);
}

/* Main Content */
.main-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.section-title {
  font-size: 1.2rem;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

/* Activity Card */
.activity-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.activity-card {
  border-radius: 12px;
  border: none;
  overflow: hidden;
  transition: transform 0.3s, box-shadow 0.3s;
}

.activity-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0,0,0,0.05);
}

.card-content {
  display: flex;
  padding: 20px;
  position: relative;
}

.activity-date-badge {
  background: #e8f5e9;
  color: #2e7d32;
  padding: 10px 15px;
  border-radius: 8px;
  text-align: center;
  margin-right: 20px;
  height: fit-content;
  min-width: 60px;
}

.activity-date-badge .month {
  font-size: 0.9rem;
  font-weight: bold;
}

.activity-date-badge .day {
  font-size: 1.8rem;
  font-weight: 800;
  line-height: 1.2;
}

.activity-main {
  flex: 1;
}

.activity-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}

.activity-header .title {
  margin: 0;
  font-size: 1.1rem;
  color: #333;
}

.activity-info p {
  margin: 5px 0;
  color: #666;
  font-size: 0.9rem;
  display: flex;
  align-items: center;
  gap: 6px;
}

.activity-info .desc {
  color: #999;
  margin-top: 8px;
}

.activity-footer {
  margin-top: 15px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px solid #eee;
  padding-top: 12px;
}

.participants {
  font-size: 0.9rem;
  color: #666;
  display: flex;
  align-items: center;
  gap: 5px;
}

.participants .highlight {
  color: #4caf50;
  font-weight: bold;
}

/* Pagination */
.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

/* Responsive */
@media (max-width: 768px) {
  .activity-grid {
    grid-template-columns: 1fr;
  }

  .card-content {
    flex-direction: column;
  }
  
  .activity-date-badge {
    margin-bottom: 15px;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
    width: 100%;
  }
  
  .activity-date-badge .day {
    font-size: 1.2rem;
  }
  
  .community-header h1 {
    font-size: 1.8rem;
  }
}

/* 简单动画补充 */
.animate__animated {
  animation-duration: 1s;
  animation-fill-mode: both;
}
.animate__fadeIn {
  animation-name: fadeIn;
}
.animate__fadeInDown {
  animation-name: fadeInDown;
}
.animate__fadeInUp {
  animation-name: fadeInUp;
}
@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}
@keyframes fadeInDown {
  from { opacity: 0; transform: translate3d(0, -20px, 0); }
  to { opacity: 1; transform: translate3d(0, 0, 0); }
}
@keyframes fadeInUp {
  from { opacity: 0; transform: translate3d(0, 20px, 0); }
  to { opacity: 1; transform: translate3d(0, 0, 0); }
}
</style>