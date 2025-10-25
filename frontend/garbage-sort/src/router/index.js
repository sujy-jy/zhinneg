import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import ImageRecognition from '../views/ImageRecognition.vue'
import TextSearch from '../views/TextSearch.vue'
import GarbageThrow from '../views/GarbageThrow.vue'
import Records from '../views/Records.vue'
import CarbonFootprint from '../views/CarbonFootprint.vue'
import Science from '../views/Science.vue'
import Settings from '../views/Settings.vue'
import Admin from '../views/Admin.vue'
import BlindBox from '../views/BlindBox.vue'
import SpeechRecognition from '../views/SpeechRecognition.vue'
import Regional from '../views/Regional.vue'
import Community from '../views/Community.vue'
import LoyaltyProgram from '../views/LoyaltyProgram.vue'
import Challenges from '../views/Challenges.vue'
import CulturalHeritage from '../views/CulturalHeritage.vue'

const routes = [
  {
    path: '/',
    name: 'Default',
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
    path: '/search',
    name: 'TextSearch',
    component: TextSearch
  },
  {
    path: '/throw',
    name: 'GarbageThrow',
    component: GarbageThrow
  },
  {
    path: '/records',
    name: 'Records',
    component: Records
  },
  {
    path: '/carbon',
    name: 'CarbonFootprint',
    component: CarbonFootprint
  },
  {
    path: '/science',
    name: 'Science',
    component: Science
  },
  {
    path: '/settings',
    name: 'Settings',
    component: Settings
  },
  {
    path: '/admin',
    name: 'Admin',
    component: Admin
  },
  {
    path: '/blindbox',
    name: 'BlindBox',
    component: BlindBox
  },
  {
    path: '/speech',
    name: 'SpeechRecognition',
    component: SpeechRecognition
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
    path: '/challenges',
    name: 'Challenges',
    component: Challenges
  },
  {
    path: '/cultural',
    name: 'CulturalHeritage',
    component: CulturalHeritage
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 添加路由守卫
router.beforeEach(async (to, from, next) => {
  // 检查目标路由是否需要认证（除了登录和注册页面）
  if (to.name !== 'Login' && to.name !== 'Register') {
    // 这里应该检查用户的登录状态
    // 简单起见，我们检查localStorage中是否有用户信息
    const isLoggedIn = localStorage.getItem('isLoggedIn') === 'true';
    if (!isLoggedIn) {
      // 未登录，重定向到登录页面
      next({ name: 'Login' });
    } else {
      // 已登录，允许访问
      next();
    }
  } else {
    // 访问登录或注册页面，直接允许
    next();
  }
});

export default router