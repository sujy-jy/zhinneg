<template>
  <div class="home">
    <el-container>
      <el-header>
        <h1 style="margin: 0; padding: 0;">智能垃圾分类助手</h1>
      </el-header>
      
      <el-main>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-card class="feature-card image-recognition" @click="goToImageRecognition">
              <div class="card-content">
                <el-icon :size="50"><Picture /></el-icon>
                <h3>图像识别</h3>
                <p>拍照识别垃圾类型</p>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="8">
            <el-card class="feature-card text-search" @click="goToTextSearch">
              <div class="card-content">
                <el-icon :size="50"><Search /></el-icon>
                <h3>文字查询</h3>
                <p>输入文字查询分类</p>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="8">
            <el-card class="feature-card garbage-throw" @click="goToGarbageThrow">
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
            <el-card class="feature-card records" @click="goToRecords">
              <div class="card-content">
                <el-icon :size="50"><Document /></el-icon>
                <h3>分类记录</h3>
                <p>查看历史分类记录</p>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="8">
            <el-card class="feature-card science" @click="goToScience">
              <div class="card-content">
                <el-icon :size="50"><Reading /></el-icon>
                <h3>科普知识</h3>
                <p>学习垃圾分类知识</p>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="8">
            <el-card class="feature-card settings" @click="goToSettings">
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
import { Picture, Search, Document, Reading, Setting, MagicStick } from '@element-plus/icons-vue'

export default {
  name: 'Home',
  components: {
    Picture,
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
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: 100vh;
}

.el-header {
  background-color: #409eff;
  color: white;
  text-align: center;
  line-height: 60px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(64, 158, 255, 0.3);
  padding: 0 20px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.feature-card {
  cursor: pointer;
  transition: all 0.3s ease;
  height: 200px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.feature-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 24px 0 rgba(0, 0, 0, 0.15);
}

.feature-card.image-recognition {
  background: linear-gradient(135deg, #67c23a 0%, #95de64 100%);
  color: white;
}

.feature-card.speech-recognition {
  background: linear-gradient(135deg, #409eff 0%, #64b5f6 100%);
  color: white;
}

.feature-card.text-search {
  background: linear-gradient(135deg, #e6a23c 0%, #ebb563 100%);
  color: white;
}

.feature-card.garbage-throw {
  background: linear-gradient(135deg, #f56c6c 0%, #fab6b6 100%);
  color: white;
}

.feature-card.records {
  background: linear-gradient(135deg, #909399 0%, #c0c4cc 100%);
  color: white;
}

.feature-card.science {
  background: linear-gradient(135deg, #ff9800 0%, #ffc947 100%);
  color: white;
}

.feature-card.settings {
  background: linear-gradient(135deg, #303133 0%, #606266 100%);
  color: white;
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
  font-size: 18px;
  font-weight: 600;
}

.card-content p {
  color: rgba(255, 255, 255, 0.9);
  font-size: 14px;
}

.card-content .el-icon {
  transition: transform 0.3s ease;
}

.feature-card:hover .card-content .el-icon {
  transform: scale(1.2);
}
</style>