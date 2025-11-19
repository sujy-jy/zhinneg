<template>
  <div class="science">
    <el-page-header @back="goBack" content="科普知识" />
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索科普文章" clearable @keyup.enter="search" style="width:300px" />
      <el-select v-model="selectedCategory" placeholder="分类" clearable @change="loadByCategory" style="width:140px;margin-left:10px">
        <el-option label="可回收垃圾" value="可回收垃圾" />
        <el-option label="有害垃圾" value="有害垃圾" />
        <el-option label="厨余垃圾" value="厨余垃圾" />
        <el-option label="其他垃圾" value="其他垃圾" />
      </el-select>
      <el-select v-model="selectedRegion" placeholder="地区" clearable @change="onRegionChange" style="width:140px;margin-left:10px">
        <el-option label="全国" value="全国" />
        <el-option label="上海" value="上海" />
        <el-option label="北京" value="北京" />
        <el-option label="深圳" value="深圳" />
      </el-select>
      <el-button type="primary" @click="search" style="margin-left:10px">搜索</el-button>
      <el-tooltip content="拍照或上传图片，识别垃圾类别" placement="bottom">
        <el-button type="success" @click="goImageRecognition" style="margin-left:10px">拍照识别</el-button>
      </el-tooltip>
      <el-tooltip content="通过投掷互动练习垃圾分类，提高熟练度" placement="bottom">
        <el-button @click="goThrowGame" style="margin-left:10px">垃圾投掷游戏</el-button>
      </el-tooltip>
      <el-tooltip content="趣味答题闯关巩固分类知识，赢取徽章" placement="bottom">
        <el-button @click="goBlindBox" style="margin-left:10px">垃圾盲盒</el-button>
      </el-tooltip>
    </div>
    <div class="hero">
      <div class="hero-content">懂分类 · 会分类 · 愿分类</div>
      <div class="hero-sub">认知 · 实操 · 互动，全面提升垃圾分类能力</div>
    </div>
    <el-tabs v-model="activeTab">
      <el-tab-pane label="文章列表" name="articles">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-card class="list-card">
              <template #header>
                <div class="card-header"><span>最新文章</span></div>
              </template>
              <div class="article-list">
                <div v-for="item in latest" :key="item.id" class="article-item">
                  <div class="cover" v-if="item.coverImageUrl"><img :src="item.coverImageUrl" alt="cover" /></div>
                  <div class="info">
                    <h4>{{ item.title }}</h4>
                    <div class="meta-tags">
                      <el-tag size="small" type="info">{{ item.category }}</el-tag>
                      <el-tag size="small" style="margin-left:6px">{{ item.region }}</el-tag>
                      <el-tag v-if="item.isRead" size="small" type="success" style="margin-left:6px">已读</el-tag>
                    </div>
                    <p class="stats">浏览 {{ item.views || 0 }} · 点赞 {{ item.likes || 0 }}</p>
                    <p class="content">{{ item.content }}</p>
                    <div class="actions">
                      <el-button size="small" @click="openArticle(item)">阅读</el-button>
                      <el-button size="small" type="success" @click="like(item.id)">点赞</el-button>
                    </div>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card class="list-card">
              <template #header>
                <div class="card-header"><span>热门文章</span></div>
              </template>
              <div class="article-list">
                <div v-for="item in trending" :key="item.id" class="article-item">
                  <div class="cover" v-if="item.coverImageUrl"><img :src="item.coverImageUrl" alt="cover" /></div>
                  <div class="info">
                    <h4>{{ item.title }}</h4>
                    <div class="meta-tags">
                      <el-tag size="small" type="warning">热门</el-tag>
                      <el-tag size="small" type="info" style="margin-left:6px">{{ item.category }}</el-tag>
                      <el-tag size="small" style="margin-left:6px">{{ item.region }}</el-tag>
                      <el-tag v-if="item.isRead" size="small" type="success" style="margin-left:6px">已读</el-tag>
                    </div>
                    <p class="stats">浏览 {{ item.views || 0 }} · 点赞 {{ item.likes || 0 }}</p>
                    <p class="content">{{ item.content }}</p>
                    <div class="actions">
                      <el-button size="small" @click="openArticle(item)">阅读</el-button>
                      <el-button size="small" type="success" @click="like(item.id)">点赞</el-button>
                    </div>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>
      <el-tab-pane label="知识普及" name="science">
        <el-card class="feature-card">
          <el-collapse>
            <el-collapse-item title="垃圾分类的基本概念" name="concepts">
              <div class="card-content">
                <p>垃圾分类按照来源、成分与处理方式进行划分，常见类别包括可回收物、厨余垃圾、有害垃圾、其他垃圾等。</p>
              </div>
            </el-collapse-item>
            <el-collapse-item title="分类的意义" name="meaning">
              <div class="card-content">
                <p>分类可以提升资源回收利用率、降低处理成本与环境污染，促进循环经济发展与碳减排。</p>
              </div>
            </el-collapse-item>
            <el-collapse-item title="政策依据（地区化）" name="policy">
              <div class="card-content">
                <el-table :data="policies" size="small" style="width:100%">
                  <el-table-column prop="title" label="政策" width="260" />
                  <el-table-column prop="region" label="地区" width="120" />
                  <el-table-column prop="publishTime" label="发布时间" width="160" />
                  <el-table-column prop="source" label="来源" />
                </el-table>
              </div>
            </el-collapse-item>
          </el-collapse>
          <el-card class="feature-card">
            <template #header>
              <div class="card-header">科普视频</div>
            </template>
            <div class="video-container">
              <video src="/models/lajifenlei.mp4" controls preload="metadata" style="width:100%;border-radius:8px"></video>
            </div>
          </el-card>
          <el-divider>亮点速览</el-divider>
          <el-row :gutter="12" class="tile-grid">
            <el-col :span="6" v-for="t in highlightTiles" :key="t.title">
              <el-card shadow="hover" class="stat-tile">
                <div class="tile-title">{{ t.title }}</div>
                <div class="tile-desc">{{ t.desc }}</div>
              </el-card>
            </el-col>
          </el-row>
          <el-alert title="分袋投放、保持干燥、避免混投" type="success" show-icon class="tip-alert" />
          <el-descriptions title="快速入门清单" :column="2" size="small" class="desc-block">
            <el-descriptions-item label="可回收">纸、金属、玻璃、塑料</el-descriptions-item>
            <el-descriptions-item label="厨余">菜叶果皮、饭菜残渣</el-descriptions-item>
            <el-descriptions-item label="有害">电池、灯管、药品</el-descriptions-item>
            <el-descriptions-item label="其他">污染物与不可回收物</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-tab-pane>
      <el-tab-pane label="实操指导" name="practice">
        <el-card class="feature-card">
          <el-row :gutter="20">
            <el-col :span="12">
              <div class="card-content">
                <p>常见垃圾清单</p>
                <el-table :data="filteredCommonItems" size="small" style="width:100%">
                  <el-table-column prop="name" label="示例" width="200" />
                  <el-table-column prop="category" label="分类" />
                </el-table>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="card-content">
                <p>易混淆垃圾辨析</p>
                <el-table :data="confusingItems" size="small" style="width:100%">
                  <el-table-column prop="name" label="名称" width="160" />
                  <el-table-column prop="category" label="正确分类" width="120" />
                  <el-table-column prop="tip" label="辨析提示" />
                </el-table>
              </div>
            </el-col>
          </el-row>
          <div class="card-content">
            <p>家庭分类与投放流程</p>
            <el-steps :active="3" align-center>
              <el-step title="家庭内分桶" description="设置可回收、厨余、有害、其他四类容器" />
              <el-step title="二次检查" description="按标签再确认，避免混入" />
              <el-step title="规范投放" description="按社区/城市要求在规定时间地点投放" />
            </el-steps>
          </div>
          <div class="card-content">
            <p>城市处理方式</p>
            <el-table :data="cityDisposals" size="small" style="width:100%">
              <el-table-column prop="garbageType" label="类别" width="140" />
              <el-table-column prop="disposalMethod" label="处理/投放方式" />
              <el-table-column prop="dropPoints" label="投放点" width="220" />
              <el-table-column prop="timeWindow" label="时间" width="160" />
              <el-table-column prop="policyRef" label="政策依据" width="240" />
            </el-table>
            <el-empty v-if="!cityDisposals || cityDisposals.length===0" description="该地区暂无配置" />
          </div>
        </el-card>
      </el-tab-pane>
      <el-tab-pane label="政策与标准" name="policyStd">
        <el-card class="feature-card">
          <div class="card-content">
            <el-table :data="regionStandards" size="small" style="width:100%">
              <el-table-column prop="category" label="类别" width="160" />
              <el-table-column prop="definition" label="定义与投放要求" />
              <el-table-column prop="note" label="地区差异" width="200" />
            </el-table>
            <el-empty v-if="!regionStandards || regionStandards.length===0" description="暂无标准数据" />
          </div>
          <el-divider>地区更新时间线</el-divider>
          <el-timeline>
            <el-timeline-item v-for="p in policies" :key="p.id || p.title" :timestamp="p.publishTime" :type="'primary'">{{ p.region }} · {{ p.title }}</el-timeline-item>
          </el-timeline>
        </el-card>
      </el-tab-pane>
    </el-tabs>
    <el-dialog v-model="articleDialogVisible" :title="currentArticle?.title || '科普文章'" width="600px">
      <div class="dialog-body">
        <div class="dialog-meta">
          <el-tag size="small" type="info">{{ currentArticle?.category }}</el-tag>
          <el-tag size="small" style="margin-left:6px">{{ currentArticle?.region }}</el-tag>
          <el-tag size="small" type="success" style="margin-left:6px">{{ (currentArticle?.views || 0) + ' 浏览' }}</el-tag>
        </div>
        <div class="dialog-content">{{ currentArticle?.content }}</div>
      </div>
      <template #footer>
        <el-button @click="articleDialogVisible=false">关闭</el-button>
        <el-button type="success" @click="goBlindBox">做题巩固</el-button>
        <el-button type="primary" @click="goImageRecognition">去拍照识别</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { useRouter } from 'vue-router'
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { scienceAPI, cityDisposalAPI } from '@/api/garbage'

export default {
  name: 'Science',
  setup() {
    const router = useRouter()
    const keyword = ref('')
    const activeTab = ref('articles')
    const selectedCategory = ref('')
    const selectedRegion = ref('')
    const latest = ref([])
    const trending = ref([])
    const policies = ref([])
    const regionStandards = ref([])
    const cityDisposals = ref([])
    const articleDialogVisible = ref(false)
    const currentArticle = ref(null)
    const highlightTiles = ref([
      { title: '可回收', desc: '纸/金属/玻璃/塑料' },
      { title: '厨余', desc: '菜叶果皮/饭菜残渣' },
      { title: '有害', desc: '电池/灯管/药品' },
      { title: '其他', desc: '污染物与不可回收物' }
    ])
    const commonItems = ref([
      { name: '纸巾', category: '其他垃圾' },
      { name: '易拉罐', category: '可回收垃圾' },
      { name: '菜叶果皮', category: '厨余垃圾' },
      { name: '废电池', category: '有害垃圾' },
      { name: '玻璃瓶', category: '可回收垃圾' },
      { name: '一次性口罩', category: '其他垃圾' }
    ])
    const confusingItems = ref([
      { name: '保鲜膜', category: '其他垃圾', tip: '污染较重且不可回收，投放其他垃圾桶' },
      { name: '纽扣电池', category: '有害垃圾', tip: '含重金属与化学物质，严禁混投' },
      { name: '牙刷', category: '其他垃圾', tip: '材质混合且污染，通常归入其他垃圾' }
    ])
    const filteredCommonItems = computed(() => {
      if (!selectedCategory.value) return commonItems.value
      return commonItems.value.filter(i => i.category === selectedCategory.value)
    })
    
    const loadLatest = async () => {
      const res = await scienceAPI.getLatest()
      latest.value = res.data || res
    }
    const loadTrending = async () => {
      const res = await scienceAPI.trending()
      trending.value = res.data || res
    }
    const loadByCategory = async () => {
      if (!selectedCategory.value) return loadLatest()
      const res = await scienceAPI.getByCategory(selectedCategory.value)
      latest.value = res.data || res
    }
    const loadByRegion = async () => {
      if (!selectedRegion.value) return loadLatest()
      const res = await scienceAPI.getByRegion(selectedRegion.value)
      latest.value = res.data || res
    }
    const loadPolicies = async () => {
      const region = selectedRegion.value || '全国'
      const res = await scienceAPI.latestPolicy(region)
      policies.value = (res.data || res) || []
    }
    const loadStandards = async () => {
      const region = selectedRegion.value || '全国'
      const res = await scienceAPI.regionStandards(region)
      regionStandards.value = (res.data || res) || []
    }
    const loadCityDisposals = async () => {
      const city = selectedRegion.value || '全国'
      const res = await cityDisposalAPI.listCityDisposals(city)
      cityDisposals.value = (res.data || res) || []
    }
    const search = async () => {
      if (!keyword.value) return loadLatest()
      const res = await scienceAPI.search(keyword.value)
      latest.value = res.data || res
    }
    const markRead = async (id) => {
      await scienceAPI.markAsRead(id)
      ElMessage.success('已标记为已读')
      loadTrending(); loadLatest();
    }
    const openArticle = async (item) => {
      currentArticle.value = item
      await markRead(item.id)
      item.isRead = true
      articleDialogVisible.value = true
    }
    const like = async (id) => {
      await scienceAPI.like(id)
      loadTrending(); loadLatest();
    }
    const goBack = () => router.go(-1)
    const goImageRecognition = () => router.push('/image')
    const goThrowGame = () => router.push('/throw')
    const goBlindBox = () => router.push('/blindbox')
    const onRegionChange = async () => { await loadByRegion(); await loadPolicies(); await loadStandards(); await loadCityDisposals(); }
    
    onMounted(() => { loadLatest(); loadTrending(); loadPolicies(); loadStandards(); loadCityDisposals(); })
    
    return { keyword, activeTab, selectedCategory, selectedRegion, latest, trending, policies, regionStandards, cityDisposals, commonItems, confusingItems, filteredCommonItems, articleDialogVisible, currentArticle, highlightTiles, search, loadByCategory, loadByRegion, markRead, openArticle, like, goBack, goImageRecognition, goThrowGame, goBlindBox, onRegionChange }
  }
}
</script>

<style scoped>
.science {
  padding: 0;
  width: 100%;
  margin: 0;
}

.hero { width:100%; padding: 24px; background: linear-gradient(90deg,#0db36a,#49c79a); color:#fff; border-radius: 8px; }
.hero-content { font-size: 20px; font-weight: 600; }
.hero-sub { font-size: 14px; opacity: .9; margin-top: 6px; }

.toolbar { margin: 16px 0; display:flex; align-items:center; }
.list-card { margin-top: 10px; }
.article-list { padding: 0; }
.article-item { display:flex; gap:12px; padding:10px 0; border-bottom:1px solid #f0f0f0; }
.article-item:last-child { border-bottom:none; }
.cover img { width:120px; height:80px; object-fit:cover; border-radius:6px; transition: transform .2s ease; }
.cover img:hover { transform: scale(1.02); }
.info h4 { margin:0 0 6px 0; }
.meta-tags { margin:6px 0; }
.stats { margin:0 0 6px 0; color:#909399; font-size:12px; }
.info .content { margin:0 0 8px 0; color:#606266; }

.feature-card { margin: 12px 0; }

.card-header {
  font-weight: bold;
  font-size: 18px;
}

.card-content { padding: 12px 0; }

.card-content p {
  margin-bottom: 20px;
  color: #666;
}
.video-container { padding: 12px 0; }
.tile-grid { margin-top: 8px; }
.stat-tile { text-align:center; }
.tile-title { font-weight:600; font-size:16px; }
.tile-desc { font-size:12px; color:#666; margin-top:6px; }
.tip-alert { margin: 8px 0; }
.desc-block { margin: 8px 0; }
</style>