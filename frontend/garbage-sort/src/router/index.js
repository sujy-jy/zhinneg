import { createRouter, createWebHistory } from 'vue-router'
import Login from '@/views/Login.vue'
import Register from '@/views/Register.vue'
import Home from '@/views/Home.vue'
import ImageRecognition from '@/views/ImageRecognition.vue'
import GarbageThrow from '@/views/GarbageThrow.vue'
import CarbonFootprint from '@/views/CarbonFootprint.vue'
import Records from '@/views/Records.vue'
import BlindBox from '@/views/BlindBox.vue'
import Science from '@/views/Science.vue'
import Regional from '@/views/Regional.vue'
import Community from '@/views/Community.vue'
import LoyaltyProgram from '@/views/LoyaltyProgram.vue'
import Settings from '@/views/Settings.vue'
import VirtualWallet from '@/views/VirtualWallet.vue'
import RecyclingReceipt from '@/views/RecyclingReceipt.vue'
import GreenLifeCenter from '@/views/GreenLifeCenter.vue'
import UpcycleLab from '@/views/UpcycleLab.vue'
import AdminHome from '@/views/AdminHome.vue'
import UpcycleAdmin from '@/views/UpcycleAdmin.vue'
import UpcycleEditor from '@/views/UpcycleEditor.vue'
import UpcycleComments from '@/views/UpcycleComments.vue'
import AppointmentAdmin from '@/views/AppointmentAdmin.vue'
import GovDashboard from '@/views/GovDashboard.vue'
import SuperAdminHome from '@/views/SuperAdminHome.vue'
import Profile from '@/views/Profile.vue'
import AdminRegionPolicy from '@/views/AdminRegionPolicy.vue'
import Challenges from '@/views/Challenges.vue'
import AdminChallengeManage from '@/views/AdminChallengeManage.vue'

const routes = [
  {
    path: '/super-admin',
    name: 'SuperAdminHome',
    component: SuperAdminHome
  },
  {
    path: '/gov-dashboard',
    name: 'GovDashboard',
    component: GovDashboard
  },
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
    path: '/settings',
    name: 'Settings',
    component: Settings
  },
  {
    path: '/profile',
    name: 'Profile',
    component: Profile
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
  ,
  {
    path: '/upcycle',
    name: 'UpcycleLab',
    component: UpcycleLab
  }
  ,
  {
    path: '/admin-home',
    name: 'AdminHome',
    component: AdminHome
  }
  ,
  {
    path: '/admin/upcycle',
    name: 'UpcycleAdmin',
    component: UpcycleAdmin
  }
  ,
  {
    path: '/admin/appointments',
    name: 'AppointmentAdmin',
    component: AppointmentAdmin
  }
  ,
  {
    path: '/upcycle/editor',
    name: 'UpcycleEditor',
    component: UpcycleEditor
  }
  ,
  {
    path: '/upcycle/comments',
    name: 'UpcycleComments',
    component: UpcycleComments
  },
  {
    path: '/admin/region-policy',
    name: 'AdminRegionPolicy',
    component: AdminRegionPolicy
  },
  {
    path: '/challenges',
    name: 'Challenges',
    component: Challenges
  },
  {
    path: '/admin/challenges',
    name: 'AdminChallengeManage',
    component: AdminChallengeManage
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
  const role = localStorage.getItem('role')
  
  if (requiresAuth && (!isLoggedIn || !username)) {
    // 需要登录但未登录或缺少必要信息，跳转到登录页
    next('/login')
  } else if ((to.path === '/login' || to.path === '/register') && isLoggedIn && username) {
    // 已登录用户访问登录页，重定向到主页
    if (role === 'COMMUNITY_ADMIN') {
      next('/admin-home')
    } else {
      next('/home')
    }
  } else if (to.path === '/gov-dashboard' && role !== 'COMMUNITY_ADMIN') {
    next('/home')
  } else if (to.path.startsWith('/admin') && role !== 'COMMUNITY_ADMIN') {
    next('/home')
  } else {
    // 其他情况正常跳转
    next()
  }
})

export default router
