<template>
  <div class="image-recognition">
    <el-page-header @back="goBack" content="图像识别" />
    
    <el-card style="margin-top: 20px;">
      <div class="upload-section">
        <h3>上传图片</h3>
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
              jpg/png文件，且不超过2MB
            </div>
          </template>
        </el-upload>
        
        <div v-if="previewImage" class="image-preview">
          <img :src="previewImage" alt="预览图片" style="max-width: 100%; max-height: 300px;" />
        </div>
        
        <el-button 
          type="primary" 
          @click="recognizeImage" 
          :loading="loading"
          :disabled="!imageFile"
          style="margin-top: 20px;"
        >
          识别垃圾分类
        </el-button>
      </div>
    </el-card>
    
    <el-card style="margin-top: 20px;" v-if="result">
      <div class="result-section">
        <h3>识别结果</h3>
        <div v-if="result.success">
          <el-table :data="result.results" style="width: 100%">
            <el-table-column prop="name" label="垃圾名称" width="180" />
            <el-table-column prop="category" label="分类" width="180" />
            <el-table-column prop="confidence" label="置信度">
              <template #default="scope">
                {{ (scope.row.confidence * 100).toFixed(2) }}%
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
import { UploadFilled } from '@element-plus/icons-vue'
import { imageAPI } from '@/api/garbage'

export default {
  name: 'ImageRecognition',
  components: {
    UploadFilled
  },
  data() {
    return {
      imageFile: null,
      previewImage: null,
      loading: false,
      result: null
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
    }
  }
}
</script>

<style scoped>
.image-recognition {
  padding: 20px;
}

.upload-section {
  text-align: center;
}

.image-preview {
  margin-top: 20px;
}
</style>