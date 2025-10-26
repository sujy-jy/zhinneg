<template>
  <div class="speech-recognition">
    <el-page-header @back="goBack" content="语音识别" />
    
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card class="recording-section">
          <div slot="header">
            <h3><el-icon><Microphone /></el-icon>语音输入</h3>
          </div>
          
          <div class="recording-content">
            <div class="recording-area">
              <div class="microphone-icon">
                <el-icon :size="60" color="#409EFF"><Microphone /></el-icon>
              </div>
              <p class="recording-tip">{{ recordingTip }}</p>
              <div class="recording-status" v-if="isRecording">
                <div class="pulse-ring"></div>
              </div>
            </div>
            
            <div class="action-buttons">
              <el-button 
                type="primary" 
                @click="toggleRecording" 
                :loading="isProcessing"
                size="large"
              >
                <el-icon><Microphone /></el-icon>
                {{ isRecording ? '停止录音' : '开始录音' }}
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card class="instructions-section">
          <div slot="header">
            <h3><el-icon><Document /></el-icon>使用说明</h3>
          </div>
          
          <div class="instructions-content">
            <h4>操作指南</h4>
            <ol>
              <li>点击"开始录音"按钮</li>
              <li>对着麦克风说出垃圾名称，例如"塑料瓶"</li>
              <li>点击"停止录音"按钮结束录音</li>
              <li>等待系统识别结果</li>
            </ol>
            
            <h4>示例语音</h4>
            <ul>
              <li>"这是什么垃圾？"</li>
              <li>"请识别这个塑料瓶"</li>
              <li>"废电池怎么分类？"</li>
              <li>"苹果皮属于什么垃圾？"</li>
            </ul>
            
            <h4>注意事项</h4>
            <ul>
              <li>请在安静环境下使用，避免噪音干扰</li>
              <li>尽量清晰地发音，提高识别准确率</li>
              <li>单次录音时长建议不超过30秒</li>
            </ul>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-card class="result-section" v-if="recognitionResult">
      <div slot="header">
        <h3><el-icon><Document /></el-icon>识别结果</h3>
      </div>
      
      <div class="result-content">
        <div class="basic-result" v-if="recognitionResult.garbageName">
          <h4>识别结果</h4>
          <el-tag :type="getCategoryType(recognitionResult.category)">{{ recognitionResult.category }}</el-tag>
          <p class="garbage-name">{{ recognitionResult.garbageName }}</p>
          <p class="description">{{ recognitionResult.description }}</p>
          <p class="processing-method">{{ recognitionResult.processingMethod }}</p>
          
          <div class="carbon-info" v-if="recognitionResult.carbonReductionCoefficient">
            <el-tag type="warning">
              <el-icon><Lightning /></el-icon>
              碳减排: {{ recognitionResult.carbonReductionCoefficient }} kg/{{ recognitionResult.unit || '个' }}
            </el-tag>
          </div>
        </div>
        
        <div class="overall-result" v-if="recognitionResult.garbageName">
          <h4>详细信息</h4>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="垃圾名称">{{ recognitionResult.garbageName }}</el-descriptions-item>
            <el-descriptions-item label="分类">{{ recognitionResult.category }}</el-descriptions-item>
            <el-descriptions-item label="描述">{{ recognitionResult.description }}</el-descriptions-item>
            <el-descriptions-item label="处理方法">{{ recognitionResult.processingMethod }}</el-descriptions-item>
            <el-descriptions-item label="碳减排系数" v-if="recognitionResult.carbonReductionCoefficient">
              {{ recognitionResult.carbonReductionCoefficient }} kg/{{ recognitionResult.unit || '个' }}
            </el-descriptions-item>
          </el-descriptions>
        </div>
        
        <!-- 绿色替代品推荐 -->
        <div class="alternatives-section" v-if="recognitionResult.alternatives && recognitionResult.alternatives.length > 0">
          <h4>环保替代推荐</h4>
          <div class="alternatives-list">
            <el-card 
              v-for="alternative in recognitionResult.alternatives" 
              :key="alternative.id" 
              class="alternative-card"
            >
              <div class="alternative-content">
                <h5>{{ alternative.alternativeProduct }}</h5>
                <p class="brand" v-if="alternative.brand">品牌: {{ alternative.brand }}</p>
                <p class="description">{{ alternative.description }}</p>
                
                <div class="comparison-info">
                  <el-row :gutter="10">
                    <el-col :span="12">
                      <div class="degradation-comparison">
                        <p><strong>降解时间对比:</strong></p>
                        <p>原商品: {{ alternative.originalDegradationTime }}</p>
                        <p>替代品: {{ alternative.alternativeDegradationTime }}</p>
                      </div>
                    </el-col>
                    <el-col :span="12">
                      <div class="carbon-comparison">
                        <p><strong>碳排放对比:</strong></p>
                        <p>原商品: {{ alternative.originalCarbonEmission }} kg CO₂</p>
                        <p>替代品: {{ alternative.alternativeCarbonEmission }} kg CO₂</p>
                        <p class="carbon-saving">碳减排: {{ alternative.carbonSaving }} kg CO₂</p>
                      </div>
                    </el-col>
                  </el-row>
                </div>
                
                <div class="disposal-instructions" v-if="alternative.disposalInstructions">
                  <p><strong>处理建议:</strong> {{ alternative.disposalInstructions }}</p>
                </div>
                
                <div class="purchase-link" v-if="alternative.purchaseLink">
                  <el-button type="primary" size="small" @click="goToPurchase(alternative.purchaseLink)">
                    去购买
                  </el-button>
                </div>
              </div>
            </el-card>
          </div>
        </div>
        
        <div class="no-result" v-if="!recognitionResult.success">
          <el-alert
            :title="recognitionResult.errorMsg || '未识别到有效垃圾信息'"
            type="warning"
            show-icon
          />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref } from 'vue'
import { Microphone, Document, Lightning } from '@element-plus/icons-vue'
import { speechAPI } from '@/api/garbage'
import { recordAPI } from '@/api/garbage'
import { greenAlternativeAPI } from '@/api/garbage'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

export default {
  name: 'SpeechRecognition',
  components: {
    Microphone,
    Document,
    Lightning
  },
  setup() {
    const router = useRouter()
    const mediaRecorder = ref(null)
    const audioChunks = ref([])
    const isRecording = ref(false)
    const isProcessing = ref(false)
    const recognitionResult = ref(null)
    
    const recordingTip = ref('点击开始录音按钮，然后说出垃圾名称')
    
    // 开始/停止录音
    const toggleRecording = async () => {
      if (isRecording.value) {
        stopRecording()
      } else {
        await startRecording()
      }
    }
    
    // 开始录音
    const startRecording = async () => {
      try {
        const stream = await navigator.mediaDevices.getUserMedia({ audio: true })
        mediaRecorder.value = new MediaRecorder(stream)
        audioChunks.value = []
        
        mediaRecorder.value.ondataavailable = (event) => {
          audioChunks.value.push(event.data)
        }
        
        mediaRecorder.value.onstop = processAudio
        mediaRecorder.value.start()
        isRecording.value = true
        recordingTip.value = '正在录音...请说出垃圾名称'
        
        console.log('开始录音')
      } catch (error) {
        console.error('无法访问麦克风:', error)
        ElMessage.error('无法访问麦克风，请检查权限设置')
      }
    }
    
    // 停止录音
    const stopRecording = () => {
      if (mediaRecorder.value && isRecording.value) {
        mediaRecorder.value.stop()
        isRecording.value = false
        isProcessing.value = true
        recordingTip.value = '正在识别中...'
        
        // 停止所有音频轨道
        mediaRecorder.value.stream.getTracks().forEach(track => track.stop())
        
        console.log('停止录音')
      }
    }
    
    // 处理音频数据
    const processAudio = async () => {
      try {
        const audioBlob = new Blob(audioChunks.value, { type: 'audio/wav' })
        
        // 创建一个文件对象
        const audioFile = new File([audioBlob], 'speech.wav', { type: 'audio/wav' })
        
        // 调用后端API进行语音识别
        const response = await speechAPI.recognizeSpeech(audioFile)
        recognitionResult.value = response.data
        
        if (response.data.success) {
          // 保存记录到服务器（如果用户已登录）
          const userId = localStorage.getItem('userId')
          if (userId) {
            const record = {
              garbageName: response.garbageName,
              category: response.category,
              method: 'voice',
              weight: 0.0, // 语音识别没有重量
              carbonReduction: response.carbonReduction || 0.0
            }
            
            try {
              await recordAPI.saveRecord(record)
              console.log('记录保存成功')
            } catch (error) {
              console.error('记录保存失败:', error)
            }
          }
          
          // 检查是否有绿色替代品推荐
          checkGreenAlternatives(response.data.garbageName)
          
          ElMessage.success('识别成功')
        } else {
          ElMessage.error(response.data.errorMsg || '识别失败')
        }
      } catch (error) {
        console.error('语音识别失败:', error)
        ElMessage.error('语音识别失败: ' + (error.response?.data?.errorMsg || error.message))
      } finally {
        isProcessing.value = false
        recordingTip.value = '点击开始录音按钮，然后说出垃圾名称'
      }
    }
    
    // 检查绿色替代品
    const checkGreenAlternatives = async (garbageName) => {
      try {
        const response = await greenAlternativeAPI.getGreenAlternatives(garbageName)
        if (response.data && response.data.length > 0) {
          // 将替代品信息添加到识别结果中
          recognitionResult.value.alternatives = response.data
        }
      } catch (error) {
        console.error('获取绿色替代品失败:', error)
      }
    }
    
    // 获取分类标签类型
    const getCategoryType = (category) => {
      const typeMap = {
        '可回收垃圾': 'success',
        '有害垃圾': 'danger',
        '厨余垃圾': 'warning',
        '其他垃圾': 'info'
      }
      return typeMap[category] || 'info'
    }
    
    // 返回上一页
    const goBack = () => {
      router.go(-1)
    }
    
    // 跳转到购买链接
    const goToPurchase = (link) => {
      window.open(link, '_blank')
    }
    
    return {
      mediaRecorder,
      audioChunks,
      isRecording,
      isProcessing,
      recognitionResult,
      recordingTip,
      toggleRecording,
      startRecording,
      stopRecording,
      processAudio,
      checkGreenAlternatives,
      getCategoryType,
      goBack,
      goToPurchase
    }
  }
}
</script>

<style scoped>
.speech-recognition {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: 100vh;
}

.recording-section,
.instructions-section,
.result-section {
  margin-bottom: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.recording-section :deep(.el-card__header),
.instructions-section :deep(.el-card__header),
.result-section :deep(.el-card__header) {
  border-bottom: 1px solid #ebeef5;
  padding: 15px 20px;
}

.recording-section :deep(.el-card__header) h3,
.instructions-section :deep(.el-card__header) h3,
.result-section :deep(.el-card__header) h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  color: #303133;
}

.recording-content {
  padding: 30px 0;
  text-align: center;
}

.recording-area {
  position: relative;
  margin-bottom: 30px;
}

.microphone-icon {
  margin-bottom: 20px;
}

.recording-tip {
  font-size: 16px;
  color: #606266;
}

.recording-status {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 100px;
  height: 100px;
  border-radius: 50%;
  pointer-events: none;
}

.pulse-ring {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  border: 2px solid #409EFF;
  border-radius: 50%;
  animation: pulse 1.5s ease-out infinite;
}

.pulse-ring:nth-child(2) {
  animation-delay: 0.5s;
}

.pulse-ring:nth-child(3) {
  animation-delay: 1s;
}

@keyframes pulse {
  0% {
    transform: scale(0.1);
    opacity: 1;
  }
  100% {
    transform: scale(1.2);
    opacity: 0;
  }
}

.action-buttons {
  text-align: center;
}

.instructions-content {
  padding: 20px 0;
}

.instructions-content h4 {
  margin: 20px 0 10px 0;
  color: #303133;
}

.instructions-content ol,
.instructions-content ul {
  padding-left: 20px;
}

.instructions-content li {
  margin: 8px 0;
  color: #606266;
}

.result-content {
  padding: 20px 0;
}

.basic-result {
  text-align: center;
  margin-bottom: 30px;
}

.garbage-name {
  font-size: 24px;
  font-weight: bold;
  margin: 15px 0;
  color: #303133;
}

.description,
.processing-method {
  margin: 10px 0;
  color: #606266;
}

.carbon-info {
  margin-top: 15px;
}

.alternatives-section {
  margin-top: 30px;
}

.alternatives-section h4 {
  margin-bottom: 15px;
  color: #303133;
}

.alternative-card {
  margin-bottom: 15px;
}

.alternative-content h5 {
  margin: 0 0 10px 0;
  color: #303133;
}

.brand {
  color: #909399;
  font-size: 14px;
  margin-bottom: 10px;
}

.description {
  color: #606266;
  margin-bottom: 15px;
}

.comparison-info {
  margin: 15px 0;
}

.degradation-comparison,
.carbon-comparison {
  margin-bottom: 10px;
}

.carbon-saving {
  color: #67C23A;
  font-weight: bold;
}

.disposal-instructions {
  margin: 15px 0;
  padding: 10px;
  background-color: #f4f4f5;
  border-radius: 4px;
}

.purchase-link {
  text-align: right;
  margin-top: 15px;
}
</style>