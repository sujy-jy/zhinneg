<template>
  <div class="home">
    <!-- 装饰性元素 -->
    <div class="decoration-element circle" style="top: 10%; left: 5%;"></div>
    <div class="decoration-element circle" style="top: 20%; right: 10%;"></div>
    <div class="decoration-element triangle" style="bottom: 10%; left: 15%;"></div>
    
    <!-- 顶部栏：logo + 搜索/语音快捷入口 -->
    <div class="top-bar">
      <div class="logo">
        <h1>智能垃圾分类助手</h1>
      </div>
      <div class="quick-actions">
        <el-button type="primary" @click="goToTextSearch" circle>
          <el-icon :size="20"><Search /></el-icon>
        </el-button>
        <el-button type="warning" @click="goToSpeechRecognition" circle>
          <el-icon :size="20"><Microphone /></el-icon>
        </el-button>
      </div>
    </div>

    <div class="content">
      <!-- 常用功能快速访问 -->
      <div class="section quick-access-section">
        <h2 class="quick-access-title">常用功能</h2>
        <div class="quick-access-grid">
          <div class="quick-access-item" @click="goToImageRecognition">
            <div class="icon">
              <el-icon :size="24" color="#409EFF"><Picture /></el-icon>
            </div>
            <span>图像识别</span>
          </div>
          <div class="quick-access-item" @click="goToTextSearchTab">
            <div class="icon">
              <el-icon :size="24" color="#67C23A"><Document /></el-icon>
            </div>
            <span>文本搜索</span>
          </div>
          <div class="quick-access-item" @click="goToSpeechRecognition">
            <div class="icon">
              <el-icon :size="24" color="#E6A23C"><Microphone /></el-icon>
            </div>
            <span>语音识别</span>
          </div>
          <div class="quick-access-item" @click="goToCarbonFootprint">
            <div class="icon">
              <el-icon :size="24" color="#909399"><DataAnalysis /></el-icon>
            </div>
            <span>碳足迹</span>
          </div>
          <div class="quick-access-item" @click="goToCommunity">
            <div class="icon">
              <el-icon :size="24" color="#409EFF"><User /></el-icon>
            </div>
            <span>社区</span>
          </div>
        </div>
      </div>

      <!-- 核心工具区（高频功能前置） -->
      <div class="section core-tools-section">
        <h2 class="section-title">核心识别工具</h2>
        <el-tabs v-model="activeTab" type="border-card" class="core-tools-tabs" @tab-change="handleTabChange">
          <el-tab-pane label="图像识别" name="image">
            <div class="tool-card" @click="goToImageRecognition">
              <div class="icon">
                <el-icon :size="40" color="#409EFF"><Picture /></el-icon>
              </div>
              <div class="tool-info">
                <h3>图像识别</h3>
                <p>拍照识别垃圾类型</p>
                <p class="guide-text">试试拍个饮料瓶，看看是什么垃圾？</p>
              </div>
              <!-- 相机悬浮按钮 -->
              <div class="camera-button" @click.stop="goToImageRecognition">
                <el-icon :size="20" color="#fff"><Camera /></el-icon>
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="文本搜索" name="text">
            <div class="tool-card">
              <div class="icon">
                <el-icon :size="40" color="#67C23A"><Document /></el-icon>
              </div>
              <div class="tool-info">
                <h3>文本搜索</h3>
                <p>输入垃圾名称查询分类</p>
                <!-- 搜索框 -->
                <div class="search-box">
                  <el-input
                    ref="searchInput"
                    v-model="searchText"
                    placeholder="请输入垃圾名称"
                    @keyup.enter="performTextSearch"
                    clearable
                  >
                    <template #append>
                      <el-button @click="performTextSearch">
                        <el-icon><Search /></el-icon>
                      </el-button>
                    </template>
                  </el-input>
                  <!-- 联想下拉 -->
                  <div v-if="searchSuggestions.length > 0 && searchText" class="suggestions-dropdown">
                    <div 
                      v-for="suggestion in searchSuggestions" 
                      :key="suggestion"
                      class="suggestion-item"
                      @click="selectSuggestion(suggestion)"
                    >
                      {{ suggestion }}
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="语音识别" name="speech">
            <div class="tool-card" @click="goToSpeechRecognition">
              <div class="icon">
                <el-icon :size="40" color="#E6A23C"><Microphone /></el-icon>
              </div>
              <div class="tool-info">
                <h3>语音识别</h3>
                <p>语音输入查询垃圾类型</p>
              </div>
              <!-- 语音按钮 -->
              <div class="voice-button" @click.stop="goToSpeechRecognition">
                <el-icon :size="20" color="#fff"><Microphone /></el-icon>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>

      <!-- 互动参与区 -->
      <div class="section interactive-section">
        <h2 class="section-title">互动参与</h2>
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :md="8">
            <el-card class="feature-card interactive-card" @click="goToGarbageThrow">
              <div class="card-content">
                <div class="icon">
                  <el-icon :size="40" color="#F56C6C"><Position /></el-icon>
                </div>
                <h3>垃圾投掷</h3>
                <p>垃圾分类小游戏</p>
              </div>
            </el-card>
          </el-col>
          
          <el-col :xs="24" :sm="12" :md="8">
            <el-card class="feature-card interactive-card carbon-card" @click="goToCarbonFootprint">
              <div class="card-content">
                <div class="icon">
                  <el-icon :size="40" color="#909399"><DataAnalysis /></el-icon>
                </div>
                <h3>碳足迹</h3>
                <p>查看环保贡献统计</p>
                <div class="progress-info">
                  <el-progress :percentage="70" :show-text="false" :stroke-width="12" :color="carbonProgressColor" />
                  <p>本月已减少 3.2kg 碳排放</p>
                  <p class="comparison">超过 62% 邻居</p>
                </div>
                <div class="action-button">
                  <el-button type="success" size="small" @click.stop="goToImageRecognition">去分类更多垃圾</el-button>
                </div>
              </div>
            </el-card>
          </el-col>
          
          <el-col :xs="24" :sm="12" :md="8">
            <el-card class="feature-card interactive-card community-card" @click="goToCommunity">
              <div class="card-content">
                <div class="icon">
                  <el-icon :size="40" color="#409EFF"><User /></el-icon>
                </div>
                <h3>社区</h3>
                <p>社区环保排行榜</p>
                <div class="badge-info">
                  <el-badge :value="3" class="badge-item" type="success">
                    <el-button size="small">排名</el-button>
                  </el-badge>
                </div>
                <div class="community-stats">
                  <p>本周新增 2 条动态</p>
                </div>
                <div class="community-topic">
                  <p class="topic-preview">社区热门：'秋天落叶是什么垃圾？'</p>
                </div>
              </div>
            </el-card>
          </el-col>
          
          <el-col :xs="24" :sm="12" :md="8">
            <el-card class="feature-card interactive-card records-card" @click="goToRecords">
              <div class="card-content empty-state" v-if="recordsEmpty">
                <div class="empty-illustration">
                  <el-icon :size="60" color="#C0C4CC"><Document /></el-icon>
                </div>
                <p class="empty-text">你的环保足迹还没开始<br>现在去识别第一件垃圾吧！</p>
                <el-button type="primary" @click.stop="goToImageRecognition">立即识别</el-button>
              </div>
              <div v-else>
                <div class="icon">
                  <el-icon :size="40" color="#67C23A"><Tickets /></el-icon>
                </div>
                <h3>识别记录</h3>
                <p>查看历史识别记录</p>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 知识与服务区 -->
      <div class="section knowledge-section">
        <h2 class="section-title">知识与服务</h2>
        <!-- 移除折叠面板，直接展示内容 -->
        <div class="knowledge-content">
          <!-- 科普与问答 -->
          <div class="knowledge-category">
            <h3 class="category-title">科普与问答</h3>
            <el-row :gutter="20">
              <el-col :xs="24" :sm="12" :md="8">
                <el-card class="feature-card knowledge-card category-science" @click="goToBlindBox">
                  <div class="card-content">
                    <div class="icon">
                      <el-icon :size="40" color="#E6A23C"><Help /></el-icon>
                    </div>
                    <h3>垃圾盲盒</h3>
                    <p>垃圾分类知识问答</p>
                    <div class="card-badge hot">热门</div>
                  </div>
                </el-card>
              </el-col>
              
              <el-col :xs="24" :sm="12" :md="8">
                <el-card class="feature-card knowledge-card category-science" @click="goToScience">
                  <div class="card-content">
                    <div class="icon">
                      <el-icon :size="40" color="#409EFF"><MagicStick /></el-icon>
                    </div>
                    <h3>科普知识</h3>
                    <p>垃圾分类科普文章</p>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>
          
          <!-- 区域与替代 -->
          <div class="knowledge-category">
            <h3 class="category-title">区域与替代</h3>
            <el-row :gutter="20">
              <el-col :xs="24" :sm="12" :md="8">
                <el-card class="feature-card knowledge-card category-regional" @click="goToRegional">
                  <div class="card-content">
                    <div class="icon">
                      <el-icon :size="40" color="#F56C6C"><Location /></el-icon>
                    </div>
                    <h3>区域化</h3>
                    <p>本地垃圾分类政策</p>
                  </div>
                </el-card>
              </el-col>
              
              <el-col :xs="24" :sm="12" :md="8">
                <el-card class="feature-card knowledge-card category-alternative" @click="goToGreenAlternatives">
                  <div class="card-content">
                    <div class="icon">
                      <el-icon :size="40" color="#67C23A"><Refresh /></el-icon>
                    </div>
                    <h3>绿色替代</h3>
                    <p>环保替代方案推荐</p>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>
          
          <!-- 商城与权益 -->
          <div class="knowledge-category">
            <h3 class="category-title">商城与权益</h3>
            <el-row :gutter="20">
              <el-col :xs="24" :sm="12" :md="8">
                <el-card class="feature-card knowledge-card category-shop" @click="goToVirtualWallet">
                  <div class="card-content">
                    <div class="icon">
                      <el-icon :size="40" color="#909399"><ShoppingBag /></el-icon>
                    </div>
                    <h3>绿色商城</h3>
                    <p>虚拟环保商品购买</p>
                  </div>
                </el-card>
              </el-col>
              
              <el-col :xs="24" :sm="12" :md="8">
                <el-card class="feature-card knowledge-card category-loyalty" @click="goToLoyaltyProgram">
                  <div class="card-content">
                    <div class="icon">
                      <el-icon :size="40" color="#E6A23C"><Coin /></el-icon>
                    </div>
                    <h3>积分权益</h3>
                    <p>积分兑换与权益</p>
                  </div>
                </el-card>
              </el-col>
              
              <el-col :xs="24" :sm="12" :md="8">
                <el-card class="feature-card knowledge-card category-shop" @click="goToEcoProductSearch">
                  <div class="card-content">
                    <div class="icon">
                      <el-icon :size="40" color="#409EFF"><Search /></el-icon>
                    </div>
                    <h3>环保商品</h3>
                    <p>搜索环保替代品</p>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>
          
          <!-- 其他功能 -->
          <div class="knowledge-category">
            <h3 class="category-title">其他功能</h3>
            <el-row :gutter="20">
              <el-col :xs="24" :sm="12" :md="8">
                <el-card class="feature-card knowledge-card category-ar" @click="goToArClassroom">
                  <div class="card-content">
                    <div class="icon">
                      <el-icon :size="40" color="#909399"><MagicStick /></el-icon>
                    </div>
                    <h3>AR课堂</h3>
                    <p>增强现实垃圾分类教学</p>
                    <div class="card-badge new">NEW</div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部栏：系统设置 + 退出登录 -->
    <div class="footer-bar">
      <el-button type="info" @click="goToSettings" plain>
        <el-icon><Setting /></el-icon>
        系统设置
      </el-button>
      <el-button type="danger" @click="logout" plain>
        <el-icon><SwitchButton /></el-icon>
        退出登录
      </el-button>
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

    <!-- 识别成功后的树叶飘落动效 -->
    <div class="leaf-container" v-if="showLeafAnimation">
      <div class="leaf leaf-1"></div>
      <div class="leaf leaf-2"></div>
      <div class="leaf leaf-3"></div>
    </div>

    <!-- 声波动效 -->
    <div class="sound-wave" v-if="showSoundWave">
      <div class="wave-bar"></div>
      <div class="wave-bar"></div>
      <div class="wave-bar"></div>
      <div class="wave-bar"></div>
      <div class="wave-bar"></div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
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
  Setting,
  SwitchButton,
  Check,
  Camera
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
    Setting,
    SwitchButton,
    Check,
    Camera
  },
  setup() {
    const router = useRouter()
    const activeTab = ref('image')
    const activeKnowledgePanels = ref([])
    const feedbackDialog = ref({
      visible: false,
      message: '',
      showTree: false,
      showCarbonInfo: false,
      carbonReduction: 0,
      treeCount: 0
    })
    
    // 文本搜索相关
    const searchText = ref('')
    const searchSuggestions = ref([])
    const searchInput = ref(null)
    
    // 记录相关
    const recordsEmpty = ref(true)
    
    // 动效相关
    const showLeafAnimation = ref(false)
    const showSoundWave = ref(false)

    // 碳足迹进度条颜色
    const carbonProgressColor = ref([
      { color: '#A3E4B8', percentage: 50 },
      { color: '#38B09D', percentage: 100 }
    ])

    // 模拟搜索建议
    const allGarbageNames = [
      '矿泉水瓶', '塑料袋', '废纸', '电池', '玻璃瓶', 
      '易拉罐', '旧衣服', '剩菜剩饭', '过期药品', '废灯管',
      '纽扣电池', '干电池', '锂电池', '泡沫塑料', '快递盒',
      '落叶', '果皮', '骨头', '陶瓷', '烟蒂'
    ]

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
      
      // 如果有环保贡献，显示树叶动画
      if (carbonReduction > 0) {
        showLeafAnimation.value = true
        setTimeout(() => {
          showLeafAnimation.value = false
        }, 3000)
      }
    }
    
    const handleTabChange = (tabName) => {
      // 标签切换时的处理
      if (tabName === 'text') {
        // 自动聚焦搜索框
        nextTick(() => {
          if (searchInput.value) {
            searchInput.value.focus()
          }
        })
      } else if (tabName === 'speech') {
        // 显示声波动效
        showSoundWave.value = true
        setTimeout(() => {
          showSoundWave.value = false
        }, 2000)
      }
    }
    
    const performTextSearch = () => {
      if (searchText.value && searchText.value.trim()) {
        // 模拟搜索操作
        showFeedback(`识别到：${searchText.value} 可回收物`, true, 0.1, 2)
        searchSuggestions.value = []
      }
    }
    
    const selectSuggestion = (suggestion) => {
      searchText.value = suggestion
      performTextSearch()
    }
    
    // 监听搜索文本变化，提供联想建议
    const updateSuggestions = () => {
      if (searchText.value && searchText.value.trim()) {
        searchSuggestions.value = allGarbageNames.filter(name => 
          name.includes(searchText.value.trim())
        ).slice(0, 5)
      } else {
        searchSuggestions.value = []
      }
    }
    
    const goToImageRecognition = () => {
      router.push('/image')
      // 模拟操作反馈
      showFeedback('图像识别功能已启动', true, 0.1, 3)
    }
    
    const goToTextSearchTab = () => {
      activeTab.value = 'text'
      // 模拟操作反馈
      showFeedback('文本搜索功能已启动', true, 0.05, 1)
    }
    
    const goToTextSearch = () => {
      activeTab.value = 'text'
      router.push('/text')
      // 模拟操作反馈
      showFeedback('文本搜索功能已启动', true, 0.05, 1)
    }
    
    const goToSpeechRecognition = () => {
      router.push('/speech')
      // 显示声波动效
      showSoundWave.value = true
      setTimeout(() => {
        showSoundWave.value = false
        // 模拟操作反馈
        showFeedback('语音识别功能已启动', true, 0.05, 1)
      }, 2000)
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
    
    const logout = () => {
      // 清除登录状态
      localStorage.removeItem('isLoggedIn')
      localStorage.removeItem('username')
      localStorage.removeItem('userId')
      // 跳转到登录页面
      router.push('/login')
    }
    
    // 监听搜索文本变化
    const searchTextWatcher = ref(null)
    
    onMounted(() => {
      // 监听搜索文本变化
      searchTextWatcher.value = setInterval(updateSuggestions, 300)
    })
    
    onUnmounted(() => {
      // 清理监听器
      if (searchTextWatcher.value) {
        clearInterval(searchTextWatcher.value)
      }
    })
    
    return {
      activeTab,
      activeKnowledgePanels,
      feedbackDialog,
      searchText,
      searchSuggestions,
      searchInput,
      recordsEmpty,
      showLeafAnimation,
      showSoundWave,
      carbonProgressColor,
      handleTabChange,
      performTextSearch,
      selectSuggestion,
      goToImageRecognition,
      goToTextSearch,
      goToTextSearchTab,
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
  position: relative;
  padding-bottom: 80px;
  /* 添加装饰性背景元素 */
  overflow-x: hidden;
}

.home::before {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 200px;
  background: linear-gradient(135deg, #409EFF 0%, #67C23A 100%);
  border-radius: 0 0 50% 50% / 0 0 30% 30%;
  opacity: 0.1;
  z-index: 0;
}

.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 10px 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.logo h1 {
  margin: 0;
  color: #303133;
  font-size: 20px;
}

.quick-actions {
  display: flex;
  gap: 10px;
}

.section {
  margin-bottom: 30px;
}

.section-title {
  font-size: 20px;
  color: #303133;
  margin-bottom: 15px;
  padding-left: 10px;
  border-left: 4px solid #409EFF;
}

/* 视觉层次优化 */
.core-tools-section {
  background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%);
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.interactive-section {
  background: linear-gradient(135deg, #f1f8e9 0%, #dcedc8 100%);
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.knowledge-section {
  background: linear-gradient(135deg, #fce4ec 0%, #f8bbd0 100%);
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.core-tools-tabs {
  border-radius: 12px;
  overflow: hidden;
}

.tool-card {
  display: flex;
  align-items: center;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  border-radius: 8px;
  position: relative;
  transform: scale(1);
}

.tool-card:hover {
  background-color: #f5f7fa;
  transform: translateY(-3px) scale(1.01);
}

.tool-card:active {
  transform: scale(0.98);
}

.tool-card .icon {
  margin-right: 20px;
}

.tool-info h3 {
  margin: 0 0 10px 0;
  color: #303133;
  font-size: 18px;
}

.tool-info p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.tool-info .guide-text {
  margin-top: 10px;
  font-size: 12px;
  color: #C0C4CC;
}

/* 搜索框样式 */
.search-box {
  margin-top: 15px;
  position: relative;
}

.suggestions-dropdown {
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  background: white;
  border: 1px solid #E4E7ED;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  z-index: 100;
  max-height: 200px;
  overflow-y: auto;
}

.suggestion-item {
  padding: 10px 15px;
  cursor: pointer;
  border-bottom: 1px solid #F5F7FA;
}

.suggestion-item:hover {
  background-color: #F5F7FA;
}

.suggestion-item:last-child {
  border-bottom: none;
}

/* 相机和语音按钮 */
.camera-button, .voice-button {
  position: absolute;
  top: 20px;
  right: 20px;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #409EFF;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
}

.voice-button {
  background: #E6A23C;
  box-shadow: 0 2px 8px rgba(230, 162, 60, 0.3);
}

.camera-button:hover, .voice-button:hover {
  transform: scale(1.1);
}

.feature-card {
  margin-bottom: 20px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  height: 100%;
  transform: scale(1);
}

.feature-card:hover {
  transform: translateY(-5px) scale(1.02);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.feature-card:active {
  transform: scale(0.98);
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

/* 碳足迹卡片特殊样式 */
.carbon-card .progress-info {
  margin-top: 15px;
}

.carbon-card .progress-info p {
  margin: 5px 0;
  font-size: 12px;
}

.carbon-card .comparison {
  color: #67C23A;
  font-weight: bold;
}

.carbon-card .action-button {
  margin-top: 15px;
}

/* 社区卡片特殊样式 */
.community-card .badge-info {
  margin-top: 15px;
}

.community-card .community-stats p,
.community-card .topic-preview {
  margin-top: 10px;
  font-size: 12px;
  color: #409EFF;
  cursor: pointer;
}

/* 记录卡片特殊样式 */
.records-card .empty-state {
  padding: 20px 0;
}

.records-card .empty-illustration {
  margin-bottom: 15px;
}

.records-card .empty-text {
  margin: 15px 0;
  font-size: 14px;
  color: #909399;
  line-height: 1.5;
}

.progress-info,
.badge-info {
  margin-top: 15px;
}

.footer-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  justify-content: space-between;
  padding: 15px 20px;
  background: white;
  box-shadow: 0 -2px 12px 0 rgba(0, 0, 0, 0.1);
  z-index: 100;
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

/* 树叶飘落动画 */
.leaf-container {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 9999;
}

.leaf {
  position: absolute;
  width: 20px;
  height: 20px;
  background: #67C23A;
  border-radius: 50% 0;
  transform: rotate(30deg);
  opacity: 0.8;
  animation: falling 5s linear infinite;
}

.leaf-1 {
  left: 10%;
  animation-delay: 0s;
}

.leaf-2 {
  left: 30%;
  animation-delay: 1s;
}

.leaf-3 {
  left: 70%;
  animation-delay: 2s;
}

@keyframes falling {
  0% {
    top: -20px;
    transform: rotate(30deg) translateX(0);
  }
  100% {
    top: 100vh;
    transform: rotate(30deg) translateX(20px);
  }
}

/* 声波动效 */
.sound-wave {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  background: rgba(255, 255, 255, 0.9);
  padding: 20px;
  border-radius: 10px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.wave-bar {
  width: 4px;
  height: 20px;
  background: #E6A23C;
  margin: 0 2px;
  border-radius: 2px;
  animation: wave 1s infinite ease-in-out;
}

.wave-bar:nth-child(2) {
  animation-delay: 0.1s;
  height: 30px;
}

.wave-bar:nth-child(3) {
  animation-delay: 0.2s;
  height: 40px;
}

.wave-bar:nth-child(4) {
  animation-delay: 0.3s;
  height: 30px;
}

.wave-bar:nth-child(5) {
  animation-delay: 0.4s;
  height: 20px;
}

@keyframes wave {
  0%, 100% {
    transform: scaleY(1);
  }
  50% {
    transform: scaleY(1.5);
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .home {
    padding: 10px;
  }
  
  .top-bar {
    padding: 10px;
  }
  
  .logo h1 {
    font-size: 18px;
  }
  
  .section-title {
    font-size: 18px;
  }
  
  .footer-bar {
    padding: 10px;
  }
  
  .footer-bar .el-button {
    font-size: 12px;
    padding: 8px 12px;
  }
  
  .tool-card {
    flex-direction: column;
    text-align: center;
  }
  
  .tool-card .icon {
    margin-right: 0;
    margin-bottom: 15px;
  }
  
  .camera-button, .voice-button {
    top: auto;
    bottom: 15px;
    right: 15px;
  }
  
  /* 在移动端隐藏部分次要功能 */
  .hide-on-mobile {
    display: none;
  }
  
  .category-title {
    font-size: 16px;
  }
}

/* 常用功能快速访问区域 */
.quick-access-section {
  margin-top: 20px;
  padding: 15px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.quick-access-title {
  font-size: 18px;
  color: #303133;
  margin-bottom: 15px;
  padding-left: 10px;
  border-left: 4px solid #E6A23C;
}

.quick-access-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(80px, 1fr));
  gap: 15px;
}

.quick-access-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  padding: 10px;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.quick-access-item:hover {
  background-color: #f5f7fa;
  transform: translateY(-3px);
}

.quick-access-item:active {
  transform: scale(0.95);
}

.quick-access-item .icon {
  margin-bottom: 8px;
}

.quick-access-item span {
  font-size: 12px;
  color: #606266;
  text-align: center;
}

/* 知识与服务区样式改进 */
.knowledge-section {
  background: linear-gradient(135deg, #fce4ec 0%, #f8bbd0 100%);
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.knowledge-content {
  margin-top: 15px;
}

.knowledge-category {
  margin-bottom: 30px;
}

.knowledge-category:last-child {
  margin-bottom: 0;
}

.category-title {
  font-size: 18px;
  color: #303133;
  margin-bottom: 15px;
  padding-left: 8px;
  border-left: 3px solid #E6A23C;
}

/* 卡片徽章样式 */
.card-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
  font-weight: bold;
}

.card-badge.hot {
  background-color: #F56C6C;
  color: white;
}

.card-badge.new {
  background-color: #409EFF;
  color: white;
}

/* 不同类别卡片的样式 */
.category-science {
  background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%);
  border-left: 4px solid #409EFF;
}

.category-regional {
  background: linear-gradient(135deg, #ffebee 0%, #ffcdd2 100%);
  border-left: 4px solid #F56C6C;
}

.category-alternative {
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
  border-left: 4px solid #67C23A;
}

.category-shop {
  background: linear-gradient(135deg, #fafafa 0%, #eeeeee 100%);
  border-left: 4px solid #909399;
}

.category-loyalty {
  background: linear-gradient(135deg, #fef9e7 0%, #fdf5e6 100%);
  border-left: 4px solid #E6A23C;
}

.category-ar {
  background: linear-gradient(135deg, #f5f5f5 0%, #e0e0e0 100%);
  border-left: 4px solid #909399;
}

/* 增强整体视觉效果 */
.home {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: 100vh;
  position: relative;
  padding-bottom: 80px;
  /* 添加装饰性背景元素 */
  overflow-x: hidden;
}

.home::before {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 200px;
  background: linear-gradient(135deg, #409EFF 0%, #67C23A 100%);
  border-radius: 0 0 50% 50% / 0 0 30% 30%;
  opacity: 0.1;
  z-index: 0;
}

.content {
  position: relative;
  z-index: 1;
}

/* 装饰性元素 */
.decoration-element {
  position: absolute;
  opacity: 0.1;
  z-index: 0;
  pointer-events: none;
}

.decoration-element.circle {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: #409EFF;
}

.decoration-element.triangle {
  width: 0;
  height: 0;
  border-left: 50px solid transparent;
  border-right: 50px solid transparent;
  border-bottom: 100px solid #67C23A;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .home {
    padding: 10px;
  }
  
  .top-bar {
    padding: 10px;
  }
  
  .logo h1 {
    font-size: 18px;
  }
  
  .section-title {
    font-size: 18px;
  }
  
  .footer-bar {
    padding: 10px;
  }
  
  .footer-bar .el-button {
    font-size: 12px;
    padding: 8px 12px;
  }
  
  .tool-card {
    flex-direction: column;
    text-align: center;
  }
  
  .tool-card .icon {
    margin-right: 0;
    margin-bottom: 15px;
  }
  
  .camera-button, .voice-button {
    top: auto;
    bottom: 15px;
    right: 15px;
  }
  
  /* 在移动端隐藏部分次要功能 */
  .hide-on-mobile {
    display: none;
  }
  
  .category-title {
    font-size: 16px;
  }
}
</style>