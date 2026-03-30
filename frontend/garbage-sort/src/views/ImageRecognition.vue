<template>
  <div class="image-recognition full-screen-layout">
    <!-- 顶部导航区 -->
    <div class="header-area">
      <el-page-header @back="goBack" content="图像识别" class="custom-page-header">
        <template #content>
          <div class="header-title-row">
            <span class="page-title">智能图像识别</span>
            <span class="sub-title"><el-icon><Lightning /></el-icon> 助力绿色生活</span>
          </div>
        </template>
      </el-page-header>
    </div>

    <!-- 主内容区：左右分栏，高度自适应 -->
    <div class="content-area">
      <el-row :gutter="20" class="full-height-row">
        <!-- 左侧：上传与预览 -->
        <el-col :span="24" :md="10" :lg="9" class="left-col">
          <el-card class="upload-card full-height-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <span class="title"><el-icon><Camera /></el-icon> 图像上传</span>
                <el-button type="primary" link @click="showExampleImages">使用示例图片</el-button>
              </div>
            </template>
            
            <div class="upload-container">
              <!-- 状态1: 初始上传 -->
              <div v-if="!showResult && !recognizing && !previewImage" class="upload-initial">
                <el-upload
                  class="upload-area"
                  drag
                  action="#"
                  :auto-upload="false"
                  :show-file-list="false"
                  :on-change="handleFileChange"
                  accept="image/*"
                >
                  <el-icon class="el-icon-upload"><UploadFilled /></el-icon>
                  <div class="el-upload__text">
                    <h3>点击或拖拽上传图片</h3>
                    <p>支持 JPG/PNG，最大 50MB</p>
                  </div>
                </el-upload>
              </div>

              <!-- 状态1.5: 已上传图片，显示预览和开始识别按钮 -->
              <div v-else-if="!showResult && !recognizing && previewImage" class="preview-before-recognize">
                <div class="image-wrapper">
                  <img :src="previewImage" class="preview-img" alt="预览" />
                </div>
                
                <div class="action-bar">
                  <el-button 
                    type="primary" 
                    size="large" 
                    class="start-btn"
                    @click="recognizeImage"
                    :disabled="!imageFile"
                  >
                    <el-icon><MagicStick /></el-icon> 开始识别
                  </el-button>
                  <el-upload
                    action="#"
                    :auto-upload="false"
                    :show-file-list="false"
                    :on-change="handleFileChange"
                    accept="image/*"
                    class="reupload-inline"
                  >
                    <el-button round>
                      <el-icon><Refresh /></el-icon> 重新选择
                    </el-button>
                  </el-upload>
                </div>
              </div>

              <!-- 状态2: 预览/识别中/结果展示 -->
              <div v-else class="preview-mode">
                <div class="image-wrapper">
                  <img :src="previewImage" class="preview-img" alt="预览" />
                  <div class="scan-overlay" v-if="recognizing">
                    <div class="scan-line"></div>
                  </div>
                </div>
                
                <div class="re-upload-bar">
                  <el-upload
                    action="#"
                    :auto-upload="false"
                    :show-file-list="false"
                    :on-change="handleFileChange"
                    accept="image/*"
                  >
                    <el-button round>
                      <el-icon><Refresh /></el-icon> 重新拍照
                    </el-button>
                  </el-upload>
                </div>
              </div>
            </div>
            
            <!-- 底部小贴士轮播 (仅在初始状态显示) -->
            <div class="mini-tips" v-if="!showResult && !recognizing">
              <div class="tips-header"><el-icon><InfoFilled /></el-icon> 每日知识</div>
              <el-carousel height="60px" direction="vertical" :autoplay="true" indicator-position="none">
                <el-carousel-item v-for="(tip, idx) in garbageTips" :key="idx">
                  <div class="tip-content">
                    <el-tag size="small" :type="tip.type" effect="plain">{{ tip.category }}</el-tag>
                    <span class="tip-text">{{ tip.question }} {{ tip.answer }}</span>
                  </div>
                </el-carousel-item>
              </el-carousel>
            </div>
          </el-card>
        </el-col>

        <!-- 右侧：结果与信息 -->
        <el-col :span="24" :md="14" :lg="15" class="right-col">
          
          <!-- 状态1: 常见示例 (初始状态) -->
          <el-card v-if="!showResult && !recognizing" class="examples-card full-height-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <span class="title"><el-icon><Document /></el-icon> 常见垃圾分类示例</span>
              </div>
            </template>
            <div class="examples-grid-container">
              <div v-for="(cate, key) in exampleCategories" :key="key" class="example-category-block">
                <h4 :class="['cate-name', cate.class]">
                  <el-icon><component :is="cate.icon" /></el-icon> {{ cate.name }}
                </h4>
                <div class="tags-cloud">
                  <el-tag 
                    v-for="item in cate.items" 
                    :key="item" 
                    :type="cate.type" 
                    effect="light"
                    class="example-tag"
                    @click="fillExample(item)"
                  >
                    {{ item }}
                  </el-tag>
                </div>
              </div>
            </div>
            
            <!-- 底部补充信息：排行榜或最新记录 -->
            <div class="extra-info-section">
              <el-divider><el-icon><DataAnalysis /></el-icon> 近期识别热榜</el-divider>
              <div class="hot-list">
                <div class="hot-item" v-for="(item, i) in ['外卖餐盒', '快递纸箱', '奶茶杯', '旧衣物', '废电池']" :key="i">
                  <span class="rank-num" :class="'top-' + (i+1)">{{ i+1 }}</span>
                  <span class="item-name">{{ item }}</span>
                  <span class="heat-bar"></span>
                </div>
              </div>
            </div>
          </el-card>

          <!-- 状态2: 识别中骨架屏 -->
          <el-card v-if="recognizing" class="loading-card full-height-card" shadow="never">
            <div class="loading-content">
              <el-skeleton animated>
                <template #template>
                  <div class="skeleton-header">
                    <el-skeleton-item variant="circle" style="width: 60px; height: 60px" />
                    <div style="flex: 1; margin-left: 20px">
                      <el-skeleton-item variant="h1" style="width: 50%" />
                      <el-skeleton-item variant="text" style="width: 30%; margin-top: 10px" />
                    </div>
                  </div>
                  <el-skeleton-item variant="text" style="margin-top: 30px; height: 40px" />
                  <div style="margin-top: 20px">
                    <el-skeleton-item variant="p" style="width: 100%" />
                    <el-skeleton-item variant="p" style="width: 100%" />
                    <el-skeleton-item variant="p" style="width: 80%" />
                  </div>
                </template>
              </el-skeleton>
              <div class="loading-text">正在分析图像特征...</div>
            </div>
          </el-card>

          <!-- 状态3: 识别结果 -->
          <div v-if="showResult" class="result-container full-height-card">
            <el-card class="result-card full-height-card" shadow="hover">
              <el-tabs v-model="activeTab" class="result-tabs">
                <el-tab-pane 
                  v-for="(result, index) in recognitionResults" 
                  :key="index"
                  :name="'item-'+index"
                  :label="result.garbageName"
                >
                  <div class="result-scroll-content">
                    <!-- 结果头部：名称与分类 -->
                    <div class="result-hero">
                      <div class="hero-left">
                        <h1 class="garbage-name">{{ result.garbageName }}</h1>
                        <div class="confidence-badge">
                          <el-icon><Aim /></el-icon> 置信度 {{ (result.confidence * 100).toFixed(0) }}%
                        </div>
                      </div>
                      <div class="hero-right">
                        <el-tag :type="getCategoryType(result.category)" class="category-badge" effect="dark">
                          {{ result.category }}
                        </el-tag>
                      </div>
                    </div>
                    
                    <el-alert
                      :title="result.processingMethod || '建议投放至相关分类容器'"
                      type="success"
                      :closable="false"
                      show-icon
                      class="main-advice"
                    />

                    <!-- 核心信息卡片 -->
                    <div class="core-info-section">
                      <div class="info-grid">
                        <div class="info-card">
                          <div class="info-icon">
                            <el-icon><Box /></el-icon>
                          </div>
                          <div class="info-content">
                            <div class="info-label">分类说明</div>
                            <div class="info-value">{{ getCategoryExplanation(result.category) }}</div>
                          </div>
                        </div>
                        <div class="info-card" v-if="result.recyclingValue">
                          <div class="info-icon value-icon">
                            <el-icon><DataAnalysis /></el-icon>
                          </div>
                          <div class="info-content">
                            <div class="info-label">回收价值</div>
                            <div class="info-value highlight">¥ {{ result.recyclingValue.toFixed(2) }} /个</div>
                          </div>
                        </div>
                      </div>
                    </div>

                    <!-- 碳减排卡片 -->
                    <div class="carbon-section" v-if="result.carbonReductionCoefficient">
                      <div class="carbon-icon">
                        <el-icon><Filter /></el-icon>
                      </div>
                      <div class="carbon-info">
                        <div class="carbon-title">碳减排贡献</div>
                        <div class="carbon-value">
                          <span class="num">{{ result.carbonReductionCoefficient.toFixed(2) }}</span> kg CO₂
                        </div>
                        <div class="carbon-desc">相当于节约了 {{ (result.carbonReductionCoefficient * 2).toFixed(2) }} 度电</div>
                      </div>
                      <div class="carbon-progress">
                        <el-progress 
                          :percentage="Math.min(result.carbonReductionCoefficient * 100, 100)" 
                          :color="getCarbonProgressColor(result.carbonReductionCoefficient)"
                          :format="() => ''"
                        />
                      </div>
                    </div>

                    <!-- 处理步骤 -->
                    <div class="steps-section" v-if="result.complexProcessingSteps && result.complexProcessingSteps.length">
                      <h4 class="section-title"><el-icon><List /></el-icon> 处理步骤</h4>
                      <div class="steps-container">
                        <div 
                          v-for="(step, i) in result.complexProcessingSteps" 
                          :key="i" 
                          class="step-item"
                        >
                          <div class="step-number">{{ i+1 }}</div>
                          <div class="step-content">
                            <div class="step-title">步骤 {{ i+1 }}</div>
                            <div class="step-description">{{ step }}</div>
                          </div>
                        </div>
                      </div>
                    </div>

                    <!-- 环保小贴士 -->
                    <div class="eco-tip-section" v-if="result.environmentalTip">
                      <h4 class="section-title"><el-icon><Sunny /></el-icon> 环保建议</h4>
                      <div class="eco-tip-content">
                        <p>{{ result.environmentalTip }}</p>
                      </div>
                    </div>

                    <!-- 用户反馈区域 -->
                    <div class="feedback-section">
                      <el-divider>
                        <el-icon><Star /></el-icon> 识别反馈
                      </el-divider>
                      <div class="feedback-content">
                        <p class="feedback-hint">识别结果是否正确？您的反馈将帮助我们提升识别准确率</p>
                        <div class="feedback-buttons">
                          <el-button 
                            type="success" 
                            :plain="!isFeedbackSubmitted(index) || getFeedbackResult(index) !== 'correct'"
                            @click="submitFeedback(index, true)"
                            :disabled="isFeedbackSubmitted(index)"
                          >
                            <el-icon><CircleCheck /></el-icon> 识别正确
                          </el-button>
                          <el-button 
                            type="danger" 
                            :plain="!isFeedbackSubmitted(index) || getFeedbackResult(index) !== 'incorrect'"
                            @click="showFeedbackDialog(index)"
                            :disabled="isFeedbackSubmitted(index)"
                          >
                            <el-icon><CircleClose /></el-icon> 识别有误
                          </el-button>
                        </div>
                        <div v-if="isFeedbackSubmitted(index)" class="feedback-success">
                          <el-tag type="success" effect="dark">
                            <el-icon><Check /></el-icon> 感谢您的反馈！
                            <span v-if="getFeedbackReward(index) > 0">获得 {{ getFeedbackReward(index) }} 积分</span>
                          </el-tag>
                        </div>
                      </div>
                    </div>
                  </div>
                </el-tab-pane>
              </el-tabs>
            </el-card>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 示例图片弹窗 -->
    <el-dialog v-model="showExampleDialog" title="选择示例图片" width="600px" align-center append-to-body>
      <div class="example-images-grid">
        <div 
          class="example-image-item" 
          v-for="(image, index) in exampleImages" 
          :key="index"
          @click="selectExampleImage(image)"
        >
          <img :src="image.url" :alt="image.name" />
          <div class="img-name">{{ image.name }}</div>
        </div>
      </div>
    </el-dialog>

    <!-- 反馈纠错弹窗 -->
    <el-dialog 
      v-model="feedbackDialogVisible" 
      title="纠正识别结果" 
      width="450px" 
      align-center 
      append-to-body
    >
      <div class="feedback-dialog-content">
        <p class="feedback-info">
          您认为 <strong>{{ currentFeedbackResult?.garbageName }}</strong> 应该属于哪个分类？
        </p>
        <div class="category-options">
          <el-radio-group v-model="correctCategory" class="category-radio-group">
            <el-radio-button label="可回收垃圾">
              <el-icon><Box /></el-icon> 可回收垃圾
            </el-radio-button>
            <el-radio-button label="有害垃圾">
              <el-icon><Warning /></el-icon> 有害垃圾
            </el-radio-button>
            <el-radio-button label="厨余垃圾">
              <el-icon><Food /></el-icon> 厨余垃圾
            </el-radio-button>
            <el-radio-button label="其他垃圾">
              <el-icon><Delete /></el-icon> 其他垃圾
            </el-radio-button>
          </el-radio-group>
        </div>
        <el-input
          v-model="feedbackComment"
          type="textarea"
          :rows="3"
          placeholder="请输入补充说明（可选）"
          class="feedback-comment"
        />
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="feedbackDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitCorrection" :disabled="!correctCategory">
            提交纠正
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import { imageAPI, recordAPI, virtualWalletAPI, feedbackAPI } from '@/api/garbage'
import { ElMessage } from 'element-plus'
import { 
  Camera, Picture, Lightning, UploadFilled, MagicStick, Refresh, 
  InfoFilled, Document, Delete, Warning, Food, Aim, Filter, 
  List, Sunny, Box, Van, DataAnalysis, Star, CircleCheck, CircleClose, Check
} from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'

export default {
  name: 'ImageRecognition',
  components: {
    Camera, Picture, Lightning, UploadFilled, MagicStick, Refresh,
    InfoFilled, Document, Delete, Warning, Food, Aim, Filter,
    List, Sunny, Box, Van, DataAnalysis, Star, CircleCheck, CircleClose, Check
  },
  setup() {
    const router = useRouter()
    const imageFile = ref(null)
    const previewImage = ref(null)
    const recognizing = ref(false)
    const showResult = ref(false)
    const recognitionResults = ref([])
    const activeTab = ref('item-0')
    const showExampleDialog = ref(false)
    
    // 反馈相关状态
    const feedbackDialogVisible = ref(false)
    const currentFeedbackIndex = ref(-1)
    const currentFeedbackResult = ref(null)
    const correctCategory = ref('')
    const feedbackComment = ref('')
    const feedbackStatus = reactive({})
    const imageHash = ref('')

    // 示例数据配置
    const exampleCategories = reactive({
      recyclable: { name: '可回收物', class: 'recyclable', type: 'success', icon: 'Box', items: ['塑料瓶', '废报纸', '易拉罐', '玻璃瓶', '旧衣服', '纸箱', '牛奶盒', '洗发水瓶', '书本'] },
      hazardous: { name: '有害垃圾', class: 'hazardous', type: 'danger', icon: 'Warning', items: ['废电池', '过期药品', '废灯管', '杀虫剂', '水银温度计', '油漆桶', '指甲油', '染发剂'] },
      kitchen: { name: '厨余垃圾', class: 'kitchen', type: 'warning', icon: 'Food', items: ['剩菜剩饭', '果皮', '蛋壳', '骨头', '菜叶', '鱼骨', '茶叶渣', '咖啡渣', '盆栽落叶'] },
      other: { name: '其他垃圾', class: 'other', type: 'info', icon: 'Delete', items: ['烟蒂', '卫生纸', '陶瓷碎片', '一次性餐具', '大骨头', '坚果壳', '湿纸巾', '防碎气泡膜'] }
    })

    const exampleImages = ref([
      { name: '塑料瓶', url: '/images/shilie/plastic_bottle.png' },
      { name: '废电池', url: '/images/shilie/used_batteries.png' },
      { name: '苹果皮', url: '/images/shilie/apple_peel.png' },
      { name: '易拉罐', url: '/images/shilie/old_clothes.png' }
    ])
    
    const garbageTips = ref([
      { category: '可回收', type: 'success', question: '旧手机是啥垃圾？', answer: '含贵金属，属于可回收垃圾。' },
      { category: '有害', type: 'danger', question: '废灯管别乱扔！', answer: '含汞，需特殊处理防污染。' },
      { category: '厨余', type: 'warning', question: '瓜皮果核去哪？', answer: '属于厨余垃圾，可堆肥。' },
      { category: '其他', type: 'info', question: '脏纸巾怎么扔？', answer: '已污染无法回收，属其他垃圾。' }
    ])

    const goBack = () => router.go(-1)
    
    const handleFileChange = (file) => {
      imageFile.value = file.raw
      previewImage.value = URL.createObjectURL(file.raw)
      showResult.value = false
      ElMessage.success('图片上传成功，点击"开始识别"进行分析')
    }

    const fillExample = (name) => {
      ElMessage.info(`请上传 ${name} 的图片进行识别`)
    }
    
    const recognizeImage = async () => {
      if (!imageFile.value) {
        ElMessage.warning('请先选择图片')
        return
      }
      
      try {
        recognizing.value = true
        showResult.value = false
        const userId = localStorage.getItem('userId') || 'anonymous'
        const response = await imageAPI.uploadImage(imageFile.value, userId)
        
        if (response.data && response.data.success) {
          const data = response.data.data || response.data
          const results = data.results || (data.garbageName ? [data] : [])
          
          recognitionResults.value = results.map(result => ({
            garbageName: result.name || result.garbageName,
            category: result.category,
            confidence: result.confidence || 0.95,
            processingMethod: result.suggestion || result.processingMethod,
            description: result.description,
            recyclingValue: result.recyclingValue,
            carbonReductionCoefficient: result.carbonReductionCoefficient,
            degradationTime: result.degradationTime,
            environmentalTip: result.environmentalTip,
            complexProcessingSteps: result.complexProcessingSteps,
            specialHandling: result.specialHandling
          }))
          
          showResult.value = true
          activeTab.value = 'item-0'
          saveRecord(recognitionResults.value[0])
        } else {
          ElMessage.error(response.data?.errorMsg || '识别失败')
        }
      } catch (error) {
        console.error('识别失败:', error)
        ElMessage.error('识别失败: ' + (error.response?.data?.errorMsg || error.message))
      } finally {
        recognizing.value = false
      }
    }

    const saveRecord = async (result) => {
      try {
        const userId = localStorage.getItem('userId') || 'anonymous'
        await recordAPI.saveRecord({
          userId,
          garbageName: result.garbageName,
          category: result.category,
          confidence: result.confidence,
          description: result.description,
          processingMethod: result.processingMethod,
          carbonReduction: result.carbonReductionCoefficient,
          recyclingValue: result.recyclingValue,
          carbonReductionCoefficient: result.carbonReductionCoefficient,
          degradationTime: result.degradationTime,
          environmentalTip: result.environmentalTip
        })

        // 识别成功后发放积分奖励（已登录用户）
        if (userId && userId !== 'anonymous') {
          await rewardUser(3, '图像识别')
        }
      } catch (e) {
        console.error('自动保存记录失败', e)
      }
    }

    // 发放奖励（环保币 + 积分）
    const rewardUser = async (points, source) => {
      const userId = localStorage.getItem('userId')
      if (!userId || userId === 'anonymous') {
        console.log('[ImageRecognition] 未登录用户，跳过奖励发放')
        return
      }

      try {
        // 图像识别发放积分（不发放环保币）
        const pointRes = await virtualWalletAPI.addPoints(points, source)
        console.log(`[ImageRecognition] 发放 ${points} 积分成功:`, pointRes.data)

        // 触发钱包更新事件
        window.dispatchEvent(new CustomEvent('ecoCoinUpdate', {
          detail: { coins: 0, points, source, timestamp: Date.now() }
        }))

        ElMessage.success(`识别成功！获得 ${points} 积分！`)
      } catch (error) {
        console.error('[ImageRecognition] 奖励发放失败:', error)
      }
    }
    
    const getCategoryType = (category) => {
      const map = { '可回收垃圾': 'success', '有害垃圾': 'danger', '厨余垃圾': 'warning', '其他垃圾': 'info' }
      return map[category] || 'info'
    }
    
    const getCategoryExplanation = (category) => {
      const map = {
        '可回收垃圾': '♻️ 可再生循环利用，变废为宝',
        '有害垃圾': '🚫 含毒有害，需特殊安全处理',
        '厨余垃圾': '🍲 易腐烂生物质，可堆肥发酵',
        '其他垃圾': '🗑️ 无利用价值，需卫生填埋'
      }
      return map[category] || ''
    }

    const getCarbonProgressColor = (value) => {
      if (value < 0.5) return '#4caf50'
      if (value < 1) return '#8bc34a'
      if (value < 2) return '#cddc39'
      if (value < 3) return '#ffeb3b'
      return '#ff9800'
    }

    const showExampleImages = () => showExampleDialog.value = true

    const selectExampleImage = async (image) => {
      try {
        recognizing.value = true
        showExampleDialog.value = false
        const response = await fetch(image.url)
        const blob = await response.blob()
        const file = new File([blob], `${image.name}.jpg`, { type: 'image/jpeg' })
        
        imageFile.value = file
        previewImage.value = URL.createObjectURL(file)
        
        setTimeout(() => recognizeImage(), 500)
      } catch (error) {
        ElMessage.error('加载示例失败')
        recognizing.value = false
      }
    }

    // 计算图片哈希（用于反馈关联）
    const calculateImageHash = async (file) => {
      if (!file) return ''
      try {
        const buffer = await file.arrayBuffer()
        const hashBuffer = await crypto.subtle.digest('MD5', buffer)
        const hashArray = Array.from(new Uint8Array(hashBuffer))
        return hashArray.map(b => b.toString(16).padStart(2, '0')).join('')
      } catch (e) {
        console.error('计算图片哈希失败:', e)
        return ''
      }
    }

    // 反馈相关方法
    const isFeedbackSubmitted = (index) => {
      return feedbackStatus[`item-${index}`]?.submitted || false
    }

    const getFeedbackResult = (index) => {
      return feedbackStatus[`item-${index}`]?.result || null
    }

    const getFeedbackReward = (index) => {
      return feedbackStatus[`item-${index}`]?.reward || 0
    }

    const showFeedbackDialog = (index) => {
      currentFeedbackIndex.value = index
      currentFeedbackResult.value = recognitionResults.value[index]
      correctCategory.value = ''
      feedbackComment.value = ''
      feedbackDialogVisible.value = true
    }

    const submitFeedback = async (index, isCorrect) => {
      const result = recognitionResults.value[index]
      const userId = localStorage.getItem('userId') || 'anonymous'
      
      try {
        const feedbackData = {
          userId,
          garbageName: result.garbageName,
          aiCategory: result.category,
          isCorrect,
          confidence: result.confidence,
          imageHash: imageHash.value
        }
        
        const response = await feedbackAPI.submitFeedback(feedbackData)
        
        if (response.data && response.data.success) {
          feedbackStatus[`item-${index}`] = {
            submitted: true,
            result: isCorrect ? 'correct' : 'incorrect',
            reward: isCorrect ? 2 : 5
          }
          
          ElMessage.success(`感谢您的反馈！获得 ${isCorrect ? 2 : 5} 积分奖励`)
        } else {
          ElMessage.error(response.data?.errorMsg || '提交反馈失败')
        }
      } catch (error) {
        console.error('提交反馈失败:', error)
        ElMessage.error('提交反馈失败，请稍后重试')
      }
    }

    const submitCorrection = async () => {
      if (!correctCategory.value) {
        ElMessage.warning('请选择正确的分类')
        return
      }
      
      const index = currentFeedbackIndex.value
      const result = recognitionResults.value[index]
      const userId = localStorage.getItem('userId') || 'anonymous'
      
      try {
        const feedbackData = {
          userId,
          garbageName: result.garbageName,
          aiCategory: result.category,
          isCorrect: false,
          correctCategory: correctCategory.value,
          comment: feedbackComment.value,
          confidence: result.confidence,
          imageHash: imageHash.value
        }
        
        const response = await feedbackAPI.submitFeedback(feedbackData)
        
        if (response.data && response.data.success) {
          feedbackStatus[`item-${index}`] = {
            submitted: true,
            result: 'incorrect',
            reward: 5
          }
          
          feedbackDialogVisible.value = false
          ElMessage.success('感谢您的纠错反馈！获得 5 积分奖励')
        } else {
          ElMessage.error(response.data?.errorMsg || '提交反馈失败')
        }
      } catch (error) {
        console.error('提交纠错反馈失败:', error)
        ElMessage.error('提交反馈失败，请稍后重试')
      }
    }

    return {
      imageFile, previewImage, recognizing, showResult, recognitionResults, activeTab,
      showExampleDialog, exampleCategories, exampleImages, garbageTips,
      feedbackDialogVisible, currentFeedbackResult, correctCategory, feedbackComment,
      goBack, handleFileChange, recognizeImage, getCategoryType, getCategoryExplanation,
      getCarbonProgressColor, showExampleImages, selectExampleImage, fillExample,
      isFeedbackSubmitted, getFeedbackResult, getFeedbackReward, showFeedbackDialog,
      submitFeedback, submitCorrection
    }
  }
}
</script>

<style scoped>
.full-screen-layout {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
  overflow: hidden;
  position: relative;
}

.full-screen-layout::before {
  content: "";
  position: absolute;
  top: -10%;
  right: -5%;
  width: 300px;
  height: 300px;
  background: rgba(76, 175, 80, 0.1);
  border-radius: 50%;
  pointer-events: none;
}

.header-area {
  padding: 10px 20px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  box-shadow: 0 2px 10px rgba(0,0,0,0.05);
  z-index: 10;
}

.custom-page-header :deep(.el-page-header__content) {
  width: 100%;
}

.header-title-row {
  display: flex;
  align-items: center;
  gap: 15px;
}

.page-title {
  font-size: 18px;
  font-weight: bold;
  color: #2e7d32;
}

.sub-title {
  font-size: 14px;
  color: #666;
  display: flex;
  align-items: center;
  gap: 5px;
}

.content-area {
  flex: 1;
  padding: 20px;
  overflow: hidden;
}

.full-height-row {
  height: 100%;
}

.left-col, .right-col {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.full-height-card {
  height: 100%;
  display: flex;
  flex-direction: column;
  border-radius: 12px;
  border: none;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(5px);
}

.full-height-card :deep(.el-card__body) {
  flex: 1;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header .title {
  font-size: 16px;
  font-weight: bold;
  color: #2e7d32;
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 上传区样式 */
.upload-container {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.upload-initial {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.upload-area :deep(.el-upload-dragger) {
  width: 100%;
  height: 300px;
  border: 2px dashed #81c784;
  background: rgba(232, 245, 233, 0.3);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.upload-area :deep(.el-upload-dragger:hover) {
  border-color: #2e7d32;
  background: rgba(232, 245, 233, 0.6);
}

.el-upload__text h3 {
  color: #2e7d32;
  margin: 10px 0 5px;
}

.action-bar {
  margin-top: 30px;
  text-align: center;
}

.start-btn {
  width: 200px;
  border-radius: 25px;
  font-size: 16px;
  background: linear-gradient(135deg, #66bb6a, #43a047);
  border: none;
  box-shadow: 0 4px 15px rgba(76, 175, 80, 0.3);
}

.start-btn:hover {
  background: linear-gradient(135deg, #4caf50, #2e7d32);
  transform: translateY(-2px);
}

/* 预览模式 */
.preview-mode {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.image-wrapper {
  position: relative;
  max-height: 70%;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
  border: 2px solid #fff;
}

.preview-img {
  max-width: 100%;
  max-height: 400px;
  display: block;
}

.scan-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0,0,0,0.1);
}

.scan-line {
  width: 100%;
  height: 2px;
  background: #4caf50;
  box-shadow: 0 0 10px #4caf50;
  animation: scan 2s infinite linear;
}

@keyframes scan {
  0% { transform: translateY(0); }
  100% { transform: translateY(100%); }
}

.re-upload-bar {
  margin-top: 20px;
}

/* 已上传图片预览状态（识别前） */
.preview-before-recognize {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.preview-before-recognize .image-wrapper {
  margin-bottom: 30px;
}

.preview-before-recognize .action-bar {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
}

.reupload-inline {
  margin-top: 10px;
}

/* 小贴士 */
.mini-tips {
  margin-top: auto;
  padding-top: 15px;
  border-top: 1px dashed #c8e6c9;
}

.tips-header {
  font-size: 14px;
  color: #666;
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  gap: 5px;
}

.tip-content {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 5px;
}

.tip-text {
  font-size: 13px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 常见示例 */
.examples-grid-container {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
  padding: 15px;
}

.example-category-block {
  background: rgba(255, 255, 255, 0.7);
  padding: 20px;
  border-radius: 16px;
  transition: all 0.3s ease;
  border: 1px solid transparent;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.02);
}

.example-category-block:hover {
  transform: translateY(-5px);
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
}

/* 分类卡片特定样式 */
.example-category-block:nth-child(1) { border-color: rgba(103, 194, 58, 0.2); }
.example-category-block:nth-child(1):hover { border-color: #67c23a; }

.example-category-block:nth-child(2) { border-color: rgba(245, 108, 108, 0.2); }
.example-category-block:nth-child(2):hover { border-color: #f56c6c; }

.example-category-block:nth-child(3) { border-color: rgba(230, 162, 60, 0.2); }
.example-category-block:nth-child(3):hover { border-color: #e6a23c; }

.example-category-block:nth-child(4) { border-color: rgba(144, 147, 153, 0.2); }
.example-category-block:nth-child(4):hover { border-color: #909399; }

.cate-name {
  margin: 0 0 15px 0;
  font-size: 18px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 10px;
  padding-bottom: 10px;
  border-bottom: 1px dashed rgba(0,0,0,0.1);
}

.cate-name.recyclable { color: #67c23a; }
.cate-name.hazardous { color: #f56c6c; }
.cate-name.kitchen { color: #e6a23c; }
.cate-name.other { color: #909399; }

.tags-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.example-tag {
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  padding: 6px 12px;
  font-size: 13px;
  border-radius: 20px;
}

.example-tag:hover {
  transform: scale(1.15) rotate(2deg);
  font-weight: bold;
  z-index: 2;
}

/* 悬停效果 */
.cate-name.recyclable ~ .tags-cloud .example-tag:hover {
  background-color: #e1f3d8;
  border-color: #67c23a;
  color: #67c23a;
}

.cate-name.hazardous ~ .tags-cloud .example-tag:hover {
  background-color: #fde2e2;
  border-color: #f56c6c;
  color: #f56c6c;
}

.cate-name.kitchen ~ .tags-cloud .example-tag:hover {
  background-color: #faecd8;
  border-color: #e6a23c;
  color: #e6a23c;
}

.cate-name.other ~ .tags-cloud .example-tag:hover {
  background-color: #f4f4f5;
  border-color: #909399;
  color: #909399;
}

/* 补充信息区域样式 */
.extra-info-section {
  margin-top: 20px;
  padding-top: 10px;
}

.hot-list {
  display: flex;
  justify-content: space-around;
  flex-wrap: wrap;
  gap: 10px;
  padding: 10px 0;
}

.hot-item {
  display: flex;
  align-items: center;
  gap: 8px;
  background: rgba(255,255,255,0.6);
  padding: 8px 15px;
  border-radius: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  transition: transform 0.2s;
}

.hot-item:hover {
  transform: translateY(-2px);
  background: white;
}

.rank-num {
  font-weight: bold;
  font-size: 14px;
  color: #999;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: #f0f0f0;
}

.rank-num.top-1 { background: #ff4757; color: white; }
.rank-num.top-2 { background: #ffa502; color: white; }
.rank-num.top-3 { background: #2ed573; color: white; }

.item-name {
  font-size: 14px;
  color: #333;
}


/* 结果展示 */
.result-container {
  height: 100%;
}

.result-tabs {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.result-tabs :deep(.el-tabs__content) {
  flex: 1;
  overflow-y: auto;
}

.result-scroll-content {
  padding: 10px;
}

.result-hero {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.garbage-name {
  margin: 0 0 5px 0;
  font-size: 32px;
  color: #2e7d32;
}

.confidence-badge {
  font-size: 12px;
  color: #999;
  display: flex;
  align-items: center;
  gap: 5px;
}

.category-badge {
  font-size: 16px;
  padding: 8px 16px;
  border-radius: 20px;
}

.main-advice {
  margin-bottom: 25px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 25px;
}

.info-item {
  background: #f9f9f9;
  padding: 12px;
  border-radius: 8px;
}

.info-item .label {
  font-size: 12px;
  color: #999;
  margin-bottom: 4px;
}

.info-item .value {
  font-size: 15px;
  font-weight: 500;
  color: #333;
}

.info-item .value.highlight {
  color: #ff9800;
  font-weight: bold;
}

.carbon-section {
  background: linear-gradient(135deg, #f1f8e9 0%, #dcedc8 100%);
  padding: 20px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 25px;
}

.carbon-icon {
  width: 50px;
  height: 50px;
  background: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #2e7d32;
  font-size: 24px;
}

.carbon-title {
  font-size: 14px;
  color: #558b2f;
}

.carbon-value {
  font-size: 14px;
  color: #33691e;
}

.carbon-value .num {
  font-size: 28px;
  font-weight: bold;
}

.carbon-desc {
  font-size: 12px;
  color: #689f38;
  margin-top: 4px;
}

.section-title {
  font-size: 16px;
  color: #333;
  margin: 0 0 15px 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.eco-tip-section {
  background: #fff3e0;
  padding: 15px;
  border-radius: 8px;
  color: #e65100;
  margin-top: 20px;
}

/* 示例图片弹窗 */
.example-images-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.example-image-item {
  position: relative;
  cursor: pointer;
  border-radius: 8px;
  overflow: hidden;
  border: 2px solid transparent;
}

.example-image-item:hover {
  border-color: #4caf50;
}

.example-image-item img {
  width: 100%;
  height: 150px;
  object-fit: cover;
  display: block;
}

.img-name {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  background: rgba(0,0,0,0.6);
  color: white;
  padding: 8px;
  text-align: center;
  font-size: 14px;
}

/* 核心信息卡片 */
.core-info-section {
  margin-bottom: 25px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.info-card {
  background: #f9f9f9;
  padding: 20px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  gap: 15px;
  transition: all 0.3s ease;
  border: 1px solid #e0e0e0;
}

.info-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08);
  border-color: #4caf50;
}

.info-icon {
  width: 48px;
  height: 48px;
  background: #e8f5e9;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #4caf50;
  font-size: 20px;
  flex-shrink: 0;
}

.info-icon.value-icon {
  background: #fff3e0;
  color: #ff9800;
}

.info-content {
  flex: 1;
}

.info-label {
  font-size: 12px;
  color: #999;
  margin-bottom: 4px;
}

.info-value {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  line-height: 1.4;
}

.info-value.highlight {
  color: #ff9800;
  font-weight: bold;
  font-size: 18px;
}

/* 碳减排卡片增强 */
.carbon-section {
  background: linear-gradient(135deg, #f1f8e9 0%, #dcedc8 100%);
  padding: 25px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 25px;
  border: 1px solid #c8e6c9;
}

.carbon-progress {
  flex: 1;
  min-width: 100px;
}

/* 步骤样式优化 */
.steps-container {
  background: #f9f9f9;
  border-radius: 12px;
  padding: 20px;
}

.step-item {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px dashed #e0e0e0;
}

.step-item:last-child {
  margin-bottom: 0;
  padding-bottom: 0;
  border-bottom: none;
}

.step-number {
  width: 32px;
  height: 32px;
  background: #4caf50;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  flex-shrink: 0;
}

.step-content {
  flex: 1;
}

.step-title {
  font-weight: 600;
  color: #333;
  margin-bottom: 5px;
  font-size: 14px;
}

.step-description {
  color: #666;
  font-size: 14px;
  line-height: 1.4;
}

/* 环保建议样式 */
.eco-tip-section {
  background: linear-gradient(135deg, #fff3e0 0%, #ffe0b2 100%);
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 25px;
  border: 1px solid #ffcc80;
}

.eco-tip-content {
  color: #e65100;
  line-height: 1.5;
}

.eco-tip-content p {
  margin: 0;
  font-size: 14px;
}

/* 反馈区域样式 */
.feedback-section {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px dashed #e0e0e0;
}

.feedback-content {
  text-align: center;
  padding: 20px;
  background: #f9f9f9;
  border-radius: 12px;
}

.feedback-hint {
  color: #666;
  font-size: 14px;
  margin-bottom: 15px;
}

.feedback-buttons {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-bottom: 15px;
}

.feedback-buttons .el-button {
  padding: 12px 24px;
  font-size: 14px;
}

.feedback-success {
  margin-top: 15px;
}

/* 反馈对话框样式 */
.feedback-dialog-content {
  padding: 10px 0;
}

.feedback-info {
  font-size: 15px;
  color: #333;
  margin-bottom: 20px;
  text-align: center;
}

.feedback-info strong {
  color: #2e7d32;
  font-size: 18px;
}

.category-options {
  margin-bottom: 20px;
}

.category-radio-group {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: center;
}

.category-radio-group :deep(.el-radio-button__inner) {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 10px 16px;
}

.feedback-comment {
  margin-top: 15px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

/* 响应式适配 */
@media (max-width: 768px) {
  .full-screen-layout {
    height: auto;
    overflow-y: auto;
  }
  .content-area {
    overflow: visible;
  }
  .full-height-card {
    height: auto;
    min-height: 400px;
  }
  .left-col {
    height: auto;
    margin-bottom: 20px;
  }
  .info-grid {
    grid-template-columns: 1fr;
  }
  .carbon-section {
    flex-direction: column;
    text-align: center;
  }
  .carbon-progress {
    width: 100%;
    margin-top: 15px;
  }
  .feedback-buttons {
    flex-direction: column;
    gap: 10px;
  }
  .category-radio-group {
    flex-direction: column;
  }
}
</style>
