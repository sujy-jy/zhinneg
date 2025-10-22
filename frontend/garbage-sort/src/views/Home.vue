<template>
  <div class="home">
    <el-container>
      <el-header>
        <h1>智能垃圾分类助手</h1>
      </el-header>
      
      <el-main>
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card class="feature-card" @click="goToImageRecognition">
              <div class="card-content">
                <el-icon :size="50"><Picture /></el-icon>
                <h3>图像识别</h3>
                <p>拍照识别垃圾类型</p>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="6">
            <el-card class="feature-card" @click="goToSpeechRecognition">
              <div class="card-content">
                <el-icon :size="50"><Microphone /></el-icon>
                <h3>语音识别</h3>
                <p>语音查询垃圾分类</p>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="6">
            <el-card class="feature-card" @click="goToTextSearch">
              <div class="card-content">
                <el-icon :size="50"><Search /></el-icon>
                <h3>文字查询</h3>
                <p>输入文字查询分类</p>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="6">
            <el-card class="feature-card" @click="goToGarbageThrow">
              <div class="card-content">
                <el-icon :size="50"><MagicStick /></el-icon>
                <h3>垃圾投掷</h3>
                <p>按空格键投掷垃圾</p>
              </div>
            </el-card>
          </el-col>
        </el-row>
        
        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="8">
            <el-card class="feature-card" @click="goToRecords">
              <div class="card-content">
                <el-icon :size="50"><Document /></el-icon>
                <h3>分类记录</h3>
                <p>查看历史分类记录</p>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="8">
            <el-card class="feature-card" @click="goToScience">
              <div class="card-content">
                <el-icon :size="50"><Reading /></el-icon>
                <h3>科普知识</h3>
                <p>学习垃圾分类知识</p>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="8">
            <el-card class="feature-card" @click="goToSettings">
              <div class="card-content">
                <el-icon :size="50"><Setting /></el-icon>
                <h3>系统设置</h3>
                <p>配置系统参数</p>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-main>
    </el-container>
  </div>
</template>

<script>
import { Picture, Microphone, Search, Document, Reading, Setting, MagicStick } from '@element-plus/icons-vue'

export default {
  name: 'Home',
  components: {
    Picture,
    Microphone,
    Search,
    Document,
    Reading,
    Setting,
    MagicStick
  },
  methods: {
    goToImageRecognition() {
      this.$router.push('/image')
    },
    goToSpeechRecognition() {
      this.$router.push('/speech')
    },
    goToTextSearch() {
      this.$router.push('/search')
    },
    goToGarbageThrow() {
      this.$router.push('/throw')
    },
    goToRecords() {
      this.$router.push('/records')
    },
    goToScience() {
      this.$router.push('/science')
    },
    goToSettings() {
      this.$router.push('/settings')
    }
  }
}
</script>

<style scoped>
.home {
  padding: 20px;
}

.feature-card {
  cursor: pointer;
  transition: all 0.3s ease;
  height: 200px;
}

.feature-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.feature-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.card-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
}

.card-content h3 {
  margin: 15px 0 5px 0;
}

.card-content p {
  color: #909399;
}
</style>