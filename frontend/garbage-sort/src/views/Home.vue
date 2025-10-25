<template>
  <div class="home">
    <el-container>
      <el-header>
        <div class="header-content">
          <h1>智能垃圾分类助手</h1>
          <div class="user-info" v-if="isLoggedIn">
            <span>欢迎, {{ username }}!</span>
            <el-button type="text" @click="handleLogout">退出</el-button>
          </div>
          <div class="auth-buttons" v-else>
            <el-button type="text" @click="goToLogin">登录</el-button>
            <el-button type="text" @click="goToRegister">注册</el-button>
          </div>
        </div>
      </el-header>
      
      <el-main>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-card class="feature-card image-recognition" @click="goToImageRecognition">
              <div class="card-content">
                <el-icon :size="50"><Picture /></el-icon>
                <h3>图像识别</h3>
                <p>拍照识别垃圾类型</p>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="8">
            <el-card class="feature-card speech-recognition" @click="goToSpeechRecognition">
              <div class="card-content">
                <el-icon :size="50"><Microphone /></el-icon>
                <h3>语音识别</h3>
                <p>语音查询垃圾分类</p>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="8">
            <el-card class="feature-card garbage-throw" @click="goToGarbageThrow">
              <div class="card-content">
                <el-icon :size="50"><MagicStick /></el-icon>
                <h3>垃圾投掷</h3>
                <p>按空格键投掷垃圾</p>
              </div>
            </el-card>
          </el-col>
        </el-row>
        
        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="8">
            <el-card class="stats-card" @click="goToRecords">
              <div class="stats-content">
                <el-icon :size="30"><Document /></el-icon>
                <div class="stats-text">
                  <h4>分类记录</h4>
                  <p>查看历史记录</p>
                </div>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="8">
            <el-card class="stats-card" @click="goToCarbonFootprint">
              <div class="stats-content">
                <el-icon :size="30"><Coin /></el-icon>
                <div class="stats-text">
                  <h4>碳足迹</h4>
                  <p>{{ formatNumber(todayCarbonReduction) }}kg CO₂</p>
                </div>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="8">
            <el-card class="stats-card" @click="goToScience">
              <div class="stats-content">
                <el-icon :size="30"><Reading /></el-icon>
                <div class="stats-text">
                  <h4>科普知识</h4>
                  <p>学习环保知识</p>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        
        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="8">
            <el-card class="stats-card" @click="goToRegional">
              <div class="stats-content">
                <el-icon :size="30"><Location /></el-icon>
                <div class="stats-text">
                  <h4>区域服务</h4>
                  <p>查看投放点信息</p>
                </div>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="8">
            <el-card class="stats-card" @click="goToCommunity">
              <div class="stats-content">
                <el-icon :size="30"><House /></el-icon>
                <div class="stats-text">
                  <h4>社区统计</h4>
                  <p>查看环保排名</p>
                </div>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="8">
            <el-card class="stats-card" @click="goToLoyaltyProgram">
              <div class="stats-content">
                <el-icon :size="30"><Medal /></el-icon>
                <div class="stats-text">
                  <h4>环保积分</h4>
                  <p>兑换丰富权益</p>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        
        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="8">
            <el-card class="stats-card" @click="goToChallenges">
              <div class="stats-content">
                <el-icon :size="30"><Trophy /></el-icon>
                <div class="stats-text">
                  <h4>环保挑战</h4>
                  <p>参与挑战赢积分</p>
                </div>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="8">
            <el-card class="stats-card" @click="goToCulturalHeritage">
              <div class="stats-content">
                <el-icon :size="30"><MagicStick /></el-icon>
                <div class="stats-text">
                  <h4>非遗+环保</h4>
                  <p>传统文化新体验</p>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-main>
    </el-container>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Picture, Search, Document, Reading, Setting, MagicStick, Coin, Microphone, Location, House, Medal, Trophy } from '@element-plus/icons-vue'
import { carbonAPI } from '@/api/garbage'

export default {
  name: 'Home',
  components: {
    Picture,
    Search,
    Document,
    Reading,
    Setting,
    MagicStick,
    Coin,
    Microphone,
    Location,
    House,
    Medal,
    Trophy
  },
  setup() {
    const router = useRouter()
    const todayCarbonReduction = ref(0)
    const isLoggedIn = ref(false)
    const username = ref('')
    
    const loadCarbonData = async () => {
      try {
        const userId = localStorage.getItem('userId') || 'anonymous';
        const response = await carbonAPI.getCarbonFootprint(userId)
        todayCarbonReduction.value = response.data.todayCarbonReduction || 0
      } catch (error) {
        console.error('加载碳足迹数据失败:', error)
      }
    }
    
    const checkLoginStatus = () => {
      // 检查本地存储中的登录状态
      const loggedIn = localStorage.getItem('isLoggedIn') === 'true';
      const storedUsername = localStorage.getItem('username');
      
      if (loggedIn && storedUsername) {
        isLoggedIn.value = true
        username.value = storedUsername
      } else {
        isLoggedIn.value = false
        username.value = ''
        // 未登录则跳转到登录页面
        router.push('/login')
      }
    }
    
    const handleLogout = () => {
      // 清除登录状态
      localStorage.removeItem('isLoggedIn')
      localStorage.removeItem('username')
      isLoggedIn.value = false
      username.value = ''
      // 跳转到登录页面
      router.push('/login')
    }
    
    const goToLogin = () => {
      router.push('/login')
    }
    
    const goToRegister = () => {
      router.push('/register')
    }
    
    const goToImageRecognition = () => {
      router.push('/image')
    }
    
    const goToSpeechRecognition = () => {
      router.push('/speech')
    }
    
    const goToGarbageThrow = () => {
      router.push('/throw')
    }
    
    const goToRecords = () => {
      router.push('/records')
    }
    
    const goToCarbonFootprint = () => {
      router.push('/carbon')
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
    
    const goToChallenges = () => {
      router.push('/challenges')
    }
    
    const goToCulturalHeritage = () => {
      router.push('/cultural')
    }
    
    const formatNumber = (num) => {
      return num ? num.toFixed(2) : '0.00'
    }
    
    onMounted(() => {
      loadCarbonData()
      checkLoginStatus()
    })
    
    return {
      todayCarbonReduction,
      isLoggedIn,
      username,
      goToLogin,
      goToRegister,
      handleLogout,
      goToImageRecognition,
      goToSpeechRecognition,
      goToGarbageThrow,
      goToRecords,
      goToCarbonFootprint,
      goToScience,
      goToRegional,
      goToCommunity,
      goToLoyaltyProgram,
      goToChallenges,
      goToCulturalHeritage,
      formatNumber
    }
  }
}
</script>

<style scoped>
.home {
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: 100vh;
  padding: 20px;
}

.el-header {
  background-color: #409eff;
  color: white;
  border-radius: 8px;
  margin-bottom: 20px;
  padding: 0;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  height: 60px;
}

.header-content h1 {
  margin: 0;
  padding: 0;
}

.user-info, .auth-buttons {
  display: flex;
  align-items: center;
}

.user-info span {
  margin-right: 15px;
}

.feature-card {
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  height: 180px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.feature-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
}

.card-content {
  text-align: center;
}

.card-content h3 {
  margin: 10px 0 5px 0;
  color: #303133;
}

.card-content p {
  margin: 0;
  color: #909399;
}

.image-recognition {
  background: linear-gradient(135deg, #ffd700 0%, #ffa500 100%);
}

.speech-recognition {
  background: linear-gradient(135deg, #409eff 0%, #64b5f6 100%);
}

.garbage-throw {
  background: linear-gradient(135deg, #67c23a 0%, #95d475 100%);
}

.stats-card {
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.stats-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.stats-content {
  display: flex;
  align-items: center;
}

.stats-text {
  margin-left: 15px;
}

.stats-text h4 {
  margin: 0 0 5px 0;
  color: #303133;
}

.stats-text p {
  margin: 0;
  color: #909399;
}
</style>