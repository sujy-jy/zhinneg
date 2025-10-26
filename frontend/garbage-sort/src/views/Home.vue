<template>
  <div class="home">
    <div class="header">
      <h1>智能垃圾分类助手</h1>
      <p>让垃圾分类变得更简单、更环保</p>
    </div>
    
    <!-- 绿色生活中心聚合入口 -->
    <el-card class="green-life-center" @click="goToGreenLifeCenter">
      <div class="green-life-content">
        <div class="green-life-icon">
          <el-icon :size="50" color="#67C23A"><MagicStick /></el-icon>
        </div>
        <div class="green-life-text">
          <h2>绿色生活中心</h2>
          <p>数据驱动绿色生活，开启您的环保之旅</p>
        </div>
        <div class="green-life-arrow">
          <el-icon :size="20" color="#67C23A"><ArrowRight /></el-icon>
        </div>
      </div>
    </el-card>
    
    <div class="content">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card class="feature-card" @click="goToImageRecognition">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#409EFF"><Picture /></el-icon>
              </div>
              <h3>图像识别</h3>
              <p>拍照识别垃圾类型</p>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card class="feature-card" @click="goToTextSearch">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#67C23A"><Document /></el-icon>
              </div>
              <h3>文本搜索</h3>
              <p>输入垃圾名称查询分类</p>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card class="feature-card" @click="goToSpeechRecognition">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#E6A23C"><Microphone /></el-icon>
              </div>
              <h3>语音识别</h3>
              <p>语音输入查询垃圾类型</p>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card class="feature-card" @click="goToGarbageThrow">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#F56C6C"><Position /></el-icon>
              </div>
              <h3>垃圾投掷</h3>
              <p>垃圾分类小游戏</p>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card class="feature-card" @click="goToCarbonFootprint">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#909399"><DataAnalysis /></el-icon>
              </div>
              <h3>碳足迹</h3>
              <p>查看环保贡献统计</p>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card class="feature-card" @click="goToRecords">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#409EFF"><Tickets /></el-icon>
              </div>
              <h3>识别记录</h3>
              <p>查看历史识别记录</p>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card class="feature-card" @click="goToBlindBox">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#67C23A"><Help /></el-icon>
              </div>
              <h3>垃圾盲盒</h3>
              <p>垃圾分类知识问答</p>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card class="feature-card" @click="goToScience">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#E6A23C"><MagicStick /></el-icon>
              </div>
              <h3>科普知识</h3>
              <p>垃圾分类科普文章</p>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card class="feature-card" @click="goToRegional">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#F56C6C"><Location /></el-icon>
              </div>
              <h3>区域化</h3>
              <p>本地垃圾分类政策</p>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card class="feature-card" @click="goToCommunity">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#909399"><User /></el-icon>
              </div>
              <h3>社区</h3>
              <p>社区环保排行榜</p>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card class="feature-card" @click="goToLoyaltyProgram">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#409EFF"><Coin /></el-icon>
              </div>
              <h3>积分权益</h3>
              <p>积分兑换与权益</p>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card class="feature-card" @click="goToEcoProductSearch">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#67C23A"><Search /></el-icon>
              </div>
              <h3>环保商品</h3>
              <p>搜索环保替代品</p>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card class="feature-card" @click="goToGreenAlternatives">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#E6A23C"><Refresh /></el-icon>
              </div>
              <h3>绿色替代</h3>
              <p>环保替代方案推荐</p>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card class="feature-card" @click="goToVirtualWallet">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#F56C6C"><ShoppingBag /></el-icon>
              </div>
              <h3>绿色商城</h3>
              <p>虚拟环保商品购买</p>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card class="feature-card" @click="goToArClassroom">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#909399"><MagicStick /></el-icon>
              </div>
              <h3>AR课堂</h3>
              <p>增强现实垃圾分类教学</p>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card class="feature-card" @click="goToSettings">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#409EFF"><Edit /></el-icon>
              </div>
              <h3>系统设置</h3>
              <p>个性化设置</p>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <div class="footer">
        <el-button type="danger" @click="logout" plain>退出登录</el-button>
      </div>
    </div>
    
    <!-- 动态可视化反馈弹窗 -->
    <el-dialog v-model="feedbackDialog.visible" :show-close="false" width="300px" custom-class="feedback-dialog">
      <div class="feedback-content">
        <div class="feedback-icon">
          <el-icon :size="40" color="#67C23A"><Check /></el-icon>
        </div>
        <div class="feedback-text">
          <p>{{ feedbackDialog.message }}</p>
        </div>
        <div class="tree-animation" v-if="feedbackDialog.showTree">
          <div class="sapling"></div>
        </div>
        <div class="carbon-info" v-if="feedbackDialog.showCarbonInfo">
          <p>本次分类减碳 {{ feedbackDialog.carbonReduction }}kg，累计减碳可兑换 {{ feedbackDialog.treeCount }} 棵虚拟公益树</p>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { 
  Picture, 
  Document, 
  Microphone, 
  Position, 
  DataAnalysis, 
  Tickets, 
  Help, 
  MagicStick,
  Location,
  User,
  Coin,
  Search,
  Refresh,
  ShoppingBag,
  Edit,
  ArrowRight,
  Check
} from '@element-plus/icons-vue'

export default {
  name: 'Home',
  components: {
    Picture,
    Document,
    Microphone,
    Position,
    DataAnalysis,
    Tickets,
    Help,
    MagicStick,
    Location,
    User,
    Coin,
    Search,
    Refresh,
    ShoppingBag,
    Edit,
    ArrowRight,
    Check
  },
  setup() {
    const router = useRouter()
    const feedbackDialog = ref({
      visible: false,
      message: '',
      showTree: false,
      showCarbonInfo: false,
      carbonReduction: 0,
      treeCount: 0
    })

    const showFeedback = (message, showTree = false, carbonReduction = 0, treeCount = 0) => {
      feedbackDialog.value = {
        visible: true,
        message,
        showTree,
        showCarbonInfo: carbonReduction > 0,
        carbonReduction,
        treeCount
      }

      // 3秒后自动关闭
      setTimeout(() => {
        feedbackDialog.value.visible = false
      }, 3000)
    }
    
    const goToImageRecognition = () => {
      router.push('/image')
      // 模拟操作反馈
      showFeedback('图像识别功能已启动', true, 0.1, 3)
    }
    
    const goToTextSearch = () => {
      router.push('/text')
      // 模拟操作反馈
      showFeedback('文本搜索功能已启动', true, 0.05, 1)
    }
    
    const goToSpeechRecognition = () => {
      router.push('/speech')
      // 模拟操作反馈
      showFeedback('语音识别功能已启动', true, 0.05, 1)
    }
    
    const goToGarbageThrow = () => {
      router.push('/throw')
      // 模拟操作反馈
      showFeedback('垃圾投掷游戏已启动', true, 0.2, 5)
    }
    
    const goToCarbonFootprint = () => {
      router.push('/carbon')
      // 模拟操作反馈
      showFeedback('碳足迹统计已打开', false)
    }
    
    const goToRecords = () => {
      router.push('/records')
      // 模拟操作反馈
      showFeedback('识别记录已打开', false)
    }
    
    const goToBlindBox = () => {
      router.push('/blindbox')
      // 模拟操作反馈
      showFeedback('垃圾盲盒已打开', true, 0.1, 2)
    }
    
    const goToScience = () => {
      router.push('/science')
      // 模拟操作反馈
      showFeedback('科普知识已打开', false)
    }
    
    const goToRegional = () => {
      router.push('/regional')
      // 模拟操作反馈
      showFeedback('区域化设置已打开', false)
    }
    
    const goToCommunity = () => {
      router.push('/community')
      // 模拟操作反馈
      showFeedback('社区排行榜已打开', false)
    }
    
    const goToLoyaltyProgram = () => {
      router.push('/loyalty')
      // 模拟操作反馈
      showFeedback('积分权益已打开', false)
    }
    
    const goToEcoProductSearch = () => {
      router.push('/eco-product-search')
      // 模拟操作反馈
      showFeedback('环保商品搜索已打开', true, 0.3, 8)
    }
    
    const goToGreenAlternatives = () => {
      router.push('/green-alternatives')
      // 模拟操作反馈
      showFeedback('绿色替代方案已打开', true, 0.15, 4)
    }
    
    const goToVirtualWallet = () => {
      router.push('/virtual-wallet')
      // 模拟操作反馈
      showFeedback('您为地球减少 0.5kg 碳排！', true, 0.5, 10)
    }
    
    const goToArClassroom = () => {
      router.push('/ar-classroom')
      // 模拟操作反馈
      showFeedback('AR课堂已打开', true, 0.25, 6)
    }
    
    const goToSettings = () => {
      router.push('/settings')
      // 模拟操作反馈
      showFeedback('系统设置已打开', false)
    }
    
    const goToGreenLifeCenter = () => {
      router.push('/green-life-center')
      // 模拟操作反馈
      showFeedback('绿色生活中心已打开', false)
    }
    
    const logout = () => {
      // 清除登录状态
      localStorage.removeItem('isLoggedIn')
      localStorage.removeItem('username')
      localStorage.removeItem('userId')
      // 跳转到登录页面
      router.push('/login')
    }
    
    return {
      feedbackDialog,
      goToImageRecognition,
      goToTextSearch,
      goToSpeechRecognition,
      goToGarbageThrow,
      goToCarbonFootprint,
      goToRecords,
      goToBlindBox,
      goToScience,
      goToRegional,
      goToCommunity,
      goToLoyaltyProgram,
      goToEcoProductSearch,
      goToGreenAlternatives,
      goToVirtualWallet,
      goToArClassroom,
      goToSettings,
      goToGreenLifeCenter,
      logout,
      showFeedback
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

.header {
  text-align: center;
  margin-bottom: 30px;
}

.header h1 {
  font-size: 28px;
  color: #303133;
  margin-bottom: 10px;
}

.header p {
  font-size: 16px;
  color: #909399;
}

.green-life-center {
  margin: 0 auto 30px auto;
  width: 80%;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  background: linear-gradient(135deg, #67C23A 0%, #4CAF50 100%);
  color: white;
}

.green-life-center:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.green-life-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px;
}

.green-life-icon {
  margin-right: 20px;
}

.green-life-text h2 {
  margin: 0 0 10px 0;
  color: white;
  font-size: 18px;
}

.green-life-text p {
  margin: 0;
  color: rgba(255, 255, 255, 0.9);
  font-size: 14px;
}

.green-life-arrow {
  margin-left: 20px;
}

.content {
  max-width: 800px;
  margin: 0 auto;
}

.feature-card {
  margin-bottom: 20px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.feature-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.card-content {
  text-align: center;
  padding: 20px 0;
}

.icon {
  margin-bottom: 15px;
}

.card-content h3 {
  margin: 0 0 10px 0;
  color: #303133;
  font-size: 18px;
}

.card-content p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.footer {
  text-align: center;
  margin-top: 30px;
}

.feedback-dialog {
  border-radius: 12px;
}

.feedback-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.feedback-icon {
  margin-bottom: 10px;
}

.feedback-text p {
  margin: 0 0 15px 0;
  color: #303133;
  font-size: 16px;
  text-align: center;
}

.tree-animation {
  position: relative;
  width: 100px;
  height: 100px;
  margin: 20px 0;
}

.sapling {
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 0;
  height: 0;
  border-left: 20px solid transparent;
  border-right: 20px solid transparent;
  border-bottom: 40px solid #67C23A;
  animation: grow 2s ease-in-out forwards;
}

@keyframes grow {
  0% {
    width: 0;
    height: 0;
    border-bottom-color: #c8e6c9;
  }
  50% {
    width: 40px;
    height: 80px;
    border-bottom-color: #81c784;
  }
  100% {
    width: 80px;
    height: 160px;
    border-bottom-color: #4caf50;
  }
}

.carbon-info {
  margin-top: 15px;
  padding: 10px;
  background-color: #e8f5e9;
  border-radius: 8px;
  text-align: center;
}

.carbon-info p {
  margin: 0;
  color: #2e7d32;
  font-weight: 500;
}
</style>