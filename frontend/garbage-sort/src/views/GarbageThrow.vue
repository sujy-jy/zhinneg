<template>
  <div class="garbage-throw">
    <el-page-header @back="goBack" content="垃圾投掷游戏" />
    
    <el-card class="game-card">
      <div class="game-container">
        <div class="instructions">
          <h3>游戏说明</h3>
          <p>按下空格键投掷垃圾，或将垃圾拖拽到正确的垃圾桶中</p>
          <p class="drag-hint" v-if="currentGarbage">
            <el-tooltip content="将垃圾图标拖拽到下方对应分类的垃圾桶中" placement="top">
              <el-tag type="success" effect="dark" size="small">
                <el-icon><InfoFilled /></el-icon>
                操作提示
              </el-tag>
            </el-tooltip>
            你可以将 {{ currentGarbage.name }} 拖拽到下方对应的垃圾桶中
          </p>
        </div>
        
        <div class="game-info" v-if="currentGarbage">
          <el-alert 
            :title="`当前垃圾: ${currentGarbage.name} ${currentGarbage.emoji}`" 
            type="info" 
            show-icon
            :closable="false"
          />
        </div>
        
        <div class="score-board">
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="score-item">
                <div class="score-label">得分</div>
                <div class="score-value">{{ score }}</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="score-item">
                <div class="score-label">正确率</div>
                <div class="score-value">{{ accuracy }}%</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="score-item">
                <div class="score-label">投掷次数</div>
                <div class="score-value">{{ throwCount }}</div>
              </div>
            </el-col>
          </el-row>
        </div>
        
        <div class="game-area">
          <div class="bin-container">
            <div 
              class="bin" 
              :class="[bin.category, { 'highlight': highlightedBin === bin.category }]"
              v-for="bin in bins" 
              :key="bin.category"
              @dragover.prevent
              @drop="onBinDrop(bin.category)"
            >
              <div class="bin-label">{{ bin.name }}</div>
              <div class="bin-icon">{{ bin.icon }}</div>
            </div>
          </div>
          
          <div class="throw-area">
            <div 
              class="garbage-item" 
              :class="{ throwing: isThrowing, 'dragging': isDragging }"
              :style="{ left: garbagePosition + 'px' }"
              v-if="currentGarbage"
              draggable="true"
              @dragstart="onDragStart"
              @dragend="onDragEnd"
            >
              {{ currentGarbage.emoji }}
            </div>
          </div>
        </div>
        
        <div class="controls">
          <el-button 
            type="primary" 
            @click="throwGarbage" 
            :disabled="isThrowing"
            size="large"
            round
          >
            <el-icon><MagicStick /></el-icon>
            投掷垃圾 (空格键)
          </el-button>
          <el-button 
            type="success" 
            @click="generateGarbage"
            size="large"
            round
          >
            <el-icon><Refresh /></el-icon>
            换一个垃圾
          </el-button>
          <p v-if="isThrowing" class="throwing-text">
            <el-icon class="is-loading"><Loading /></el-icon>
            投掷中...
          </p>
        </div>
      </div>
    </el-card>
    
    <el-card class="result-card" v-if="recognitionResult || lastThrowResult">
      <div class="result-section">
        <h3>识别结果</h3>
        <div v-if="recognitionResult && recognitionResult.success">
          <el-table :data="recognitionResult.results" style="width: 100%" stripe>
            <el-table-column prop="name" label="垃圾名称" width="180" />
            <el-table-column prop="category" label="分类" width="180" />
            <el-table-column prop="confidence" label="置信度">
              <template #default="scope">
                <el-progress 
                  :percentage="Number((scope.row.confidence * 100).toFixed(0))" 
                  :status="scope.row.confidence > 0.9 ? 'success' : 'warning'"
                />
              </template>
            </el-table-column>
            <el-table-column prop="suggestion" label="处理建议" />
          </el-table>
        </div>
        <div v-else-if="recognitionResult && !recognitionResult.success">
          <el-alert
            :title="recognitionResult.errorMsg"
            type="error"
            show-icon
          />
        </div>
        
        <div class="result-feedback" v-if="lastThrowResult">
          <el-alert 
            :title="lastThrowResult.message" 
            :type="lastThrowResult.isCorrect ? 'success' : 'error'" 
            show-icon
            style="margin-top: 15px;"
            :closable="false"
          />
        </div>
      </div>
    </el-card>
    
    <el-card class="tips-card">
      <div class="game-tips">
        <h3>
          <el-icon><Lightning /></el-icon>
          垃圾分类小贴士
        </h3>
        <ul>
          <li v-for="(tip, index) in tips" :key="index">{{ tip }}</li>
        </ul>
      </div>
    </el-card>
  </div>
</template>

<script>
import { throwAPI, recordAPI, virtualWalletAPI } from '@/api/garbage'
import { InfoFilled, MagicStick, Refresh, Loading, Lightning } from '@element-plus/icons-vue'

export default {
  name: 'GarbageThrow',
  components: {
    InfoFilled,
    MagicStick,
    Refresh,
    Loading,
    Lightning
  },
  data() {
    return {
      bins: [
        { category: 'recyclable', name: '可回收垃圾', icon: '♻️' },
        { category: 'hazardous', name: '有害垃圾', icon: '☠️' },
        { category: 'kitchen', name: '厨余垃圾', icon: '🍎' },
        { category: 'other', name: '其他垃圾', icon: '🗑️' }
      ],
      garbages: [],
      tips: [
        '可回收垃圾应保持清洁干燥，避免污染',
        '有害垃圾要轻投轻放，注意防破损',
        '厨余垃圾应沥干水分，纯流质食物垃圾应直接倒进下水口',
        '其他垃圾应尽量沥干水分，难以辨识类别的生活垃圾投入其他垃圾桶',
        '废纸类垃圾应折好压平，避免污染',
        '玻璃类物品应小心轻放，避免破损'
      ],
      currentGarbage: null,
      garbagePosition: 50,
      isThrowing: false,
      isDragging: false,
      recognitionResult: null,
      score: 0,
      correctCount: 0,
      throwCount: 0,
      lastThrowResult: null,
      highlightedBin: null
    }
  },
  computed: {
    accuracy() {
      return this.throwCount > 0 ? Math.round((this.correctCount / this.throwCount) * 100) : 0
    }
  },
  mounted() {
    window.addEventListener('keydown', this.handleKeyDown)
    this.loadGarbageItems()
  },
  beforeUnmount() {
    window.removeEventListener('keydown', this.handleKeyDown)
  },
  methods: {
    goBack() {
      this.$router.go(-1)
    },
    
    async loadGarbageItems() {
      try {
        const response = await throwAPI.getAllGarbageItems()
        this.garbages = response.data.map(item => ({
          name: item.name,
          category: this.mapCategoryToBin(item.category), // 映射为英文分类
          emoji: this.getEmojiForGarbage(item.name),
          suggestion: item.suggestion
        }))
        this.generateGarbage()
      } catch (error) {
        console.error('加载垃圾数据失败:', error)
        // 使用默认数据
        this.garbages = [
          { name: '塑料瓶', category: 'recyclable', emoji: '🥤' },
          { name: '电池', category: 'hazardous', emoji: '🔋' },
          { name: '苹果皮', category: 'kitchen', emoji: '🍎' },
          { name: '纸巾', category: 'other', emoji: '🧻' },
          { name: '易拉罐', category: 'recyclable', emoji: '🥫' },
          { name: '温度计', category: 'hazardous', emoji: '🌡️' },
          { name: '鱼骨', category: 'kitchen', emoji: '🐟' },
          { name: '烟蒂', category: 'other', emoji: '🚬' }
        ]
        this.generateGarbage()
      }
    },
    
    // 将后端返回的中文分类映射为前端使用的英文分类
    mapCategoryToBin(category) {
      const categoryMap = {
        '可回收垃圾': 'recyclable',
        '有害垃圾': 'hazardous',
        '厨余垃圾': 'kitchen',
        '其他垃圾': 'other'
      }
      return categoryMap[category] || 'other'
    },
    
    getEmojiForGarbage(garbageName) {
      const emojiMap = {
        '塑料瓶': '🥤',
        '电池': '🔋',
        '苹果皮': '🍎',
        '纸巾': '🧻',
        '易拉罐': '🥫',
        '温度计': '🌡️',
        '鱼骨': '🐟',
        '烟蒂': '🚬',
        '废灯管': '💡',
        '剩菜': '🍛',
        '报纸': '📰',
        '陶瓷': '🍵'
      }
      return emojiMap[garbageName] || '🗑️'
    },
    
    handleKeyDown(event) {
      if (event.code === 'Space' && !this.isThrowing) {
        event.preventDefault()
        this.throwGarbage()
      }
    },
    
    generateGarbage() {
      if (this.garbages.length === 0) return
      const randomIndex = Math.floor(Math.random() * this.garbages.length)
      this.currentGarbage = { ...this.garbages[randomIndex] }
      this.garbagePosition = 50
    },
    
    throwGarbage() {
      if (this.isThrowing || !this.currentGarbage) return
      
      this.isThrowing = true
      this.garbagePosition = 300
      
      setTimeout(() => {
        this.recognizeGarbage()
        setTimeout(() => {
          this.isThrowing = false
          this.generateGarbage()
        }, 2000)
      }, 1000)
    },
    
    async recognizeGarbage() {
      if (!this.currentGarbage) return
      
      try {
        // 获取当前登录用户的ID
        const userId = localStorage.getItem('userId') || 'anonymous';
        const response = await throwAPI.recognizeThrownGarbage(this.currentGarbage.name, userId)
        this.recognitionResult = response.data
        
        if (response.data.success) {
          // 自动判断投放是否正确（仅用于按键投掷的情况）
          this.throwCount++
          const result = response.data.results[0]
          const isCorrect = this.mapCategoryToBin(result.category) === this.currentGarbage.category
          
          if (isCorrect) {
            this.correctCount++
            this.score += 10
            try {
              await virtualWalletAPI.addBalance(10)
              this.$message.success('正确投掷奖励：+10环保币已入账')
            } catch (e) {
              this.$message.warning('环保币发放失败，请稍后重试')
            }
            this.lastThrowResult = {
              isCorrect: true,
              message: `正确！${this.currentGarbage.name} 属于${this.getBinName(this.currentGarbage.category)}，获得10分！`
            }
          } else {
            this.lastThrowResult = {
              isCorrect: false,
              message: `错误！${this.currentGarbage.name} 应该属于${this.getBinName(this.currentGarbage.category)}，但被识别为${result.category}`
            }
          }
          
          this.$message.success('垃圾识别完成！')
        } else {
          this.$message.error('识别失败: ' + response.data.errorMsg)
        }
      } catch (error) {
        this.$message.error('识别失败: ' + error.message)
        this.recognitionResult = {
          success: false,
          errorMsg: error.message
        }
      }
    },
    
    onDragStart() {
      this.isDragging = true
      this.highlightedBin = this.currentGarbage.category
    },
    
    onDragEnd() {
      this.isDragging = false
      this.highlightedBin = null
    },
    
    onBinDrop(binCategory) {
      this.isDragging = false
      this.highlightedBin = null
      
      if (this.isThrowing || !this.currentGarbage) return
      
      this.isThrowing = true
      this.garbagePosition = 300
      
      // 判断投放是否正确
      const isCorrect = binCategory === this.currentGarbage.category
      
      setTimeout(() => {
        // 显示投放反馈
        if (isCorrect) {
          this.correctCount++
          this.score += 10
          ;(async () => {
            try {
              await virtualWalletAPI.addBalance(10)
              this.$message.success('正确投掷奖励：+10环保币已入账')
            } catch (e) {
              this.$message.warning('环保币发放失败，请稍后重试')
            }
          })()
          this.$message.success(`正确投放！${this.currentGarbage.name} 属于${this.getBinName(this.currentGarbage.category)}`)
          this.lastThrowResult = {
            isCorrect: true,
            message: `正确投放！${this.currentGarbage.name} 属于${this.getBinName(this.currentGarbage.category)}，获得10分！`
          }
        } else {
          this.$message.error(`投放错误！${this.currentGarbage.name} 应该属于${this.getBinName(this.currentGarbage.category)}，而不是${this.getBinName(binCategory)}`)
          this.lastThrowResult = {
            isCorrect: false,
            message: `投放错误！${this.currentGarbage.name} 应该属于${this.getBinName(this.currentGarbage.category)}，而不是${this.getBinName(binCategory)}`
          }
        }
        
        this.throwCount++
        
        // 显示识别结果
        this.recognizeGarbageWithoutScoring()
        
        setTimeout(() => {
          this.isThrowing = false
          this.generateGarbage()
        }, 2000)
      }, 1000)
    },
    
    async recognizeGarbageWithoutScoring() {
      if (!this.currentGarbage) return
      
      try {
        // 获取当前登录用户的ID
        const userId = localStorage.getItem('userId') || 'anonymous';
        const response = await throwAPI.recognizeThrownGarbage(this.currentGarbage.name, userId)
        this.recognitionResult = response.data
        
        // 保存记录到服务器（如果用户已登录）
        if (userId && userId !== 'anonymous') {
          const record = {
            userId,
            garbageName: this.currentGarbage.name,
            category: this.getBinName(this.currentGarbage.category),
            confidence: 1.0,
            description: '',
            processingMethod: '',
            carbonReduction: 0.1,
            recyclingValue: 0,
            carbonReductionCoefficient: 0.1,
            degradationTime: null,
            environmentalTip: ''
          }
          
          try {
            await recordAPI.saveRecord(record)
            console.log('记录保存成功')
          } catch (error) {
            console.error('记录保存失败:', error)
          }
        }
        
        if (!response.data.success) {
          this.$message.error('识别失败: ' + response.data.errorMsg)
        }
      } catch (error) {
        this.$message.error('识别失败: ' + error.message)
        this.recognitionResult = {
          success: false,
          errorMsg: error.message
        }
      }
    },
    
    getBinName(category) {
      const binMap = {
        'recyclable': '可回收垃圾',
        'hazardous': '有害垃圾',
        'kitchen': '厨余垃圾',
        'other': '其他垃圾'
      }
      return binMap[category] || category
    }
  }
}
</script>

<style scoped>
.garbage-throw {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: 100vh;
}

.game-card, .result-card, .tips-card {
  margin-top: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.game-container {
  text-align: center;
}

.instructions {
  margin-bottom: 20px;
}

.instructions h3 {
  color: #303133;
  margin-bottom: 10px;
}

.drag-hint {
  color: #409eff;
  font-weight: bold;
  margin-top: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.game-info {
  margin-bottom: 20px;
}

.score-board {
  margin-bottom: 20px;
}

.score-item {
  background: linear-gradient(135deg, #ecf5ff 0%, #d9ecff 100%);
  border-radius: 8px;
  padding: 15px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.score-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 5px;
}

.score-value {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
}

.bin-container {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-bottom: 50px;
  flex-wrap: wrap;
}

.bin {
  width: 120px;
  height: 120px;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  cursor: pointer;
}

.bin:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.15);
}

.bin.highlight {
  transform: scale(1.1);
  box-shadow: 0 0 20px rgba(64, 158, 255, 0.5);
}

.bin.recyclable {
  background: linear-gradient(135deg, #67c23a 0%, #95de64 100%);
  color: white;
}

.bin.hazardous {
  background: linear-gradient(135deg, #f56c6c 0%, #fab6b6 100%);
  color: white;
}

.bin.kitchen {
  background: linear-gradient(135deg, #ff9800 0%, #ffc947 100%);
  color: white;
}

.bin.other {
  background: linear-gradient(135deg, #909399 0%, #c0c4cc 100%);
  color: white;
}

.bin-label {
  font-size: 14px;
  margin-bottom: 5px;
  font-weight: bold;
}

.throw-area {
  position: relative;
  height: 200px;
  border: 2px dashed #c0c4cc;
  margin: 20px 0;
  border-radius: 12px;
  background-color: #f4f4f5;
  background-image: radial-gradient(circle, #e9e9eb 1px, transparent 1px);
  background-size: 20px 20px;
}

.garbage-item {
  position: absolute;
  font-size: 40px;
  top: 50%;
  transform: translateY(-50%);
  transition: left 1s ease-in-out;
  cursor: grab;
  user-select: none;
}

.garbage-item:active {
  cursor: grabbing;
}

.garbage-item.dragging {
  opacity: 0.8;
  transform: translateY(-50%) scale(1.2);
}

.garbage-item.throwing {
  animation: throwAnimation 1s ease-in-out;
}

@keyframes throwAnimation {
  0% {
    transform: translateY(-50%) scale(1);
  }
  50% {
    transform: translateY(-100%) scale(1.2);
  }
  100% {
    transform: translateY(-50%) scale(1);
  }
}

.controls {
  margin-top: 30px;
  display: flex;
  justify-content: center;
  gap: 20px;
  flex-wrap: wrap;
  align-items: center;
}

.throwing-text {
  color: #409eff;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 5px;
}

.result-section h3 {
  color: #303133;
  margin-bottom: 15px;
}

.game-tips h3 {
  color: #303133;
  margin-bottom: 15px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.game-tips ul {
  padding-left: 20px;
}

.game-tips li {
  margin-bottom: 10px;
  color: #606266;
}

@media (max-width: 768px) {
  .bin-container {
    gap: 10px;
  }
  
  .bin {
    width: 100px;
    height: 100px;
    font-size: 20px;
  }
  
  .controls {
    flex-direction: column;
  }
  
  .controls .el-button {
    width: 100%;
  }
}
</style>
