<template>
  <div class="image-recognition">
    <div class="container">
      <el-page-header @back="goBack" content="图像识别" />
      
      <div class="page-header">
        <h1>智能图像识别</h1>
        <p>拍照识别垃圾类型，助力绿色生活</p>
      </div>
      
      <el-row :gutter="40" class="main-content">
        <el-col :span="24" :md="12" class="left-column">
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
                  :disabled="!imageFile || recognizing"
                  size="large"
                >
                  <el-icon><MagicStick /></el-icon>
                  开始识别
                </el-button>
              </div>
            </div>
          </el-card>
          
          <div class="result-section" v-if="showResult && recognitionResults && recognitionResults.length > 0">
            <el-card class="result-card">
              <template #header>
                <div class="card-header">
                  <span>识别结果</span>
                </div>
              </template>
              
              <div class="result-content">
                <el-tabs type="card">
                  <el-tab-pane 
                    v-for="(result, index) in recognitionResults" 
                    :key="index"
                    :label="'物品' + (index + 1)"
                  >
                    <div class="result-main">
                      <div class="garbage-name">{{ result.garbageName }}</div>
                      <div class="category">
                        <el-tag :type="getCategoryType(result.category)" size="large">
                          {{ result.category }}
                        </el-tag>
                      </div>
                      <div class="confidence" v-if="result.confidence">
                        置信度: {{ (result.confidence * 100).toFixed(2) }}%
                      </div>
                    </div>
                    
                    <div class="result-details">
                      <div class="description" v-if="result.description">
                        <h4>描述</h4>
                        <p>{{ result.description }}</p>
                      </div>
                      
                      <div class="processing-method" v-if="result.processingMethod">
                        <h4>处理方式</h4>
                        <p>{{ result.processingMethod }}</p>
                      </div>
                      
                      <div class="carbon-reduction" v-if="result.carbonReduction">
                        <h4>碳减排</h4>
                        <p>本次分类可减少 {{ result.carbonReduction.toFixed(2) }} kg CO₂ 排放</p>
                      </div>
                    </div>
                    
                    <!-- 回收价值信息 -->
                    <div class="recycling-info" v-if="result.recyclingValue || result.garbageName === '旧衣服'">
                      <h4><el-icon><Coin /></el-icon> 回收价值</h4>
                      <div v-if="result.recyclingValue">
                        <p>
                          单个回收价值约 <span class="highlight">{{ result.recyclingValue.toFixed(2) }} 元</span>，
                          <span v-if="result.carbonReductionCoefficient">
                            1 吨{{ result.garbageName }}可减少 {{ (result.carbonReductionCoefficient * 10000).toFixed(2) }} kg 碳排放
                          </span>
                          <span v-if="result.degradationTime">
                            ，相当于种植 {{ Math.round(result.degradationTime / 25) }} 棵树
                          </span>
                        </p>
                      </div>
                      <div v-if="result.garbageName === '旧衣服'">
                        <p>
                          <span class="highlight">捐赠可帮助 3 人</span>，
                          <span v-if="result.degradationTime">
                            若填埋降解需 {{ result.degradationTime }} 年，建议优先捐赠
                          </span>
                        </p>
                      </div>
                    </div>
                    
                    <!-- 全周期管理建议 -->
                    <div class="lifecycle-info" v-if="result.environmentalTip || result.garbageName === '外卖餐盒'">
                      <h4><el-icon><InfoFilled /></el-icon> 全周期管理建议</h4>
                      <p v-if="result.environmentalTip">{{ result.environmentalTip }}</p>
                      <div v-if="result.garbageName === '外卖餐盒'">
                        <p>
                          该餐盒若为不可降解，从生产到填埋需 500 年，
                          建议后续点外卖备注「无需一次性餐具 / 使用可降解餐盒」，
                          平台已为您匹配 3 家提供可降解包装的商家
                        </p>
                      </div>
                    </div>
                    
                    <!-- 复杂垃圾处理步骤 -->
                    <div class="complex-steps" v-if="result.complexProcessingSteps && result.complexProcessingSteps.length > 0">
                      <h4><el-icon><List /></el-icon> 处理步骤</h4>
                      <el-steps :space="150" direction="vertical" :active="result.complexProcessingSteps.length">
                        <el-step 
                          v-for="(step, stepIndex) in result.complexProcessingSteps" 
                          :key="stepIndex"
                          :title="step"
                        />
                      </el-steps>
                    </div>
                    
                    <!-- 特殊处理规范 -->
                    <div class="special-handling" v-if="result.specialHandling && result.specialHandling !== ''">
                      <h4><el-icon><Warning /></el-icon> 特殊处理规范</h4>
                      <p>{{ result.specialHandling }}</p>
                    </div>
                  </el-tab-pane>
                </el-tabs>
              </div>
              
              <div class="result-actions">
                <el-button @click="submitRecyclingReceipt" type="success" v-if="hasRecyclableItems">提交回收凭证</el-button>
                <el-button @click="goToAlternatives">查看替代品</el-button>
                <el-button @click="showResult = false">继续识别</el-button>
              </div>
            </el-card>
          </div>
        </el-col>
        
        <el-col :span="24" :md="12" class="right-column">
          <el-card class="examples-section">
            <div slot="header">
              <h3><el-icon><Document /></el-icon>常见垃圾示例</h3>
            </div>
            
            <div class="category-section">
              <h4 class="category-title recyclable"><el-icon><Delete /></el-icon>可回收垃圾</h4>
              <div class="example-grid">
                <el-tag v-for="item in recyclableExamples" :key="item" type="success">{{ item }}</el-tag>
              </div>
            </div>
            
            <div class="category-section">
              <h4 class="category-title hazardous"><el-icon><Warning /></el-icon>有害垃圾</h4>
              <div class="example-grid">
                <el-tag v-for="item in hazardousExamples" :key="item" type="danger">{{ item }}</el-tag>
              </div>
            </div>
            
            <div class="category-section">
              <h4 class="category-title kitchen"><el-icon><Food /></el-icon>厨余垃圾</h4>
              <div class="example-grid">
                <el-tag v-for="item in kitchenExamples" :key="item" type="warning">{{ item }}</el-tag>
              </div>
            </div>
            
            <div class="category-section">
              <h4 class="category-title other"><el-icon><Document /></el-icon>其他垃圾</h4>
              <div class="example-grid">
                <el-tag v-for="item in otherExamples" :key="item" type="info">{{ item }}</el-tag>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <!-- 回到顶部按钮 -->
    <el-backtop :right="50" :bottom="50" />
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { imageAPI, recordAPI, recyclingAPI } from '@/api/garbage'
import { ElMessage } from 'element-plus'
import { Coin, InfoFilled, List, Warning, Picture, MagicStick, Document, Delete, Food } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'

export default {
  name: 'ImageRecognition',
  components: {
    Coin,
    InfoFilled,
    List,
    Warning,
    Picture,
    MagicStick,
    Document,
    Delete,
    Food
  },
  setup() {
    const router = useRouter()
    const imageFile = ref(null)
    const previewImage = ref(null)
    const recognizing = ref(false)
    const showResult = ref(false)
    const recognitionResult = ref(null)
    const recognitionResults = ref([]) // 用于存储所有识别结果
    const recyclingInfo = ref(null)
    
    // 计算是否有可回收物品
    const hasRecyclableItems = computed(() => {
      return recognitionResults.value && recognitionResults.value.some(result => 
        result.category === '可回收垃圾' || 
        (result.recyclingValue && result.recyclingValue > 0) ||
        result.garbageName === '旧衣服' ||
        result.garbageName === '纸团' ||
        result.garbageName === '易拉罐' ||
        result.garbageName === '塑料瓶'
      )
    })
    
    const recyclableExamples = [
      '塑料瓶', '玻璃瓶', '易拉罐', '废纸箱', '旧衣服', 
      '泡沫塑料', '金属制品', '报纸', '杂志', '纸板箱',
      '金属罐头盒', '快递盒', '纸箱', '易拉罐', '塑料容器',
      '铁罐', '铝罐', '书本', '纸袋', '布料', '纸团', '废纸'
    ]
    const hazardousExamples = [
      '废旧电池', '废灯管', '过期药品', '废油漆', '温度计', 
      '废胶片', '杀虫剂', '纽扣电池', '充电电池', '荧光灯',
      '节能灯', '手机电池', '电脑电池', '血压计', '打印机墨盒',
      '杀虫剂瓶', '农药瓶', '日光灯管', '节能灯', '水银温度计'
    ]
    const kitchenExamples = [
      '剩菜剩饭', '瓜果皮', '茶叶渣', '鱼骨', '落叶', 
      '菜叶', '蛋壳', '骨头', '咖啡渣', '中药渣',
      '果皮', '果核', '菜根', '虾壳', '蟹壳',
      '玉米棒', '甘蔗皮', '西瓜皮', '橘子皮', '柚子皮'
    ]
    const otherExamples = [
      '烟蒂', '纸巾', '陶瓷碎片', '尿不湿', '一次性餐具', 
      '尘土', '头发', '宠物粪便', '破损陶瓷', '卫生纸',
      '塑料袋', '普通垃圾袋'
    ]
    
    const goBack = () => {
      router.go(-1)
    }
    
    const handleFileChange = (file) => {
      imageFile.value = file.raw
      previewImage.value = URL.createObjectURL(file.raw)
      showResult.value = false
    }
    
    const recognizeImage = async () => {
      if (!imageFile.value) {
        ElMessage.warning('请先选择图片')
        return
      }
      
      try {
        recognizing.value = true
        const userId = localStorage.getItem('userId') || 'anonymous'
        const response = await imageAPI.uploadImage(imageFile.value, userId)
        
        if (response.data && response.data.success) {
          // 处理单个主要识别结果
          recognitionResult.value = response.data.data || response.data
          
          // 处理所有识别结果
          if (response.data.data && response.data.data.results) {
            recognitionResults.value = response.data.data.results.map(result => ({
              garbageName: result.name,
              category: result.category,
              confidence: result.confidence,
              processingMethod: result.suggestion,
              description: '', // 可以从数据库获取更详细的信息
              carbonReduction: result.carbonReductionCoefficient,
              recyclingValue: result.recyclingValue,
              carbonReductionCoefficient: result.carbonReductionCoefficient,
              degradationTime: result.degradationTime,
              environmentalTip: result.environmentalTip,
              complexProcessingSteps: result.complexProcessingSteps,
              specialHandling: result.specialHandling
            }))
          } else if (response.data.results) {
            recognitionResults.value = response.data.results.map(result => ({
              garbageName: result.name,
              category: result.category,
              confidence: result.confidence,
              processingMethod: result.suggestion,
              description: '',
              carbonReduction: result.carbonReductionCoefficient,
              recyclingValue: result.recyclingValue,
              carbonReductionCoefficient: result.carbonReductionCoefficient,
              degradationTime: result.degradationTime,
              environmentalTip: result.environmentalTip,
              complexProcessingSteps: result.complexProcessingSteps,
              specialHandling: result.specialHandling
            }))
          } else {
            // 如果只有一个结果，将其放入数组中
            recognitionResults.value = [{
              garbageName: recognitionResult.value.garbageName,
              category: recognitionResult.value.category,
              confidence: recognitionResult.value.confidence,
              processingMethod: recognitionResult.value.processingMethod,
              description: recognitionResult.value.description,
              carbonReduction: recognitionResult.value.carbonReduction,
              recyclingValue: recognitionResult.value.recyclingValue,
              carbonReductionCoefficient: recognitionResult.value.carbonReductionCoefficient,
              degradationTime: recognitionResult.value.degradationTime,
              environmentalTip: recognitionResult.value.environmentalTip
            }]
          }
          
          showResult.value = true
          
          // 获取回收信息
          if (recognitionResult.value.garbageName) {
            try {
              const recyclingResponse = await recyclingAPI.getGarbageRecyclingInfo(recognitionResult.value.garbageName)
              if (recyclingResponse.data && recyclingResponse.data.success) {
                recyclingInfo.value = recyclingResponse.data.data || recyclingResponse.data
              }
            } catch (error) {
              console.error('获取回收信息失败:', error)
            }
          }
        } else {
          ElMessage.error((response.data && response.data.errorMsg) || response.errorMsg || '识别失败')
        }
      } catch (error) {
        console.error('识别失败:', error)
        ElMessage.error('识别失败: ' + (error.response?.data?.errorMsg || error.message))
      } finally {
        recognizing.value = false
      }
    }
    
    const getCategoryType = (category) => {
      const typeMap = {
        '可回收垃圾': 'success',
        '有害垃圾': 'danger',
        '厨余垃圾': 'warning',
        '其他垃圾': 'info'
      }
      return typeMap[category] || 'info'
    }
    
    const submitAllRecords = async () => {
      try {
        const userId = localStorage.getItem('userId') || 'anonymous'
        const promises = recognitionResults.value.map(result => 
          recordAPI.submitRecord({
            userId,
            garbageName: result.garbageName,
            category: result.category,
            confidence: result.confidence,
            description: result.description,
            processingMethod: result.processingMethod,
            carbonReduction: result.carbonReduction,
            recyclingValue: result.recyclingValue,
            carbonReductionCoefficient: result.carbonReductionCoefficient,
            degradationTime: result.degradationTime,
            environmentalTip: result.environmentalTip
          })
        )
        
        await Promise.all(promises)
        ElMessage.success('所有记录保存成功')
      } catch (error) {
        console.error('保存记录失败:', error)
        ElMessage.error('保存记录失败: ' + (error.response?.data?.errorMsg || error.message))
      }
    }
    
    // 跳转到购买链接
    const goToPurchase = (link) => {
      window.open(link, '_blank');
    }
    
    // 提交回收凭证
    const submitRecyclingReceipt = () => {
      router.push('/recycling-receipt')
    }
    
    // 提交单个记录
    const submitRecord = async () => {
      try {
        const userId = localStorage.getItem('userId') || 'anonymous'
        // 提交当前选中的识别结果（第一个）
        const result = recognitionResults.value[0];
        const response = await recordAPI.submitRecord({
          userId,
          garbageName: result.garbageName,
          category: result.category,
          confidence: result.confidence,
          description: result.description,
          processingMethod: result.processingMethod,
          carbonReduction: result.carbonReduction,
          recyclingValue: result.recyclingValue,
          carbonReductionCoefficient: result.carbonReductionCoefficient,
          degradationTime: result.degradationTime,
          environmentalTip: result.environmentalTip
        })
        
        if (response.success) {
          ElMessage.success('记录保存成功')
        } else {
          ElMessage.error(response.errorMsg || '保存失败')
        }
      } catch (error) {
        console.error('保存记录失败:', error)
        ElMessage.error('保存记录失败: ' + (error.response?.data?.errorMsg || error.message))
      }
    }
    
    // 跳转到替代品页面
    const goToAlternatives = () => {
      router.push('/alternatives')
    }
    
    // 检查绿色替代品
    const checkGreenAlternatives = async (garbageName) => {
      try {
        // 这里应该实现检查绿色替代品的逻辑
        console.log('检查绿色替代品:', garbageName)
      } catch (error) {
        console.error('检查绿色替代品失败:', error)
      }
    }
    
    return {
      imageFile,
      previewImage,
      recognizing,
      showResult,
      recognitionResult,
      recognitionResults, // 添加到返回值中
      recyclingInfo,
      submitRecyclingReceipt,
      recyclableExamples,
      hazardousExamples,
      kitchenExamples,
      otherExamples,
      goBack,
      handleFileChange,
      recognizeImage,
      getCategoryType,
      goToAlternatives,
      checkGreenAlternatives,
      goToPurchase,
      hasRecyclableItems // 添加这个计算属性到返回值中
    }
  }
}
</script>

<style scoped>
.image-recognition {
  padding: 20px;
  background: linear-gradient(135deg, #e0f7e0 0%, #c8e6c9 100%);
  min-height: 100vh;
  position: relative;
  overflow: hidden;
}

.image-recognition::before {
  content: "";
  position: absolute;
  top: -50px;
  right: -50px;
  width: 200px;
  height: 200px;
  border-radius: 50%;
  background: rgba(76, 175, 80, 0.1);
  z-index: 0;
}

.image-recognition::after {
  content: "";
  position: absolute;
  bottom: -80px;
  left: -30px;
  width: 300px;
  height: 300px;
  border-radius: 50%;
  background: rgba(139, 195, 74, 0.1);
  z-index: 0;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  position: relative;
  z-index: 1;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
  position: relative;
  z-index: 1;
}

.page-header h1 {
  font-size: 2.5rem;
  color: #2e7d32;
  margin-bottom: 10px;
  font-weight: 600;
}

.page-header p {
  font-size: 1.1rem;
  color: #4caf50;
  margin-bottom: 0;
}

.main-content {
  margin-bottom: 20px;
}

.upload-section,
.result-section,
.examples-section {
  margin-bottom: 20px;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  border: none;
  position: relative;
  z-index: 1;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(10px);
}

.upload-section :deep(.el-card__header),
.result-section :deep(.el-card__header),
.examples-section :deep(.el-card__header) {
  border-bottom: 1px solid #e8f5e9;
  padding: 15px 20px;
  background: rgba(76, 175, 80, 0.05);
}

.upload-section :deep(.el-card__header) h3,
.result-section :deep(.el-card__header) h3,
.examples-section :deep(.el-card__header) h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  color: #2e7d32;
  font-weight: 600;
}

.upload-demo :deep(.el-upload) {
  width: 100%;
}

.upload-demo :deep(.el-upload-dragger) {
  width: 100%;
  border: 2px dashed #81c784;
  border-radius: 12px;
  background: rgba(232, 245, 233, 0.5);
  transition: all 0.3s ease;
}

.upload-demo :deep(.el-upload-dragger:hover) {
  border-color: #4caf50;
  background: rgba(222, 240, 223, 0.7);
}

.upload-demo :deep(.el-upload-dragger .el-icon-upload) {
  font-size: 67px;
  color: #4caf50;
  margin: 20px 0;
}

.preview-container {
  text-align: center;
  margin: 20px 0;
}

.preview-image {
  max-width: 100%;
  max-height: 300px;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border: 1px solid #e0e0e0;
}

.action-buttons {
  text-align: center;
  margin-top: 20px;
}

.action-buttons :deep(.el-button) {
  background: linear-gradient(135deg, #4caf50, #2e7d32);
  border: none;
  padding: 12px 24px;
  font-size: 16px;
  border-radius: 30px;
  box-shadow: 0 4px 15px rgba(76, 175, 80, 0.3);
  transition: all 0.3s ease;
}

.action-buttons :deep(.el-button:hover) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(76, 175, 80, 0.4);
  background: linear-gradient(135deg, #43a047, #1b5e20);
}

.action-buttons :deep(.el-button:disabled) {
  background: #cccccc;
  box-shadow: none;
}

.result-content {
  padding: 20px 0;
}

.result-main {
  text-align: center;
  padding: 20px;
  background: rgba(232, 245, 233, 0.5);
  border-radius: 12px;
  margin-bottom: 20px;
}

.garbage-name {
  font-size: 28px;
  font-weight: bold;
  margin: 15px 0;
  color: #2e7d32;
}

.category :deep(.el-tag) {
  font-size: 16px;
  padding: 10px 20px;
  border-radius: 30px;
  border: none;
  font-weight: 600;
}

.confidence {
  font-size: 16px;
  color: #666;
  margin-top: 10px;
}

.result-details h4 {
  color: #2e7d32;
  margin-top: 20px;
  margin-bottom: 10px;
  font-size: 18px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.result-details p {
  color: #666;
  line-height: 1.6;
  font-size: 15px;
}

.category-section {
  margin-bottom: 25px;
}

.category-title {
  color: #2e7d32;
  padding-left: 10px;
  border-left: 4px solid #4caf50;
  margin-bottom: 15px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
}

.category-title.recyclable {
  border-color: #4caf50;
}

.category-title.hazardous {
  border-color: #f44336;
}

.category-title.kitchen {
  border-color: #ff9800;
}

.category-title.other {
  border-color: #9e9e9e;
}

.example-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin: 15px 0 25px 0;
}

.example-grid .el-tag {
  margin: 5px;
  border-radius: 20px;
  padding: 8px 15px;
  background: rgba(232, 245, 233, 0.7);
  border: 1px solid #c8e6c9;
  color: #2e7d32;
}

.example-grid .el-tag:hover {
  background: #c8e6c9;
  transform: translateY(-2px);
  transition: all 0.3s ease;
}

.recycling-info {
  background-color: #e8f5e9;
  border: 1px solid #c8e6c9;
  border-radius: 12px;
  padding: 20px;
  margin-top: 20px;
}

.recycling-info h4 {
  margin: 0 0 15px 0;
  color: #2e7d32;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
}

.recycling-info p {
  margin: 8px 0;
  color: #666;
  line-height: 1.6;
}

.recycling-info .highlight {
  color: #2e7d32;
  font-weight: bold;
}

.lifecycle-info {
  background-color: #e3f2fd;
  border: 1px solid #bbdefb;
  border-radius: 12px;
  padding: 20px;
  margin-top: 20px;
}

.lifecycle-info h4 {
  margin: 0 0 15px 0;
  color: #1976d2;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
}

.lifecycle-info p {
  margin: 8px 0;
  color: #666;
  line-height: 1.6;
}

.complex-steps {
  margin-top: 20px;
}

.complex-steps h4 {
  color: #2e7d32;
  margin-bottom: 15px;
  font-size: 18px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.special-handling {
  background-color: #fff3e0;
  border: 1px solid #ffe0b2;
  border-radius: 12px;
  padding: 20px;
  margin-top: 20px;
}

.special-handling h4 {
  margin: 0 0 15px 0;
  color: #ef6c00;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
}

.special-handling p {
  margin: 8px 0;
  color: #666;
  line-height: 1.6;
}

.result-actions {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-top: 20px;
  padding: 20px;
  border-top: 1px solid #eee;
}

.result-actions :deep(.el-button) {
  border-radius: 30px;
  padding: 10px 20px;
}

.result-actions :deep(.el-button--success) {
  background: linear-gradient(135deg, #4caf50, #2e7d32);
  border: none;
}

/* 响应式设计 */
@media (max-width: 992px) {
  .container {
    padding: 10px;
  }
  
  .page-header h1 {
    font-size: 2rem;
  }
  
  .page-header p {
    font-size: 1rem;
  }
  
  .main-content {
    gap: 20px;
  }
  
  .example-grid .el-tag {
    padding: 6px 12px;
    font-size: 14px;
  }
}

@media (max-width: 768px) {
  .image-recognition {
    padding: 10px;
  }
  
  .page-header h1 {
    font-size: 1.8rem;
  }
  
  .page-header p {
    font-size: 0.9rem;
  }
  
  .upload-demo :deep(.el-upload-dragger .el-icon-upload) {
    font-size: 48px;
    margin: 15px 0;
  }
  
  .example-grid {
    gap: 8px;
  }
  
  .example-grid .el-tag {
    padding: 5px 10px;
    font-size: 13px;
  }
  
  .result-actions {
    flex-direction: column;
    align-items: center;
  }
  
  .result-actions :deep(.el-button) {
    width: 80%;
    margin-bottom: 10px;
  }
}

@media (max-width: 576px) {
  .page-header h1 {
    font-size: 1.5rem;
  }
  
  .page-header p {
    font-size: 0.8rem;
  }
  
  .example-grid .el-tag {
    padding: 4px 8px;
    font-size: 12px;
  }
  
  .garbage-name {
    font-size: 24px;
  }
  
  .category :deep(.el-tag) {
    font-size: 14px;
    padding: 8px 16px;
  }
}
</style>