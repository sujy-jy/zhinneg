<template>
  <div class="image-recognition">
    <el-page-header @back="goBack" title="返回">
      <template #content>
        <span class="font-bold">图像识别</span>
      </template>
    </el-page-header>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card class="main-card">
          <div slot="header">
            <h3><el-icon><Picture /></el-icon>上传图片</h3>
          </div>
          
          <div class="upload-section">
            <el-upload
              class="upload-demo"
              drag
              :auto-upload="false"
              :on-change="handleFileChange"
              :show-file-list="false"
              accept="image/*"
            >
              <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
              <div class="el-upload__text">
                将图片拖到此处，或<em>点击上传</em>
              </div>
              <div class="el-upload__tip" slot="tip">
                请上传jpg、png等格式的图片，大小不超过50MB
              </div>
            </el-upload>
            
            <div class="image-preview" v-if="previewImage">
              <h4>图片预览</h4>
              <img :src="previewImage" class="preview-image" alt="预览图片">
            </div>
            
            <div class="action-buttons">
              <el-button 
                type="primary" 
                @click="recognizeImage" 
                :loading="loading"
                size="large"
                :disabled="!imageFile"
              >
                <el-icon><MagicStick /></el-icon>
                开始识别
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card class="examples-section">
          <div slot="header">
            <h3><el-icon><Document /></el-icon>常见垃圾示例</h3>
          </div>
          
          <h4>可回收垃圾</h4>
          <div class="example-grid">
            <el-tag v-for="item in recyclableExamples" :key="item" type="success">{{ item }}</el-tag>
          </div>
          
          <h4>有害垃圾</h4>
          <div class="example-grid">
            <el-tag v-for="item in hazardousExamples" :key="item" type="danger">{{ item }}</el-tag>
          </div>
          
          <h4>厨余垃圾</h4>
          <div class="example-grid">
            <el-tag v-for="item in kitchenExamples" :key="item" type="warning">{{ item }}</el-tag>
          </div>
          
          <h4>其他垃圾</h4>
          <div class="example-grid">
            <el-tag v-for="item in otherExamples" :key="item" type="info">{{ item }}</el-tag>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" v-if="result && result.success">
      <el-col :span="24">
        <el-card class="result-card">
          <div slot="header">
            <h3><el-icon><MagicStick /></el-icon>识别结果</h3>
          </div>
          
          <div class="result-content">
            <el-alert
              v-if="result.results && result.results.length > 0"
              :title="'共识别到 ' + result.results.length + ' 个垃圾物品'"
              type="success"
              show-icon
              :closable="false"
            >
            </el-alert>
            
            <el-alert
              v-else
              title="未识别到垃圾物品"
              type="warning"
              show-icon
              :closable="false"
            >
            </el-alert>
            
            <div class="results-grid" v-if="result.results && result.results.length > 0">
              <el-card 
                v-for="(item, index) in result.results" 
                :key="index" 
                class="result-item"
                :class="getCategoryType(item.category)"
              >
                <div class="result-header">
                  <h4>{{ item.name }}</h4>
                  <el-tag :type="getCategoryType(item.category)">{{ item.category }}</el-tag>
                </div>
                
                <div class="result-details">
                  <p><strong>置信度:</strong> {{ (item.confidence * 100).toFixed(2) }}%</p>
                  <p><strong>处理建议:</strong> {{ item.suggestion }}</p>
                  <p v-if="item.carbonReductionCoefficient">
                    <strong>碳减排系数:</strong> {{ item.carbonReductionCoefficient }} kg/{{ item.unit || '个' }}
                  </p>
                  
                  <!-- 复杂垃圾处理步骤 -->
                  <div v-if="item.complexProcessingSteps && item.complexProcessingSteps.length > 0" class="complex-steps">
                    <p><strong>复杂垃圾处理步骤:</strong></p>
                    <ol>
                      <li v-for="(step, stepIndex) in item.complexProcessingSteps" :key="stepIndex">
                        {{ step }}
                      </li>
                    </ol>
                  </div>
                  
                  <!-- 特殊垃圾处理规范 -->
                  <div v-if="item.specialHandling" class="special-handling">
                    <p><strong>特殊处理规范:</strong> {{ item.specialHandling }}</p>
                  </div>
                </div>
              </el-card>
            </div>
            
            <div class="overall-result" v-if="result.garbageName">
              <h4>主要垃圾信息</h4>
              <el-descriptions :column="1" border>
                <el-descriptions-item label="垃圾名称">{{ result.garbageName }}</el-descriptions-item>
                <el-descriptions-item label="分类">{{ result.category }}</el-descriptions-item>
                <el-descriptions-item label="描述">{{ result.description }}</el-descriptions-item>
                <el-descriptions-item label="处理方法">{{ result.processingMethod }}</el-descriptions-item>
                <el-descriptions-item label="碳减排系数" v-if="result.carbonReductionCoefficient">
                  {{ result.carbonReductionCoefficient }} kg/{{ result.unit || '个' }}
                </el-descriptions-item>
              </el-descriptions>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { Picture, UploadFilled, MagicStick, Document } from '@element-plus/icons-vue'
import { imageAPI } from '@/api/garbage'

export default {
  name: 'ImageRecognition',
  components: {
    Picture,
    UploadFilled,
    MagicStick,
    Document
  },
  data() {
    return {
      imageFile: null,
      previewImage: null,
      loading: false,
      result: null,
      recyclableExamples: [
        '塑料瓶', '玻璃瓶', '易拉罐', '废纸箱', '旧衣服', 
        '泡沫塑料', '金属制品', '报纸', '杂志', '纸板箱',
        '金属罐头盒', '快递盒', '纸箱', '易拉罐', '塑料容器',
        '铁罐', '铝罐', '书本', '纸袋', '布料', '纸团', '废纸'
      ],
      hazardousExamples: [
        '废旧电池', '废灯管', '过期药品', '废油漆', '温度计', 
        '废胶片', '杀虫剂', '纽扣电池', '充电电池', '荧光灯',
        '节能灯', '手机电池', '电脑电池', '血压计', '打印机墨盒',
        '杀虫剂瓶', '农药瓶', '日光灯管', '节能灯', '水银温度计'
      ],
      kitchenExamples: [
        '剩菜剩饭', '瓜果皮', '茶叶渣', '鱼骨', '落叶', 
        '菜叶', '蛋壳', '骨头', '咖啡渣', '中药渣',
        '果皮', '果核', '菜根', '虾壳', '蟹壳',
        '玉米棒', '甘蔗皮', '西瓜皮', '橘子皮', '柚子皮'
      ],
      otherExamples: [
        '烟蒂', '纸巾', '陶瓷碎片', '尿不湿', '一次性餐具', 
        '尘土', '头发', '宠物粪便', '破损陶瓷', '卫生纸',
        '大骨头', '污染纸张', '一次性杯子', '口香糖', '橡皮泥'
      ]
    }
  },
  methods: {
    goBack() {
      this.$router.go(-1)
    },
    
    handleFileChange(file) {
      // 检查文件大小
      const maxSize = 50 * 1024 * 1024; // 50MB
      if (file.raw.size > maxSize) {
        this.$message.error('图片文件过大，请选择小于50MB的图片')
        return false
      }
      
      // 检查文件类型
      const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/bmp', 'image/webp']
      if (!allowedTypes.includes(file.raw.type)) {
        this.$message.error('不支持的文件类型，请上传图片文件')
        return false
      }
      
      this.imageFile = file.raw
      this.previewImage = URL.createObjectURL(file.raw)
      return true
    },
    
    async recognizeImage() {
      if (!this.imageFile) {
        this.$message.warning('请先选择图片')
        return
      }
      
      this.loading = true
      try {
        // 将图片转换为Base64
        const reader = new FileReader()
        reader.onload = async (e) => {
          const base64 = e.target.result.split(',')[1] // 去掉data:image部分
          
          // 检查Base64数据大小
          if (base64.length > 67 * 1024 * 1024) { // 约50MB原始数据的Base64大小
            this.$message.error('图片数据过大，请选择较小的图片')
            this.loading = false
            return
          }
          
          try {
            // 获取当前登录用户的ID
            const userId = localStorage.getItem('userId') || 'anonymous';
            const response = await imageAPI.recognizeImage(base64, userId)
            this.result = response.data
            if (this.result.success) {
              this.$message.success('识别完成')
            } else {
              this.$message.error('识别失败: ' + this.result.errorMsg)
            }
          } catch (error) {
            console.error('识别失败:', error)
            this.$message.error('识别失败: ' + (error.response?.data?.errorMsg || error.message || '未知错误'))
          } finally {
            this.loading = false
          }
        }
        reader.onerror = () => {
          this.$message.error('读取图片文件失败')
          this.loading = false
        }
        reader.readAsDataURL(this.imageFile)
      } catch (error) {
        this.$message.error('识别失败: ' + error.message)
        this.loading = false
      }
    },
    
    getCategoryType(category) {
      const typeMap = {
        '可回收垃圾': 'success',
        '有害垃圾': 'danger',
        '厨余垃圾': 'warning',
        '其他垃圾': 'info'
      }
      return typeMap[category] || 'info'
    }
  }
}
</script>

<style scoped>
.image-recognition {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: 100vh;
}

.main-card, .result-card {
  margin-top: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.upload-section h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #303133;
  margin-bottom: 20px;
}

.examples-section {
  margin-top: 20px;
}

.examples-section h4 {
  color: #303133;
  margin-bottom: 15px;
}

.example-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.example-grid .el-tag {
  margin-bottom: 5px;
}

.image-preview {
  margin-top: 20px;
}

.preview-image {
  max-width: 100%;
  max-height: 300px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.upload-demo :deep(.el-upload) {
  border-radius: 12px;
}

.upload-demo :deep(.el-upload-dragger) {
  border-radius: 12px;
}

.upload-demo :deep(.el-upload-dragger:hover) {
  border-color: #409eff;
}

.action-buttons {
  margin-top: 20px;
  text-align: center;
}

.result-content {
  padding: 20px 0;
}

.results-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  margin: 20px 0;
}

.result-item {
  border-radius: 8px;
  transition: all 0.3s;
}

.result-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.result-header h4 {
  margin: 0;
  color: #303133;
}

.result-details p {
  margin: 8px 0;
  color: #606266;
}

.result-details ol {
  margin: 8px 0 8px 20px;
  color: #606266;
}

.result-details ol li {
  margin: 5px 0;
}

.overall-result {
  margin-top: 30px;
}

.overall-result h4 {
  color: #303133;
  margin-bottom: 15px;
}

.complex-steps, .special-handling {
  margin-top: 10px;
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
}
</style>