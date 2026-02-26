import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

// 应用重启时清除登录状态
const APP_SESSION_KEY = 'app_session_key'
const currentSessionKey = sessionStorage.getItem(APP_SESSION_KEY)

if (!currentSessionKey) {
  // 第一次加载或会话已丢失，清除登录状态
  localStorage.removeItem('isLoggedIn')
  localStorage.removeItem('username')
  localStorage.removeItem('userId')
}

// 设置新的会话标识
sessionStorage.setItem(APP_SESSION_KEY, Math.random().toString(36).substring(2, 15))

const app = createApp(App)
app.use(store)
app.use(router)
app.use(ElementPlus)
app.mount('#app')