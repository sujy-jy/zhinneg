<template>
  <div class="garbage-game-container">
    <!-- 顶部状态栏 -->
    <div class="game-header">
      <div class="header-left">
        <el-button circle plain @click="goBack" class="back-btn">
          <el-icon><Back /></el-icon>
        </el-button>
        <div class="level-badge">
          <span class="level-icon">🏆</span>
          <span class="level-text">Lv.{{ level }} {{ levelTitle }}</span>
        </div>
      </div>
      
      <div class="header-center">
        <div class="score-panel">
          <div class="score-label">SCORE</div>
          <div class="score-number" :class="{ 'score-pop': scorePop }">{{ score }}</div>
        </div>
      </div>
      
      <div class="header-right">
        <el-tooltip content="游戏说明" placement="bottom">
          <el-button circle plain @click="showGuide = true">
            <el-icon><QuestionFilled /></el-icon>
          </el-button>
        </el-tooltip>
      </div>
    </div>

    <!-- 连击显示 -->
    <div class="combo-container" v-if="streakCount > 1">
      <div class="combo-text" :class="{ 'combo-pulse': comboPulse }">
        <span class="combo-count">{{ streakCount }}</span>
        <span class="combo-label">COMBO!</span>
      </div>
    </div>

    <!-- 游戏主区域 -->
    <div class="game-main-area" ref="gameArea">
      <!-- 垃圾桶区域 -->
      <div class="bins-wrapper">
        <div 
          class="bin-item" 
          v-for="bin in bins" 
          :key="bin.category"
          :class="[
            bin.category, 
            { 'bin-active': activeBin === bin.category },
            { 'bin-shake': shakeBin === bin.category },
            { 'bin-eat': eatBin === bin.category }
          ]"
          ref="binRefs"
          :data-category="bin.category"
        >
          <div class="bin-lid"></div>
          <div class="bin-body">
            <div class="bin-icon">{{ bin.icon }}</div>
            <div class="bin-name">{{ bin.name }}</div>
          </div>
          <div class="bin-particle" v-if="eatBin === bin.category">✨</div>
        </div>
      </div>

      <!-- 投掷区域 & 垃圾生成 -->
      <div class="throw-zone">
        <div class="garbage-spawner" v-if="currentGarbage">
          <div 
            class="garbage-draggable"
            :class="{ 
              'is-dragging': isDragging,
              'garbage-appear': !isDragging && !isThrowing
            }"
            :style="garbageStyle"
            @mousedown="startDrag"
            @touchstart.prevent="startDrag"
          >
            <div class="garbage-emoji">{{ currentGarbage.emoji }}</div>
            <div class="garbage-name">{{ currentGarbage.name }}</div>
          </div>
          <div class="spawn-platform"></div>
        </div>
        
        <div class="empty-state" v-else>
          <el-button type="primary" round size="large" @click="generateGarbage" :loading="loading">
            <el-icon><Refresh /></el-icon> 下一个垃圾
          </el-button>
        </div>
      </div>
    </div>

    <!-- 反馈提示弹窗 -->
    <div class="feedback-toast" :class="feedback.type" v-if="feedback.show">
      <div class="feedback-icon">{{ feedback.icon }}</div>
      <div class="feedback-text">{{ feedback.message }}</div>
    </div>

    <!-- 游戏说明弹窗 -->
    <el-dialog v-model="showGuide" title="游戏说明" width="90%" class="game-guide-dialog">
      <div class="guide-content">
        <div class="guide-item">
          <div class="guide-icon">👆</div>
          <p>拖动垃圾到对应的垃圾桶</p>
        </div>
        <div class="guide-item">
          <div class="guide-icon">🔥</div>
          <p>连续答对获得连击分数加成</p>
        </div>
        <div class="guide-item">
          <div class="guide-icon">💰</div>
          <p>每次正确分类 +10 环保币</p>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { throwAPI, recordAPI, virtualWalletAPI } from '@/api/garbage'
import { Back, QuestionFilled, Refresh } from '@element-plus/icons-vue'

export default {
  name: 'GarbageThrow',
  components: {
    Back,
    QuestionFilled,
    Refresh
  },
  data() {
    return {
      // 游戏状态
      score: 0,
      streakCount: 0,
      level: 1,
      correctCount: 0,
      throwCount: 0,
      
      // 数据
      bins: [
        { category: 'recyclable', name: '可回收', icon: '♻️' },
        { category: 'hazardous', name: '有害', icon: '☠️' },
        { category: 'kitchen', name: '厨余', icon: '🍎' },
        { category: 'other', name: '其他', icon: '🗑️' }
      ],
      garbages: [],
      currentGarbage: null,
      
      // 交互状态
      isDragging: false,
      isThrowing: false,
      dragOffset: { x: 0, y: 0 },
      dragPosition: { x: 0, y: 0 },
      startPosition: { x: 0, y: 0 },
      activeBin: null, // 当前悬停的垃圾桶
      
      // 动画状态
      scorePop: false,
      comboPulse: false,
      shakeBin: null,
      eatBin: null,
      loading: false,
      
      // UI控制
      showGuide: false,
      feedback: {
        show: false,
        type: '',
        message: '',
        icon: ''
      }
    }
  },
  computed: {
    levelTitle() {
      if (this.level < 3) return '新手'
      if (this.level < 5) return '熟练工'
      if (this.level < 10) return '环保达人'
      return '分类大师'
    },
    garbageStyle() {
      if (this.isDragging) {
        return {
          transform: `translate(${this.dragPosition.x - this.startPosition.x}px, ${this.dragPosition.y - this.startPosition.y}px) scale(1.2) rotate(5deg)`,
          cursor: 'grabbing',
          zIndex: 100,
          transition: 'none'
        }
      }
      return {}
    }
  },
  mounted() {
    this.loadGarbageItems()
    window.addEventListener('mouseup', this.endDrag)
    window.addEventListener('touchend', this.endDrag)
    window.addEventListener('mousemove', this.onDragMove)
    window.addEventListener('touchmove', this.onDragMove, { passive: false })
  },
  beforeUnmount() {
    window.removeEventListener('mouseup', this.endDrag)
    window.removeEventListener('touchend', this.endDrag)
    window.removeEventListener('mousemove', this.onDragMove)
    window.removeEventListener('touchmove', this.onDragMove)
  },
  methods: {
    goBack() {
      this.$router.go(-1)
    },
    
    async loadGarbageItems() {
      this.loading = true
      try {
        const response = await throwAPI.getAllGarbageItems()
        this.garbages = response.data.map(item => ({
          name: item.name,
          category: this.mapCategoryToBin(item.category),
          emoji: this.getEmojiForGarbage(item.name),
          suggestion: item.suggestion
        }))
        this.generateGarbage()
      } catch (error) {
        console.error('加载垃圾数据失败:', error)
        // 备用数据
        this.garbages = [
          { name: '塑料瓶', category: 'recyclable', emoji: '🥤' },
          { name: '电池', category: 'hazardous', emoji: '🔋' },
          { name: '苹果皮', category: 'kitchen', emoji: '🍎' },
          { name: '纸巾', category: 'other', emoji: '🧻' },
          { name: '易拉罐', category: 'recyclable', emoji: '🥫' },
          { name: '快递盒', category: 'recyclable', emoji: '📦' },
          { name: '剩菜', category: 'kitchen', emoji: '🍲' },
          { name: '过期药', category: 'hazardous', emoji: '💊' }
        ]
        this.generateGarbage()
      } finally {
        this.loading = false
      }
    },
    
    generateGarbage() {
      if (this.garbages.length === 0) return
      
      // 简单的随机算法，尽量不重复上一个
      let nextGarbage
      do {
        const index = Math.floor(Math.random() * this.garbages.length)
        nextGarbage = this.garbages[index]
      } while (this.currentGarbage && nextGarbage.name === this.currentGarbage.name && this.garbages.length > 1)
      
      this.currentGarbage = { ...nextGarbage }
      
      // 重置位置
      this.dragPosition = { x: 0, y: 0 }
      this.startPosition = { x: 0, y: 0 }
    },
    
    // 拖拽逻辑
    startDrag(event) {
      if (this.isThrowing) return
      
      this.isDragging = true
      
      const clientX = event.clientX || event.touches[0].clientX
      const clientY = event.clientY || event.touches[0].clientY
      
      // 记录初始点击位置
      this.startPosition = { x: clientX, y: clientY }
      this.dragPosition = { x: clientX, y: clientY }
      
      // 获取元素相对于点击位置的偏移（为了保持抓取点不变，暂时简化为中心抓取）
    },
    
    onDragMove(event) {
      if (!this.isDragging) return
      
      event.preventDefault() // 防止滚动
      
      const clientX = event.clientX || (event.touches ? event.touches[0].clientX : 0)
      const clientY = event.clientY || (event.touches ? event.touches[0].clientY : 0)
      
      this.dragPosition = { x: clientX, y: clientY }
      
      // 检测碰撞
      this.checkCollision(clientX, clientY)
    },
    
    endDrag() {
      if (!this.isDragging) return
      this.isDragging = false
      
      if (this.activeBin) {
        this.handleThrow(this.activeBin)
      } else {
        // 回弹效果由 CSS transition 处理（移除 transform 即可）
        this.activeBin = null
      }
    },
    
    checkCollision(x, y) {
      // 获取所有垃圾桶的位置
      const binElements = document.querySelectorAll('.bin-item')
      let found = null
      
      binElements.forEach(el => {
        const rect = el.getBoundingClientRect()
        // 简单的矩形碰撞检测
        if (x >= rect.left && x <= rect.right && y >= rect.top && y <= rect.bottom) {
          found = el.getAttribute('data-category')
        }
      })
      
      this.activeBin = found
    },
    
    async handleThrow(targetBinCategory) {
      if (this.isThrowing || !this.currentGarbage) return
      this.isThrowing = true
      
      const isCorrect = targetBinCategory === this.currentGarbage.category
      
      // 动画反馈
      if (isCorrect) {
        this.handleCorrectThrow(targetBinCategory)
      } else {
        this.handleWrongThrow(targetBinCategory)
      }
      
      // 记录数据
      this.throwCount++
      this.recordThrow(isCorrect)
      
      // 延迟后生成下一个
      setTimeout(() => {
        this.isThrowing = false
        this.generateGarbage()
        this.eatBin = null
        this.shakeBin = null
        this.activeBin = null
      }, 1500)
    },
    
    handleCorrectThrow(category) {
      this.eatBin = category
      this.score += 10 + (this.streakCount * 2) // 连击加分
      this.streakCount++
      this.correctCount++
      
      // 升级检测
      if (this.score > this.level * 100) {
        this.level++
        this.showFeedback('success', '升级啦！', '🎉')
      } else {
        // 连击特效
        if (this.streakCount > 1) {
          this.comboPulse = true
          setTimeout(() => { this.comboPulse = false }, 300)
        }
      }
      
      // 分数跳动动画
      this.scorePop = true
      setTimeout(() => { this.scorePop = false }, 300)

      // 奖励环保币和积分
      this.rewardUser(10, 5, '垃圾投掷游戏')
    },

    // 发放奖励（环保币 + 积分）
    async rewardUser(coins, points, source) {
      const userId = localStorage.getItem('userId')
      if (!userId || userId === 'anonymous') {
        console.log('[GarbageThrow] 未登录用户，跳过奖励发放')
        return
      }

      try {
        // 发放环保币
        const coinRes = await virtualWalletAPI.addBalance(coins)
        console.log(`[GarbageThrow] 发放 ${coins} 环保币成功:`, coinRes.data)

        // 发放积分
        const pointRes = await virtualWalletAPI.addPoints(points, source)
        console.log(`[GarbageThrow] 发放 ${points} 积分成功:`, pointRes.data)

        // 触发钱包更新事件，通知其他组件刷新
        window.dispatchEvent(new CustomEvent('ecoCoinUpdate', {
          detail: { coins, points, source, timestamp: Date.now() }
        }))

        // 显示奖励提示
        this.$message.success(`获得 ${coins} 环保币和 ${points} 积分！`)
      } catch (error) {
        console.error('[GarbageThrow] 奖励发放失败:', error)
      }
    },
    
    handleWrongThrow(category) {
      this.shakeBin = category
      this.streakCount = 0
      this.showFeedback('error', '分类错误', '❌')
      
      // 错误提示
      const correctBinName = this.getBinName(this.currentGarbage.category)
      setTimeout(() => {
         this.$message.warning({
           message: `${this.currentGarbage.name} 属于 ${correctBinName}`,
           duration: 2000
         })
      }, 500)
    },
    
    showFeedback(type, message, icon) {
      this.feedback = { show: true, type, message, icon }
      setTimeout(() => {
        this.feedback.show = false
      }, 1500)
    },
    
    async recordThrow(isCorrect) {
      const userId = localStorage.getItem('userId') || 'anonymous'
      if (userId === 'anonymous') return
      
      try {
        await throwAPI.recognizeThrownGarbage(this.currentGarbage.name, userId)
      } catch (e) {
        console.error('记录失败', e)
      }
    },
    
    // 辅助方法
    mapCategoryToBin(category) {
      const map = {
        '可回收垃圾': 'recyclable',
        '有害垃圾': 'hazardous',
        '厨余垃圾': 'kitchen',
        '其他垃圾': 'other'
      }
      return map[category] || 'other'
    },
    
    getEmojiForGarbage(name) {
      const emojiMap = {
        '塑料瓶': '🥤', '电池': '🔋', '苹果皮': '🍎', '纸巾': '🧻',
        '易拉罐': '🥫', '温度计': '🌡️', '鱼骨': '🐟', '烟蒂': '🚬',
        '废灯管': '💡', '剩菜': '🍛', '报纸': '📰', '陶瓷': '🍵',
        '纸箱': '📦', '西瓜皮': '🍉', '过期药': '💊'
      }
      return emojiMap[name] || '🗑️'
    },
    
    getBinName(category) {
      const map = {
        'recyclable': '可回收垃圾',
        'hazardous': '有害垃圾',
        'kitchen': '厨余垃圾',
        'other': '其他垃圾'
      }
      return map[category] || category
    }
  }
}
</script>

<style scoped>
/* 全局容器 */
.garbage-game-container {
  position: relative;
  width: 100%;
  height: 100vh;
  min-height: 600px;
  /* 绿色环保主题渐变 */
  background: linear-gradient(180deg, #a8e6cf 0%, #dcedc1 100%);
  overflow: hidden;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  user-select: none;
}

/* 顶部栏 */
.game-header {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 80px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  box-sizing: border-box;
  z-index: 10;
}

.header-left, .header-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.level-badge {
  background: rgba(255, 255, 255, 0.9);
  padding: 6px 12px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  gap: 5px;
  box-shadow: 0 2px 5px rgba(0,0,0,0.1);
  font-weight: bold;
  color: #333;
}

.score-panel {
  background: #fff;
  padding: 5px 20px;
  border-radius: 15px;
  text-align: center;
  box-shadow: 0 4px 0 #ddd;
  min-width: 100px;
}

.score-label {
  font-size: 10px;
  color: #999;
  letter-spacing: 1px;
}

.score-number {
  font-size: 24px;
  font-weight: 800;
  color: #409EFF;
  transition: transform 0.1s;
}

.score-pop {
  transform: scale(1.5);
  color: #FF9800;
}

/* 连击特效 */
.combo-container {
  position: absolute;
  top: 100px;
  right: 20px;
  pointer-events: none;
  z-index: 5;
}

.combo-text {
  font-size: 20px;
  color: #FF5722;
  font-weight: 900;
  text-shadow: 2px 2px 0 #fff;
  transform: rotate(-10deg);
  transition: transform 0.1s;
}

.combo-count {
  font-size: 40px;
  margin-right: 5px;
}

.combo-pulse {
  transform: rotate(-10deg) scale(1.3);
}

/* 游戏主区域 */
.game-main-area {
  position: absolute;
  top: 80px;
  bottom: 0;
  width: 100%;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding-bottom: 40px;
  box-sizing: border-box;
}

/* 垃圾桶区域 */
.bins-wrapper {
  display: flex;
  justify-content: center;
  align-items: flex-end;
  gap: 15px;
  height: 50%;
  padding: 0 10px;
}

.bin-item {
  position: relative;
  width: 22%;
  max-width: 120px;
  height: 140px;
  background: #fff;
  border-radius: 10px 10px 5px 5px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-end;
  padding-bottom: 10px;
  transition: transform 0.2s, filter 0.2s;
  box-shadow: 0 5px 15px rgba(0,0,0,0.2);
}

.bin-lid {
  position: absolute;
  top: -10px;
  left: -5%;
  width: 110%;
  height: 20px;
  background: inherit;
  border-radius: 10px;
  transform-origin: left bottom;
  transition: transform 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  z-index: 2;
  box-shadow: 0 -2px 5px rgba(0,0,0,0.1);
}

.bin-body {
  text-align: center;
  z-index: 1;
}

.bin-icon {
  font-size: 40px;
  margin-bottom: 5px;
}

.bin-name {
  font-size: 12px;
  font-weight: bold;
  color: #fff;
  background: rgba(0,0,0,0.2);
  padding: 2px 8px;
  border-radius: 10px;
}

/* 垃圾桶颜色与状态 */
.bin-item.recyclable { background: #409EFF; border-bottom: 5px solid #2b7bc4; }
.bin-item.recyclable .bin-lid { background: #409EFF; }

.bin-item.hazardous { background: #F56C6C; border-bottom: 5px solid #c74646; }
.bin-item.hazardous .bin-lid { background: #F56C6C; }

.bin-item.kitchen { background: #67C23A; border-bottom: 5px solid #488f24; }
.bin-item.kitchen .bin-lid { background: #67C23A; }

.bin-item.other { background: #909399; border-bottom: 5px solid #66686d; }
.bin-item.other .bin-lid { background: #909399; }

/* 交互状态样式 */
.bin-active {
  transform: scale(1.05);
  filter: brightness(1.1);
}

.bin-active .bin-lid {
  transform: rotate(-45deg);
}

.bin-shake {
  animation: shake 0.5s cubic-bezier(.36,.07,.19,.97) both;
}

.bin-eat {
  animation: rubberBand 0.6s;
}

.bin-eat .bin-lid {
  animation: openClose 0.6s;
}

/* 投掷区域 */
.throw-zone {
  height: 40%;
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
}

.garbage-spawner {
  position: relative;
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
}

.spawn-platform {
  position: absolute;
  bottom: 20px;
  width: 100px;
  height: 10px;
  background: rgba(0,0,0,0.1);
  border-radius: 50%;
  filter: blur(2px);
}

.garbage-draggable {
  position: relative; /* 初始相对定位，拖拽时通过 transform 移动 */
  width: 80px;
  height: 80px;
  background: #fff;
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  box-shadow: 0 5px 15px rgba(0,0,0,0.15);
  cursor: grab;
  touch-action: none; /* 防止触摸滚动 */
}

.garbage-emoji {
  font-size: 40px;
  pointer-events: none;
}

.garbage-name {
  font-size: 12px;
  color: #666;
  pointer-events: none;
}

.garbage-appear {
  animation: popIn 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}

/* 动画定义 */
@keyframes shake {
  10%, 90% { transform: translate3d(-1px, 0, 0); }
  20%, 80% { transform: translate3d(2px, 0, 0); }
  30%, 50%, 70% { transform: translate3d(-4px, 0, 0); }
  40%, 60% { transform: translate3d(4px, 0, 0); }
}

@keyframes popIn {
  0% { opacity: 0; transform: scale(0); }
  100% { opacity: 1; transform: scale(1); }
}

@keyframes rubberBand {
  0% { transform: scale3d(1, 1, 1); }
  30% { transform: scale3d(1.25, 0.75, 1); }
  40% { transform: scale3d(0.75, 1.25, 1); }
  50% { transform: scale3d(1.15, 0.85, 1); }
  65% { transform: scale3d(0.95, 1.05, 1); }
  75% { transform: scale3d(1.05, 0.95, 1); }
  100% { transform: scale3d(1, 1, 1); }
}

@keyframes openClose {
  0% { transform: rotate(0); }
  20% { transform: rotate(-60deg); }
  100% { transform: rotate(0); }
}

/* 反馈 Toast */
.feedback-toast {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background: rgba(0, 0, 0, 0.8);
  color: white;
  padding: 20px 40px;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  z-index: 1000;
  animation: fadeInOut 1.5s forwards;
}

.feedback-toast.success { background: rgba(103, 194, 58, 0.9); }
.feedback-toast.error { background: rgba(245, 108, 108, 0.9); }

.feedback-icon { font-size: 40px; }
.feedback-text { font-size: 18px; font-weight: bold; }

@keyframes fadeInOut {
  0% { opacity: 0; transform: translate(-50%, -40%); }
  20% { opacity: 1; transform: translate(-50%, -50%); }
  80% { opacity: 1; transform: translate(-50%, -50%); }
  100% { opacity: 0; transform: translate(-50%, -60%); }
}

/* 适配移动端 */
@media (max-width: 480px) {
  .bin-item { height: 100px; }
  .bin-icon { font-size: 30px; }
  .garbage-draggable { width: 70px; height: 70px; }
}
</style>
