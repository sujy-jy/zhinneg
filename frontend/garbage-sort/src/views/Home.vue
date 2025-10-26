<template>
  <div class="home">
    <div class="header">
      <h1>智能垃圾分类助手</h1>
      <p>让垃圾分类变得更简单、更智能</p>
    </div>
    
    <div class="content">
      <el-row :gutter="20">
        <el-col :span="12">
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
        
        <el-col :span="12">
          <el-card class="feature-card" @click="goToTextSearch">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#67C23A"><Document /></el-icon>
              </div>
              <h3>文本搜索</h3>
              <p>输入垃圾名称查询</p>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card class="feature-card" @click="goToSpeechRecognition">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#E6A23C"><Microphone /></el-icon>
              </div>
              <h3>语音识别</h3>
              <p>语音描述垃圾信息</p>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="12">
          <el-card class="feature-card" @click="goToGarbageThrow">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#F56C6C"><Position /></el-icon>
              </div>
              <h3>模拟投掷</h3>
              <p>游戏化学习分类</p>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card class="feature-card" @click="goToCarbonFootprint">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#909399"><DataAnalysis /></el-icon>
              </div>
              <h3>碳足迹</h3>
              <p>查看环保贡献</p>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="12">
          <el-card class="feature-card" @click="goToRecords">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#409EFF"><Tickets /></el-icon>
              </div>
              <h3>分类记录</h3>
              <p>历史查询记录</p>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card class="feature-card" @click="goToBlindBox">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#67C23A"><Help /></el-icon>
              </div>
              <h3>垃圾盲盒</h3>
              <p>趣味答题挑战</p>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="12">
          <el-card class="feature-card" @click="goToScience">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#E6A23C"><MagicStick /></el-icon>
              </div>
              <h3>科普知识</h3>
              <p>垃圾分类科普</p>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card class="feature-card" @click="goToRegional">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#F56C6C"><Location /></el-icon>
              </div>
              <h3>区域服务</h3>
              <p>附近投放点查询</p>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="12">
          <el-card class="feature-card" @click="goToCommunity">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#909399"><User /></el-icon>
              </div>
              <h3>社区统计</h3>
              <p>社区排名信息</p>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card class="feature-card" @click="goToLoyaltyProgram">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#409EFF"><Coin /></el-icon>
              </div>
              <h3>环保积分</h3>
              <p>积分兑换权益</p>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="12">
          <el-card class="feature-card" @click="goToEcoProductSearch">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#67C23A"><Search /></el-icon>
              </div>
              <h3>商品环保查询</h3>
              <p>商品环保属性查询</p>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card class="feature-card" @click="goToGreenAlternatives">
            <div class="card-content">
              <div class="icon">
                <el-icon :size="40" color="#E6A23C"><Refresh /></el-icon>
              </div>
              <h3>绿色替代</h3>
              <p>环保替代品推荐</p>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <div class="footer">
      <el-button type="danger" @click="logout" plain>退出登录</el-button>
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
  Refresh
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
    Refresh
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