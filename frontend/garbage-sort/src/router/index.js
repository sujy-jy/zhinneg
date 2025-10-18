import { createRouter, createWebHistory } from 'vue-router'
import Home from '@/views/Home.vue'
import ImageRecognition from '@/views/ImageRecognition.vue'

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
    path: '/speech',
    name: 'SpeechRecognition',
    component: () => import('@/views/SpeechRecognition.vue')
  },
  {
    path: '/search',
    name: 'TextSearch',
    component: () => import('@/views/TextSearch.vue')
  },
  {
    path: '/records',
    name: 'Records',
    component: () => import('@/views/Records.vue')
  },
  {
    path: '/science',
    name: 'Science',
    component: () => import('@/views/Science.vue')
  },
  {
    path: '/settings',
    name: 'Settings',
    component: () => import('@/views/Settings.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router