<template>
  <div class="science">
    <el-page-header content="科普知识" />
    
    <div class="content">
      <el-card class="feature-card">
        <template #header>
          <div class="card-header">
            <span>垃圾分类指南</span>
          </div>
        </template>
        <div class="card-content">
          <p>了解垃圾分类的基本知识和技巧</p>
          <el-button type="primary" @click="goToCategoryGuide">查看分类指南</el-button>
        </div>
      </el-card>
      
      <el-card class="feature-card">
        <template #header>
          <div class="card-header">
            <span>垃圾盲盒</span>
          </div>
        </template>
        <div class="card-content">
          <p>通过游戏方式学习垃圾分类，寓教于乐</p>
          <el-button type="primary" @click="goToBlindBox">开始游戏</el-button>
        </div>
      </el-card>
      
      <el-card class="feature-card">
        <template #header>
          <div class="card-header">
            <span>环保小贴士</span>
          </div>
        </template>
        <div class="card-content">
          <p>日常生活中的环保小技巧和建议</p>
          <el-button type="primary" @click="goToTips">查看贴士</el-button>
        </div>
      </el-card>
      
      <el-card class="feature-card">
        <template #header>
          <div class="card-header">
            <span>非遗+环保</span>
          </div>
        </template>
        <div class="card-content">
          <p>传统文化与现代环保理念的融合</p>
          <el-button type="primary" @click="goToCulturalHeritage">查看内容</el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import { useRouter } from 'vue-router'

export default {
  name: 'Science',
  setup() {
    const router = useRouter()
    
    const goToCategoryGuide = () => {
      // 跳转到分类指南页面
      console.log('跳转到分类指南页面')
    }
    
    const goToBlindBox = () => {
      // 跳转到垃圾盲盒游戏页面
      router.push('/blindbox')
    }
    
    const goToTips = () => {
      // 跳转到环保小贴士页面
      console.log('跳转到环保小贴士页面')
    }
    
    const goToCulturalHeritage = () => {
      // 跳转到非遗+环保页面
      router.push('/cultural')
    }
    
    return {
      goToCategoryGuide,
      goToBlindBox,
      goToTips,
      goToCulturalHeritage
    }
  }
}
</script>

<style scoped>
.science {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.content {
  margin-top: 20px;
}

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