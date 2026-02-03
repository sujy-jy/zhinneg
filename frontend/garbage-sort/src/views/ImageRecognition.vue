<template>
  <div class="image-recognition">
    <div class="container">
      <el-page-header @back="goBack" content="图像识别" />
      
      <div class="page-header">
        <div class="header-content">
          <h1 class="main-title">
            <span class="title-icon"><el-icon><Camera /></el-icon></span>
            智能图像识别
          </h1>
          <div class="subtitle-section">
            <p class="subtitle-item">
              <el-icon><Picture /></el-icon>
              拍照识别垃圾类型
            </p>
            <p class="subtitle-item">
              <el-icon><Lightning /></el-icon>
              助力绿色生活
            </p>
          </div>
        </div>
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
                
                <!-- 添加示例图片入口 -->
                <el-button @click="showExampleImages" type="info" size="large">
                  <el-icon><Picture /></el-icon>
                  示例图片
                </el-button>
              </div>
            </div>
          </el-card>
          
          <!-- 添加垃圾分类知识小贴士模块 -->
          <el-card class="tips-section" v-if="!showResult && !recognizing">
            <div slot="header">
              <h3><el-icon><Lightning /></el-icon>垃圾分类知识小贴士</h3>
            </div>
            
            <div class="tips-content">
              <div class="tip-item" v-for="(tip, index) in garbageTips" :key="index">
                <el-tag :type="tip.type">{{ tip.category }}</el-tag>
                <p class="tip-question">{{ tip.question }}</p>
                <p class="tip-answer">{{ tip.answer }}</p>
              </div>
            </div>
          </el-card>
          
          <!-- Loading Skeleton -->
          <el-card class="result-section" v-if="recognizing">
            <el-skeleton animated :rows="5">
              <template #template>
                <div style="padding: 20px">
                  <el-skeleton-item variant="h1" style="width: 50%; margin-bottom: 20px" />
                  <div style="display: flex; gap: 10px; margin-bottom: 20px">
                    <el-skeleton-item variant="button" style="width: 80px" />
                    <el-skeleton-item variant="button" style="width: 80px" />
                  </div>
                  <el-skeleton-item variant="p" style="width: 100%" />
                  <el-skeleton-item variant="p" style="width: 80%" />
                  <el-skeleton-item variant="p" style="width: 60%" />
                </div>
              </template>
            </el-skeleton>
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
                        <!-- 添加为何这样分的说明 -->
                        <p class="category-explanation">{{ getCategoryExplanation(result.category) }}</p>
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
                      
                    <div class="carbon-reduction-card" v-if="result.carbonReductionCoefficient">
                      <div class="card-icon">
                        <el-icon><DataAnalysis /></el-icon>
                      </div>
                      <div class="card-content">
                        <h4>碳减排贡献</h4>
                        <p>回收此物品可减少约 <span class="highlight">{{ result.carbonReductionCoefficient.toFixed(2) }}</span> kg CO₂</p>
                        <el-progress 
                          :percentage="Math.min((result.carbonReductionCoefficient / 0.5) * 100, 100)" 
                          status="success" 
                          :show-text="false" 
                          :stroke-width="10"
                        />
                        <p class="small-text">相当于节约了 {{ (result.carbonReductionCoefficient * 2).toFixed(2) }} 度电</p>
                      </div>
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

                    <!-- 处理步骤（时间线样式） -->
                    <div class="steps-card" v-if="result.complexProcessingSteps && result.complexProcessingSteps.length">
                      <div class="steps-header">
                        <h4><el-icon><InfoFilled /></el-icon> 处理步骤</h4>
                        <el-button size="small" @click="copyItemSteps(result)">复制</el-button>
                      </div>
                      <el-timeline>
                        <el-timeline-item v-for="(s, i) in result.complexProcessingSteps" :key="i" :timestamp="`步骤 ${i+1}`">
                          <div class="steps-item">
                            <div class="steps-badge">{{ i + 1 }}</div>
                            <div class="steps-text">{{ s }}</div>
                          </div>
                        </el-timeline-item>
                      </el-timeline>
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
                <el-tag 
                  v-for="item in recyclableExamples" 
                  :key="item" 
                  type="success"
                  @mouseenter="showCategoryDetail('可回收垃圾', item)"
                >
                  {{ item }}
                </el-tag>
              </div>
            </div>
            
            <div class="category-section">
              <h4 class="category-title hazardous"><el-icon><Warning /></el-icon>有害垃圾</h4>
              <div class="example-grid">
                <el-tag 
                  v-for="item in hazardousExamples" 
                  :key="item" 
                  type="danger"
                  @mouseenter="showCategoryDetail('有害垃圾', item)"
                >
                  {{ item }}
                </el-tag>
              </div>
            </div>
            
            <div class="category-section">
              <h4 class="category-title kitchen"><el-icon><Food /></el-icon>厨余垃圾</h4>
              <div class="example-grid">
                <el-tag 
                  v-for="item in kitchenExamples" 
                  :key="item" 
                  type="warning"
                  @mouseenter="showCategoryDetail('厨余垃圾', item)"
                >
                  {{ item }}
                </el-tag>
              </div>
            </div>
            
            <div class="category-section">
              <h4 class="category-title other"><el-icon><Document /></el-icon>其他垃圾</h4>
              <div class="example-grid">
                <el-tag 
                  v-for="item in otherExamples" 
                  :key="item" 
                  type="info"
                  @mouseenter="showCategoryDetail('其他垃圾', item)"
                >
                  {{ item }}
                </el-tag>
              </div>
            </div>
          </el-card>
          
          <!-- 添加分类原因和处理流程浮窗 -->
          <el-card class="category-detail-section" v-if="showCategoryDetailCard">
            <div slot="header">
              <h3><el-icon><InfoFilled /></el-icon>{{ categoryDetail.title }}</h3>
            </div>
            
            <div class="detail-content">
              <p><strong>分类原因：</strong>{{ categoryDetail.reason }}</p>
              <p><strong>处理流程：</strong>{{ categoryDetail.process }}</p>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    <!-- 示例图片对话框 -->
    <el-dialog v-model="showExampleDialog" title="示例图片" width="60%">
      <div class="example-images-grid">
        <div 
          class="example-image-item" 
          v-for="(image, index) in exampleImages" 
          :key="index"
          @click="selectExampleImage(image)"
        >
          <img :src="image.url" :alt="image.name" />
          <p>{{ image.name }}</p>
        </div>
      </div>
    </el-dialog>
    
    <!-- 回到顶部按钮 -->
    <el-backtop :right="50" :bottom="50" />
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { imageAPI, recordAPI } from '@/api/garbage'
import { ElMessage } from 'element-plus'
import { Coin, InfoFilled, List, Warning, Picture, MagicStick, Document, Delete, Food, Lightning, DataAnalysis, Camera } from '@element-plus/icons-vue'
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
    Food,
    Lightning,
    DataAnalysis,
    Camera
  },
  setup() {
    const router = useRouter()
    const imageFile = ref(null)
    const previewImage = ref(null)
    const recognizing = ref(false)
    const showResult = ref(false)
    const recognitionResult = ref(null)
    const recognitionResults = ref([]) // 用于存储所有识别结果
    
    const showCategoryDetailCard = ref(false)
    const categoryDetail = ref({
      title: '',
      reason: '',
      process: ''
    })
    
    // 示例图片相关
    const showExampleDialog = ref(false)
    const exampleImages = ref([
      { name: '塑料瓶', url: '/images/shilie/plastic_bottle.png' },
      { name: '废电池', url: '/images/shilie/used_batteries.png' },
      { name: '苹果皮', url: '/images/shilie/apple_peel.png' },
      { name: '旧衣服', url: '/images/shilie/old_clothes.png' }
    ])
    
    // 垃圾分类知识小贴士
    const garbageTips = ref([
      {
        category: '可回收垃圾',
        type: 'success',
        question: '你知道旧手机属于啥垃圾不？',
        answer: '旧手机属于可回收垃圾，含有贵金属可以回收利用。'
      },
      {
        category: '有害垃圾',
        type: 'danger',
        question: '废灯管为什么不能随意丢弃？',
        answer: '废灯管含有汞等有害物质，需要特殊处理防止污染环境。'
      },
      {
        category: '厨余垃圾',
        type: 'warning',
        question: '瓜果皮核属于什么垃圾？',
        answer: '瓜果皮核属于厨余垃圾，可以用于堆肥制作有机肥料。'
      },
      {
        category: '其他垃圾',
        type: 'info',
        question: '用过的纸巾属于什么垃圾？',
        answer: '用过的纸巾属于其他垃圾，因为已被污染无法回收利用。'
      }
    ])
    
    
    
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
    
    // 获取分类解释
    const getCategoryExplanation = (category) => {
      const explanationMap = {
        '可回收垃圾': '可再生循环利用的废弃物',
        '有害垃圾': '含毒有害物质，需特殊处理',
        '厨余垃圾': '易腐烂，可堆肥或沼气发酵',
        '其他垃圾': '除上述三类外的其他生活废弃物'
      }
      return explanationMap[category] || ''
    }
    
    const submitAllRecords = async () => {
      try {
        const userId = localStorage.getItem('userId') || 'anonymous'
        const promises = recognitionResults.value.map(result => 
          recordAPI.saveRecord({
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
    
    // 提交单个记录
    const submitRecord = async () => {
      try {
        const userId = localStorage.getItem('userId') || 'anonymous'
        // 提交当前选中的识别结果（第一个）
        const result = recognitionResults.value[0];
        const response = await recordAPI.saveRecord({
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
    
    
    // 检查绿色替代品
    const checkGreenAlternatives = async (garbageName) => {
      try {
        // 这里应该实现检查绿色替代品的逻辑
        console.log('检查绿色替代品:', garbageName)
      } catch (error) {
        console.error('检查绿色替代品失败:', error)
      }
    }
    
    // 显示分类详情
    const showCategoryDetail = (category, itemName) => {
      showCategoryDetailCard.value = true;
      
      // 根据分类和物品名称设置详细信息
      const detailMap = {
        '可回收垃圾': {
          title: `${itemName}的分类信息`,
          reason: `${itemName}可以回收再利用，具有再生价值。`,
          process: '清洁晾干后投放至可回收物收集容器。'
        },
        '有害垃圾': {
          title: `${itemName}的分类信息`,
          reason: `${itemName}含有害物质，随意丢弃会污染环境。`,
          process: '密封包装后投放至有害垃圾收集容器，或送至指定回收点。'
        },
        '厨余垃圾': {
          title: `${itemName}的分类信息`,
          reason: `${itemName}易腐烂，可用于堆肥或沼气发酵。`,
          process: '沥干水分后投放至厨余垃圾收集容器。'
        },
        '其他垃圾': {
          title: `${itemName}的分类信息`,
          reason: `${itemName}无再生利用价值，且不易降解。`,
          process: '装入垃圾袋后投放至其他垃圾收集容器。'
        }
      };
      
      categoryDetail.value = detailMap[category] || {
        title: `${itemName}的分类信息`,
        reason: '暂无详细分类原因',
        process: '请按当地垃圾分类标准投放'
      };
    }
    
    // 显示示例图片
    const showExampleImages = () => {
      showExampleDialog.value = true;
    }
    
    // 选择示例图片
    const selectExampleImage = async (image) => {
      try {
        // 显示加载状态
        recognizing.value = true;
        showExampleDialog.value = false;
        
        // 构建图片的完整URL
        const imageUrl = image.url;
        
        // 使用fetch获取图片数据
        const response = await fetch(imageUrl);
        const blob = await response.blob();
        
        // 创建File对象
        const fileName = `${image.name}.jpg`;
        const file = new File([blob], fileName, { type: 'image/jpeg' });
        
        // 设置imageFile
        imageFile.value = file;
        
        // 设置预览图片
        previewImage.value = URL.createObjectURL(file);
        
        // 显示成功消息
        ElMessage.success(`已选择示例图片: ${image.name}，正在识别中...`);
        
        // 等待一段时间确保UI更新后再开始识别
        setTimeout(() => {
          recognizeImage();
        }, 500);
      } catch (error) {
        console.error('选择示例图片失败:', error);
        ElMessage.error('选择示例图片失败: ' + (error.message || '未知错误'));
        recognizing.value = false;
      }
    }
    
    // 跳转到垃圾分类游戏
    const goToGarbageGame = () => {
      router.push('/throw')
    }
    
    const copyItemSteps = async (item) => {
      try {
        const arr = Array.isArray(item?.complexProcessingSteps) ? item.complexProcessingSteps : []
        if (!arr.length) return
        const text = arr.map((s, i) => `${i + 1}. ${s}`).join('\n')
        await navigator.clipboard.writeText(text)
        ElMessage.success('已复制处理步骤')
      } catch (e) {
        ElMessage.error('复制失败')
      }
    }
    
    return {
      imageFile,
      previewImage,
      recognizing,
      showResult,
      recognitionResult,
      recognitionResults,
      
      recyclableExamples,
      hazardousExamples,
      kitchenExamples,
      otherExamples,
      goBack,
      handleFileChange,
      recognizeImage,
      getCategoryType,
      getCategoryExplanation,
      goToPurchase,
      showCategoryDetailCard,
      categoryDetail,
      showCategoryDetail,
      garbageTips,
      showExampleDialog,
      exampleImages,
      showExampleImages,
      selectExampleImage,
      copyItemSteps,
      goToGarbageGame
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
  background: rgba(255, 255, 255, 0.7);
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.header-content {
  max-width: 800px;
  margin: 0 auto;
}

.main-title {
  font-size: 2.2rem;
  color: #2e7d32;
  margin-bottom: 20px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}

.title-icon {
  background: linear-gradient(135deg, #4caf50, #2e7d32);
  border-radius: 50%;
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.subtitle-section {
  display: flex;
  justify-content: center;
  gap: 30px;
  flex-wrap: wrap;
}

.subtitle-item {
  font-size: 1.1rem;
  color: #4caf50;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

.main-content {
  margin-bottom: 20px;
}

.upload-section,
.result-section,
.examples-section,
.tips-section,
.category-detail-section {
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
.examples-section :deep(.el-card__header),
.tips-section :deep(.el-card__header),
.category-detail-section :deep(.el-card__header) {
  border-bottom: 1px solid #e8f5e9;
  padding: 15px 20px;
  background: rgba(76, 175, 80, 0.05);
}

.upload-section :deep(.el-card__header) h3,
.result-section :deep(.el-card__header) h3,
.examples-section :deep(.el-card__header) h3,
.tips-section :deep(.el-card__header) h3,
.category-detail-section :deep(.el-card__header) h3 {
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
  display: flex;
  gap: 15px;
  justify-content: center;
  flex-wrap: wrap;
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

.action-buttons :deep(.el-button--info) {
  background: linear-gradient(135deg, #909399, #606266);
}

.action-buttons :deep(.el-button--info:hover) {
  background: linear-gradient(135deg, #707276, #404244);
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

.category-explanation {
  margin-top: 10px;
  font-size: 14px;
  color: #666;
  font-style: italic;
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
  cursor: pointer;
  transition: all 0.3s ease;
}

.example-grid .el-tag:hover {
  background: #c8e6c9;
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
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

/* 新增样式 */
.tips-content {
  padding: 15px 0;
}

.tip-item {
  margin-bottom: 20px;
  padding: 15px;
  border-radius: 10px;
  background-color: #f5f9ff;
  border: 1px solid #e1ebf5;
}

.tip-item:last-child {
  margin-bottom: 0;
}

.tip-question {
  font-weight: bold;
  margin: 10px 0 5px 0;
  color: #333;
}

.tip-answer {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.history-content {
  padding: 15px 0;
}

.history-item {
  margin-bottom: 15px;
  padding: 15px;
  border-radius: 10px;
  background-color: #fffaf0;
  border: 1px solid #ffe5b4;
}

.history-item:last-child {
  margin-bottom: 0;
}

.history-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.history-name {
  font-weight: bold;
  color: #333;
}

.history-description {
  font-size: 14px;
  color: #666;
  margin: 0;
}

.game-entry {
  text-align: center;
  padding: 15px 0;
  border-top: 1px dashed #e0e0e0;
  margin-top: 15px;
}

.detail-content {
  padding: 15px 0;
}

.detail-content p {
  margin: 10px 0;
  line-height: 1.6;
}

.example-images-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 20px;
  padding: 20px 0;
}

.example-image-item {
  text-align: center;
  cursor: pointer;
  transition: transform 0.3s ease;
  border-radius: 10px;
  padding: 10px;
}

.example-image-item:hover {
  transform: translateY(-5px);
  background-color: #f5f9ff;
}

.example-image-item img {
  width: 100%;
  height: 120px;
  object-fit: cover;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  border: 2px solid transparent;
  transition: border-color 0.3s ease;
}

.example-image-item:hover img {
  border-color: #4caf50;
}

.example-image-item p {
  margin: 10px 0 0 0;
  font-size: 14px;
  color: #333;
  font-weight: 500;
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
  
  .action-buttons {
    flex-direction: column;
    align-items: center;
  }
  
  .action-buttons :deep(.el-button) {
    width: 80%;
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
  
  .example-images-grid {
    grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  }
}

@media (max-width: 576px) {
  .page-header {
    padding: 15px 10px;
  }
  
  .main-title {
    font-size: 1.5rem;
  }
  
  .title-icon {
    width: 40px;
    height: 40px;
  }
  
  .subtitle-item {
    font-size: 0.9rem;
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
  
  .example-images-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
 
.carbon-reduction-card {
  display: flex;
  align-items: center;
  background: linear-gradient(135deg, #f1f8e9 0%, #dcedc8 100%);
  border-radius: 12px;
  padding: 15px;
  margin-top: 20px;
  border: 1px solid #c5e1a5;
}

.carbon-reduction-card .card-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
  color: #4caf50;
  font-size: 24px;
  box-shadow: 0 4px 10px rgba(76, 175, 80, 0.2);
}

.carbon-reduction-card .card-content {
  flex: 1;
}

.carbon-reduction-card h4 {
  margin: 0 0 5px 0;
  color: #33691e;
  font-size: 16px;
}

.carbon-reduction-card p {
  margin: 5px 0;
  font-size: 14px;
  color: #558b2f;
}

.carbon-reduction-card .highlight {
  font-weight: bold;
  font-size: 18px;
  color: #2e7d32;
}

.carbon-reduction-card .small-text {
  font-size: 12px;
  color: #689f38;
  margin-top: 5px;
}

.steps-card { margin-top: 20px; }
.steps-header { display:flex; align-items:center; justify-content: space-between; }
.steps-item { display:flex; align-items:flex-start; gap:10px; padding:8px 0; }
.steps-badge { width:24px; height:24px; border-radius:50%; background:#409EFF; color:#fff; display:flex; align-items:center; justify-content:center; font-size:12px; box-shadow: 0 2px 6px rgba(64,158,255,.3); }
.steps-text { flex:1; color:#606266; }
</style>
