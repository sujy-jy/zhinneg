import { createRouter, createWebHistory } from 'vue-router'
import Login from '@/views/Login.vue'
import Register from '@/views/Register.vue'
import Home from '@/views/Home.vue'
import ImageRecognition from '@/views/ImageRecognition.vue'
import TextSearch from '@/views/TextSearch.vue'
import SpeechRecognition from '@/views/SpeechRecognition.vue'
import GarbageThrow from '@/views/GarbageThrow.vue'
import CarbonFootprint from '@/views/CarbonFootprint.vue'
import Records from '@/views/Records.vue'
import BlindBox from '@/views/BlindBox.vue'
import Science from '@/views/Science.vue'
import Regional from '@/views/Regional.vue'
import Community from '@/views/Community.vue'
import LoyaltyProgram from '@/views/LoyaltyProgram.vue'
import EcoProductSearch from '@/views/EcoProductSearch.vue'
import GreenAlternatives from '@/views/GreenAlternatives.vue'
import Settings from '@/views/Settings.vue'
import VirtualWallet from '@/views/VirtualWallet.vue'
import RecyclingReceipt from '@/views/RecyclingReceipt.vue'
import GreenLifeCenter from '@/views/GreenLifeCenter.vue'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/register',
    name: 'Register',
    component: Register
  },
  {
    path: '/home',
    name: 'Home',
    component: Home
  },
  {
    path: '/image',
    name: 'ImageRecognition',
    component: ImageRecognition
  },
  {
    path: '/text',
    name: 'TextSearch',
    component: TextSearch
  },
  {
    path: '/speech',
    name: 'SpeechRecognition',
    component: SpeechRecognition
  },
  {
    path: '/throw',
    name: 'GarbageThrow',
    component: GarbageThrow
  },
  {
    path: '/carbon',
    name: 'CarbonFootprint',
    component: CarbonFootprint
  },
  {
    path: '/records',
    name: 'Records',
    component: Records
  },
  {
    path: '/blindbox',
    name: 'BlindBox',
    component: BlindBox
  },
  {
    path: '/science',
    name: 'Science',
    component: Science
  },
  {
    path: '/regional',
    name: 'Regional',
    component: Regional
  },
  {
    path: '/community',
    name: 'Community',
    component: Community
  },
  {
    path: '/loyalty',
    name: 'LoyaltyProgram',
    component: LoyaltyProgram
  },
  {
    path: '/eco-product-search',
    name: 'EcoProductSearch',
    component: EcoProductSearch
  },
  {
    path: '/green-alternatives',
    name: 'GreenAlternatives',
    component: GreenAlternatives
  },
  {
    path: '/settings',
    name: 'Settings',
    component: Settings
  },
  {
    path: '/virtual-wallet',
    name: 'VirtualWallet',
    component: VirtualWallet
  },
  {
    path: '/recycling-receipt',
    name: 'RecyclingReceipt',
    component: RecyclingReceipt
  },
  {
    path: '/green-life-center',
    name: 'GreenLifeCenter',
    component: GreenLifeCenter
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 全局前置守卫
router.beforeEach((to, from, next) => {
  // 白名单路径，不需要登录验证
  const whiteList = ['/login', '/register']
  
  // 检查是否需要登录权限
  const requiresAuth = !whiteList.includes(to.path)
  
  // 检查登录状态
  const isLoggedIn = localStorage.getItem('isLoggedIn') === 'true'
  
  // 检查用户信息
  const username = localStorage.getItem('username')
  
  if (requiresAuth && (!isLoggedIn || !username)) {
    // 需要登录但未登录或缺少必要信息，跳转到登录页
    next('/login')
  } else if ((to.path === '/login' || to.path === '/register') && isLoggedIn && username) {
    // 已登录用户访问登录页，重定向到主页
    next('/home')
  } else {
    // 其他情况正常跳转
    next()
  }
})

export default router