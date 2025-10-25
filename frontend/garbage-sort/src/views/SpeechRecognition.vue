<template>
  <div class="speech-recognition">
    <el-page-header @back="goBack" content="语音识别" />
    
    <el-card class="main-card">
      <div class="recognition-container">
        <div class="microphone-section">
          <div 
            class="microphone-icon" 
            :class="{ recording: isRecording }"
            @click="toggleRecording"
          >
            <el-icon :size="60">
              <Microphone v-if="!isRecording" />
              <VideoPause v-else />
            </el-icon>
          </div>
          
          <div class="recording-status">
            <p v-if="!isRecording">点击麦克风开始录音</p>
            <p v-else class="recording-text">
              录音中<span class="dot-animation">...</span>
            </p>
          </div>
        </div>
        
        <div class="instructions">
          <h3>使用说明</h3>
          <ul>
            <li>点击麦克风图标开始录音</li>
            <li>说出垃圾的名称（如：塑料瓶、废电池等）</li>
            <li>再次点击麦克风图标停止录音并提交识别</li>
            <li>系统将自动识别垃圾类型并提供分类建议</li>
          </ul>
        </div>
        
        <div class="result-section" v-if="recognitionResult">
          <el-alert
            v-if="!recognitionResult.success" 
            :title="recognitionResult.errorMsg" 
            type="error" 
            show-icon
            style="margin-bottom: 20px;"
          />
          
          <div v-else>
            <el-card class="result-card">
              <div class="result-header">
                <h3>{{ recognitionResult.garbageName }}</h3>
                <el-tag :type="getCategoryType(recognitionResult.category)">
                  {{ recognitionResult.category }}
                </el-tag>
              </div>
              
              <div class="result-details">
                <p><strong>描述：</strong>{{ recognitionResult.description }}</p>
                <p><strong>处理方法：</strong>{{ recognitionResult.processingMethod }}</p>
                <div v-if="recognitionResult.carbonReductionCoefficient !== null">
                  <p><strong>碳减排系数：</strong>{{ recognitionResult.carbonReductionCoefficient }} {{ recognitionResult.unit }}</p>
                </div>
              </div>
              
              <div class="voice-response">
                <el-button @click="playVoiceResponse" type="primary" :icon="Headset">
                  播放语音回复
                </el-button>
                <p class="voice-text">{{ voiceResponseText }}</p>
              </div>
            </el-card>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted, onUnmounted } from 'vue'
import { speechAPI } from '@/api/garbage'
import { Microphone, VideoPause, Headset } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'

export default {
  name: 'SpeechRecognition',
  components: {
    Microphone,
    VideoPause,
    Headset
  },
  setup() {
    const router = useRouter()
    
    const isRecording = ref(false)
    const recognitionResult = ref(null)
    const mediaRecorder = ref(null)
    const audioChunks = ref([])
    const voiceResponseText = ref('')
    
    let audioContext = null
    let audioBuffer = null
    
    const goBack = () => {
      router.go(-1)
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
    
    // 切换录音状态
    const toggleRecording = async () => {
      if (!isRecording.value) {
        startRecording()
      } else {
        stopRecording()
      }
    }
    
    // 开始录音
    const startRecording = async () => {
      try {
        const stream = await navigator.mediaDevices.getUserMedia({ audio: true })
        mediaRecorder.value = new MediaRecorder(stream)
        audioChunks.value = []
        
        mediaRecorder.value.ondataavailable = event => {
          audioChunks.value.push(event.data)
        }
        
        mediaRecorder.value.onstop = processAudio
        mediaRecorder.value.start()
        isRecording.value = true
        
        console.log('开始录音')
      } catch (error) {
        console.error('无法访问麦克风:', error)
        alert('无法访问麦克风，请检查权限设置')
      }
    }
    
    // 停止录音
    const stopRecording = () => {
      if (mediaRecorder.value && isRecording.value) {
        mediaRecorder.value.stop()
        isRecording.value = false
        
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
        // 获取当前登录用户的ID
        const userId = localStorage.getItem('userId') || 'anonymous';
        const response = await speechAPI.recognizeSpeech(audioFile, userId)
        recognitionResult.value = response.data
        
        if (response.data.success) {
          // 构造语音回复文本
          voiceResponseText.value = `${response.data.garbageName}属于${response.data.category}，${response.data.processingMethod}`
        }
      } catch (error) {
        console.error('语音识别失败:', error)
        recognitionResult.value = {
          success: false,
          errorMsg: '语音识别失败: ' + (error.response?.data?.message || error.message)
        }
      }
    }
    
    // 播放语音回复
    const playVoiceResponse = async () => {
      if (!recognitionResult.value || !recognitionResult.value.success) {
        return
      }
      
      try {
        // 使用Web Speech API播放语音
        if ('speechSynthesis' in window) {
          const utterance = new SpeechSynthesisUtterance(voiceResponseText.value)
          utterance.lang = 'zh-CN'
          utterance.rate = 1.0
          utterance.pitch = 1.0
          speechSynthesis.speak(utterance)
        } else {
          alert('您的浏览器不支持语音播放功能')
        }
      } catch (error) {
        console.error('播放语音回复失败:', error)
        alert('播放语音回复失败')
      }
    }
    
    // 页面卸载时停止录音
    onUnmounted(() => {
      if (isRecording.value) {
        stopRecording()
      }
    })
    
    return {
      isRecording,
      recognitionResult,
      voiceResponseText,
      goBack,
      getCategoryType,
      toggleRecording,
      playVoiceResponse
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

.main-card {
  margin-top: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.recognition-container {
  text-align: center;
  padding: 20px;
}

.microphone-section {
  margin-bottom: 30px;
}

.microphone-icon {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: linear-gradient(135deg, #409eff 0%, #64b5f6 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  cursor: pointer;
  transition: all 0.3s;
  color: white;
}

.microphone-icon:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 20px rgba(64, 158, 255, 0.4);
}

.microphone-icon.recording {
  background: linear-gradient(135deg, #f56c6c 0%, #ff7b7b 100%);
  animation: pulse 1.5s infinite;
}

@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(245, 108, 108, 0.4);
  }
  70% {
    box-shadow: 0 0 0 10px rgba(245, 108, 108, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(245, 108, 108, 0);
  }
}

.recording-status p {
  font-size: 16px;
  color: #606266;
  margin: 0;
}

.recording-text {
  color: #f56c6c;
  font-weight: bold;
}

.dot-animation {
  animation: dot-blink 1.5s infinite;
}

@keyframes dot-blink {
  0%, 20% { opacity: 1; }
  40%, 100% { opacity: 0; }
}

.instructions {
  background: #f0f2f5;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 30px;
  text-align: left;
}

.instructions h3 {
  margin-top: 0;
  color: #303133;
}

.instructions ul {
  padding-left: 20px;
}

.instructions li {
  margin-bottom: 10px;
  color: #606266;
}

.result-section {
  margin-top: 30px;
}

.result-card {
  text-align: left;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.result-header h3 {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.result-details p {
  margin: 10px 0;
  font-size: 16px;
  color: #606266;
  line-height: 1.6;
}

.voice-response {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.voice-text {
  margin-top: 10px;
  padding: 10px;
  background: #f0f2f5;
  border-radius: 4px;
  font-style: italic;
  color: #909399;
}
</style>