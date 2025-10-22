<template>
  <div class="garbage-throw">
    <el-page-header @back="goBack" content="垃圾投掷游戏" />
    
    <el-card style="margin-top: 20px;">
      <div class="game-container">
        <div class="instructions">
          <h3>游戏说明</h3>
          <p>按下空格键投掷垃圾，系统会自动识别垃圾类型并分类</p>
        </div>
        
        <div class="game-info" v-if="currentGarbage">
          <p class="current-garbage">当前垃圾: {{ currentGarbage.name }} {{ currentGarbage.emoji }}</p>
        </div>
        
        <div class="game-area">
          <div class="bin-container">
            <div class="bin" :class="bin.category" v-for="bin in bins" :key="bin.category">
              <div class="bin-label">{{ bin.name }}</div>
              <div class="bin-icon">{{ bin.icon }}</div>
            </div>
          </div>
          
          <div class="throw-area">
            <div 
              class="garbage-item" 
              :class="{ throwing: isThrowing }"
              :style="{ left: garbagePosition + 'px' }"
              v-if="currentGarbage"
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
          >
            投掷垃圾 (空格键)
          </el-button>
          <p v-if="isThrowing">投掷中...</p>
        </div>
      </div>
    </el-card>
    
    <el-card style="margin-top: 20px;" v-if="recognitionResult">
      <div class="result-section">
        <h3>识别结果</h3>
        <div v-if="recognitionResult.success">
          <el-table :data="recognitionResult.results" style="width: 100%">
            <el-table-column prop="name" label="垃圾名称" width="180" />
            <el-table-column prop="category" label="分类" width="180" />
            <el-table-column prop="confidence" label="置信度">
              <template #default="scope">
                {{ (scope.row.confidence * 100).toFixed(2) }}%
              </template>
            </el-table-column>
            <el-table-column prop="suggestion" label="处理建议" />
          </el-table>
        </div>
        <div v-else>
          <el-alert
            :title="recognitionResult.errorMsg"
            type="error"
            show-icon
          />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script>
import { throwAPI } from '@/api/garbage'

export default {
  name: 'GarbageThrow',
  data() {
    return {
      bins: [
        { category: 'recyclable', name: '可回收垃圾', icon: '♻️' },
        { category: 'hazardous', name: '有害垃圾', icon: '☠️' },
        { category: 'kitchen', name: '厨余垃圾', icon: '🍎' },
        { category: 'other', name: '其他垃圾', icon: '🗑️' }
      ],
      garbages: [
        { name: '塑料瓶', category: '可回收垃圾', emoji: '🥤' },
        { name: '电池', category: '有害垃圾', emoji: '🔋' },
        { name: '苹果皮', category: '厨余垃圾', emoji: '🍎' },
        { name: '纸巾', category: '其他垃圾', emoji: '🧻' },
        { name: '易拉罐', category: '可回收垃圾', emoji: '🥫' },
        { name: '温度计', category: '有害垃圾', emoji: '🌡️' },
        { name: '鱼骨', category: '厨余垃圾', emoji: '🐟' },
        { name: '烟蒂', category: '其他垃圾', emoji: '🚬' }
      ],
      currentGarbage: null,
      garbagePosition: 0,
      isThrowing: false,
      recognitionResult: null
    }
  },
  mounted() {
    // 添加键盘事件监听器
    window.addEventListener('keydown', this.handleKeyDown)
    // 初始化第一个垃圾
    this.generateGarbage()
  },
  beforeUnmount() {
    // 移除键盘事件监听器
    window.removeEventListener('keydown', this.handleKeyDown)
  },
  methods: {
    goBack() {
      this.$router.go(-1)
    },
    
    handleKeyDown(event) {
      // 检测空格键
      if (event.code === 'Space' && !this.isThrowing) {
        event.preventDefault()
        this.throwGarbage()
      }
    },
    
    generateGarbage() {
      // 随机生成一个垃圾
      const randomIndex = Math.floor(Math.random() * this.garbages.length)
      this.currentGarbage = { ...this.garbages[randomIndex] }
      this.garbagePosition = 50 // 初始位置
    },
    
    throwGarbage() {
      if (this.isThrowing) return
      
      this.isThrowing = true
      this.garbagePosition = 300 // 投掷到中间位置
      
      // 模拟投掷动画
      setTimeout(() => {
        this.recognizeGarbage()
        setTimeout(() => {
          this.isThrowing = false
          this.generateGarbage()
        }, 2000)
      }, 1000)
    },
    
    async recognizeGarbage() {
      try {
        // 调用垃圾投掷识别API，传递当前垃圾的名称
        const response = await throwAPI.recognizeThrownGarbage(this.currentGarbage.name)
        this.recognitionResult = response.data
        
        // 显示识别结果
        if (response.data.success) {
          this.$message.success('垃圾识别完成！')
        } else {
          this.$message.error('识别失败: ' + response.data.errorMsg)
        }
      } catch (error) {
        this.$message.error('识别失败: ' + error.message)
        // 创建一个模拟的错误结果
        this.recognitionResult = {
          success: false,
          errorMsg: error.message
        }
      }
    },

    getSuggestion(category) {
      const suggestions = {
        '可回收垃圾': '请清洗干净后投放至可回收垃圾桶',
        '有害垃圾': '请投放至有害垃圾桶，避免污染环境',
        '厨余垃圾': '请投放至厨余垃圾桶，可用于堆肥',
        '其他垃圾': '请投放至其他垃圾桶'
      }
      return suggestions[category] || '请按规定分类投放'
    }
  }
}
</script>

<style scoped>
.garbage-throw {
  padding: 20px;
}

.game-container {
  text-align: center;
}

.instructions {
  margin-bottom: 30px;
}

.bin-container {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-bottom: 50px;
}

.bin {
  width: 120px;
  height: 120px;
  border-radius: 10px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.bin.recyclable {
  background-color: #4caf50;
  color: white;
}

.bin.hazardous {
  background-color: #f44336;
  color: white;
}

.bin.kitchen {
  background-color: #ff9800;
  color: white;
}

.bin.other {
  background-color: #9e9e9e;
  color: white;
}

.bin-label {
  font-size: 14px;
  margin-bottom: 5px;
}

.throw-area {
  position: relative;
  height: 200px;
  border: 2px dashed #ccc;
  margin: 20px 0;
  border-radius: 10px;
  background-color: #f9f9f9;
}

.garbage-item {
  position: absolute;
  font-size: 40px;
  top: 50%;
  transform: translateY(-50%);
  transition: left 1s ease-in-out;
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
}

.result-section {
  margin-top: 20px;
}

.game-info {
  background-color: #e3f2fd;
  border-radius: 4px;
  padding: 15px;
  margin-bottom: 20px;
}

.current-garbage {
  font-size: 18px;
  font-weight: bold;
  color: #1976d2;
}
</style>