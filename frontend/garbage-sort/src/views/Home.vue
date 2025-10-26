<template>
  <div class="home">
    <div class="header">
      <h1>智能垃圾分类助手</h1>
      <p>让垃圾分类变得更简单、更环保</p>
    </div>
    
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
  </div>
</template>

<script>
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
  Edit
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
    Edit
  },
  setup() {
    const router = useRouter()
    
    const goToImageRecognition = () => {
      router.push('/image')
    }
    
    const goToTextSearch = () => {
      router.push('/text')
    }
    
    const goToSpeechRecognition = () => {
      router.push('/speech')
    }
    
    const goToGarbageThrow = () => {
      router.push('/throw')
    }
    
    const goToCarbonFootprint = () => {
      router.push('/carbon')
    }
    
    const goToRecords = () => {
      router.push('/records')
    }
    
    const goToBlindBox = () => {
      router.push('/blindbox')
    }
    
    const goToScience = () => {
      router.push('/science')
    }
    
    const goToRegional = () => {
      router.push('/regional')
    }
    
    const goToCommunity = () => {
      router.push('/community')
    }
    
    const goToLoyaltyProgram = () => {
      router.push('/loyalty')
    }
    
    const goToEcoProductSearch = () => {
      router.push('/eco-product-search')
    }
    
    const goToGreenAlternatives = () => {
      router.push('/green-alternatives')
    }
    
    const goToVirtualWallet = () => {
      router.push('/virtual-wallet')
    }
    
    const goToArClassroom = () => {
      router.push('/ar-classroom')
    }
    
    const goToSettings = () => {
      router.push('/settings')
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
      logout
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
</style>