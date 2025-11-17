<template>
  <div class="science">
    <el-page-header content="科普知识" />
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索科普文章" clearable @keyup.enter="search" style="width:300px" />
      <el-select v-model="selectedCategory" placeholder="分类" clearable @change="loadByCategory" style="width:140px;margin-left:10px">
        <el-option label="可回收垃圾" value="可回收垃圾" />
        <el-option label="有害垃圾" value="有害垃圾" />
        <el-option label="厨余垃圾" value="厨余垃圾" />
        <el-option label="其他垃圾" value="其他垃圾" />
      </el-select>
      <el-select v-model="selectedRegion" placeholder="地区" clearable @change="loadByRegion" style="width:140px;margin-left:10px">
        <el-option label="全国" value="全国" />
        <el-option label="上海" value="上海" />
        <el-option label="北京" value="北京" />
        <el-option label="深圳" value="深圳" />
      </el-select>
      <el-button type="primary" @click="search" style="margin-left:10px">搜索</el-button>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card class="list-card">
          <template #header>
            <div class="card-header">
              <span>最新文章</span>
            </div>
          </template>
          <div class="article-list">
            <div v-for="item in latest" :key="item.id" class="article-item">
              <div class="cover" v-if="item.coverImageUrl"><img :src="item.coverImageUrl" alt="cover" /></div>
              <div class="info">
                <h4>{{ item.title }}</h4>
                <p class="meta">{{ item.category }} · {{ item.region }} · 浏览 {{ item.views || 0 }} · 点赞 {{ item.likes || 0 }}</p>
                <p class="content">{{ item.content }}</p>
                <div class="actions">
                  <el-button size="small" @click="markRead(item.id)">阅读</el-button>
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
            <div class="card-header">
              <span>热门文章</span>
            </div>
          </template>
          <div class="article-list">
            <div v-for="item in trending" :key="item.id" class="article-item">
              <div class="cover" v-if="item.coverImageUrl"><img :src="item.coverImageUrl" alt="cover" /></div>
              <div class="info">
                <h4>{{ item.title }}</h4>
                <p class="meta">{{ item.category }} · {{ item.region }} · 浏览 {{ item.views || 0 }} · 点赞 {{ item.likes || 0 }}</p>
                <p class="content">{{ item.content }}</p>
                <div class="actions">
                  <el-button size="small" @click="markRead(item.id)">阅读</el-button>
                  <el-button size="small" type="success" @click="like(item.id)">点赞</el-button>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { useRouter } from 'vue-router'
import { ref, onMounted } from 'vue'
import { scienceAPI } from '@/api/garbage'

export default {
  name: 'Science',
  setup() {
    const router = useRouter()
    const keyword = ref('')
    const selectedCategory = ref('')
    const selectedRegion = ref('')
    const latest = ref([])
    const trending = ref([])
    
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
    const search = async () => {
      if (!keyword.value) return loadLatest()
      const res = await scienceAPI.search(keyword.value)
      latest.value = res.data || res
    }
    const markRead = async (id) => {
      await scienceAPI.markAsRead(id)
      loadTrending(); loadLatest();
    }
    const like = async (id) => {
      await scienceAPI.like(id)
      loadTrending(); loadLatest();
    }
    
    onMounted(() => { loadLatest(); loadTrending(); })
    
    return { keyword, selectedCategory, selectedRegion, latest, trending, search, loadByCategory, loadByRegion, markRead, like }
  }
}
</script>

<style scoped>
.science {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.toolbar { margin: 16px 0; display:flex; align-items:center; }
.list-card { margin-top: 10px; }
.article-list { padding: 0; }
.article-item { display:flex; gap:12px; padding:10px 0; border-bottom:1px solid #f0f0f0; }
.article-item:last-child { border-bottom:none; }
.cover img { width:100px; height:70px; object-fit:cover; border-radius:6px; }
.info h4 { margin:0 0 6px 0; }
.info .meta { margin:0 0 6px 0; color:#909399; font-size:12px; }
.info .content { margin:0 0 8px 0; color:#606266; }

.feature-card {
  margin-bottom: 20px;
}

.card-header {
  font-weight: bold;
  font-size: 18px;
}

.card-content {
  text-align: center;
  padding: 20px 0;
}

.card-content p {
  margin-bottom: 20px;
  color: #666;
}
</style>