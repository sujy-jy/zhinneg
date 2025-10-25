import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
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

const routes = [
  {
    path: '/',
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
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router