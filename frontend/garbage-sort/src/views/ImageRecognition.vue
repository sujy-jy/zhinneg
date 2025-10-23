<template>
  <div class="image-recognition">
    <el-page-header @back="goBack" content="图像识别" />
    
    <el-card class="main-card">
      <div class="upload-section">
        <h3>
          <el-icon color="#409eff"><Picture /></el-icon>
          上传图片
        </h3>
        <el-upload
          class="upload-demo"
          drag
          action="#"
          :auto-upload="false"
          :on-change="handleFileChange"
          :show-file-list="false"
        >
          <el-icon class="el-icon--upload"><upload-filled /></el-icon>
          <div class="el-upload__text">
            将文件拖到此处，或<em>点击上传</em>
          </div>
          <template #tip>
            <div class="el-upload__tip">
              <el-alert
                title="jpg/png文件，且不超过2MB"
                type="info"
                :closable="false"
                show-icon
                size="small"
              />
            </div>
          </template>
        </el-upload>
        
        <div class="examples-section">
          <h4>可识别的垃圾类型示例：</h4>
          <el-tabs type="border-card">
            <el-tab-pane label="可回收垃圾">
              <div class="example-grid">
                <el-tag v-for="item in recyclableExamples" :key="item" type="success">{{ item }}</el-tag>
              </div>
            </el-tab-pane>
            <el-tab-pane label="有害垃圾">
              <div class="example-grid">
                <el-tag v-for="item in hazardousExamples" :key="item" type="danger">{{ item }}</el-tag>
              </div>
            </el-tab-pane>
            <el-tab-pane label="厨余垃圾">
              <div class="example-grid">
                <el-tag v-for="item in kitchenExamples" :key="item" type="warning">{{ item }}</el-tag>
              </div>
            </el-tab-pane>
            <el-tab-pane label="其他垃圾">
              <div class="example-grid">
                <el-tag v-for="item in otherExamples" :key="item">{{ item }}</el-tag>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
        
        <div v-if="previewImage" class="image-preview">
          <el-divider>预览图片</el-divider>
          <img :src="previewImage" alt="预览图片" class="preview-image" />
        </div>
        
        <el-button 
          type="primary" 
          @click="recognizeImage" 
          :loading="loading"
          :disabled="!imageFile"
          style="margin-top: 20px;"
          size="large"
          round
        >
          <el-icon><MagicStick /></el-icon>
          识别垃圾分类
        </el-button>
      </div>
    </el-card>
    
    <el-card class="result-card" v-if="result">
      <div class="result-section">
        <h3>
          <el-icon color="#67c23a"><Document /></el-icon>
          识别结果
        </h3>
        <div v-if="result.success">
          <el-table :data="result.results" style="width: 100%" stripe>
            <el-table-column prop="name" label="垃圾名称" width="180">
              <template #default="scope">
                <el-tag>{{ scope.row.name }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="category" label="分类" width="180">
              <template #default="scope">
                <el-tag :type="getCategoryType(scope.row.category)">{{ scope.row.category }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="confidence" label="置信度" width="150">
              <template #default="scope">
                <el-progress 
                  :percentage="(scope.row.confidence * 100).toFixed(0)" 
                  :status="scope.row.confidence > 0.9 ? 'success' : 'warning'"
                />
              </template>
            </el-table-column>
            <el-table-column prop="suggestion" label="处理建议" />
          </el-table>
        </div>
        <div v-else>
          <el-alert
            :title="result.errorMsg"
            type="error"
            show-icon
          />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script>
import { UploadFilled, Picture, MagicStick, Document } from '@element-plus/icons-vue'
import { imageAPI } from '@/api/garbage'

export default {
  name: 'ImageRecognition',
  components: {
    UploadFilled,
    Picture,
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
        '塑料袋', '破旧鞋子', '猫砂', '榴莲壳', '坚果壳',
        '大骨头', '污染纸张', '一次性杯子', '口香糖', '橡皮泥'
      ]
    }
  },
  methods: {
    goBack() {
      this.$router.go(-1)
    },
    
    handleFileChange(file) {
      this.imageFile = file.raw
      this.previewImage = URL.createObjectURL(file.raw)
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
          try {
            const response = await imageAPI.recognizeImage(base64)
            this.result = response.data
            this.$message.success('识别完成')
          } catch (error) {
            this.$message.error('识别失败: ' + error.message)
          } finally {
            this.loading = false
          }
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
</style>