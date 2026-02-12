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
    
    <!-- ========== 第一层：顶部导航层 ========== -->
    <header class="layer layer-header">
      <div class="top-bar">
        <div class="logo">
          <h1>智能垃圾分类助手</h1>
        </div>
        <div class="quick-actions">
          <el-tooltip content="图像识别" placement="bottom">
            <el-button type="primary" @click="goToImageRecognition" circle>
              <el-icon :size="20"><Picture /></el-icon>
            </el-button>
          </el-tooltip>
          <el-tooltip content="绿色生活中心" placement="bottom">
            <el-button type="success" @click="goToGreenLifeCenter" circle>
              <el-icon :size="20"><DataAnalysis /></el-icon>
            </el-button>
          </el-tooltip>
          <el-tooltip content="再生工坊" placement="bottom">
            <el-button type="success" @click="goToUpcycle" circle>
              <el-icon :size="20"><ShoppingBag /></el-icon>
            </el-button>
          </el-tooltip>
        </div>
      </div>
    </header>

    <!-- ========== 第二层：主内容层 ========== -->
    <main class="layer layer-main">
      <!-- 信息公告区 -->
      <section class="info-announcement-zone">
        <!-- 我的社区信息卡片 -->
        <div class="community-section-soft" v-if="isLoggedIn">
          <div class="section-header-soft">
            <span class="section-icon">
              <el-icon><OfficeBuilding /></el-icon>
            </span>
            <h2 class="section-title-soft">我的社区</h2>
          </div>
          <div class="community-card-soft">
            <!-- 已加入社区 -->
            <div v-if="communityStatus.hasCommunity" class="community-info-soft joined">
              <div class="community-status-icon success">
                <el-icon :size="28"><OfficeBuilding /></el-icon>
              </div>
              <div class="community-details-soft">
                <h3>{{ communityInfo.communityName || '我的社区' }}</h3>
                <span class="status-badge success">
                  <el-icon><Check /></el-icon>
                  已加入
                </span>
              </div>
              <el-button type="danger" plain size="small" class="leave-btn" @click="leaveCommunity">
                <el-icon><Close /></el-icon>
                退出
              </el-button>
            </div>
            
            <!-- 待审核状态 -->
            <div v-else-if="communityStatus.status === 0" class="community-info-soft pending">
              <div class="community-status-icon warning">
                <el-icon :size="28"><Timer /></el-icon>
              </div>
              <div class="community-details-soft">
                <h3>申请审核中</h3>
                <span class="status-badge warning">
                  <el-icon><Timer /></el-icon>
                  待审核
                </span>
              </div>
              <p class="community-tip-soft">您的加入申请正在审核中，请耐心等待</p>
            </div>
            
            <!-- 已拒绝状态 -->
            <div v-else-if="communityStatus.status === 2" class="community-info-soft rejected">
              <div class="community-status-icon danger">
                <el-icon :size="28"><Close /></el-icon>
              </div>
              <div class="community-details-soft">
                <h3>申请被拒绝</h3>
                <span class="status-badge danger">已拒绝</span>
              </div>
              <p class="community-tip-soft" v-if="communityStatus.auditRemark">原因：{{ communityStatus.auditRemark }}</p>
              <el-button type="primary" size="small" class="reapply-btn" @click="showApplyDialog = true">
                <el-icon><Plus /></el-icon>
                重新申请
              </el-button>
            </div>
            
            <!-- 未加入社区 -->
            <div v-else class="community-info-soft empty">
              <div class="community-status-icon info">
                <el-icon :size="28"><OfficeBuilding /></el-icon>
              </div>
              <div class="community-details-soft">
                <h3>未加入社区</h3>
                <span class="status-badge info">未加入</span>
              </div>
              <p class="community-tip-soft">加入社区后可参与社区活动、查看社区公告</p>
              <el-button type="primary" size="small" class="apply-btn" @click="showApplyDialog = true">
                <el-icon><Plus /></el-icon>
                申请加入
              </el-button>
            </div>
          </div>
        </div>

        <!-- 社区公告卡片 -->
        <div class="announcement-section-soft" v-if="latestAnnouncements.length > 0">
          <div class="section-header-soft">
            <span class="section-icon announcement-icon">
              <el-icon><Document /></el-icon>
            </span>
            <h2 class="section-title-soft">社区公告</h2>
          </div>
          <div class="announcement-carousel-soft">
            <el-carousel height="44px" direction="vertical" indicator-position="none" :interval="4000">
              <el-carousel-item v-for="item in latestAnnouncements" :key="item.id">
                <div class="announcement-item-soft" @click="showAnnouncementDetail(item)">
                  <span class="top-tag" v-if="item.isTop">置顶</span>
                  <span class="announcement-title-soft">{{ item.title }}</span>
                  <span class="announcement-time-soft">{{ formatDateTime(item.publishTime) }}</span>
                </div>
              </el-carousel-item>
            </el-carousel>
          </div>
        </div>
      </section>

      <!-- 核心功能区 -->
      <section class="core-function-zone">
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
          </el-tabs>
        </div>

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
            <div class="quick-access-item" @click="goToCarbonFootprint">
              <div class="icon">
                <el-icon :size="24" color="#909399"><DataAnalysis /></el-icon>
              </div>
              <span>碳足迹</span>
            </div>
            <div class="quick-access-item" @click="goToGreenLifeCenter">
              <div class="icon">
                <el-icon :size="24" color="#67C23A"><DataAnalysis /></el-icon>
              </div>
              <span>绿色生活中心</span>
            </div>
            <div class="quick-access-item" @click="goToUpcycle">
              <div class="icon">
                <el-icon :size="24" color="#67C23A"><ShoppingBag /></el-icon>
              </div>
              <span>再生工坊</span>
            </div>
            <div class="quick-access-item" @click="goToCommunity" v-if="isCommunityAdmin">
              <div class="icon">
                <el-icon :size="24" color="#409EFF"><User /></el-icon>
              </div>
              <span>社区</span>
            </div>
          </div>
        </div>
      </section>

      <!-- 扩展服务区 -->
      <section class="extended-service-zone">
        <!-- 互动参与区 -->
        <div class="section interactive-section" id="interactive-section">
          <h2 class="section-title">互动参与</h2>
          <el-row :gutter="20">
            <el-col :xs="24" :sm="12" :md="6">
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
            
            <el-col :xs="24" :sm="12" :md="6">
              <el-card class="feature-card interactive-card" @click="goToBlindBox">
                <div class="card-content">
                  <div class="icon">
                    <el-icon :size="40" color="#E6A23C"><Present /></el-icon>
                  </div>
                  <h3>智能盲盒</h3>
                  <p>每日答题赢积分</p>
                </div>
              </el-card>
            </el-col>

            <el-col :xs="24" :sm="12" :md="6">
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
            
            <el-col :xs="24" :sm="12" :md="6">
              <el-card class="feature-card interactive-card" @click="goToActivities">
                <div class="card-content">
                  <div class="icon">
                    <el-icon :size="40" color="#409EFF"><Flag /></el-icon>
                  </div>
                  <h3>社区活动</h3>
                  <p>参与活动共建家园</p>
                  <p class="reward-text" v-if="latestActivity" style="font-size: 12px; color: #E6A23C">
                    最新: {{ latestActivity.title }}
                  </p>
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
                <el-col :xs="24" :sm="12" :md="4">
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
                
                <el-col :xs="24" :sm="12" :md="4">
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
                <el-col :xs="24" :sm="12" :md="4">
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
                <el-col :xs="24" :sm="12" :md="6">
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
                
                
              </el-row>
            </div>
            
            <!-- 商城与权益 -->
            <div class="knowledge-category">
              <h3 class="category-title">商城与权益</h3>
              <el-row :gutter="20">
                <el-col :xs="24" :sm="12" :md="4">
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
                
                <el-col :xs="24" :sm="12" :md="4">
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
                
                
              </el-row>
            </div>
            
            <!-- 其他功能 -->
            <div class="knowledge-category">
              <h3 class="category-title">其他功能</h3>
              <el-row :gutter="20">
                <el-col :xs="24" :sm="12" :md="4">
                  <el-card class="feature-card knowledge-card" @click="goToGreenLifeCenter">
                    <div class="card-content">
                      <div class="icon">
                        <el-icon :size="40" color="#67C23A"><DataAnalysis /></el-icon>
                      </div>
                      <h3>绿色生活中心</h3>
                      <p>数据驱动绿色生活</p>
                    </div>
                  </el-card>
                </el-col>
                <el-col :xs="24" :sm="12" :md="4">
                  <el-card class="feature-card knowledge-card" @click="goToUpcycle">
                    <div class="card-content">
                      <div class="icon">
                        <el-icon :size="40" color="#67C23A"><ShoppingBag /></el-icon>
                      </div>
                      <h3>再生工坊</h3>
                      <p>把垃圾变好物</p>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>
          </div>
        </div>
      </section>
    </main>

    <!-- ========== 第三层：底部操作层 ========== -->
    <footer class="layer layer-footer">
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
    </footer>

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

    <!-- 申请加入社区弹窗 -->
    <el-dialog v-model="showApplyDialog" title="申请加入社区" width="500px" destroy-on-close>
      <div class="apply-community-dialog">
        <p class="apply-tip">请选择您要加入的社区：</p>
        <el-select v-model="selectedCommunity" placeholder="请选择社区" style="width: 100%" filterable>
          <el-option
            v-for="community in allCommunities"
            :key="community.id"
            :label="community.communityName"
            :value="community.id"
          >
            <div class="community-option">
              <span class="community-name">{{ community.communityName }}</span>
              <span class="community-address">{{ community.address }}</span>
            </div>
          </el-option>
        </el-select>
        <div class="apply-notice">
          <el-alert
            title="提示"
            description="申请提交后需要社区管理员审核，审核通过后即可加入该社区。"
            type="info"
            :closable="false"
            show-icon
          />
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showApplyDialog = false">取消</el-button>
          <el-button type="primary" @click="applyJoinCommunity" :loading="applying" :disabled="!selectedCommunity">
            提交申请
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
  Picture, Document, Position, DataAnalysis, Tickets, Help, MagicStick,
  Location, User, Coin, Search, Refresh, ShoppingBag, Setting,
  SwitchButton, Check, Camera, Close, List, ChatDotRound, Avatar,
  More, Loading, ArrowRight, Flag, Present, Basketball, OfficeBuilding, Timer, Plus
} from '@element-plus/icons-vue'

// 导入AI聊天API
import { aiChatAPI, communityAdminAPI, userAPI, superAdminAPI, communityAPI } from '@/api/garbage'

export default {
  name: 'Home',
  components: {
    Picture, Document, Position, DataAnalysis, Tickets, Help, MagicStick,
    Location, User, Coin, Search, Refresh, ShoppingBag, Setting,
    SwitchButton, Check, Camera, Close, List, ChatDotRound, Avatar,
    More, Loading, ArrowRight, Flag, Present, Basketball, OfficeBuilding, Timer, Plus
  },
  setup() {
    const router = useRouter()
    const activeTab = ref('image')
    const isCommunityAdmin = ref(localStorage.getItem('role') === 'COMMUNITY_ADMIN')
    const isLoggedIn = ref(!!localStorage.getItem('isLoggedIn'))

    // 公告和活动
    const latestAnnouncements = ref([])
    const latestActivity = ref(null)
    const announcementDialogVisible = ref(false)
    const currentAnnouncement = ref({})

    // 社区相关
    const communityStatus = ref({
      hasCommunity: false,
      status: null,
      statusText: '未加入社区',
      auditRemark: ''
    })
    const communityInfo = ref({})
    const showApplyDialog = ref(false)
    const selectedCommunity = ref(null)
    const allCommunities = ref([])
    const applying = ref(false)

    // 加载用户社区状态
    const loadCommunityStatus = async () => {
      if (!isLoggedIn.value) return
      try {
        const res = await userAPI.getCommunityStatus()
        if (res.data.success) {
          communityStatus.value = res.data
          // 如果已加入社区，加载社区信息
          if (res.data.hasCommunity && res.data.communityId) {
            const communityRes = await communityAdminAPI.getCommunityById(res.data.communityId)
            if (communityRes.data) {
              communityInfo.value = communityRes.data
            }
          }
        }
      } catch (error) {
        console.error('加载社区状态失败', error)
      }
    }

    // 加载所有社区列表
    const loadAllCommunities = async () => {
      try {
        const res = await communityAPI.getAllCommunities()
        allCommunities.value = res.data || []
      } catch (error) {
        console.error('加载社区列表失败', error)
      }
    }

    // 申请加入社区
    const applyJoinCommunity = async () => {
      if (!selectedCommunity.value) return
      applying.value = true
      try {
        const res = await userAPI.applyJoinCommunity(selectedCommunity.value)
        if (res.data.success) {
          ElMessage.success('申请已提交，请等待审核')
          showApplyDialog.value = false
          selectedCommunity.value = null
          await loadCommunityStatus()
        } else {
          ElMessage.error(res.data.message)
        }
      } catch (error) {
        ElMessage.error(error.response?.data?.message || '申请失败')
      } finally {
        applying.value = false
      }
    }

    // 退出社区
    const leaveCommunity = async () => {
      try {
        await ElMessageBox.confirm('确定要退出当前社区吗？', '退出确认', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        const res = await userAPI.leaveCommunity()
        if (res.data.success) {
          ElMessage.success('已退出社区')
          localStorage.removeItem('communityId')
          await loadCommunityStatus()
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error.response?.data?.message || '退出失败')
        }
      }
    }

    // 加载公告
    const loadAnnouncements = async () => {
      try {
        const communityId = localStorage.getItem('communityId')
        if (communityId) {
          const res = await communityAdminAPI.getAnnouncements(communityId, 0, 5)
          latestAnnouncements.value = res.data.content || []
        }
      } catch (error) {
        console.error('加载公告失败', error)
      }
    }
    
    // 加载最新活动
    const loadLatestActivity = async () => {
      try {
        const communityId = localStorage.getItem('communityId')
        if (communityId) {
          const res = await communityAdminAPI.getActivities(communityId, 0, 1)
          if (res.data.content && res.data.content.length > 0) {
            latestActivity.value = res.data.content[0]
          }
        }
      } catch (error) {
        console.error('加载活动失败', error)
      }
    }
    
    // 显示公告详情
    const showAnnouncementDetail = (item) => {
      currentAnnouncement.value = item
      announcementDialogVisible.value = true
    }
    
    const goToActivities = () => router.push('/community')
    
    // 移除这里重复定义的 goToBlindBox
    // const goToBlindBox = () => router.push('/blindbox')
    
    onMounted(() => {
      loadAnnouncements()
      loadLatestActivity()
      loadCommunityStatus()
      loadAllCommunities()
      // ... 其他初始化逻辑
    })
    
    const activeKnowledgePanels = ref(['science']) // 默认展开科普与问答面板
    const feedbackDialog = ref({
      visible: false,
      message: '',
      showTree: false,
      showCarbonInfo: false,
      carbonReduction: 0,
      treeCount: 0
    })
    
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
    
    const chatMessagesRef = ref(null)

    // 碳足迹进度条颜色
    const carbonProgressColor = ref([
      { color: '#A3E4B8', percentage: 50 },
      { color: '#38B09D', percentage: 100 }
    ])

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
    const goToGreenLifeCenter = () => { router.push('/green-life-center'); showFeedback('绿色生活中心已打开', false) }
    const goToUpcycle = () => { router.push('/upcycle'); showFeedback('再生工坊已打开', false) }
    
    
    
    const goToVirtualWallet = () => {
      router.push('/virtual-wallet')
      // 模拟操作反馈
      showFeedback('您为地球减少 0.5kg 碳排！', true, 0.5, 10)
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
    
    // 辅助方法
    const formatDateTime = (dt) => {
      if (!dt) return ''
      return new Date(dt).toLocaleString()
    }
    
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
      // 初始化动态背景
      initDynamicBackground()
    })
    
    return {
      activeTab,
      isCommunityAdmin,
      activeKnowledgePanels,
      feedbackDialog,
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
      chatMessagesRef,
      handleTabChange,
      goToImageRecognition,
      goToGarbageThrow,
      goToCarbonFootprint,
      goToRecords,
      goToBlindBox,
      goToScience,
      goToRegional,
      goToCommunity,
      goToLoyaltyProgram,
      goToGreenLifeCenter,
      goToUpcycle,
      goToVirtualWallet,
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
      sendAIQuestion,
      
      // 新增
      latestAnnouncements,
      latestActivity,
      announcementDialogVisible,
      currentAnnouncement,
      showAnnouncementDetail,
      goToActivities,
      formatDateTime,

      // 社区相关
      isLoggedIn,
      communityStatus,
      communityInfo,
      showApplyDialog,
      selectedCommunity,
      allCommunities,
      applying,
      applyJoinCommunity,
      leaveCommunity
    }
  }
}
</script>

<style scoped>
/* ==================== 三层布局基础样式 ==================== */
.layer {
  position: relative;
  width: 100%;
}

.layer-header {
  z-index: 100;
  margin-bottom: 20px;
}

.layer-main {
  z-index: 1;
  min-height: calc(100vh - 200px);
  padding-bottom: 100px;
}

.layer-footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 100;
}

/* ==================== 信息公告区样式 ==================== */
.info-announcement-zone {
  display: flex;
  gap: 20px;
  margin-bottom: 25px;
  flex-wrap: wrap;
}

/* 柔和的社区信息卡片样式 */
.community-section-soft {
  flex: 1;
  min-width: 280px;
  background: linear-gradient(135deg, rgba(232, 245, 233, 0.95) 0%, rgba(255, 255, 255, 0.98) 100%);
  border-radius: 20px;
  padding: 20px;
  box-shadow: 0 4px 20px rgba(76, 175, 80, 0.08), 0 2px 8px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(129, 199, 132, 0.2);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.community-section-soft:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 30px rgba(76, 175, 80, 0.12), 0 4px 12px rgba(0, 0, 0, 0.06);
}

.section-header-soft {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid rgba(129, 199, 132, 0.15);
}

.section-icon {
  width: 36px;
  height: 36px;
  border-radius: 12px;
  background: linear-gradient(135deg, #81C784 0%, #4CAF50 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 18px;
  box-shadow: 0 3px 10px rgba(76, 175, 80, 0.25);
}

.section-icon.announcement-icon {
  background: linear-gradient(135deg, #64B5F6 0%, #2196F3 100%);
  box-shadow: 0 3px 10px rgba(33, 150, 243, 0.25);
}

.section-title-soft {
  font-size: 18px;
  font-weight: 600;
  color: #2e7d32;
  margin: 0;
}

.community-card-soft {
  background: rgba(255, 255, 255, 0.7);
  border-radius: 16px;
  padding: 16px;
  transition: all 0.3s ease;
}

.community-info-soft {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.community-info-soft.joined {
  flex-direction: row;
  align-items: center;
  justify-content: space-between;
}

.community-info-soft.joined .community-details-soft {
  flex: 1;
}

.community-status-icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.community-status-icon.success {
  background: linear-gradient(135deg, rgba(129, 199, 132, 0.2) 0%, rgba(76, 175, 80, 0.15) 100%);
  color: #4CAF50;
}

.community-status-icon.warning {
  background: linear-gradient(135deg, rgba(255, 183, 77, 0.2) 0%, rgba(255, 152, 0, 0.15) 100%);
  color: #FF9800;
}

.community-status-icon.danger {
  background: linear-gradient(135deg, rgba(239, 154, 154, 0.2) 0%, rgba(244, 67, 54, 0.15) 100%);
  color: #F44336;
}

.community-status-icon.info {
  background: linear-gradient(135deg, rgba(176, 190, 197, 0.2) 0%, rgba(158, 158, 158, 0.15) 100%);
  color: #9E9E9E;
}

.community-details-soft h3 {
  margin: 0 0 6px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.status-badge.success {
  background: rgba(76, 175, 80, 0.12);
  color: #388E3C;
}

.status-badge.warning {
  background: rgba(255, 152, 0, 0.12);
  color: #F57C00;
}

.status-badge.danger {
  background: rgba(244, 67, 54, 0.12);
  color: #D32F2F;
}

.status-badge.info {
  background: rgba(158, 158, 158, 0.12);
  color: #616161;
}

.community-tip-soft {
  margin: 8px 0 0 0;
  color: #78909c;
  font-size: 13px;
  line-height: 1.5;
}

.leave-btn,
.reapply-btn,
.apply-btn {
  margin-top: 8px;
  border-radius: 10px;
  transition: all 0.3s ease;
}

.leave-btn:hover,
.reapply-btn:hover,
.apply-btn:hover {
  transform: translateY(-2px);
}

/* 柔和的公告卡片样式 */
.announcement-section-soft {
  flex: 1;
  min-width: 280px;
  background: linear-gradient(135deg, rgba(227, 242, 253, 0.95) 0%, rgba(255, 255, 255, 0.98) 100%);
  border-radius: 20px;
  padding: 20px;
  box-shadow: 0 4px 20px rgba(33, 150, 243, 0.08), 0 2px 8px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(100, 181, 246, 0.2);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.announcement-section-soft:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 30px rgba(33, 150, 243, 0.12), 0 4px 12px rgba(0, 0, 0, 0.06);
}

.announcement-section-soft .section-title-soft {
  color: #1565C0;
}

.announcement-carousel-soft {
  background: rgba(255, 255, 255, 0.6);
  border-radius: 14px;
  overflow: hidden;
}

.announcement-item-soft {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  height: 100%;
  cursor: pointer;
  transition: all 0.3s ease;
  gap: 10px;
}

.announcement-item-soft:hover {
  background: rgba(33, 150, 243, 0.05);
}

.top-tag {
  background: linear-gradient(135deg, #FF8A80 0%, #FF5252 100%);
  color: white;
  padding: 2px 8px;
  border-radius: 8px;
  font-size: 11px;
  font-weight: 600;
  flex-shrink: 0;
}

.announcement-title-soft {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: #37474f;
  font-size: 14px;
}

.announcement-time-soft {
  color: #90a4ae;
  font-size: 12px;
  flex-shrink: 0;
}

/* ==================== 核心功能区样式 ==================== */
.core-function-zone {
  margin-bottom: 25px;
  animation: fadeInUp 0.5s ease-out;
}

/* ==================== 扩展服务区样式 ==================== */
.extended-service-zone {
  margin-bottom: 25px;
  animation: fadeInUp 0.6s ease-out;
}

/* ==================== 过渡动画效果 ==================== */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes slideInLeft {
  from {
    opacity: 0;
    transform: translateX(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes slideInRight {
  from {
    opacity: 0;
    transform: translateX(20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

/* 信息公告区动画 */
.info-announcement-zone {
  animation: fadeInUp 0.4s ease-out;
}

.community-section-soft {
  animation: slideInLeft 0.5s ease-out;
}

.announcement-section-soft {
  animation: slideInRight 0.5s ease-out;
}

/* 顶部栏动画 */
.layer-header {
  animation: fadeIn 0.3s ease-out;
}

/* 底部栏动画 */
.layer-footer {
  animation: fadeIn 0.3s ease-out;
}

/* 社区信息样式（旧版兼容） */
.community-section {
  margin-bottom: 20px;
}

.community-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.community-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.community-header {
  display: flex;
  align-items: center;
  gap: 15px;
}

.community-details h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  color: #303133;
}

.community-tip {
  margin: 10px 0 0 0;
  color: #909399;
  font-size: 14px;
}

.community-actions {
  display: flex;
  gap: 10px;
}

/* 申请社区弹窗样式 */
.apply-community-dialog {
  padding: 10px 0;
}

.apply-tip {
  margin-bottom: 15px;
  color: #606266;
}

.community-option {
  display: flex;
  flex-direction: column;
  padding: 5px 0;
}

.community-name {
  font-weight: 500;
  color: #303133;
}

.community-address {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.apply-notice {
  margin-top: 20px;
}

/* 公告栏样式 */
.announcement-section {
  margin-bottom: 20px;
}

.announcement-item {
  display: flex;
  align-items: center;
  padding: 0 15px;
  height: 100%;
  cursor: pointer;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}

.announcement-title {
  margin-left: 10px;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: #303133;
}

.announcement-time {
  color: #909399;
  font-size: 12px;
  margin-left: 10px;
}

.home {
  padding: 20px;
  background: 
    linear-gradient(180deg, #E0F7FA 0%, #E8F5E9 100%);
  min-height: 100vh;
  position: relative;
  padding-bottom: 80px;
  overflow-x: hidden;
}

/* 优化布局结构 */
.section {
  margin-bottom: 25px;
}

.section-title {
  font-size: 22px;
  font-weight: 600;
  color: #2c5234;
  margin-bottom: 20px;
  position: relative;
  padding-left: 15px;
}

.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 5px;
  height: 22px;
  background: linear-gradient(to bottom, #4CAF50, #81C784);
  border-radius: 2px;
}

/* 装饰性元素 */
.decoration-element {
  position: absolute;
  opacity: 0.03;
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
  margin-top: 20px;
}

.section {
  margin-bottom: 30px;
}

.section-title {
  font-size: 20px;
  font-weight: 500;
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
  height: 3px;
  background: linear-gradient(90deg, #4CAF50, #81C784);
  border-radius: 2px;
}

/* 核心工具区样式 */
.core-tools-section {
  background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%);
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 12px rgba(0, 200, 100, 0.05), 0 8px 24px rgba(0, 200, 100, 0.1);
  border: 1px solid #bbdefb;
}

.core-tools-container {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}

.tool-card {
  flex: 1;
  min-width: 280px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.tool-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.tool-content {
  display: flex;
  align-items: center;
  padding: 20px;
}

.tool-content .icon {
  margin-right: 20px;
}

.tool-info h3 {
  margin: 0 0 8px 0;
  color: #303133;
  font-size: 20px;
}

.tool-info p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.camera-button {
  margin-left: auto;
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: #409EFF;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
}

.camera-button:hover {
  transform: scale(1.1);
}

/* 文本搜索增强样式 */
.enhanced-search-box {
  padding: 0 20px 20px 20px;
}

/* 互动参与区样式 */
.interactive-section {
  background: linear-gradient(135deg, #D9F9C5 0%, #FFFFFF 100%);
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 12px rgba(0, 200, 100, 0.05), 0 8px 24px rgba(0, 200, 100, 0.1);
  border: 1px solid #c8e6c9;
}

.interactive-card {
  transition: all 0.3s ease;
  height: 100%;
}

.interactive-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);
}

.card-content {
  text-align: center;
  padding: 20px 15px;
}

.card-content .icon {
  margin-bottom: 15px;
}

.card-content h3 {
  margin: 0 0 8px 0;
  color: #2c5234;
  font-size: 18px;
  font-weight: 600;
}

.card-content p {
  margin: 0;
  color: #606266;
  font-size: 14px;
}

/* 环保足迹卡片 */
.records-card .empty-state {
  text-align: center;
  padding: 20px;
}

.records-card .empty-illustration {
  margin-bottom: 15px;
}

.records-card .empty-text {
  margin: 10px 0 20px 0;
  font-size: 16px;
  color: #909399;
}

/* 知识与服务区样式 */
.knowledge-section {
  background: linear-gradient(135deg, #E8F5E9 0%, #FFFFFF 100%);
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 12px rgba(0, 200, 100, 0.05), 0 8px 24px rgba(0, 200, 100, 0.1);
  border: 1px solid #c8e6c9;
}

.collapse-title {
  font-size: 18px;
  font-weight: 500;
  color: #303133;
}

.knowledge-content {
  padding: 15px 0;
}

.knowledge-card {
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  cursor: pointer;
  margin-bottom: 15px;
}

.knowledge-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);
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

/* 底部栏 */
.footer-bar {
  display: flex;
  justify-content: space-between;
  padding: 15px 20px;
  background: white;
  box-shadow: 0 -2px 12px 0 rgba(0, 0, 0, 0.1);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .home {
    padding: 10px;
  }
  
  /* 信息公告区响应式 */
  .info-announcement-zone {
    flex-direction: column;
  }
  
  .community-section-soft,
  .announcement-section-soft {
    min-width: 100%;
  }
  
  .core-tools-container {
    flex-direction: column;
  }
  
  .tool-card {
    min-width: 100%;
  }
  
  .interactive-flow {
    flex-direction: column;
  }
  
  .flow-arrow {
    transform: rotate(90deg);
  }
  
  .top-bar {
    padding: 10px;
  }
  
  .logo h1 {
    font-size: 18px;
  }
  
  .section-title {
    font-size: 20px;
  }
  
  .section-title-soft {
    font-size: 16px;
  }
  
  .tool-content {
    flex-direction: column;
    text-align: center;
  }
  
  .tool-content .icon {
    margin-right: 0;
    margin-bottom: 15px;
  }
  
  .camera-button {
    margin-left: 0;
    margin-top: 15px;
  }
  
  .enhanced-search-box {
    padding: 15px 0 0 0;
  }
  
  /* 调整移动端网格布局 */
  .quick-access-grid {
    grid-template-columns: repeat(4, 1fr);
  }
  
  .el-col {
    margin-bottom: 15px;
  }
  
  /* 底部栏响应式 */
  .layer-footer {
    position: fixed;
  }
  
  .footer-bar {
    padding: 12px 10px;
  }
  
  .footer-bar .el-button {
    font-size: 12px;
    padding: 8px 12px;
  }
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
  padding: 20px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.quick-access-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.quick-access-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  padding: 15px 10px;
  border-radius: 12px;
  transition: all 0.3s ease;
  background: #f8f9fa;
}

.quick-access-item:hover {
  background-color: #e8f5e9;
  transform: translateY(-3px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.quick-access-item:active {
  transform: scale(0.95);
}

.quick-access-item .icon {
  margin-bottom: 10px;
}

.quick-access-item span {
  font-size: 14px;
  color: #2c5234;
  text-align: center;
  font-weight: 500;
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
  transition: all 0.3s ease;
}

.category-science:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 12px rgba(64, 158, 255, 0.2);
}

.category-regional {
  background: linear-gradient(135deg, #ffebee 0%, #ffcdd2 100%);
  border-left: 4px solid #F56C6C;
  transition: all 0.3s ease;
}

.category-regional:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 12px rgba(245, 108, 108, 0.2);
}

.category-alternative {
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
  border-left: 4px solid #67C23A;
  transition: all 0.3s ease;
}

.category-alternative:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 12px rgba(103, 194, 58, 0.2);
}

.category-shop {
  background: linear-gradient(135deg, #fafafa 0%, #eeeeee 100%);
  border-left: 4px solid #909399;
  transition: all 0.3s ease;
}

.category-shop:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 12px rgba(144, 147, 153, 0.2);
}

.category-loyalty {
  background: linear-gradient(135deg, #fef9e7 0%, #fdf5e6 100%);
  border-left: 4px solid #E6A23C;
  transition: all 0.3s ease;
}

.category-loyalty:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 12px rgba(230, 162, 60, 0.2);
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
