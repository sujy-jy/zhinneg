<template>
  <div class="regional-page">
    <div class="page-header">
      <div class="header-content">
        <el-button class="back-btn" circle @click="goBack">
          <el-icon><Back /></el-icon>
        </el-button>
        <div class="header-text">
          <h1>区域化垃圾分类</h1>
          <p>了解您所在区域的垃圾分类政策与投放点</p>
        </div>
        <div class="header-decoration">
          <div class="leaf leaf-1">🌿</div>
          <div class="leaf leaf-2">🍃</div>
          <div class="leaf leaf-3">🌱</div>
        </div>
      </div>
    </div>
    
    <div class="page-content">
      <el-row :gutter="20">
        <el-col :xs="24" :lg="8">
          <el-card class="region-info-card" shadow="hover" v-if="regionInfo">
            <template #header>
              <div class="card-header">
                <el-icon class="card-icon"><Location /></el-icon>
                <span>{{ regionInfo.regionName }}分类规则</span>
              </div>
            </template>
            <div class="region-content">
              <div class="region-badge">
                <span class="badge-icon">📋</span>
                <span class="badge-text">分类政策</span>
              </div>
              <p class="rule-text">{{ regionInfo.classificationRule }}</p>
              <div class="region-stats">
                <div class="stat-item">
                  <span class="stat-value">{{ regionInfo.disposalPoints?.length || 0 }}</span>
                  <span class="stat-label">投放点</span>
                </div>
                <div class="stat-item">
                  <span class="stat-value">{{ regionInfo.appointments?.length || 0 }}</span>
                  <span class="stat-label">我的预约</span>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
        
        <el-col :xs="24" :lg="16">
          <el-card class="disposal-points-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <el-icon class="card-icon"><OfficeBuilding /></el-icon>
                <span>附近投放点</span>
                <el-tag type="success" effect="dark" size="small" class="header-tag">
                  {{ regionInfo.disposalPoints?.length || 0 }} 个
                </el-tag>
              </div>
            </template>
            <div class="disposal-points-content">
              <el-table :data="regionInfo.disposalPoints" style="width: 100%" stripe>
                <el-table-column prop="pointName" label="投放点名称" min-width="120">
                  <template #default="scope">
                    <div class="point-name">
                      <el-icon><Position /></el-icon>
                      {{ scope.row.pointName }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="address" label="地址" min-width="150" />
                <el-table-column label="营运时间" min-width="180">
                  <template #default="scope">
                    <div v-if="scope.row.operatingHours" class="operating-hours">
                      <el-tag 
                        v-for="(time, type) in parseOperatingHours(scope.row.operatingHours)" 
                        :key="type"
                        size="small" 
                        :type="getTimeTagType(type)"
                        class="time-tag"
                      >
                        {{ type }}: {{ time }}
                      </el-tag>
                    </div>
                    <span v-else class="no-info">暂无信息</span>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="100" fixed="right">
                  <template #default="scope">
                    <el-button type="success" size="small" plain @click="showAppointmentDialog(scope.row)">
                      <el-icon><Calendar /></el-icon>
                      预约
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <el-card class="appointments-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <el-icon class="card-icon"><Calendar /></el-icon>
            <span>我的预约</span>
            <el-tag type="warning" effect="dark" size="small" class="header-tag">
              {{ regionInfo.appointments?.length || 0 }} 条
            </el-tag>
          </div>
        </template>
        <div class="appointments-content">
          <el-table :data="regionInfo.appointments" style="width: 100%" stripe v-if="regionInfo.appointments?.length">
            <el-table-column prop="disposalPointName" label="投放点" min-width="150">
              <template #default="scope">
                <div class="appointment-point">
                  <el-icon><Position /></el-icon>
                  {{ scope.row.disposalPointName }}
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="appointmentTime" label="预约时间" min-width="180">
              <template #default="scope">
                <div class="appointment-time">
                  <el-icon><Clock /></el-icon>
                  {{ formatDateTime(scope.row.appointmentTime) }}
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="garbageType" label="垃圾类型" width="120">
              <template #default="scope">
                <el-tag :type="getGarbageTagType(scope.row.garbageType)" effect="light">
                  {{ scope.row.garbageType }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)" effect="dark">
                  {{ scope.row.status }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="scope">
                <el-button type="danger" size="small" plain @click="cancelAppointment(scope.row.id)">
                  <el-icon><Close /></el-icon>
                  取消
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-else description="暂无预约记录" :image-size="100">
            <template #image>
              <div class="empty-icon">📅</div>
            </template>
          </el-empty>
        </div>
      </el-card>
    </div>
    
    <el-dialog 
      title="预约投放" 
      v-model="appointmentDialogVisible" 
      width="450px"
      class="appointment-dialog"
      :close-on-click-modal="false"
    >
      <div class="dialog-header-decoration">
        <span class="deco-leaf">🌿</span>
        <span class="deco-text">预约信息</span>
        <span class="deco-leaf">🍃</span>
      </div>
      <el-form :model="appointmentForm" label-width="80px" class="appointment-form">
         <el-form-item label="投放点">
           <el-input v-model="appointmentForm.disposalPointName" disabled>
             <template #prefix>
               <el-icon><Position /></el-icon>
             </template>
           </el-input>
         </el-form-item>
        <el-form-item label="预约时间">
          <el-date-picker
            v-model="appointmentForm.appointmentTime"
            type="datetime"
            placeholder="选择日期时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="垃圾类型">
          <el-select v-model="appointmentForm.garbageType" placeholder="请选择" style="width: 100%">
            <el-option label="♻️ 大件垃圾" value="大件垃圾"></el-option>
            <el-option label="⚠️ 有害垃圾" value="有害垃圾"></el-option>
            <el-option label="📦 其他" value="其他"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="appointmentDialogVisible = false" round>取 消</el-button>
          <el-button type="primary" @click="createAppointment" round class="confirm-btn">
            确 定 预 约
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue';
import { regionalAPI } from '@/api/garbage';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { Back, Location, OfficeBuilding, Calendar, Timer, Clock, Close, Position } from '@element-plus/icons-vue';

export default {
  name: 'Regional',
  components: {
    Back,
    Location,
    OfficeBuilding,
    Calendar,
    Timer,
    Clock,
    Close,
    Position
  },
  setup() {
    const router = useRouter();
    
    const regionInfo = ref({
      regionName: '',
      classificationRule: '',
      disposalPoints: [],
      appointments: []
    });
    
    const appointmentDialogVisible = ref(false);
    const appointmentForm = reactive({
      disposalPointId: null,
      disposalPointName: '',
      appointmentTime: '',
      garbageType: ''
    });
    
    onMounted(() => {
      loadRegionalInfo();
    });
    
    const loadRegionalInfo = async () => {
      try {
        const regionName = '上海';
        const userId = localStorage.getItem('userId') || 'anonymous';
        const response = await regionalAPI.getRegionalInfo(regionName, userId);
        if (response.data && response.data.success) {
          const data = response.data;
          regionInfo.value = {
            ...data,
            disposalPoints: Array.isArray(data.disposalPoints) ? data.disposalPoints : [],
            appointments: Array.isArray(data.appointments) ? data.appointments : []
          };
        } else {
          ElMessage.error((response.data && response.data.errorMsg) || '获取区域化信息失败');
        }
      } catch (error) {
        console.error('获取区域化信息失败:', error);
        ElMessage.error('获取区域化信息失败');
      }
    };
    
    const showAppointmentDialog = (disposalPoint) => {
      appointmentForm.disposalPointId = disposalPoint.id;
      appointmentForm.disposalPointName = disposalPoint.pointName;
      appointmentForm.appointmentTime = '';
      appointmentForm.garbageType = '';
      appointmentDialogVisible.value = true;
    };
    
    const createAppointment = async () => {
      if (!appointmentForm.appointmentTime || !appointmentForm.garbageType) {
        ElMessage.warning('请填写完整信息');
        return;
      }
      
      try {
        const userId = localStorage.getItem('userId') || 'anonymous';
        const response = await regionalAPI.createAppointment(
          userId,
          appointmentForm.disposalPointId,
          appointmentForm.appointmentTime,
          appointmentForm.garbageType
        );
        const result = response.data || response;
        if (result && result.success) {
          ElMessage.success('预约成功');
          appointmentDialogVisible.value = false;
          loadRegionalInfo();
        } else {
          ElMessage.error((result && (result.errorMsg || result.message)) || '预约失败');
        }
      } catch (error) {
        console.error('预约失败:', error);
        ElMessage.error('预约失败');
      }
    };
    
    const cancelAppointment = async (appointmentId) => {
      try {
        const response = await regionalAPI.cancelAppointment(appointmentId);
        const result = response.data || response;
        if (result && result.success) {
          ElMessage.success('取消预约成功');
          loadRegionalInfo();
        } else {
          ElMessage.error((result && (result.errorMsg || result.message)) || '取消预约失败');
        }
      } catch (error) {
        console.error('取消预约失败:', error);
        ElMessage.error('取消预约失败');
      }
    };
    
    const goBack = () => {
      router.go(-1);
    };
    
    const formatDateTime = (dateTime) => {
      if (!dateTime) return '';
      return dateTime.replace('T', ' ').substring(0, 19);
    };
    
    const parseOperatingHours = (hoursJson) => {
      try {
        return JSON.parse(hoursJson);
      } catch {
        return {};
      }
    };
    
    const getTimeTagType = (type) => {
      const typeMap = {
        '工作日': 'success',
        '周末': 'warning',
        '节假日': 'danger'
      };
      return typeMap[type] || '';
    };
    
    const getGarbageTagType = (type) => {
      const typeMap = {
        '大件垃圾': 'success',
        '有害垃圾': 'danger',
        '其他': 'info'
      };
      return typeMap[type] || '';
    };
    
    const getStatusType = (status) => {
      const statusMap = {
        '已预约': 'warning',
        '已完成': 'success',
        '已取消': 'info'
      };
      return statusMap[status] || '';
    };
    
    return {
      regionInfo,
      appointmentDialogVisible,
      appointmentForm,
      showAppointmentDialog,
      createAppointment,
      cancelAppointment,
      goBack,
      formatDateTime,
      parseOperatingHours,
      getTimeTagType,
      getGarbageTagType,
      getStatusType
    };
  }
};
</script>

<style scoped>
.regional-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #f0f9f4 0%, #e8f5e9 50%, #c8e6c9 100%);
  padding-bottom: 40px;
}

.page-header {
  background: linear-gradient(135deg, #2e7d32 0%, #43a047 50%, #66bb6a 100%);
  padding: 30px 20px;
  position: relative;
  overflow: hidden;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  gap: 20px;
  position: relative;
  z-index: 2;
}

.back-btn {
  background: rgba(255, 255, 255, 0.2);
  border: 2px solid rgba(255, 255, 255, 0.5);
  color: white;
  backdrop-filter: blur(10px);
}

.back-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  border-color: white;
}

.header-text h1 {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  color: white;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-text p {
  margin: 5px 0 0;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
}

.header-decoration {
  position: absolute;
  right: 40px;
  top: 50%;
  transform: translateY(-50%);
}

.leaf {
  position: absolute;
  font-size: 32px;
  opacity: 0.3;
  animation: float 3s ease-in-out infinite;
}

.leaf-1 {
  right: 120px;
  top: -20px;
  animation-delay: 0s;
}

.leaf-2 {
  right: 80px;
  top: 10px;
  animation-delay: 0.5s;
}

.leaf-3 {
  right: 40px;
  top: -10px;
  animation-delay: 1s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-10px) rotate(10deg);
  }
}

.page-content {
  max-width: 1200px;
  margin: -30px auto 0;
  padding: 0 20px;
  position: relative;
  z-index: 3;
}

.region-info-card {
  margin-bottom: 20px;
  border-radius: 16px;
  border: none;
  box-shadow: 0 8px 24px rgba(46, 125, 50, 0.15);
}

.region-info-card :deep(.el-card__header) {
  background: linear-gradient(135deg, #e8f5e9, #c8e6c9);
  border-radius: 16px 16px 0 0;
  padding: 18px 20px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
}

.card-icon {
  font-size: 20px;
  color: #2e7d32;
}

.card-header span {
  font-size: 16px;
  font-weight: 600;
  color: #1b5e20;
}

.region-content {
  padding: 10px 0;
}

.region-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  background: linear-gradient(135deg, #e8f5e9, #c8e6c9);
  padding: 8px 16px;
  border-radius: 20px;
  margin-bottom: 16px;
}

.badge-icon {
  font-size: 16px;
}

.badge-text {
  font-size: 14px;
  font-weight: 500;
  color: #2e7d32;
}

.rule-text {
  font-size: 15px;
  line-height: 1.8;
  color: #424242;
  margin: 0 0 20px;
}

.region-stats {
  display: flex;
  gap: 30px;
  padding-top: 15px;
  border-top: 1px dashed #a5d6a7;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #2e7d32;
}

.stat-label {
  font-size: 12px;
  color: #757575;
}

.disposal-points-card {
  margin-bottom: 20px;
  border-radius: 16px;
  border: none;
  box-shadow: 0 8px 24px rgba(46, 125, 50, 0.15);
}

.disposal-points-card :deep(.el-card__header) {
  background: linear-gradient(135deg, #e8f5e9, #c8e6c9);
  border-radius: 16px 16px 0 0;
  padding: 18px 20px;
}

.header-tag {
  margin-left: auto;
}

.disposal-points-content {
  padding: 10px;
}

.point-name {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #2e7d32;
  font-weight: 500;
}

.operating-hours {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.time-tag {
  font-size: 12px;
}

.no-info {
  color: #9e9e9e;
  font-size: 13px;
}

.appointments-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 8px 24px rgba(46, 125, 50, 0.15);
}

.appointments-card :deep(.el-card__header) {
  background: linear-gradient(135deg, #e8f5e9, #c8e6c9);
  border-radius: 16px 16px 0 0;
  padding: 18px 20px;
}

.appointments-content {
  padding: 10px;
}

.appointment-point,
.appointment-time {
  display: flex;
  align-items: center;
  gap: 8px;
}

.appointment-point {
  color: #2e7d32;
  font-weight: 500;
}

.appointment-time {
  color: #757575;
}

.empty-icon {
  font-size: 60px;
  opacity: 0.5;
}

.appointment-dialog :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
}

.appointment-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #2e7d32, #43a047);
  padding: 20px;
  margin: 0;
}

.appointment-dialog :deep(.el-dialog__title) {
  color: white;
  font-weight: 600;
}

.appointment-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: white;
}

.dialog-header-decoration {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 20px;
}

.deco-leaf {
  font-size: 20px;
}

.deco-text {
  font-size: 16px;
  font-weight: 600;
  color: #2e7d32;
}

.appointment-form {
  padding: 0 20px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 15px 20px;
  background: #f5f5f5;
}

.confirm-btn {
  background: linear-gradient(135deg, #43a047, #66bb6a);
  border: none;
}

.confirm-btn:hover {
  background: linear-gradient(135deg, #388e3c, #43a047);
}

:deep(.el-table) {
  border-radius: 8px;
  overflow: hidden;
}

:deep(.el-table th) {
  background: #f5f5f5 !important;
  color: #424242;
  font-weight: 600;
}

:deep(.el-table--striped .el-table__body tr.el-table__row--striped td) {
  background: #f8fdf5;
}

:deep(.el-button--success) {
  background: linear-gradient(135deg, #43a047, #66bb6a);
  border: none;
}

:deep(.el-button--success:hover) {
  background: linear-gradient(135deg, #388e3c, #43a047);
}

:deep(.el-button--danger) {
  background: linear-gradient(135deg, #e53935, #ef5350);
  border: none;
}

@media (max-width: 768px) {
  .header-text h1 {
    font-size: 22px;
  }
  
  .header-decoration {
    display: none;
  }
  
  .page-content {
    padding: 0 12px;
  }
  
  .region-stats {
    justify-content: center;
  }
}
</style>
