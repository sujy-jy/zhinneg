<template>
  <div class="login-container">
    <div class="eco-overlay"></div>
    <div class="leaf-particles"></div>
    <div class="login-content">
      <div class="eco-scene">
        <div 
          class="sapling" 
          :class="{ 'sway': isSwaying, 'grow': isLoggedIn }"
          @mouseenter="handleSaplingHover"
        ></div>
        <div 
          class="garbage-bin"
          @mouseenter="handleBinHover"
        >
          <div class="bin-lid" :class="{ 'open': isBinOpen }"></div>
          <div class="bin-slot"></div>
          <div class="bin-body"></div>
          <div class="garbage" :class="{ 'dropping': isDropping }"></div>
        </div>
        <p class="eco-message" ref="messageEl"></p>
      </div>
      
      <el-card class="login-card">
        <div slot="header">
          <h2>绿源智分</h2>
        </div>
        <el-form :model="loginForm" :rules="loginRules" ref="loginForm" class="login-form">
          <el-form-item label="用户名" prop="username">
            <el-input 
              v-model="loginForm.username" 
              placeholder="请输入用户名"
              class="eco-input"
              @focus="handleInputFocus"
              @blur="handleInputBlur"
            ></el-input>
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input 
              v-model="loginForm.password" 
              type="password" 
              placeholder="请输入密码"
              class="eco-input"
              @focus="handleInputFocus"
              @blur="handleInputBlur"
            ></el-input>
          </el-form-item>
          <el-form-item>
            <el-button 
              type="primary" 
              @click="handleLogin" 
              :loading="loading"
              class="eco-button"
            >
              <span v-if="!loading">登录</span>
              <div v-else class="tree-loader">
                <div class="tree-sapling"></div>
              </div>
            </el-button>
            <el-button @click="goToRegister" class="eco-secondary-button">注册</el-button>
          </el-form-item>
        </el-form>
        
        <div class="eco-footer">
          <a href="#" class="eco-link">忘记密码？</a>
          <a href="#" class="eco-link" @click="goToRegister">注册新账户</a>
        </div>
      </el-card>
    </div>
    
    <!-- 树叶飘落动画 -->
    <div class="leaf-container" v-if="showLeafAnimation">
      <div class="leaf leaf-1"></div>
      <div class="leaf leaf-2"></div>
      <div class="leaf leaf-3"></div>
    </div>
  </div>
</template>

<script>
import { userAPI } from '@/api/garbage'

export default {
  name: 'Login',
  data() {
    return {
      loginForm: {
        username: '',
        password: ''
      },
      loginRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' }
        ]
      },
      loading: false,
      isSwaying: true,
      isDropping: false,
      showLeafAnimation: false,
      isBinOpen: false,
      isLoggedIn: false,
      currentMessage: "你的每一次分类，都在让这里更生动",
      typedMessage: "",
      messageIndex: 0,
      typingSpeed: 50,
      typingTimer: null
    }
  },
  methods: {
    handleLogin() {
      this.$refs.loginForm.validate(async (valid) => {
        if (valid) {
          this.loading = true
          try {
            const response = await userAPI.login(this.loginForm)
            if (response.data.success) {
              this.$message.success('登录成功')
              // 显示树叶飘落动画
              this.showLeafAnimation = true
              this.isLoggedIn = true
              // 保存登录状态
              localStorage.setItem('isLoggedIn', 'true')
              localStorage.setItem('username', this.loginForm.username)
              localStorage.setItem('userId', response.data.userId)
              localStorage.setItem('role', response.data.role || 'RESIDENT')
              if (response.data.communityId) {
                localStorage.setItem('communityId', response.data.communityId)
              }
              if (response.data.token) {
                localStorage.setItem('token', response.data.token)
              }
              // 延迟跳转以显示动画
              setTimeout(() => {
                const role = localStorage.getItem('role')
                if (role === 'COMMUNITY_ADMIN') {
                  this.$router.push('/admin-home')
                } else if (role === 'SUPER_ADMIN') {
                  this.$router.push('/super-admin')
                } else {
                  this.$router.push('/home')
                }
              }, 1500)
            } else {
              this.$message.error(response.data.errorMsg || '登录失败')
              // 播放错误动画
              this.playErrorAnimation()
            }
          } catch (error) {
            this.$message.error('登录失败: ' + (error.response?.data?.errorMsg || error.message))
            // 播放错误动画
            this.playErrorAnimation()
          } finally {
            this.loading = false
          }
        }
      })
    },
    goToRegister() {
      this.$router.push('/register')
    },
    handleSaplingHover() {
      this.isSwaying = true
    },
    handleBinHover() {
      this.isBinOpen = true
      setTimeout(() => {
        this.isBinOpen = false
      }, 1000)
    },
    handleInputFocus(event) {
      const input = event.target.querySelector('.el-input__inner')
      if (input) {
        input.classList.add('focused')
      }
    },
    handleInputBlur(event) {
      const input = event.target.querySelector('.el-input__inner')
      if (input) {
        input.classList.remove('focused')
      }
    },
    playErrorAnimation() {
      const buttons = document.querySelectorAll('.eco-button, .eco-secondary-button')
      buttons.forEach(button => {
        button.classList.add('error-shake')
        setTimeout(() => {
          button.classList.remove('error-shake')
        }, 300)
      })
    },
    typeMessage() {
      if (this.messageIndex < this.currentMessage.length) {
        this.typedMessage += this.currentMessage.charAt(this.messageIndex)
        // 检查ref是否存在再设置innerText
        if (this.$refs.messageEl) {
          this.$refs.messageEl.innerText = this.typedMessage
        }
        this.messageIndex++
        this.typingTimer = setTimeout(this.typeMessage, this.typingSpeed)
      }
    },
    changeMessage(newMessage) {
      clearTimeout(this.typingTimer)
      this.typedMessage = ""
      this.messageIndex = 0
      this.currentMessage = newMessage
      this.typeMessage()
    }
  },
  mounted() {
    // 定时触发垃圾投放动画
    setInterval(() => {
      this.isDropping = true
      setTimeout(() => {
        this.isDropping = false
      }, 2000)
    }, 5000)
    
    // 初始化打字机动效
    this.typeMessage()
    
    // 定时更换标语
    setTimeout(() => {
      this.changeMessage("准备好为环境助力了吗？")
    }, 8000)
  },
  beforeDestroy() {
    clearTimeout(this.typingTimer)
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: linear-gradient(135deg, #8ea6a2 0%, #f0e6d2 100%);
  position: relative;
  overflow: hidden;
  animation: bgNoise 30s infinite linear;
}

@keyframes bgNoise {
  0% { 
    background-position: 0 0;
  }
  100% { 
    background-position: 100vw 100vh;
  }
}

.eco-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: url("data:image/svg+xml,%3Csvg width='100' height='100' viewBox='0 0 100 100' xmlns='http://www.w3.org/2000/svg'%3E%3Cpath d='M20,20 Q30,5 40,20 T60,20 T80,20 Q95,5 85,30 Q95,50 70,40 Q80,70 50,60 Q60,90 30,70 Q20,90 10,60 Q5,40 20,40 Q10,30 20,20 Z' fill='rgba(144, 164, 174, 0.05)'/%3E%3C/svg%3E");
  background-size: 200px;
  backdrop-filter: blur(2px);
}

/* 粒子动画 */
.leaf-particles {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
}

.leaf-particles::before {
  content: "";
  position: absolute;
  top: -10px;
  left: 5%;
  width: 10px;
  height: 10px;
  background: #4CAF50;
  border-radius: 50% 0;
  opacity: 0.3;
  animation: fallingParticle 15s linear infinite;
}

.leaf-particles::after {
  content: "";
  position: absolute;
  top: -10px;
  left: 90%;
  width: 8px;
  height: 8px;
  background: #81C784;
  border-radius: 0 50%;
  opacity: 0.2;
  animation: fallingParticle 18s linear infinite;
  animation-delay: 2s;
}

@keyframes fallingParticle {
  0% {
    transform: translateY(0) translateX(0);
    opacity: 0.3;
  }
  100% {
    transform: translateY(100vh) translateX(20px);
    opacity: 0;
  }
}

.login-content {
  display: flex;
  gap: 40px;
  z-index: 1;
  align-items: center;
}

.eco-scene {
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  border-radius: 24px;
  padding: 30px;
  box-shadow: 0 8px 32px rgba(31, 38, 135, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.18);
  width: 300px;
  text-align: center;
  position: relative;
  overflow: hidden;
}

.eco-scene::before {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='20' height='20' viewBox='0 0 20 20'%3E%3Cg fill='%234CAF50' fill-opacity='0.05'%3E%3Cpath d='M10 2c4.418 0 8 3.582 8 8s-3.582 8-8 8-8-3.582-8-8 3.582-8 8-8zm0 14c3.314 0 6-2.686 6-6s-2.686-6-6-6-6 2.686-6 6 2.686 6 6 6z'/%3E%3C/g%3E%3C/svg%3E");
  background-size: 20px 20px;
}

.sapling {
  width: 60px;
  height: 80px;
  margin: 0 auto 30px;
  position: relative;
  transform-origin: bottom center;
  transition: all 1s ease;
}

.sapling::before {
  content: "";
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 8px;
  height: 60px;
  background: #8B4513;
  border-radius: 4px;
  transition: all 1s ease;
}

.sapling::after {
  content: "";
  position: absolute;
  top: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 40px;
  height: 40px;
  background: #4CAF50;
  border-radius: 50% 50% 50% 50% / 60% 60% 40% 40%;
  transition: all 1s ease;
}

.sapling.sway {
  animation: sway 3s ease-in-out infinite;
}

.sapling.grow {
  height: 100px;
}

.sapling.grow::before {
  height: 80px;
}

.sapling.grow::after {
  width: 50px;
  height: 50px;
}

@keyframes sway {
  0%, 100% { transform: rotate(0deg); }
  50% { transform: rotate(5deg); }
}

.garbage-bin {
  position: relative;
  width: 80px;
  height: 100px;
  margin: 0 auto 20px;
}

.bin-lid {
  position: absolute;
  top: -10px;
  left: 10px;
  width: 60px;
  height: 10px;
  background: #6D4C41;
  border-radius: 3px;
  transform-origin: left top;
  transition: transform 0.5s ease;
}

.bin-lid.open {
  transform: rotate(-20deg);
}

.bin-slot {
  width: 60px;
  height: 10px;
  background: #795548;
  margin: 0 auto;
  border-radius: 2px 2px 0 0;
}

.bin-body {
  width: 80px;
  height: 80px;
  background: #9E9E9E;
  margin: 0 auto;
  border-radius: 0 0 4px 4px;
  position: relative;
  overflow: hidden;
}

.bin-body::before {
  content: "";
  position: absolute;
  top: 10px;
  left: 10px;
  right: 10px;
  height: 5px;
  background: rgba(0, 0, 0, 0.1);
  border-radius: 2px;
}

.garbage {
  position: absolute;
  top: -20px;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 20px;
  background: #4CAF50;
  border-radius: 50%;
  opacity: 0;
}

.garbage.dropping {
  animation: drop 2s ease-in-out;
}

@keyframes drop {
  0% {
    top: -20px;
    opacity: 1;
  }
  80% {
    opacity: 1;
  }
  100% {
    top: 90px;
    opacity: 0;
  }
}

.eco-message {
  color: #2E7D32;
  font-size: 14px;
  margin: 0;
  font-weight: 500;
  min-height: 20px;
}

.login-card {
  width: 400px;
  border-radius: 24px;
  box-shadow: 0 8px 32px rgba(31, 38, 135, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.18);
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(10px);
  overflow: hidden;
}

.login-card :deep(.el-card__header) {
  text-align: center;
  border-bottom: 1px solid rgba(235, 238, 245, 0.5);
  background: rgba(226, 244, 234, 0.5);
}

.login-card :deep(.el-card__header) h2 {
  margin: 0;
  color: #2E7D32;
  font-weight: 500;
}

.login-form {
  padding: 30px;
}

.login-form .el-form-item:last-child {
  text-align: center;
  margin-top: 30px;
}

.eco-input :deep(.el-input__inner) {
  border-radius: 12px;
  border: 1px solid #E0E0E0;
  padding-left: 15px;
  height: 45px;
  transition: all 0.3s ease;
  position: relative;
  z-index: 1;
}

.eco-input :deep(.el-input__inner):focus {
  border-color: #4CAF50;
  box-shadow: none;
}

.eco-input :deep(.el-input__inner).focused {
  border-color: #4CAF50;
  animation: ripple 1s ease-out;
}

@keyframes ripple {
  0% {
    box-shadow: 0 0 0 0 rgba(76, 175, 80, 0.4);
  }
  100% {
    box-shadow: 0 0 0 10px rgba(76, 175, 80, 0);
  }
}

.eco-input :deep(.el-input__inner).error-shake {
  border-color: #FF9800;
  animation: shake 0.3s ease-in-out;
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-5px); }
  75% { transform: translateX(5px); }
}

.eco-button {
  width: 120px;
  height: 45px;
  border-radius: 22px;
  background: linear-gradient(135deg, #2B7B57, #8CD9A3);
  border: none;
  font-weight: 500;
  margin: 0 10px;
  transition: all 0.3s ease;
  animation: breath 4s infinite;
  position: relative;
  overflow: hidden;
}

.eco-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(43, 123, 87, 0.3);
}

.eco-button:active {
  transform: scale(0.98);
}

.eco-button.error-shake {
  animation: shake 0.3s ease-in-out;
}

@keyframes breath {
  0%, 100% {
    background: linear-gradient(135deg, #2B7B57, #8CD9A3);
  }
  50% {
    background: linear-gradient(135deg, #3b9e6d, #a3e6b7);
  }
}

.tree-loader {
  display: flex;
  align-items: center;
  justify-content: center;
}

.tree-sapling {
  width: 20px;
  height: 20px;
  position: relative;
  animation: growRotate 1s infinite linear;
}

.tree-sapling::before {
  content: "";
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 3px;
  height: 15px;
  background: #8B4513;
}

.tree-sapling::after {
  content: "";
  position: absolute;
  top: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 12px;
  height: 12px;
  background: #4CAF50;
  border-radius: 50% 50% 50% 50% / 60% 60% 40% 40%;
}

@keyframes growRotate {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.eco-secondary-button {
  width: 120px;
  height: 45px;
  border-radius: 22px;
  border: 1px solid #B0BEC5;
  background: transparent;
  color: #546E7A;
  font-weight: 500;
  margin: 0 10px;
  transition: all 0.3s ease;
}

.eco-secondary-button:hover {
  background: #ECEFF1;
  transform: translateY(-2px);
}

.eco-secondary-button.error-shake {
  animation: shake 0.3s ease-in-out;
}

.eco-footer {
  display: flex;
  justify-content: space-between;
  padding: 0 30px 20px;
}

.eco-link {
  color: #546E7A;
  text-decoration: none;
  position: relative;
  font-size: 14px;
  transition: color 0.3s ease;
}

.eco-link::after {
  content: "";
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 0;
  height: 1px;
  background: #4CAF50;
  transition: width 0.3s ease;
}

.eco-link:hover {
  color: #4CAF50;
}

.eco-link:hover::after {
  width: 100%;
}

.eco-link:hover::after {
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 24 24'%3E%3Cpath fill='%234CAF50' d='M17,8C8,10 5.9,16.17 3.82,21.34L5.71,22L6.66,19.7C7.14,19.87 7.64,20 8,20C19,20 22,3 22,3C21,5 14,5.25 9,6.25C4,7.25 2,11.5 2,13.5C2,15.5 3.75,17.25 3.75,17.25C7,8 17,8 17,8Z'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right center;
  height: 12px;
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
  background: #4CAF50;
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

@media (max-width: 992px) {
  .login-content {
    flex-direction: column;
    padding: 20px;
  }
  
  .eco-scene {
    width: 100%;
    max-width: 400px;
  }
  
  .login-card {
    width: 100%;
    max-width: 400px;
  }
  
  .eco-button, .eco-secondary-button {
    width: 100px;
    height: 44px;
  }
}
</style>