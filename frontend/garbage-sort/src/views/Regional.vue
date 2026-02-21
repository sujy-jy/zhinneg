<template>
  <div class="regional">
    <el-page-header @back="goBack" content="区域化垃圾分类" />
    
    <el-card class="region-info-card" v-if="regionInfo">
      <template #header>
        <h3>{{ regionInfo.regionName }}垃圾分类规则</h3>
      </template>
      <div class="region-content">
        <p><strong>分类规则：</strong>{{ regionInfo.classificationRule }}</p>
      </div>
    </el-card>
    
    <el-card class="disposal-points-card">
      <template #header>
        <h3>附近投放点</h3>
      </template>
      <div class="disposal-points-content">
        <el-table :data="regionInfo.disposalPoints" style="width: 100%">
          <el-table-column prop="pointName" label="投放点名称" />
          <el-table-column prop="address" label="地址" />
          <el-table-column label="营运时间">
            <template #default="scope">
              <div v-if="scope.row.operatingHours">
                <div v-for="(time, type) in JSON.parse(scope.row.operatingHours)" :key="type">
                  <strong>{{ type }}：</strong>{{ time }}
                </div>
              </div>
              <div v-else>
                暂无信息
              </div>
            </template>
          </el-table-column>
          <el-table-column label="操作">
            <template #default="scope">
              <el-button size="small" @click="showAppointmentDialog(scope.row)">预约</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>
    
    <el-card class="appointments-card">
      <template #header>
        <h3>我的预约</h3>
      </template>
      <div class="appointments-content">
        <el-table :data="regionInfo.appointments" style="width: 100%">
          <el-table-column prop="disposalPointName" label="投放点" />
          <el-table-column prop="appointmentTime" label="预约时间">
            <template #default="scope">
              {{ formatDateTime(scope.row.appointmentTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="garbageType" label="垃圾类型" />
          <el-table-column prop="status" label="状态" />
          <el-table-column label="操作">
            <template #default="scope">
              <el-button size="small" type="danger" @click="cancelAppointment(scope.row.id)">取消</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>
    
    <el-dialog title="预约投放" v-model="appointmentDialogVisible" width="400px">
      <el-form :model="appointmentForm" label-width="80px">
        <el-form-item label="投放点">
          <el-input v-model="appointmentForm.disposalPointName" disabled></el-input>
        </el-form-item>
        <el-form-item label="预约时间">
          <el-date-picker
            v-model="appointmentForm.appointmentTime"
            type="datetime"
            placeholder="选择日期时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            format="YYYY-MM-DD HH:mm:ss">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="垃圾类型">
          <el-select v-model="appointmentForm.garbageType" placeholder="请选择">
            <el-option label="大件垃圾" value="大件垃圾"></el-option>
            <el-option label="有害垃圾" value="有害垃圾"></el-option>
            <el-option label="其他" value="其他"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="appointmentDialogVisible = false">取 消</el-button>
          <el-button type="primary" @click="createAppointment">确 定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue';
import { regionalAPI } from '@/api/garbage';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';

export default {
  name: 'Regional',
  setup() {
    const router = useRouter();
    
    // 响应式数据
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
    
    // 页面加载时获取区域信息
    onMounted(() => {
      loadRegionalInfo();
    });
    
    // 获取区域化信息
    const loadRegionalInfo = async () => {
      try {
        // 这里应该根据用户位置获取区域名称，暂时写死为上海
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
    
    // 显示预约对话框
    const showAppointmentDialog = (disposalPoint) => {
      appointmentForm.disposalPointId = disposalPoint.id;
      appointmentForm.disposalPointName = disposalPoint.pointName;
      appointmentForm.appointmentTime = '';
      appointmentForm.garbageType = '';
      appointmentDialogVisible.value = true;
    };
    
    // 创建预约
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
          loadRegionalInfo(); // 重新加载数据
        } else {
          ElMessage.error((result && (result.errorMsg || result.message)) || '预约失败');
        }
      } catch (error) {
        console.error('预约失败:', error);
        ElMessage.error('预约失败');
      }
    };
    
    // 取消预约
    const cancelAppointment = async (appointmentId) => {
      try {
        const response = await regionalAPI.cancelAppointment(appointmentId);
        const result = response.data || response;
        if (result && result.success) {
          ElMessage.success('取消预约成功');
          loadRegionalInfo(); // 重新加载数据
        } else {
          ElMessage.error((result && (result.errorMsg || result.message)) || '取消预约失败');
        }
      } catch (error) {
        console.error('取消预约失败:', error);
        ElMessage.error('取消预约失败');
      }
    };
    
    // 返回上一页
    const goBack = () => {
      router.go(-1);
    };
    
    // 格式化日期时间
    const formatDateTime = (dateTime) => {
      if (!dateTime) return '';
      return dateTime.replace('T', ' ').substring(0, 19);
    };
    
    return {
      regionInfo,
      appointmentDialogVisible,
      appointmentForm,
      showAppointmentDialog,
      createAppointment,
      cancelAppointment,
      goBack,
      formatDateTime
    };
  }
};
</script>

<style scoped>
.regional {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: 100vh;
}

.region-info-card,
.disposal-points-card,
.appointments-card {
  margin-top: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.region-info-card :deep(.el-card__header),
.disposal-points-card :deep(.el-card__header),
.appointments-card :deep(.el-card__header) {
  border-bottom: 1px solid #ebeef5;
  padding: 15px 20px;
}

.region-info-card :deep(.el-card__header) h3,
.disposal-points-card :deep(.el-card__header) h3,
.appointments-card :deep(.el-card__header) h3 {
  margin: 0;
  color: #303133;
}

.region-content p {
  font-size: 16px;
  line-height: 1.6;
  color: #606266;
}

.dialog-footer {
  text-align: right;
}
</style>
