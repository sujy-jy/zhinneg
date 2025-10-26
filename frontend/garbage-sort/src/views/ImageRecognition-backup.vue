<template>
  <div class="image-recognition">
    <el-page-header @back="goBack" content="图像识别" />
    
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card class="upload-section">
          <div slot="header">
            <h3><el-icon><Picture /></el-icon>上传图片</h3>
          </div>
          
          <div class="upload-content">
            <el-upload
              class="upload-demo"
              drag
              action="#"
              :auto-upload="false"
              :show-file-list="false"
              :on-change="handleFileChange"
              accept="image/*"
            >
              <i class="el-icon-upload"></i>
              <div class="el-upload__text">将图片拖到此处，或<em>点击上传</em></div>
              <div class="el-upload__tip" slot="tip">只能上传jpg/png/gif文件，且不超过50MB</div>
            </el-upload>
            
            <div v-if="previewImage" class="preview-container">
              <img :src="previewImage" class="preview-image" alt="预览图片">
            </div>
            
            <div class="action-buttons">
              <el-button 
                type="primary" 
                @click="recognizeImage" 
                :disabled="!imageFile || loading"
                size="large"
              >
                <el-icon><MagicStick /></el-icon>
                开始识别
              </el-button>
            </div>
          </div>
        </el-card>
        
        <el-card class="result-section" v-if="result">
          <div slot="header">
            <h3><el-icon><Document /></el-icon>识别结果</h3>
          </div>
          
          <div class="result-content">
            <!-- 显示所有识别结果 -->
            <div v-if="result.results && result.results.length > 0">
              <el-table :data="result.results" style="width: 100%" stripe>
                <el-table-column prop="name" label="垃圾名称" width="180" />
                <el-table-column prop="category" label="分类" width="180" />
                <el-table-column prop="confidence" label="置信度">
                  <template #default="scope">
                    <el-progress 
                      :percentage="(scope.row.confidence * 100).toFixed(0)" 
                      :status="scope.row.confidence > 0.9 ? 'success' : 'warning'"
                    />
                  </template>
                </el-table-column>
                <el-table-column prop="suggestion" label="处理建议" />
                <el-table-column label="碳减排">
                  <template #default="scope">
                    <div v-if="scope.row.carbonReductionCoefficient">
                      <el-tag type="warning">
                        {{ scope.row.carbonReductionCoefficient }} kg/{{ scope.row.unit || '个' }}
                      </el-tag>
                    </div>
                  </template>
                </el-table-column>
              </el-table>
            </div>
            
            <!-- 主要垃圾信息 -->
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
            
            <!-- 绿色替代品推荐 -->
            <div class="alternatives-section" v-if="result.alternatives && result.alternatives.length > 0">
              <h4>环保替代推荐</h4>
              <div class="alternatives-list">
                <el-card 
                  v-for="alternative in result.alternatives" 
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
  </div>
</template>

<script>
import { Picture, UploadFilled, MagicStick, Document, Lightning } from '@element-plus/icons-vue'
import { imageAPI } from '@/api/garbage'
import { recordAPI } from '@/api/garbage'
import { greenAlternativeAPI } from '@/api/garbage'
import { ElMessage } from 'element-plus'

export default {
  name: 'ImageRecognition',
  components: {
    Picture,
    UploadFilled,
    MagicStick,
    Document,
    Lightning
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
        '塑料袋', '普通垃圾袋'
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
      this.result = null
    },
    
    async recognizeImage() {
      if (!this.imageFile) {
        ElMessage.warning('请先选择图片')
        return
      }
      
      try {
        this.loading = true
        const userId = localStorage.getItem('userId') || 'anonymous'
        const response = await imageAPI.uploadImage(this.imageFile, userId)
        this.handleRecognitionResult(response)
      } catch (error) {
        console.error('识别失败:', error)
        ElMessage.error('识别失败: ' + (error.response?.data?.errorMsg || error.message))
      } finally {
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
    },
    
    // 处理识别结果
    async handleRecognitionResult(response) {
      // 修复：正确处理响应数据结构
      const data = response.data || response;
      if (data.success) {
        this.result = data;
        
        // 保存记录到服务器（如果用户已登录）
        const userId = localStorage.getItem('userId')
        if (userId) {
          const record = {
            garbageName: data.garbageName,
            category: data.category,
            method: 'image',
            weight: 0.0, // 图像识别没有重量
            carbonReduction: data.carbonReduction || 0.0
          }
          
          try {
            await recordAPI.saveRecord(record)
            console.log('记录保存成功')
          } catch (error) {
            console.error('记录保存失败:', error)
          }
        }
        
        // 检查是否有绿色替代品推荐
        this.checkGreenAlternatives(data.garbageName);
      } else {
        ElMessage.error(data.errorMsg || '识别失败');
      }
    },
    
    // 检查绿色替代品
    async checkGreenAlternatives(garbageName) {
      try {
        const response = await greenAlternativeAPI.getGreenAlternatives(garbageName);
        const data = response.data || response;
        if (data && data.length > 0) {
          // 将替代品信息添加到识别结果中
          if (this.result) {
            this.result.alternatives = data;
          }
        }
      } catch (error) {
        console.error('获取绿色替代品失败:', error);
      }
    },
    
    // 保存识别记录
    async saveRecognitionRecord() {
      if (!this.result || !this.result.garbageName) return;
      
      try {
        const userId = localStorage.getItem('userId') || 'anonymous';
        const record = {
          garbageName: this.result.garbageName,
          category: this.result.category,
          method: 'image',
          weight: 1.0,
          carbonReduction: this.result.carbonReductionCoefficient || 0
        };
        
        await recordAPI.saveRecord(record);
      } catch (error) {
        console.error('保存识别记录失败:', error);
      }
    },
    
    // 跳转到购买链接
    goToPurchase(link) {
      window.open(link, '_blank');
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

.upload-section,
.result-section,
.examples-section {
  margin-bottom: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.upload-section :deep(.el-card__header),
.result-section :deep(.el-card__header),
.examples-section :deep(.el-card__header) {
  border-bottom: 1px solid #ebeef5;
  padding: 15px 20px;
}

.upload-section :deep(.el-card__header) h3,
.result-section :deep(.el-card__header) h3,
.examples-section :deep(.el-card__header) h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  color: #303133;
}

.preview-container {
  text-align: center;
  margin: 20px 0;
}

.preview-image {
  max-width: 100%;
  max-height: 300px;
  border-radius: 8px;
}

.action-buttons {
  text-align: center;
}

.result-content {
  padding: 20px 0;
}

.overall-result {
  margin-top: 30px;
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

.example-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin: 15px 0;
}

.example-grid .el-tag {
  margin: 5px;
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