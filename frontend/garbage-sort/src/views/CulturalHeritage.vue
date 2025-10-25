<template>
  <div class="cultural-heritage">
    <el-page-header @back="goBack" content="非遗+环保" />
    
    <el-card class="intro-card">
      <template #header>
        <h3><el-icon><MagicStick /></el-icon>非遗与环保的完美结合</h3>
      </template>
      <div class="intro-content">
        <p>探索传统文化与现代环保理念的融合，学习如何用传统技艺创造环保新价值。</p>
      </div>
    </el-card>
    
    <el-tabs v-model="activeTab" style="margin-top: 20px;">
      <el-tab-pane label="塑料瓶编织艺术" name="plastic-weaving">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-card class="tutorial-card">
              <template #header>
                <h3>用回收塑料瓶制作传统编织品</h3>
              </template>
              <div class="tutorial-content">
                <div class="tutorial-video">
                  <div class="video-placeholder">
                    <el-icon :size="50"><VideoCamera /></el-icon>
                    <p>视频教程</p>
                  </div>
                </div>
                <div class="tutorial-steps">
                  <h4>制作步骤：</h4>
                  <ol>
                    <li>收集清洁的塑料瓶，剪去瓶口和底部</li>
                    <li>将瓶身剪成宽度一致的塑料条</li>
                    <li>参考传统竹编技法，开始编织</li>
                    <li>可以编织成篮子、收纳盒等实用物品</li>
                    <li>完成后进行装饰美化</li>
                  </ol>
                </div>
                <div class="tutorial-benefits">
                  <h4>环保价值：</h4>
                  <ul>
                    <li>减少塑料垃圾，延长材料使用寿命</li>
                    <li>传承传统编织工艺</li>
                    <li>制作实用的家居用品</li>
                    <li>提高环保意识和动手能力</li>
                  </ul>
                </div>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="12">
            <el-card class="examples-card">
              <template #header>
                <h3>作品展示</h3>
              </template>
              <div class="examples-content">
                <div class="example-item" v-for="item in plasticWeavingExamples" :key="item.id">
                  <div class="example-image">
                    <img :src="item.image" :alt="item.title">
                  </div>
                  <div class="example-info">
                    <h4>{{ item.title }}</h4>
                    <p>{{ item.description }}</p>
                  </div>
                </div>
              </div>
            </el-card>
            
            <el-card class="share-card" style="margin-top: 20px;">
              <template #header>
                <h3>分享你的作品</h3>
              </template>
              <div class="share-content">
                <p>完成作品后分享到社区，可以获得额外积分奖励！</p>
                <el-button type="primary" @click="shareWork">分享作品</el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>
      
      <el-tab-pane label="旧衣改造" name="clothes-upcycling">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-card class="tutorial-card">
              <template #header>
                <h3>传统刺绣与旧衣改造</h3>
              </template>
              <div class="tutorial-content">
                <div class="tutorial-video">
                  <div class="video-placeholder">
                    <el-icon :size="50"><VideoCamera /></el-icon>
                    <p>视频教程</p>
                  </div>
                </div>
                <div class="tutorial-steps">
                  <h4>改造步骤：</h4>
                  <ol>
                    <li>选择需要改造的旧衣物</li>
                    <li>设计改造方案，融入传统刺绣元素</li>
                    <li>使用传统刺绣技法进行装饰</li>
                    <li>添加珠片、丝带等装饰元素</li>
                    <li>完成改造，焕发旧衣新生命</li>
                  </ol>
                </div>
                <div class="tutorial-benefits">
                  <h4>环保价值：</h4>
                  <ul>
                    <li>延长衣物使用寿命，减少纺织废料</li>
                    <li>传承传统刺绣工艺</li>
                    <li>培养创意设计能力</li>
                    <li>减少购买新衣物的消费需求</li>
                  </ul>
                </div>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="12">
            <el-card class="examples-card">
              <template #header>
                <h3>作品展示</h3>
              </template>
              <div class="examples-content">
                <div class="example-item" v-for="item in clothesUpcyclingExamples" :key="item.id">
                  <div class="example-image">
                    <img :src="item.image" :alt="item.title">
                  </div>
                  <div class="example-info">
                    <h4>{{ item.title }}</h4>
                    <p>{{ item.description }}</p>
                  </div>
                </div>
              </div>
            </el-card>
            
            <el-card class="share-card" style="margin-top: 20px;">
              <template #header>
                <h3>分享你的作品</h3>
              </template>
              <div class="share-content">
                <p>完成作品后分享到社区，可以获得额外积分奖励！</p>
                <el-button type="primary" @click="shareWork">分享作品</el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>
      
      <el-tab-pane label="废纸艺术" name="paper-art">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-card class="tutorial-card">
              <template #header>
                <h3>传统剪纸与废纸再造</h3>
              </template>
              <div class="tutorial-content">
                <div class="tutorial-video">
                  <div class="video-placeholder">
                    <el-icon :size="50"><VideoCamera /></el-icon>
                    <p>视频教程</p>
                  </div>
                </div>
                <div class="tutorial-steps">
                  <h4>制作步骤：</h4>
                  <ol>
                    <li>收集废纸、杂志等纸质材料</li>
                    <li>将纸张撕成小片，用水浸泡成纸浆</li>
                    <li>使用传统剪纸模具制作纸模</li>
                    <li>将纸浆倒入模具，压平晾干</li>
                    <li>脱模后进行装饰，制作成精美工艺品</li>
                  </ol>
                </div>
                <div class="tutorial-benefits">
                  <h4>环保价值：</h4>
                  <ul>
                    <li>回收利用废纸，减少森林砍伐</li>
                    <li>传承传统剪纸艺术</li>
                    <li>制作独特的装饰艺术品</li>
                    <li>提高废物利用意识</li>
                  </ul>
                </div>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="12">
            <el-card class="examples-card">
              <template #header>
                <h3>作品展示</h3>
              </template>
              <div class="examples-content">
                <div class="example-item" v-for="item in paperArtExamples" :key="item.id">
                  <div class="example-image">
                    <img :src="item.image" :alt="item.title">
                  </div>
                  <div class="example-info">
                    <h4>{{ item.title }}</h4>
                    <p>{{ item.description }}</p>
                  </div>
                </div>
              </div>
            </el-card>
            
            <el-card class="share-card" style="margin-top: 20px;">
              <template #header>
                <h3>分享你的作品</h3>
              </template>
              <div class="share-content">
                <p>完成作品后分享到社区，可以获得额外积分奖励！</p>
                <el-button type="primary" @click="shareWork">分享作品</el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { MagicStick, VideoCamera } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

export default {
  name: 'CulturalHeritage',
  components: {
    MagicStick,
    VideoCamera
  },
  setup() {
    const router = useRouter()
    const activeTab = ref('plastic-weaving')
    
    const plasticWeavingExamples = reactive([
      { 
        id: 1, 
        title: '塑料瓶编织花篮', 
        description: '使用废弃塑料瓶制作的传统样式花篮，美观实用', 
        image: '/images/cultural/plastic-basket.jpg' 
      },
      { 
        id: 2, 
        title: '塑料瓶收纳盒', 
        description: '融合传统竹编技法的桌面收纳盒', 
        image: '/images/cultural/plastic-storage.jpg' 
      }
    ])
    
    const clothesUpcyclingExamples = reactive([
      { 
        id: 1, 
        title: '刺绣牛仔夹克', 
        description: '在旧牛仔夹克上添加传统苏绣元素', 
        image: '/images/cultural/embroidery-jacket.jpg' 
      },
      { 
        id: 2, 
        title: '改造旗袍连衣裙', 
        description: '将两件旧旗袍改造成一件新式连衣裙', 
        image: '/images/cultural/qipao-dress.jpg' 
      }
    ])
    
    const paperArtExamples = reactive([
      { 
        id: 1, 
        title: '剪纸装饰画', 
        description: '使用废纸制作的传统剪纸装饰画', 
        image: '/images/cultural/paper-cutting.jpg' 
      },
      { 
        id: 2, 
        title: '再造纸台灯', 
        description: '废纸再造制作的创意台灯罩', 
        image: '/images/cultural/paper-lamp.jpg' 
      }
    ])
    
    // 分享作品
    const shareWork = () => {
      ElMessage.success('分享成功！获得50积分奖励')
      // 这里应该调用API提交作品并增加积分
    }
    
    // 返回上一页
    const goBack = () => {
      router.go(-1)
    }
    
    return {
      activeTab,
      plasticWeavingExamples,
      clothesUpcyclingExamples,
      paperArtExamples,
      shareWork,
      goBack
    }
  }
}
</script>

<style scoped>
.cultural-heritage {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: 100vh;
}

.intro-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.intro-card :deep(.el-card__header) {
  border-bottom: 1px solid #ebeef5;
  padding: 15px 20px;
}

.intro-card :deep(.el-card__header) h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  color: #303133;
}

.intro-content {
  padding: 20px;
  text-align: center;
  font-size: 16px;
  color: #606266;
}

.tutorial-card,
.examples-card,
.share-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.tutorial-card :deep(.el-card__header),
.examples-card :deep(.el-card__header),
.share-card :deep(.el-card__header) {
  border-bottom: 1px solid #ebeef5;
  padding: 15px 20px;
}

.tutorial-card :deep(.el-card__header) h3,
.examples-card :deep(.el-card__header) h3,
.share-card :deep(.el-card__header) h3 {
  margin: 0;
  color: #303133;
}

.tutorial-video {
  text-align: center;
  margin-bottom: 20px;
}

.video-placeholder {
  background: #f0f2f5;
  border-radius: 8px;
  padding: 30px;
  color: #909399;
}

.tutorial-steps,
.tutorial-benefits {
  margin-bottom: 20px;
}

.tutorial-steps h4,
.tutorial-benefits h4 {
  margin-bottom: 10px;
  color: #303133;
}

.tutorial-steps ol,
.tutorial-benefits ul {
  padding-left: 20px;
}

.tutorial-steps li,
.tutorial-benefits li {
  margin-bottom: 8px;
  line-height: 1.5;
}

.examples-content {
  max-height: 400px;
  overflow-y: auto;
}

.example-item {
  display: flex;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
}

.example-item:last-child {
  margin-bottom: 0;
  padding-bottom: 0;
  border-bottom: none;
}

.example-image {
  width: 100px;
  height: 100px;
  margin-right: 15px;
  border-radius: 8px;
  overflow: hidden;
}

.example-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.example-info h4 {
  margin: 0 0 10px 0;
  color: #303133;
}

.example-info p {
  margin: 0;
  color: #909399;
  font-size: 14px;
  line-height: 1.5;
}

.share-content {
  text-align: center;
}

.share-content p {
  margin-bottom: 20px;
  color: #606266;
}
</style>