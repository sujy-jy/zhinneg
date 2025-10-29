<template>
  <div class="home">
    <!-- 装饰性元素 -->
    <div class="decoration-element leaf" style="top: 10%; left: 5%;"></div>
    <div class="decoration-element leaf" style="top: 20%; right: 10%;"></div>
    <div class="decoration-element recycle" style="bottom: 10%; left: 15%;"></div>
    
    <!-- 动态河流背景 -->
    <div class="river-flow"></div>
    
    <!-- 星光粒子背景（核心识别区） -->
    <div class="star-particles" id="core-tools-particles"></div>
    
    <!-- 树苗粒子背景（互动参与区） -->
    <div class="sapling-particles" id="interactive-particles"></div>
    
    <!-- 翻书纹理背景（知识服务区） -->
    <div class="paper-texture" id="knowledge-paper-texture"></div>
    
    <!-- 顶部栏：logo + 搜索/语音快捷入口 -->
    <div class="top-bar">
      <div class="logo">
        <h1>智能垃圾分类助手</h1>
      </div>
      <div class="quick-actions">
        <el-button type="primary" @click="goToTextSearch" circle>
          <el-icon :size="20"><Search /></el-icon>
        </el-button>
      </div>
    </div>

    <div class="content">
      <!-- 常用功能快速访问 -->
      <div class="section quick-access-section">
        <h2 class="section-title">常用功能</h2>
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
      <div class="section core-tools-section" id="core-tools-section">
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
                <!-- 相机波纹动效 -->
                <div class="camera-ripple" v-if="showCameraRipple"></div>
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
        </el-tabs>
      </div>

      <!-- 互动参与区 -->
      <div class="section interactive-section" id="interactive-section">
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
                  <!-- 小树苗生长动画 -->
                  <div class="sapling-animation" :class="{ growing: isSaplingGrowing }"></div>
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
                  <el-icon :size="60" color="#C0C4CC" class="records-icon"><Document /></el-icon>
                </div>
                <p class="empty-text">你的环保足迹还没开始<br>现在去识别第一件垃圾吧！</p>
                <el-button type="primary" @click.stop="goToImageRecognition">立即识别</el-button>
              </div>
              <div v-else>
                <div class="icon">
                  <el-icon :size="40" color="#67C23A" class="records-icon" :class="{ 'pulse-animation': isRecordsIconPulsing }"><List /></el-icon>
                </div>
                <h3>识别记录</h3>
                <p>查看历史识别记录</p>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 知识与服务区 -->
      <div class="section knowledge-section" id="knowledge-section">
        <h2 class="section-title">知识与服务</h2>
        <!-- 移除折叠面板，直接展示内容 -->
        <div class="knowledge-content">
          <!-- 科普与问答 -->
          <div class="knowledge-category">
            <h3 class="category-title">科普与问答</h3>
            <el-row :gutter="20">
              <el-col :xs="24" :sm="12" :md="8">
                <el-card class="feature-card knowledge-card category-science" @click="goToBlindBox">
                  <div class="card-content front">
                    <div class="icon">
                      <el-icon :size="40" color="#E6A23C"><Help /></el-icon>
                    </div>
                    <h3>垃圾盲盒</h3>
                    <p>垃圾分类知识问答</p>
                    <div class="card-badge hot">热门</div>
                  </div>
                  <div class="card-content back">
                    <h3>垃圾盲盒</h3>
                    <p class="flip-text">猜猜这个垃圾属于哪类？点击开箱</p>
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
              
              <!-- 智能问答卡片 -->
              <el-col :xs="24" :sm="12" :md="8">
                <el-card class="feature-card knowledge-card category-science" @click="openAIChat">
                  <div class="card-content">
                    <div class="icon">
                      <el-icon :size="40" color="#909399"><ChatDotRound /></el-icon>
                    </div>
                    <h3>智能问答</h3>
                    <p>AI垃圾分类助手</p>
                    <div class="card-badge new">NEW</div>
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

    <!-- 小树苗悬浮按钮 -->
    <div class="sapling-float-button" @click="toggleFeedbackPanel" :class="{ growing: isFloatButtonGrowing }">
      <div class="sapling-icon"></div>
    </div>

    <!-- 快速反馈面板 -->
    <div class="feedback-panel" v-if="showFeedbackPanel">
      <div class="feedback-header">
        <h3>快速反馈</h3>
        <el-icon @click="toggleFeedbackPanel"><Close /></el-icon>
      </div>
      <div class="feedback-content">
        <el-button @click="showSuggestionDialog = true">我要建议</el-button>
        <el-button @click="showProblemDialog = true">遇到问题</el-button>
      </div>
    </div>

    <!-- 建议对话框 -->
    <el-dialog v-model="showSuggestionDialog" title="提出建议" width="400px">
      <el-input type="textarea" placeholder="请输入您的建议..." :rows="4"></el-input>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showSuggestionDialog = false">取消</el-button>
          <el-button type="primary" @click="submitSuggestion">提交</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 问题对话框 -->
    <el-dialog v-model="showProblemDialog" title="遇到问题" width="400px">
      <el-input type="textarea" placeholder="请描述您遇到的问题..." :rows="4"></el-input>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showProblemDialog = false">取消</el-button>
          <el-button type="primary" @click="submitProblem">提交</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 树苗成长动画（用于识别成功反馈） -->
    <div class="tree-grow-animation" v-if="showTreeGrowAnimation">
      <div class="tree-grow-content">
        <div class="sapling-growing"></div>
        <p class="tree-grow-text">分类成功，你为地球种了一棵树</p>
      </div>
    </div>

    <!-- 智能问答对话框 -->
    <el-dialog v-model="aiChatDialog.visible" title="智能问答" width="600px" custom-class="ai-chat-dialog" @close="closeAIChat">
      <div class="ai-chat-container">
        <div class="chat-header">
          <div class="ai-info">
            <el-avatar>
              <el-icon><Avatar /></el-icon>
            </el-avatar>
            <div class="ai-details">
              <h4>智能环保助手</h4>
              <p>垃圾分类 · 环保生活 · 节能减排</p>
            </div>
          </div>
          <el-dropdown @command="handleAICommand">
            <el-button type="text" class="more-actions">
              <el-icon><More /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="clear">清空对话</el-dropdown-item>
                <el-dropdown-item command="export">导出对话</el-dropdown-item>
                <el-dropdown-item command="feedback">问题反馈</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
        <div class="chat-messages" ref="chatMessagesRef">
          <div 
            v-for="(message, index) in aiChatDialog.messages" 
            :key="index"
            :class="['message', message.role]"
          >
            <div class="avatar">
              <el-icon v-if="message.role === 'user'"><User /></el-icon>
              <el-icon v-else><Avatar /></el-icon>
            </div>
            <div class="content">
              <div class="text" v-html="message.content"></div>
              <div class="timestamp">{{ message.timestamp }}</div>
            </div>
          </div>
          <div v-if="aiChatDialog.loading" class="message assistant">
            <div class="avatar">
              <el-icon><Avatar /></el-icon>
            </div>
            <div class="content">
              <div class="text typing-indicator">
                <span></span>
                <span></span>
                <span></span>
              </div>
            </div>
          </div>
        </div>
        <div class="chat-input-container">
          <div class="quick-questions">
            <el-tag 
              v-for="(question, index) in aiChatDialog.quickQuestions" 
              :key="index"
              type="info" 
              size="small"
              @click="selectQuickQuestion(question)"
              class="quick-question-tag"
            >
              {{ question }}
            </el-tag>
          </div>
          <div class="chat-input">
            <el-input
              v-model="aiChatDialog.input"
              placeholder="请输入您的问题，例如：废旧电池如何处理？如何减少碳排放？"
              @keyup.enter="sendAIQuestion"
              :disabled="aiChatDialog.loading"
              clearable
            >
              <template #prepend>
                <el-button @click="toggleVoiceInput" :loading="aiChatDialog.voiceLoading">
                  <el-icon v-if="!aiChatDialog.voiceLoading"><Microphone /></el-icon>
                  <el-icon v-else><Loading /></el-icon>
                </el-button>
              </template>
              <template #append>
                <el-button 
                  @click="sendAIQuestion" 
                  :loading="aiChatDialog.loading"
                  :disabled="!aiChatDialog.input.trim()"
                  type="primary"
                >
                  发送
                </el-button>
              </template>
            </el-input>
          </div>
        </div>
      </div>
    </el-dialog>
    
    <!-- 语音输入提示对话框 -->
    <el-dialog v-model="voiceInputDialog.visible" title="语音输入" width="400px" custom-class="voice-input-dialog">
      <div class="voice-input-content">
        <div class="voice-visualizer" :class="{ 'recording': voiceInputDialog.isRecording }">
          <div class="bar"></div>
          <div class="bar"></div>
          <div class="bar"></div>
          <div class="bar"></div>
          <div class="bar"></div>
        </div>
        <p class="voice-instruction">{{ voiceInputDialog.instruction }}</p>
        <div class="voice-tips">
          <p>提示：请说"废旧电池属于什么垃圾？"</p>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="cancelVoiceInput">取消</el-button>
          <el-button 
            type="primary" 
            @click="stopVoiceInput" 
            :disabled="!voiceInputDialog.isRecording"
          >
            完成输入
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted, onUnmounted, nextTick, watch } from 'vue'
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
  Camera,
  Close,
  List,
  ChatDotRound,
  Avatar,
  More,
  Loading
} from '@element-plus/icons-vue'

// 导入AI聊天API
import { aiChatAPI } from '@/api/garbage'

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
    Camera,
    Close,
    List,
    ChatDotRound,
    Avatar,
    More,
    Loading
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
    const isRecordsIconPulsing = ref(false)
    
    // 动效相关
    const showLeafAnimation = ref(false)
    const showSoundWave = ref(false)
    const showCameraRipple = ref(false)
    const isSaplingGrowing = ref(false)
    const showFeedbackPanel = ref(false)
    const showSuggestionDialog = ref(false)
    const showProblemDialog = ref(false)
    const isFloatButtonGrowing = ref(true)
    const showTreeGrowAnimation = ref(false)
    
    // 智能问答相关
    const aiChatDialog = ref({
      visible: false,
      loading: false,
      voiceLoading: false,
      input: '',
      messages: [
        {
          role: 'assistant',
          content: '<div class="ai-response"><h3>🌱 您好！我是智能垃圾分类助手</h3><p>我可以帮您解答垃圾分类问题，也可以和您聊聊环保生活、节能减排、绿色出行等相关话题。</p><p><strong>您可以问我：</strong></p><ul><li>废旧电池怎么处理？</li><li>过期药品属于什么垃圾？</li><li>如何减少日常生活中的碳排放？</li><li>有哪些环保的生活小习惯？</li></ul></div>',
          timestamp: new Date().toLocaleTimeString()
        }
      ],
      quickQuestions: [
        '♻️ 废旧电池如何处理？',
        '💊 过期药品属于什么垃圾？',
        '🥤 塑料瓶是可回收垃圾吗？',
        '🌍 如何减少碳排放？',
        '💡 有哪些环保小习惯？'
      ]
    })
    
    // 语音输入相关
    const voiceInputDialog = ref({
      visible: false,
      isRecording: false,
      instruction: '点击下方按钮开始语音输入',
      recognition: null
    })
    
    const chatMessagesRef = ref(null)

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
      // 显示相机波纹动效
      showCameraRipple.value = true
      setTimeout(() => {
        showCameraRipple.value = false
      }, 1000)
      
      // 显示树苗成长动画
      showTreeGrowAnimation.value = true
      setTimeout(() => {
        showTreeGrowAnimation.value = false
      }, 3000)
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
    
    const goToGarbageThrow = () => {
      router.push('/throw')
      // 模拟操作反馈
      showFeedback('垃圾投掷游戏已启动', true, 0.2, 5)
    }
    
    const goToCarbonFootprint = () => {
      router.push('/carbon')
      // 模拟操作反馈
      showFeedback('碳足迹统计已打开', false)
      // 显示小树苗生长动画
      isSaplingGrowing.value = true
      setTimeout(() => {
        isSaplingGrowing.value = false
      }, 1000)
    }
    


    
    const goToRecords = () => {
      router.push('/records')
      // 触发动画效果
      isRecordsIconPulsing.value = true
      setTimeout(() => {
        isRecordsIconPulsing.value = false
      }, 1000)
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
    
    // 切换反馈面板
    const toggleFeedbackPanel = () => {
      showFeedbackPanel.value = !showFeedbackPanel.value
    }
    
    // 提交建议
    const submitSuggestion = () => {
      showSuggestionDialog.value = false
      showFeedback('感谢您的建议！', true, 0.1, 1)
    }
    
    // 提交问题
    const submitProblem = () => {
      showProblemDialog.value = false
      showFeedback('问题已提交，我们会尽快处理！', true, 0.1, 1)
    }
    
    // 打开智能问答对话框
    const openAIChat = () => {
      aiChatDialog.value.visible = true
      // 滚动到底部
      nextTick(() => {
        scrollToBottom()
      })
    }
    
    // 关闭智能问答对话框
    const closeAIChat = () => {
      // 可以在这里添加一些清理逻辑
    }
    
    // 处理AI命令
    const handleAICommand = (command) => {
      switch (command) {
        case 'clear':
          clearAIChat()
          break
        case 'export':
          exportAIChat()
          break
        case 'feedback':
          openFeedbackDialog()
          break
      }
    }
    
    // 清空对话
    const clearAIChat = () => {
      aiChatDialog.value.messages = [
        {
          role: 'assistant',
          content: '您好！我是智能垃圾分类助手，您可以问我任何关于垃圾分类的问题，比如"废旧电池属于什么垃圾？"、"如何处理过期药品？"等。',
          timestamp: new Date().toLocaleTimeString()
        }
      ]
    }
    
    // 导出对话
    const exportAIChat = () => {
      const chatContent = aiChatDialog.value.messages.map(msg => 
        `[${msg.timestamp}] ${msg.role === 'user' ? '我' : '助手'}: ${msg.content}`
      ).join('\n')
      
      const blob = new Blob([chatContent], { type: 'text/plain;charset=utf-8' })
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `垃圾分类问答对话_${new Date().toISOString().slice(0, 10)}.txt`
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      URL.revokeObjectURL(url)
      
      showFeedback('对话记录已导出', true, 0.1, 1)
    }
    
    // 打开反馈对话框
    const openFeedbackDialog = () => {
      showProblemDialog.value = true
    }
    
    // 选择快捷问题
    const selectQuickQuestion = (question) => {
      aiChatDialog.value.input = question
      sendAIQuestion()
    }
    
    // 切换语音输入
    const toggleVoiceInput = async () => {
      if (aiChatDialog.value.voiceLoading) return
      
      // 检查浏览器是否支持语音识别
      const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition
      if (!SpeechRecognition) {
        showFeedback('您的浏览器不支持语音识别功能', false)
        return
      }
      
      aiChatDialog.value.voiceLoading = true
      
      try {
        voiceInputDialog.value.visible = true
        voiceInputDialog.value.isRecording = true
        voiceInputDialog.value.instruction = '正在录音，请说话...'
        
        // 初始化语音识别
        if (!voiceInputDialog.value.recognition) {
          voiceInputDialog.value.recognition = new SpeechRecognition()
          voiceInputDialog.value.recognition.lang = 'zh-CN'
          voiceInputDialog.value.recognition.continuous = false
          voiceInputDialog.value.recognition.interimResults = false
          
          voiceInputDialog.value.recognition.onresult = (event) => {
            const transcript = event.results[0][0].transcript
            aiChatDialog.value.input = transcript
            voiceInputDialog.value.instruction = '识别完成'
          }
          
          voiceInputDialog.value.recognition.onerror = (event) => {
            console.error('语音识别错误:', event.error)
            voiceInputDialog.value.instruction = '识别出错，请重试'
            showFeedback('语音识别出错，请重试', false)
          }
          
          voiceInputDialog.value.recognition.onend = () => {
            voiceInputDialog.value.isRecording = false
          }
        }
        
        // 开始语音识别
        voiceInputDialog.value.recognition.start()
      } catch (error) {
        console.error('语音识别初始化失败:', error)
        voiceInputDialog.value.visible = false
        showFeedback('语音识别初始化失败', false)
      } finally {
        aiChatDialog.value.voiceLoading = false
      }
    }
    
    // 停止语音输入
    const stopVoiceInput = () => {
      if (voiceInputDialog.value.recognition && voiceInputDialog.value.isRecording) {
        voiceInputDialog.value.recognition.stop()
      }
      voiceInputDialog.value.visible = false
    }
    
    // 取消语音输入
    const cancelVoiceInput = () => {
      if (voiceInputDialog.value.recognition && voiceInputDialog.value.isRecording) {
        voiceInputDialog.value.recognition.stop()
      }
      voiceInputDialog.value.visible = false
      voiceInputDialog.value.isRecording = false
      voiceInputDialog.value.instruction = '点击下方按钮开始语音输入'
    }
    
    // 发送AI问题
    const sendAIQuestion = async () => {
      if (!aiChatDialog.value.input.trim() || aiChatDialog.value.loading) return
      
      const question = aiChatDialog.value.input.trim()
      
      // 添加用户消息
      aiChatDialog.value.messages.push({
        role: 'user',
        content: question,
        timestamp: new Date().toLocaleTimeString()
      })
      
      // 清空输入框
      aiChatDialog.value.input = ''
      
      // 设置加载状态
      aiChatDialog.value.loading = true
      
      // 滚动到底部
      nextTick(() => {
        scrollToBottom()
      })
      
      try {
        // 调用后端API获取回答
        const userId = localStorage.getItem('userId') || 'anonymous'
        const response = await aiChatAPI.askQuestion(question, userId)
        
        // 添加调试日志
        console.log('AI Response:', response)
        
        // 添加AI回答
        let answer = '抱歉，我暂时无法回答您的问题，请稍后重试。'
        // 检查响应是否来自axios（具有data属性）或者直接是响应数据
        const responseData = response.data || response;
        if (responseData) {
          if (responseData.success) {
            // 根据实际的响应结构处理
            if (responseData.answer) {
              // 实际结构: { answer: "...", success: true }
              answer = responseData.answer
            }
          } else if (responseData.answer) {
            // 即使success为false，但有回答内容时也显示
            answer = responseData.answer
          }
        }
        
        // 对回答进行格式化处理，添加特殊样式类
        const formattedAnswer = `<div class="ai-response">${answer}</div>`
        
        aiChatDialog.value.messages.push({
          role: 'assistant',
          content: formattedAnswer,
          timestamp: new Date().toLocaleTimeString()
        })
      } catch (error) {
        console.error('AI问答出错:', error)
        let errorMessage = '抱歉，我暂时无法回答您的问题，请稍后重试。'
        
        // 根据错误类型提供更具体的错误信息
        if (error.code === 'ECONNABORTED' || error.message.includes('timeout')) {
          errorMessage = '请求超时，请稍后重试或尝试简化问题。'
        } else if (error.response && error.response.status >= 500) {
          errorMessage = '服务器暂时无法处理您的请求，请稍后再试。'
        } else if (error.response && error.response.status >= 400) {
          errorMessage = '请求参数有误，请重新尝试。'
        }
        
        // 错误处理
        aiChatDialog.value.messages.push({
          role: 'assistant',
          content: `<div class="ai-response"><h3>⚠️ 抱歉，出现了点问题</h3><p>${errorMessage}</p><p>您可以尝试重新表述问题，或者选择其他功能模块获取帮助。</p></div>`,
          timestamp: new Date().toLocaleTimeString()
        })
      } finally {
        // 取消加载状态
        aiChatDialog.value.loading = false
        // 滚动到底部
        nextTick(() => {
          scrollToBottom()
        })
      }
    }
    
    // 滚动到底部
    const scrollToBottom = () => {
      if (chatMessagesRef.value) {
        chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight
      }
    }
    
    // 监听消息变化，自动滚动到底部
    watch(() => aiChatDialog.value.messages, () => {
      nextTick(() => {
        scrollToBottom()
      })
    })
    
    // 监听搜索文本变化
    const searchTextWatcher = ref(null)
    
    // 初始化动态背景效果
    const initDynamicBackground = () => {
      // 创建星光粒子效果
      const coreToolsSection = document.getElementById('core-tools-section')
      if (coreToolsSection) {
        // 添加鼠标移动事件监听器，创建星光粒子汇聚效果
        coreToolsSection.addEventListener('mousemove', (e) => {
          // 这里可以添加粒子汇聚效果的逻辑
        })
      }
      
      // 创建树苗粒子效果
      const interactiveSection = document.getElementById('interactive-section')
      if (interactiveSection) {
        // 添加交互事件监听器
        interactiveSection.addEventListener('mouseenter', () => {
          // 可以加速树苗粒子生长
        })
      }
      
      // 创建翻书纹理效果
      const knowledgeSection = document.getElementById('knowledge-section')
      if (knowledgeSection) {
        knowledgeSection.addEventListener('mouseenter', () => {
          const paperTexture = document.getElementById('knowledge-paper-texture')
          if (paperTexture) {
            paperTexture.classList.add('flip-animation')
            setTimeout(() => {
              paperTexture.classList.remove('flip-animation')
            }, 3000)
          }
        })
      }
    }
    
    onMounted(() => {
      // 监听搜索文本变化
      searchTextWatcher.value = setInterval(updateSuggestions, 300)
      
      // 初始化动态背景
      initDynamicBackground()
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
      showCameraRipple,
      isSaplingGrowing,
      showFeedbackPanel,
      showSuggestionDialog,
      showProblemDialog,
      isFloatButtonGrowing,
      carbonProgressColor,
      showTreeGrowAnimation,
      // 智能问答相关
      aiChatDialog,
      voiceInputDialog,
      chatMessagesRef,
      handleTabChange,
      performTextSearch,
      selectSuggestion,
      goToImageRecognition,
      goToTextSearch,
      goToTextSearchTab,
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
      showFeedback,
      toggleFeedbackPanel,
      submitSuggestion,
      submitProblem,
      isRecordsIconPulsing,
      // 智能问答相关方法
      openAIChat,
      closeAIChat,
      handleAICommand,
      clearAIChat,
      exportAIChat,
      openFeedbackDialog,
      selectQuickQuestion,
      toggleVoiceInput,
      stopVoiceInput,
      cancelVoiceInput,
      sendAIQuestion
    }
  }
}
</script>

<style scoped>
.home {
  padding: 20px;
  background: 
    linear-gradient(180deg, #E0F7FA 0%, #E8F5E9 100%),
    url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='100' height='100' viewBox='0 0 100 100'%3E%3Cpath d='M0,50 Q25,40 50,50 T100,50' fill='none' stroke='rgba(129, 199, 132, 0.2)' stroke-width='2'/%3E%3C/svg%3E");
  background-blend-mode: soft-light;
  min-height: 100vh;
  position: relative;
  padding-bottom: 80px;
  overflow-x: hidden;
  animation: riverFlow 60s infinite linear;
}

@keyframes riverFlow {
  0% { 
    background-position: 0 0;
  }
  100% { 
    background-position: 100vw 0;
  }
}

/* 装饰性元素 */
.decoration-element {
  position: absolute;
  opacity: 0.05;
  z-index: 0;
  pointer-events: none;
  background-repeat: no-repeat;
  background-size: contain;
}

.decoration-element.leaf {
  width: 80px;
  height: 80px;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%234CAF50' d='M17,8C8,10 5.9,16.17 3.82,21.34L5.71,22L6.66,19.7C7.14,19.87 7.64,20 8,20C19,20 22,3 22,3C21,5 14,5.25 9,6.25C4,7.25 2,11.5 2,13.5C2,15.5 3.75,17.25 3.75,17.25C7,8 17,8 17,8Z'/%3E%3C/svg%3E");
}

.decoration-element.recycle {
  width: 60px;
  height: 60px;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%232196F3' d='M15.5,5.67L13.41,3.59L14.83,2.17L17.66,5L14.83,7.83L13.41,6.41L15.5,4.33C14.5,3.33 13.09,2.92 12,3.21L10.05,1.25L12,0.5C13.5,0 15.5,0.5 16.89,1.89C19.28,4.28 18.64,8.21 15.5,9.67L15.5,5.67M8.5,18.33L10.59,20.41L9.17,21.83L6.34,19L9.17,16.17L10.59,17.59L8.5,19.67C9.5,20.67 10.91,21.08 12,20.79L13.95,22.75L12,23.5C10.5,24 8.5,23.5 7.11,22.11C4.72,19.72 5.36,15.79 8.5,14.33L8.5,18.33M7.5,9.5A1,1 0 0,1 8.5,8.5A1,1 0 0,1 9.5,9.5A1,1 0 0,1 8.5,10.5A1,1 0 0,1 7.5,9.5M15.5,14.5A1,1 0 0,1 16.5,13.5A1,1 0 0,1 17.5,14.5A1,1 0 0,1 16.5,15.5A1,1 0 0,1 15.5,14.5Z'/%3E%3C/svg%3E");
}

/* 动态河流背景 */
.river-flow {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: -1;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='200' height='200' viewBox='0 0 200 200'%3E%3Cpath d='M0,100 Q50,80 100,100 T200,100' fill='none' stroke='rgba(129, 199, 132, 0.1)' stroke-width='3'/%3E%3C/svg%3E");
  background-size: 200px 200px;
  animation: riverFlow 60s infinite linear;
}

/* 星光粒子背景 */
.star-particles {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: -1;
}

.star-particles::before {
  content: "";
  position: absolute;
  top: 20%;
  left: 30%;
  width: 4px;
  height: 4px;
  background: #409EFF;
  border-radius: 50%;
  box-shadow: 0 0 10px #409EFF;
  animation: twinkle 3s infinite;
}

.star-particles::after {
  content: "";
  position: absolute;
  top: 40%;
  left: 70%;
  width: 3px;
  height: 3px;
  background: #67C23A;
  border-radius: 50%;
  box-shadow: 0 0 8px #67C23A;
  animation: twinkle 2s infinite 0.5s;
}

@keyframes twinkle {
  0%, 100% { opacity: 0.3; }
  50% { opacity: 1; }
}

/* 树苗粒子背景 */
.sapling-particles {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: -1;
}

.sapling-particles::before {
  content: "";
  position: absolute;
  bottom: -20px;
  left: 20%;
  width: 15px;
  height: 20px;
  background: #81C784;
  border-radius: 50% 50% 50% 50% / 60% 60% 40% 40%;
  animation: floatUp 15s linear infinite;
}

.sapling-particles::after {
  content: "";
  position: absolute;
  bottom: -20px;
  left: 60%;
  width: 12px;
  height: 16px;
  background: #66BB6A;
  border-radius: 50% 50% 50% 50% / 60% 60% 40% 40%;
  animation: floatUp 18s linear infinite 2s;
}

@keyframes floatUp {
  0% {
    transform: translateY(0) translateX(0);
    opacity: 0;
  }
  10% {
    opacity: 1;
  }
  90% {
    opacity: 1;
  }
  100% {
    transform: translateY(-120vh) translateX(20px);
    opacity: 0;
  }
}

/* 翻书纹理背景 */
.paper-texture {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: -1;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='50' height='50' viewBox='0 0 50 50'%3E%3Cpath d='M0,0 L50,0 L50,50 Z' fill='rgba(255, 255, 255, 0.1)'/%3E%3C/svg%3E");
  background-size: 50px 50px;
  opacity: 0.5;
  transition: all 0.5s ease;
}

.paper-texture.flip-animation {
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='100' height='100' viewBox='0 0 100 100'%3E%3Cpath d='M0,0 L100,0 L100,100 Z' fill='rgba(255, 255, 255, 0.2)'/%3E%3C/svg%3E");
  background-size: 100px 100px;
  opacity: 0.8;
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

.content {
  position: relative;
  z-index: 1;
  margin-top: 32px;
}

.section {
  margin-bottom: 32px;
}

.section-title {
  font-size: 20px;
  font-weight: 300;
  color: #303133;
  margin-bottom: 16px;
  padding-left: 0;
  border-left: none;
  position: relative;
}

.section-title::after {
  content: "";
  position: absolute;
  bottom: -8px;
  left: 0;
  width: 40px;
  height: 2px;
  background: linear-gradient(90deg, #4CAF50, #81C784);
  border-radius: 1px;
}

.category-title {
  font-size: 18px;
  font-weight: 300;
  color: #303133;
  margin-bottom: 16px;
  padding-left: 0;
  border-left: none;
  position: relative;
}

.category-title::after {
  content: "";
  position: absolute;
  bottom: -8px;
  left: 0;
  width: 30px;
  height: 2px;
  background: linear-gradient(90deg, #4CAF50, #81C784);
  border-radius: 1px;
}

/* 模块卡片阴影优化 */
.core-tools-section,
.interactive-section,
.knowledge-section,
.quick-access-section {
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 12px rgba(0, 200, 100, 0.05), 0 8px 24px rgba(0, 200, 100, 0.1);
  transition: all 0.3s ease;
}

.core-tools-section:hover,
.interactive-section:hover,
.knowledge-section:hover,
.quick-access-section:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 200, 100, 0.15);
}

/* 核心工具区背景 */
.core-tools-section {
  background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%);
}

/* 互动参与区背景 */
.interactive-section {
  background: linear-gradient(135deg, #D9F9C5 0%, #FFFFFF 100%);
}

/* 知识与服务区背景 */
.knowledge-section {
  background: linear-gradient(135deg, #E8F5E9 0%, #FFFFFF 100%);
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
  overflow: hidden;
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
  position: relative;
  overflow: hidden;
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

.message.assistant .text {
  background: #fff;
  border-bottom-left-radius: 4px;
  line-height: 1.6;
  position: relative;
  padding: 15px;
}

.message.assistant .text::before {
  content: "";
  position: absolute;
  left: -8px;
  top: 12px;
  width: 0;
  height: 0;
  border-top: 6px solid transparent;
  border-bottom: 6px solid transparent;
  border-right: 8px solid #fff;
}

/* AI回答美化样式 */
.ai-response h2 {
  color: #409EFF;
  font-size: 18px;
  margin: 15px 0 10px 0;
  padding-bottom: 5px;
  border-bottom: 2px solid #E6F7FF;
}

.ai-response h3 {
  color: #67C23A;
  font-size: 16px;
  margin: 12px 0 8px 0;
}

.ai-response h4 {
  color: #E6A23C;
  font-size: 15px;
  margin: 10px 0 6px 0;
}

.ai-response ul, .ai-response ol {
  margin: 10px 0;
  padding-left: 20px;
}

.ai-response li {
  margin-bottom: 5px;
}

.ai-response p {
  margin: 8px 0;
  line-height: 1.6;
}

.ai-response blockquote {
  margin: 10px 0;
  padding: 10px 15px;
  border-left: 4px solid #409EFF;
  background-color: #f5f7fa;
  border-radius: 0 4px 4px 0;
}

.ai-response code {
  background-color: #f5f7fa;
  padding: 2px 5px;
  border-radius: 3px;
  font-family: 'Courier New', monospace;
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

/* 树苗成长动画 */
.tree-grow-animation {
  position: fixed;
  bottom: 20px;
  right: 20px;
  z-index: 9999;
  animation: fadeInOut 3s ease-in-out;
}

.tree-grow-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  background: rgba(255, 255, 255, 0.9);
  padding: 15px;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.sapling-growing {
  width: 40px;
  height: 60px;
  background: #4CAF50;
  border-radius: 50% 50% 50% 50% / 60% 60% 40% 40%;
  margin-bottom: 10px;
  animation: growBig 3s ease-in-out;
}

.tree-grow-text {
  margin: 0;
  color: #2E7D32;
  font-size: 14px;
  font-weight: 500;
  text-align: center;
}

@keyframes fadeInOut {
  0% { opacity: 0; transform: translateY(20px); }
  20% { opacity: 1; transform: translateY(0); }
  80% { opacity: 1; transform: translateY(0); }
  100% { opacity: 0; transform: translateY(20px); }
}

@keyframes growBig {
  0% { transform: scale(0.5); opacity: 0; }
  50% { transform: scale(1.2); opacity: 1; }
  100% { transform: scale(1); opacity: 1; }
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

/* 相机波纹动效 */
.camera-ripple {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  border: 2px solid rgba(64, 158, 255, 0.5);
  border-radius: 50%;
  transform: translate(-50%, -50%);
  animation: ripple 1s linear infinite;
}

@keyframes ripple {
  0% {
    width: 0;
    height: 0;
    opacity: 1;
  }
  100% {
    width: 100px;
    height: 100px;
    opacity: 0;
  }
}

/* 声波动效 */
.sound-wave-animation {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 50%;
}

.sound-wave-animation .wave-bar {
  width: 3px;
  height: 15px;
  background: #4CAF50;
  margin: 0 1px;
  border-radius: 2px;
  animation: wave 1s infinite ease-in-out;
}

.sound-wave-animation .wave-bar:nth-child(2) {
  animation-delay: 0.1s;
  height: 20px;
}

.sound-wave-animation .wave-bar:nth-child(3) {
  animation-delay: 0.2s;
  height: 25px;
}

.sound-wave-animation .wave-bar:nth-child(4) {
  animation-delay: 0.3s;
  height: 20px;
}

.sound-wave-animation .wave-bar:nth-child(5) {
  animation-delay: 0.4s;
  height: 15px;
}

@keyframes wave {
  0%, 100% {
    transform: scaleY(1);
  }
  50% {
    transform: scaleY(1.5);
  }
}

/* 碳足迹小树苗动画 */
.sapling-animation {
  position: absolute;
  bottom: 10px;
  right: 10px;
  width: 20px;
  height: 20px;
  background: #8BC34A;
  border-radius: 50% 50% 50% 50% / 60% 60% 40% 40%;
  opacity: 0.3;
  transition: all 1s ease;
}

.sapling-animation.growing {
  opacity: 1;
  width: 30px;
  height: 40px;
  border-radius: 50% 50% 50% 50% / 70% 70% 30% 30%;
}

/* 卡片翻转动效 */
.knowledge-card {
  perspective: 1000px;
}

.card-content {
  transition: transform 0.6s;
  transform-style: preserve-3d;
  backface-visibility: hidden;
}

.card-content.back {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  transform: rotateY(180deg);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 20px;
  text-align: center;
}

.flip-text {
  font-size: 14px;
  color: #666;
  margin-top: 10px;
}

.knowledge-card:hover .card-content.front {
  transform: rotateY(180deg);
}

.knowledge-card:hover .card-content.back {
  transform: rotateY(0deg);
}

/* 小树苗悬浮按钮 */
.sapling-float-button {
  position: fixed;
  bottom: 100px;
  right: 20px;
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: linear-gradient(135deg, #81C784, #4CAF50);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  cursor: pointer;
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.sapling-float-button:hover {
  transform: scale(1.1);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.2);
}

.sapling-float-button.growing::before {
  content: "";
  position: absolute;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background: rgba(129, 199, 132, 0.3);
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% {
    transform: scale(1);
    opacity: 1;
  }
  100% {
    transform: scale(1.5);
    opacity: 0;
  }
}

.sapling-icon {
  width: 24px;
  height: 24px;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%23FFFFFF' d='M17,8C8,10 5.9,16.17 3.82,21.34L5.71,22L6.66,19.7C7.14,19.87 7.64,20 8,20C19,20 22,3 22,3C21,5 14,5.25 9,6.25C4,7.25 2,11.5 2,13.5C2,15.5 3.75,17.25 3.75,17.25C7,8 17,8 17,8Z'/%3E%3C/svg%3E");
  background-size: contain;
  background-repeat: no-repeat;
}

/* 快速反馈面板 */
.feedback-panel {
  position: fixed;
  bottom: 170px;
  right: 20px;
  width: 250px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
  z-index: 1000;
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from {
    transform: translateY(20px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

.feedback-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  border-bottom: 1px solid #eee;
}

.feedback-header h3 {
  margin: 0;
  font-size: 16px;
  color: #333;
}

.feedback-content {
  padding: 15px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.feedback-content .el-button {
  width: 100%;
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
  background: linear-gradient(135deg, #E8F5E9 0%, #FFFFFF 100%);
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

/* 智能问答对话框样式 */
.ai-chat-dialog {
  border-radius: 12px;
}

.ai-chat-container {
  display: flex;
  flex-direction: column;
  height: 500px;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 15px;
  border-bottom: 1px solid #eee;
  background: #f5f7fa;
  border-radius: 8px 8px 0 0;
}

.ai-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.ai-details h4 {
  margin: 0;
  font-size: 16px;
  color: #303133;
  font-weight: bold;
}

.ai-details p {
  margin: 0;
  font-size: 12px;
  color: #67C23A;
  font-weight: 500;
}

.more-actions {
  font-size: 20px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 15px;
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.message {
  display: flex;
  gap: 10px;
  max-width: 80%;
}

.message.user {
  align-self: flex-end;
}

.message.assistant {
  align-self: flex-start;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #409EFF;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.message.assistant .avatar {
  background: linear-gradient(135deg, #67C23A 0%, #409EFF 100%);
}

.content {
  display: flex;
  flex-direction: column;
}

.text {
  padding: 10px 15px;
  border-radius: 18px;
  background: #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  word-wrap: break-word;
  white-space: pre-wrap;
}

.message.user .text {
  background: #409EFF;
  color: white;
  border-bottom-right-radius: 4px;
}

.message.assistant .text {
  background: #fff;
  border-bottom-left-radius: 4px;
}

/* AI回复内容样式优化 */
.ai-response {
  line-height: 1.6;
}

.ai-response h3 {
  margin: 10px 0 5px 0;
  color: #303133;
  font-size: 16px;
  font-weight: bold;
}

.ai-response p {
  margin: 5px 0;
  color: #606266;
}

.ai-response ul, 
.ai-response ol {
  padding-left: 20px;
  margin: 8px 0;
}

.ai-response li {
  margin: 3px 0;
  color: #606266;
}

.ai-response strong {
  color: #303133;
}

.timestamp {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}

.typing-indicator {
  display: flex;
  align-items: center;
  padding: 10px;
}

.typing-indicator span {
  height: 8px;
  width: 8px;
  background: #909399;
  border-radius: 50%;
  margin: 0 2px;
  display: inline-block;
  animation: typing 1.4s infinite ease-in-out;
}

.typing-indicator span:nth-child(1) {
  animation-delay: 0s;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
  }
  30% {
    transform: translateY(-5px);
  }
}

.chat-input-container {
  margin-top: auto;
}

.quick-questions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 10px;
  max-height: 60px;
  overflow-y: auto;
}

.quick-question-tag {
  cursor: pointer;
  background-color: #ecf5ff;
  border-color: #b3d8ff;
  color: #409EFF;
}

.quick-question-tag:hover {
  opacity: 0.8;
  background-color: #409EFF;
  color: white;
}

.chat-input {
  display: flex;
  gap: 10px;
}

/* 语音输入对话框样式 */
.voice-input-dialog {
  border-radius: 12px;
}

.voice-input-content {
  text-align: center;
  padding: 20px;
}

.voice-visualizer {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100px;
  gap: 5px;
  margin-bottom: 20px;
}

.voice-visualizer .bar {
  width: 8px;
  height: 30px;
  background: #409EFF;
  border-radius: 4px;
  transition: height 0.2s ease;
}

.voice-visualizer.recording .bar {
  animation: voiceAnimation 0.8s infinite ease-in-out;
}

.voice-visualizer.recording .bar:nth-child(1) { animation-delay: 0s; }
.voice-visualizer.recording .bar:nth-child(2) { animation-delay: 0.1s; }
.voice-visualizer.recording .bar:nth-child(3) { animation-delay: 0.2s; }
.voice-visualizer.recording .bar:nth-child(4) { animation-delay: 0.3s; }
.voice-visualizer.recording .bar:nth-child(5) { animation-delay: 0.4s; }

@keyframes voiceAnimation {
  0%, 100% { height: 30px; }
  50% { height: 60px; }
}

.voice-instruction {
  font-size: 16px;
  margin: 15px 0;
  color: #303133;
}

.voice-tips {
  background: #e8f5e9;
  padding: 10px;
  border-radius: 8px;
  margin-top: 15px;
}

.voice-tips p {
  margin: 0;
  font-size: 14px;
  color: #67C23A;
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
  
  /* 移动端隐藏装饰元素 */
  .decoration-element {
    display: none;
  }
  
  /* 移动端模块间距调整 */
  .content {
    margin-top: 20px;
  }
  
  .section {
    margin-bottom: 24px;
  }
  
  .core-tools-section,
  .interactive-section,
  .knowledge-section,
  .quick-access-section {
    padding: 16px;
  }
  
  .message {
    max-width: 90%;
  }
  
  .ai-chat-container {
    height: 400px;
  }
  
  .quick-questions {
    max-height: 50px;
  }
}

/* 识别记录图标脉冲动画 */
.pulse-animation {
  animation: pulse 1s ease-in-out;
}

@keyframes pulse {
  0% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.2);
  }
  100% {
    transform: scale(1);
  }
}
</style>