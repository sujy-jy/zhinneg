<template>
  <div class="science-page">
    <!-- 顶部 Hero 区域 -->
    <section class="science-hero">
      <div class="hero-bg-decoration">
        <div class="floating-leaf leaf-1"></div>
        <div class="floating-leaf leaf-2"></div>
        <div class="floating-leaf leaf-3"></div>
        <div class="eco-circle circle-1"></div>
        <div class="eco-circle circle-2"></div>
      </div>
      <div class="hero-content">
        <el-page-header @back="goBack" class="hero-back">
          <template #content>
            <span class="hero-title">科普知识</span>
          </template>
        </el-page-header>
        <h1 class="hero-main-title">懂分类 · 会分类 · 愿分类</h1>
        <p class="hero-subtitle">认知 · 实操 · 互动，全面提升垃圾分类能力</p>
        
        <!-- 搜索工具栏 -->
        <div class="search-toolbar">
          <div class="search-input-wrapper">
            <el-icon class="search-icon"><Search /></el-icon>
            <el-input 
              v-model="keyword" 
              placeholder="搜索科普文章、知识点..." 
              clearable 
              @keyup.enter="search"
              class="search-input"
            />
          </div>
          <el-select v-model="selectedCategory" placeholder="分类筛选" clearable @change="onFilterChange" class="filter-select">
            <el-option label="全部" value="" />
            <el-option label="可回收垃圾" value="可回收垃圾">
              <template #default>
                <span class="category-dot recyclable"></span> 可回收垃圾
              </template>
            </el-option>
            <el-option label="有害垃圾" value="有害垃圾">
              <template #default>
                <span class="category-dot hazardous"></span> 有害垃圾
              </template>
            </el-option>
            <el-option label="厨余垃圾" value="厨余垃圾">
              <template #default>
                <span class="category-dot kitchen"></span> 厨余垃圾
              </template>
            </el-option>
            <el-option label="其他垃圾" value="其他垃圾">
              <template #default>
                <span class="category-dot other"></span> 其他垃圾
              </template>
            </el-option>
          </el-select>
          <el-select v-model="selectedRegion" placeholder="地区" clearable @change="onFilterChange" class="filter-select">
            <el-option label="全国" value="全国" />
            <el-option label="上海" value="上海" />
            <el-option label="北京" value="北京" />
            <el-option label="深圳" value="深圳" />
          </el-select>
          <el-button type="primary" class="search-btn" @click="search">
            <el-icon><Search /></el-icon> 搜索
          </el-button>
        </div>
      </div>
    </section>

    <!-- 快捷功能入口 -->
    <section class="quick-actions">
      <div class="gs-container">
        <div class="action-cards">
          <div class="action-card image-recognition" @click="goImageRecognition">
            <div class="card-icon">
              <el-icon><Camera /></el-icon>
            </div>
            <div class="card-info">
              <h4>拍照识别</h4>
              <p>AI智能识别垃圾类别</p>
            </div>
            <div class="card-arrow">
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
          <div class="action-card throw-game" @click="goThrowGame">
            <div class="card-icon">
              <el-icon><Basketball /></el-icon>
            </div>
            <div class="card-info">
              <h4>垃圾投掷</h4>
              <p>互动练习提高熟练度</p>
            </div>
            <div class="card-arrow">
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
          <div class="action-card blind-box" @click="goBlindBox">
            <div class="card-icon">
              <el-icon><Present /></el-icon>
            </div>
            <div class="card-info">
              <h4>知识盲盒</h4>
              <p>答题闯关赢取徽章</p>
            </div>
            <div class="card-arrow">
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 主体内容区域 -->
    <main class="science-main gs-container">
      <el-tabs v-model="activeTab" class="science-tabs" type="border-card">
        <!-- 文章列表 Tab -->
        <el-tab-pane name="articles">
          <template #label>
            <span class="tab-label"><el-icon><Document /></el-icon> 文章列表</span>
          </template>
          
          <div class="articles-section">
            <el-row :gutter="24">
              <!-- 最新文章 -->
              <el-col :xs="24" :lg="12">
                <div class="section-header">
                  <h3 class="section-title">
                    <span class="title-icon new"></span>
                    最新文章
                  </h3>
                </div>
                <div v-loading="loading.latest" class="article-list">
                  <el-empty v-if="latest.length === 0" description="暂无文章" />
                  <div v-else class="article-cards">
                    <div 
                      v-for="item in latest" 
                      :key="item.id" 
                      class="article-card"
                      @click="openArticle(item)"
                    >
                      <div class="card-image" v-if="item.coverImageUrl">
                        <img :src="item.coverImageUrl" :alt="item.title" loading="lazy" />
                        <div class="image-overlay">
                          <el-icon><View /></el-icon>
                        </div>
                      </div>
                      <div class="card-body">
                        <div class="card-meta">
                          <el-tag size="small" :type="getCategoryType(item.category)">{{ item.category }}</el-tag>
                          <el-tag size="small" effect="plain">{{ item.region }}</el-tag>
                          <el-tag v-if="item.isRead" size="small" type="success" effect="dark">已读</el-tag>
                        </div>
                        <h4 class="card-title">{{ item.title }}</h4>
                        <p class="card-summary">{{ truncateContent(item.content, 60) }}</p>
                        <div class="card-footer">
                          <div class="stats">
                            <span><el-icon><View /></el-icon> {{ item.views || 0 }}</span>
                            <span><el-icon><Star /></el-icon> {{ item.likes || 0 }}</span>
                          </div>
                          <el-button type="primary" link size="small" @click.stop="like(item.id)">
                            <el-icon><Pointer /></el-icon> 点赞
                          </el-button>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </el-col>
              
              <!-- 热门文章 -->
              <el-col :xs="24" :lg="12">
                <div class="section-header">
                  <h3 class="section-title">
                    <span class="title-icon hot"></span>
                    热门文章
                  </h3>
                </div>
                <div v-loading="loading.trending" class="article-list">
                  <el-empty v-if="trending.length === 0" description="暂无热门文章" />
                  <div v-else class="article-cards">
                    <div 
                      v-for="(item, index) in trending" 
                      :key="item.id" 
                      class="article-card trending"
                      @click="openArticle(item)"
                    >
                      <div class="rank-badge" :class="getRankClass(index)">{{ index + 1 }}</div>
                      <div class="card-image" v-if="item.coverImageUrl">
                        <img :src="item.coverImageUrl" :alt="item.title" loading="lazy" />
                        <div class="image-overlay">
                          <el-icon><View /></el-icon>
                        </div>
                      </div>
                      <div class="card-body">
                        <div class="card-meta">
                          <el-tag size="small" type="danger" effect="dark">热门</el-tag>
                          <el-tag size="small" :type="getCategoryType(item.category)">{{ item.category }}</el-tag>
                          <el-tag v-if="item.isRead" size="small" type="success" effect="dark">已读</el-tag>
                        </div>
                        <h4 class="card-title">{{ item.title }}</h4>
                        <p class="card-summary">{{ truncateContent(item.content, 60) }}</p>
                        <div class="card-footer">
                          <div class="stats">
                            <span><el-icon><View /></el-icon> {{ item.views || 0 }}</span>
                            <span><el-icon><Star /></el-icon> {{ item.likes || 0 }}</span>
                          </div>
                          <el-button type="primary" link size="small" @click.stop="like(item.id)">
                            <el-icon><Pointer /></el-icon> 点赞
                          </el-button>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </el-col>
            </el-row>
          </div>
        </el-tab-pane>

        <!-- 知识普及 Tab -->
        <el-tab-pane name="science">
          <template #label>
            <span class="tab-label"><el-icon><Reading /></el-icon> 知识普及</span>
          </template>
          
          <div class="knowledge-section">
            <!-- 分类知识卡片 -->
            <div class="category-knowledge">
              <h3 class="section-title">垃圾分类指南</h3>
              <el-row :gutter="16">
                <el-col :xs="24" :sm="12" :lg="6" v-for="cat in categoryKnowledge" :key="cat.name">
                  <div class="knowledge-card" :class="cat.className">
                    <div class="card-header">
                      <div class="category-icon">{{ cat.icon }}</div>
                      <h4>{{ cat.name }}</h4>
                    </div>
                    <div class="card-content">
                      <p class="category-desc">{{ cat.description }}</p>
                      <div class="examples">
                        <el-tag v-for="ex in cat.examples" :key="ex" size="small" effect="plain">{{ ex }}</el-tag>
                      </div>
                    </div>
                  </div>
                </el-col>
              </el-row>
            </div>

            <!-- 科普视频 -->
            <div class="video-section">
              <h3 class="section-title">科普视频</h3>
              <div class="video-container">
                <video 
                  src="/models/lajifenlei.mp4" 
                  controls 
                  preload="metadata"
                  class="science-video"
                ></video>
              </div>
            </div>

            <!-- 易混淆垃圾辨析 -->
            <div class="confusing-items-section">
              <h3 class="section-title">易混淆垃圾辨析</h3>
              <el-table :data="confusingItems" size="default" class="confusing-table" stripe>
                <el-table-column prop="name" label="物品名称" width="160">
                  <template #default="{ row }">
                    <span class="item-name">{{ row.name }}</span>
                  </template>
                </el-table-column>
                <el-table-column prop="category" label="正确分类" width="140">
                  <template #default="{ row }">
                    <el-tag :type="getCategoryType(row.category)" effect="dark" size="small">{{ row.category }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="tip" label="辨析提示" />
              </el-table>
            </div>

            <!-- 政策与标准 -->
            <div class="policy-section">
              <h3 class="section-title">政策依据</h3>
              <el-table :data="policies" size="default" stripe>
                <el-table-column prop="title" label="政策名称" min-width="260" />
                <el-table-column prop="region" label="地区" width="100">
                  <template #default="{ row }">
                    <el-tag size="small" effect="plain">{{ row.region }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="publishTime" label="发布时间" width="140" />
                <el-table-column prop="source" label="来源" min-width="150" />
              </el-table>
              <el-empty v-if="!policies || policies.length === 0" description="暂无政策数据" />
            </div>
          </div>
        </el-tab-pane>

        <!-- 实操指导 Tab -->
        <el-tab-pane name="practice">
          <template #label>
            <span class="tab-label"><el-icon><Tools /></el-icon> 实操指导</span>
          </template>
          
          <div class="practice-section">
            <!-- 家庭分类流程 -->
            <div class="process-section">
              <h3 class="section-title">家庭分类与投放流程</h3>
              <el-steps :active="3" align-center finish-status="success">
                <el-step title="家庭内分桶" description="设置可回收、厨余、有害、其他四类容器" />
                <el-step title="二次检查" description="按标签再确认，避免混入" />
                <el-step title="规范投放" description="按社区/城市要求在规定时间地点投放" />
              </el-steps>
            </div>

            <!-- 常见垃圾清单 -->
            <div class="common-items-section">
              <h3 class="section-title">常见垃圾清单</h3>
              <div class="category-filter">
                <el-radio-group v-model="practiceCategoryFilter" size="default">
                  <el-radio-button label="">全部</el-radio-button>
                  <el-radio-button label="可回收垃圾">可回收</el-radio-button>
                  <el-radio-button label="有害垃圾">有害</el-radio-button>
                  <el-radio-button label="厨余垃圾">厨余</el-radio-button>
                  <el-radio-button label="其他垃圾">其他</el-radio-button>
                </el-radio-group>
              </div>
              <el-table :data="filteredCommonItems" size="default" stripe class="common-table">
                <el-table-column prop="name" label="物品名称" width="200" />
                <el-table-column prop="category" label="分类">
                  <template #default="{ row }">
                    <el-tag :type="getCategoryType(row.category)" effect="dark" size="small">{{ row.category }}</el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <!-- 城市处理方式 -->
            <div class="disposal-section">
              <h3 class="section-title">城市处理方式</h3>
              <el-table :data="cityDisposals" size="default" stripe>
                <el-table-column prop="garbageType" label="类别" width="140">
                  <template #default="{ row }">
                    <el-tag :type="getCategoryType(row.garbageType)" effect="dark" size="small">{{ row.garbageType }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="disposalMethod" label="处理/投放方式" min-width="200" />
                <el-table-column prop="dropPoints" label="投放点" width="180" />
                <el-table-column prop="timeWindow" label="时间" width="140" />
              </el-table>
              <el-empty v-if="!cityDisposals || cityDisposals.length === 0" description="该地区暂无配置" />
            </div>
          </div>
        </el-tab-pane>

        <!-- 政策标准 Tab -->
        <el-tab-pane name="policyStd">
          <template #label>
            <span class="tab-label"><el-icon><Collection /></el-icon> 政策与标准</span>
          </template>
          
          <div class="policy-standards-section">
            <el-row :gutter="24">
              <el-col :xs="24" :lg="16">
                <h3 class="section-title">地区分类标准</h3>
                <el-table :data="regionStandards" size="default" stripe>
                  <el-table-column prop="category" label="类别" width="160">
                    <template #default="{ row }">
                      <el-tag :type="getCategoryType(row.category)" effect="dark" size="small">{{ row.category }}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="definition" label="定义与投放要求" min-width="300" />
                  <el-table-column prop="note" label="地区差异" width="200" />
                </el-table>
                <el-empty v-if="!regionStandards || regionStandards.length === 0" description="暂无标准数据" />
              </el-col>
              
              <el-col :xs="24" :lg="8">
                <h3 class="section-title">政策更新时间线</h3>
                <el-timeline class="policy-timeline">
                  <el-timeline-item 
                    v-for="p in policies" 
                    :key="p.id || p.title" 
                    :timestamp="p.publishTime" 
                    type="primary"
                    placement="top"
                  >
                    <el-card class="timeline-card" shadow="hover">
                      <h4>{{ p.title }}</h4>
                      <p>{{ p.region }}</p>
                    </el-card>
                  </el-timeline-item>
                </el-timeline>
                <el-empty v-if="!policies || policies.length === 0" description="暂无政策数据" />
              </el-col>
            </el-row>
          </div>
        </el-tab-pane>
      </el-tabs>
    </main>

    <!-- 文章详情弹窗 -->
    <el-dialog 
      v-model="articleDialogVisible" 
      :title="currentArticle?.title || '科普文章'" 
      width="700px"
      class="article-dialog"
      destroy-on-close
    >
      <div v-if="currentArticle" class="article-detail">
        <div class="article-header">
          <div class="article-meta">
            <el-tag :type="getCategoryType(currentArticle.category)" effect="dark">{{ currentArticle.category }}</el-tag>
            <el-tag effect="plain">{{ currentArticle.region }}</el-tag>
            <span class="meta-item"><el-icon><View /></el-icon> {{ currentArticle.views || 0 }} 浏览</span>
            <span class="meta-item"><el-icon><Star /></el-icon> {{ currentArticle.likes || 0 }} 点赞</span>
          </div>
        </div>
        <div class="article-cover" v-if="currentArticle.coverImageUrl">
          <img :src="currentArticle.coverImageUrl" :alt="currentArticle.title" />
        </div>
        <div class="article-content">{{ currentArticle.content }}</div>
        
        <!-- 相关推荐 -->
        <div v-if="relatedArticles.length > 0" class="related-articles">
          <h4>相关推荐</h4>
          <div class="related-list">
            <div 
              v-for="item in relatedArticles" 
              :key="item.id" 
              class="related-item"
              @click="openArticle(item)"
            >
              <img v-if="item.coverImageUrl" :src="item.coverImageUrl" :alt="item.title" />
              <div class="related-info">
                <h5>{{ item.title }}</h5>
                <span>{{ item.category }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="articleDialogVisible = false">关闭</el-button>
          <el-button type="success" @click="goBlindBox">
            <el-icon><EditPen /></el-icon> 做题巩固
          </el-button>
          <el-button type="primary" @click="goImageRecognition">
            <el-icon><Camera /></el-icon> 拍照识别
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { useRouter } from 'vue-router'
import { ref, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { scienceAPI, cityDisposalAPI } from '@/api/garbage'
import {
  Search, Camera, Basketball, Present, ArrowRight,
  Document, Reading, Tools, Collection, View, Star,
  Pointer, EditPen
} from '@element-plus/icons-vue'

export default {
  name: 'Science',
  components: {
    Search, Camera, Basketball, Present, ArrowRight,
    Document, Reading, Tools, Collection, View, Star,
    Pointer, EditPen
  },
  setup() {
    const router = useRouter()
    
    // 搜索与筛选状态
    const keyword = ref('')
    const activeTab = ref('articles')
    const selectedCategory = ref('')
    const selectedRegion = ref('')
    const practiceCategoryFilter = ref('')
    
    // 加载状态
    const loading = ref({
      latest: false,
      trending: false,
      policies: false,
      standards: false,
      disposals: false
    })
    
    // 数据列表
    const latest = ref([])
    const trending = ref([])
    const policies = ref([])
    const regionStandards = ref([])
    const cityDisposals = ref([])
    
    // 弹窗状态
    const articleDialogVisible = ref(false)
    const currentArticle = ref(null)
    const relatedArticles = ref([])

    // 分类知识数据
    const categoryKnowledge = ref([
      {
        name: '可回收垃圾',
        className: 'recyclable',
        icon: '♻️',
        description: '适宜回收利用和资源化利用的生活废弃物',
        examples: ['纸类', '塑料', '玻璃', '金属', '织物']
      },
      {
        name: '有害垃圾',
        className: 'hazardous',
        icon: '☠️',
        description: '对人体健康或自然环境造成直接或潜在危害的废弃物',
        examples: ['电池', '灯管', '药品', '油漆', '温度计']
      },
      {
        name: '厨余垃圾',
        className: 'kitchen',
        icon: '🍃',
        description: '居民日常生活及食品加工等活动中产生的废弃物',
        examples: ['剩菜', '果皮', '蛋壳', '茶渣', '骨头']
      },
      {
        name: '其他垃圾',
        className: 'other',
        icon: '🗑️',
        description: '除可回收物、有害垃圾、厨余垃圾外的其他生活废弃物',
        examples: ['纸巾', '烟蒂', '破碎陶瓷', '一次性餐具']
      }
    ])

    // 常见垃圾数据
    const commonItems = ref([
      { name: '纸巾', category: '其他垃圾' },
      { name: '易拉罐', category: '可回收垃圾' },
      { name: '菜叶果皮', category: '厨余垃圾' },
      { name: '废电池', category: '有害垃圾' },
      { name: '玻璃瓶', category: '可回收垃圾' },
      { name: '一次性口罩', category: '其他垃圾' },
      { name: '报纸', category: '可回收垃圾' },
      { name: '过期药品', category: '有害垃圾' },
      { name: '剩饭剩菜', category: '厨余垃圾' },
      { name: '塑料袋', category: '其他垃圾' },
      { name: '易拉罐', category: '可回收垃圾' },
      { name: '荧光灯管', category: '有害垃圾' }
    ])

    // 易混淆垃圾数据
    const confusingItems = ref([
      { name: '保鲜膜', category: '其他垃圾', tip: '污染较重且不可回收，投放其他垃圾桶' },
      { name: '纽扣电池', category: '有害垃圾', tip: '含重金属与化学物质，严禁混投' },
      { name: '牙刷', category: '其他垃圾', tip: '材质混合且污染，通常归入其他垃圾' },
      { name: '大棒骨', category: '其他垃圾', tip: '质地坚硬不易腐烂，属于其他垃圾' },
      { name: '厕纸', category: '其他垃圾', tip: '遇水即溶，不可回收' },
      { name: '陶瓷碗', category: '其他垃圾', tip: '回收价值低，归为其他垃圾' }
    ])

    // 计算属性
    const filteredCommonItems = computed(() => {
      if (!practiceCategoryFilter.value) return commonItems.value
      return commonItems.value.filter(i => i.category === practiceCategoryFilter.value)
    })

    // 获取分类标签类型
    const getCategoryType = (category) => {
      const typeMap = {
        '可回收垃圾': 'success',
        '有害垃圾': 'danger',
        '厨余垃圾': 'warning',
        '其他垃圾': 'info'
      }
      return typeMap[category] || 'info'
    }

    // 获取排名样式
    const getRankClass = (index) => {
      if (index === 0) return 'rank-1'
      if (index === 1) return 'rank-2'
      if (index === 2) return 'rank-3'
      return ''
    }

    // 截断内容
    const truncateContent = (content, length = 60) => {
      if (!content) return ''
      return content.length > length ? content.substring(0, length) + '...' : content
    }

    // 数据加载方法
    const loadLatest = async () => {
      loading.value.latest = true
      try {
        const res = await scienceAPI.getLatest()
        latest.value = res.data || res || []
      } catch (error) {
        console.error('加载最新文章失败:', error)
        latest.value = []
      } finally {
        loading.value.latest = false
      }
    }

    const loadTrending = async () => {
      loading.value.trending = true
      try {
        const res = await scienceAPI.trending()
        trending.value = res.data || res || []
      } catch (error) {
        console.error('加载热门文章失败:', error)
        trending.value = []
      } finally {
        loading.value.trending = false
      }
    }

    const loadPolicies = async () => {
      loading.value.policies = true
      try {
        const region = selectedRegion.value || '全国'
        const res = await scienceAPI.latestPolicy(region)
        policies.value = (res.data || res) || []
      } catch (error) {
        console.error('加载政策失败:', error)
        policies.value = []
      } finally {
        loading.value.policies = false
      }
    }

    const loadStandards = async () => {
      loading.value.standards = true
      try {
        const region = selectedRegion.value || '全国'
        const res = await scienceAPI.regionStandards(region)
        regionStandards.value = (res.data || res) || []
      } catch (error) {
        console.error('加载标准失败:', error)
        regionStandards.value = []
      } finally {
        loading.value.standards = false
      }
    }

    const loadCityDisposals = async () => {
      loading.value.disposals = true
      try {
        const city = selectedRegion.value || '全国'
        const res = await cityDisposalAPI.listCityDisposals(city)
        cityDisposals.value = (res.data || res) || []
      } catch (error) {
        console.error('加载处理方式失败:', error)
        cityDisposals.value = []
      } finally {
        loading.value.disposals = false
      }
    }

    // 搜索功能
    const search = async () => {
      if (!keyword.value.trim()) {
        await loadLatest()
        return
      }
      loading.value.latest = true
      try {
        const res = await scienceAPI.search(keyword.value.trim())
        latest.value = res.data || res || []
        ElMessage.success(`搜索完成，找到 ${latest.value.length} 条结果`)
      } catch (error) {
        console.error('搜索失败:', error)
        ElMessage.error('搜索失败，请稍后重试')
      } finally {
        loading.value.latest = false
      }
    }

    // 筛选变化处理
    const onFilterChange = async () => {
      await Promise.all([
        loadLatest(),
        loadPolicies(),
        loadStandards(),
        loadCityDisposals()
      ])
    }

    // 标记已读
    const markRead = async (id) => {
      try {
        await scienceAPI.markAsRead(id)
        // 更新本地状态
        const updateItem = (list) => {
          const item = list.find(i => i.id === id)
          if (item) item.isRead = true
        }
        updateItem(latest.value)
        updateItem(trending.value)
      } catch (error) {
        console.error('标记已读失败:', error)
      }
    }

    // 打开文章详情
    const openArticle = async (item) => {
      currentArticle.value = item
      await markRead(item.id)
      
      // 获取相关推荐
      relatedArticles.value = [...latest.value, ...trending.value]
        .filter(a => a.id !== item.id && a.category === item.category)
        .slice(0, 3)
      
      articleDialogVisible.value = true
    }

    // 点赞功能
    const like = async (id) => {
      try {
        await scienceAPI.like(id)
        ElMessage.success('点赞成功')
        // 刷新数据
        await Promise.all([loadLatest(), loadTrending()])
      } catch (error) {
        console.error('点赞失败:', error)
        ElMessage.error('点赞失败，请稍后重试')
      }
    }

    // 导航方法
    const goBack = () => router.go(-1)
    const goImageRecognition = () => router.push('/image')
    const goThrowGame = () => router.push('/throw')
    const goBlindBox = () => router.push('/blindbox')

    // 监听地区变化
    watch(selectedRegion, async () => {
      await onFilterChange()
    })

    // 初始化加载
    onMounted(() => {
      Promise.all([
        loadLatest(),
        loadTrending(),
        loadPolicies(),
        loadStandards(),
        loadCityDisposals()
      ])
    })

    return {
      // 状态
      keyword,
      activeTab,
      selectedCategory,
      selectedRegion,
      practiceCategoryFilter,
      loading,
      latest,
      trending,
      policies,
      regionStandards,
      cityDisposals,
      articleDialogVisible,
      currentArticle,
      relatedArticles,
      categoryKnowledge,
      confusingItems,
      filteredCommonItems,
      
      // 方法
      search,
      onFilterChange,
      openArticle,
      like,
      goBack,
      goImageRecognition,
      goThrowGame,
      goBlindBox,
      getCategoryType,
      getRankClass,
      truncateContent
    }
  }
}
</script>

<style scoped>
/* 页面整体样式 */
.science-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #f0f9f4 0%, #f5f9f6 100%);
  font-family: 'PingFang SC', 'Helvetica Neue', Helvetica, 'microsoft yahei', arial, STHeiTi, sans-serif;
}

.gs-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

/* Hero 区域 */
.science-hero {
  background: linear-gradient(135deg, #1B5E20 0%, #2E7D32 50%, #388E3C 100%);
  padding: 40px 0 60px;
  position: relative;
  overflow: hidden;
}

.hero-bg-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  overflow: hidden;
  pointer-events: none;
}

.floating-leaf {
  position: absolute;
  width: 60px;
  height: 60px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 0 50% 0 50%;
  animation: float 6s ease-in-out infinite;
}

.leaf-1 {
  top: 20%;
  left: 10%;
  animation-delay: 0s;
  transform: rotate(45deg);
}

.leaf-2 {
  top: 60%;
  right: 15%;
  animation-delay: 2s;
  transform: rotate(-30deg);
}

.leaf-3 {
  bottom: 20%;
  left: 20%;
  animation-delay: 4s;
  transform: rotate(60deg);
}

.eco-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.05);
}

.circle-1 {
  width: 300px;
  height: 300px;
  top: -100px;
  right: -100px;
}

.circle-2 {
  width: 200px;
  height: 200px;
  bottom: -50px;
  left: 10%;
}

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(45deg); }
  50% { transform: translateY(-20px) rotate(45deg); }
}

.hero-content {
  position: relative;
  z-index: 1;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.hero-back {
  margin-bottom: 20px;
}

.hero-back :deep(.el-page-header__content) {
  color: #fff;
  font-size: 16px;
}

.hero-back :deep(.el-page-header__left) {
  color: rgba(255, 255, 255, 0.8);
}

.hero-main-title {
  font-size: 36px;
  font-weight: 700;
  color: #fff;
  margin: 0 0 12px 0;
  text-align: center;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.hero-subtitle {
  font-size: 18px;
  color: rgba(255, 255, 255, 0.9);
  margin: 0 0 32px 0;
  text-align: center;
}

/* 搜索工具栏 */
.search-toolbar {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  flex-wrap: wrap;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
  padding: 16px 24px;
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.search-input-wrapper {
  position: relative;
  flex: 1;
  min-width: 280px;
  max-width: 400px;
}

.search-icon {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: rgba(255, 255, 255, 0.7);
  font-size: 18px;
  z-index: 1;
}

.search-input :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 10px;
  padding-left: 40px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.filter-select {
  width: 140px;
}

.filter-select :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 10px;
}

.search-btn {
  background: #fff;
  color: #2E7D32;
  border: none;
  border-radius: 10px;
  padding: 0 24px;
  height: 40px;
  font-weight: 600;
  transition: all 0.3s;
}

.search-btn:hover {
  background: #f5f5f5;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.category-dot {
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  margin-right: 6px;
}

.category-dot.recyclable { background: #67C23A; }
.category-dot.hazardous { background: #F56C6C; }
.category-dot.kitchen { background: #E6A23C; }
.category-dot.other { background: #909399; }

/* 快捷功能入口 */
.quick-actions {
  margin-top: -30px;
  position: relative;
  z-index: 10;
  margin-bottom: 40px;
}

.action-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
}

.action-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  cursor: pointer;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.action-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.action-card.image-recognition:hover {
  border-color: #4CAF50;
}

.action-card.throw-game:hover {
  border-color: #FF9800;
}

.action-card.blind-box:hover {
  border-color: #E91E63;
}

.card-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: #fff;
  flex-shrink: 0;
}

.image-recognition .card-icon {
  background: linear-gradient(135deg, #66BB6A, #43A047);
}

.throw-game .card-icon {
  background: linear-gradient(135deg, #FFB74D, #FF9800);
}

.blind-box .card-icon {
  background: linear-gradient(135deg, #F06292, #E91E63);
}

.card-info {
  flex: 1;
}

.card-info h4 {
  margin: 0 0 4px 0;
  font-size: 18px;
  color: #303133;
}

.card-info p {
  margin: 0;
  font-size: 13px;
  color: #909399;
}

.card-arrow {
  color: #C0C4CC;
  font-size: 20px;
  transition: all 0.3s;
}

.action-card:hover .card-arrow {
  color: #4CAF50;
  transform: translateX(4px);
}

/* 主体内容区域 */
.science-main {
  padding-bottom: 60px;
}

.science-tabs :deep(.el-tabs__header) {
  margin-bottom: 24px;
}

.science-tabs :deep(.el-tabs__nav-wrap) {
  background: #fff;
  border-radius: 12px;
  padding: 4px;
}

.science-tabs :deep(.el-tabs__item) {
  font-size: 15px;
  padding: 0 24px;
  height: 44px;
  line-height: 44px;
  border-radius: 8px;
  transition: all 0.3s;
}

.science-tabs :deep(.el-tabs__item.is-active) {
  background: linear-gradient(135deg, #66BB6A, #43A047);
  color: #fff;
}

.tab-label {
  display: flex;
  align-items: center;
  gap: 6px;
}

/* 区域标题 */
.section-header {
  margin-bottom: 20px;
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 24px 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.title-icon {
  width: 6px;
  height: 24px;
  border-radius: 3px;
}

.title-icon.new {
  background: linear-gradient(180deg, #67C23A, #85ce61);
}

.title-icon.hot {
  background: linear-gradient(180deg, #F56C6C, #f78989);
}

/* 文章列表 */
.article-list {
  min-height: 200px;
}

.article-cards {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.article-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  display: flex;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  position: relative;
}

.article-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.article-card.trending {
  padding-left: 40px;
}

.rank-badge {
  position: absolute;
  left: 0;
  top: 0;
  width: 32px;
  height: 32px;
  background: #909399;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 14px;
  border-radius: 0 0 8px 0;
}

.rank-badge.rank-1 {
  background: linear-gradient(135deg, #FFD700, #FFA000);
}

.rank-badge.rank-2 {
  background: linear-gradient(135deg, #C0C0C0, #9E9E9E);
}

.rank-badge.rank-3 {
  background: linear-gradient(135deg, #CD7F32, #8D6E63);
}

.card-image {
  width: 140px;
  height: 140px;
  flex-shrink: 0;
  position: relative;
  overflow: hidden;
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.article-card:hover .card-image img {
  transform: scale(1.05);
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}

.image-overlay .el-icon {
  font-size: 32px;
  color: #fff;
}

.article-card:hover .image-overlay {
  opacity: 1;
}

.card-body {
  flex: 1;
  padding: 16px;
  display: flex;
  flex-direction: column;
}

.card-meta {
  display: flex;
  gap: 8px;
  margin-bottom: 10px;
  flex-wrap: wrap;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-summary {
  font-size: 13px;
  color: #606266;
  margin: 0 0 12px 0;
  line-height: 1.5;
  flex: 1;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
}

.stats {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #909399;
}

.stats span {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 知识普及区域 */
.knowledge-section {
  padding: 8px 0;
}

.category-knowledge {
  margin-bottom: 40px;
}

.knowledge-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  height: 100%;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  border-top: 4px solid transparent;
}

.knowledge-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.knowledge-card.recyclable {
  border-top-color: #67C23A;
}

.knowledge-card.hazardous {
  border-top-color: #F56C6C;
}

.knowledge-card.kitchen {
  border-top-color: #E6A23C;
}

.knowledge-card.other {
  border-top-color: #909399;
}

.knowledge-card .card-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.category-icon {
  font-size: 32px;
}

.knowledge-card .card-header h4 {
  margin: 0;
  font-size: 18px;
  color: #303133;
}

.category-desc {
  font-size: 13px;
  color: #606266;
  margin: 0 0 12px 0;
  line-height: 1.5;
}

.examples {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

/* 视频区域 */
.video-section {
  margin-bottom: 40px;
}

.video-container {
  background: #000;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.science-video {
  width: 100%;
  display: block;
}

/* 表格样式 */
.confusing-items-section,
.policy-section,
.common-items-section,
.disposal-section {
  margin-bottom: 40px;
}

.confusing-table,
.common-table {
  border-radius: 12px;
  overflow: hidden;
}

.item-name {
  font-weight: 500;
  color: #303133;
}

/* 实操指导区域 */
.practice-section {
  padding: 8px 0;
}

.process-section {
  margin-bottom: 40px;
  background: #fff;
  padding: 32px;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.category-filter {
  margin-bottom: 20px;
}

/* 政策标准区域 */
.policy-standards-section {
  padding: 8px 0;
}

.policy-timeline {
  padding: 16px 0;
}

.timeline-card {
  border-radius: 12px;
}

.timeline-card h4 {
  margin: 0 0 8px 0;
  font-size: 15px;
  color: #303133;
}

.timeline-card p {
  margin: 0;
  font-size: 13px;
  color: #909399;
}

/* 文章详情弹窗 */
.article-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid #EBEEF5;
  padding: 20px 24px;
  margin-right: 0;
}

.article-dialog :deep(.el-dialog__body) {
  padding: 24px;
}

.article-detail {
  max-height: 60vh;
  overflow-y: auto;
}

.article-header {
  margin-bottom: 20px;
}

.article-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  color: #909399;
}

.article-cover {
  width: 100%;
  height: 280px;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 20px;
}

.article-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.article-content {
  font-size: 15px;
  line-height: 1.8;
  color: #303133;
  white-space: pre-wrap;
}

/* 相关推荐 */
.related-articles {
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid #EBEEF5;
}

.related-articles h4 {
  font-size: 16px;
  color: #303133;
  margin: 0 0 16px 0;
}

.related-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
}

.related-item {
  cursor: pointer;
  border-radius: 12px;
  overflow: hidden;
  background: #f5f7fa;
  transition: all 0.3s;
}

.related-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.related-item img {
  width: 100%;
  height: 100px;
  object-fit: cover;
}

.related-info {
  padding: 12px;
}

.related-info h5 {
  margin: 0 0 4px 0;
  font-size: 14px;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.related-info span {
  font-size: 12px;
  color: #909399;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .science-hero {
    padding: 24px 0 50px;
  }
  
  .hero-main-title {
    font-size: 24px;
  }
  
  .hero-subtitle {
    font-size: 14px;
  }
  
  .search-toolbar {
    flex-direction: column;
    padding: 16px;
  }
  
  .search-input-wrapper {
    width: 100%;
    max-width: none;
  }
  
  .filter-select {
    width: 100%;
  }
  
  .action-cards {
    grid-template-columns: 1fr;
  }
  
  .article-card {
    flex-direction: column;
  }
  
  .card-image {
    width: 100%;
    height: 180px;
  }
  
  .article-card.trending {
    padding-left: 0;
  }
  
  .rank-badge {
    border-radius: 0 0 8px 0;
    z-index: 1;
  }
  
  .process-section {
    padding: 20px;
  }
  
  :deep(.el-steps) {
    flex-direction: column;
  }
  
  :deep(.el-step__line) {
    display: none;
  }
}

@media (max-width: 480px) {
  .gs-container {
    padding: 0 12px;
  }
  
  .hero-main-title {
    font-size: 20px;
  }
  
  .science-tabs :deep(.el-tabs__item) {
    padding: 0 12px;
    font-size: 13px;
  }
  
  .knowledge-card {
    margin-bottom: 16px;
  }
}

/* 动画效果 */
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

.article-card {
  animation: fadeInUp 0.5s ease forwards;
}

.article-card:nth-child(1) { animation-delay: 0.1s; }
.article-card:nth-child(2) { animation-delay: 0.2s; }
.article-card:nth-child(3) { animation-delay: 0.3s; }
.article-card:nth-child(4) { animation-delay: 0.4s; }
.article-card:nth-child(5) { animation-delay: 0.5s; }
</style>
