import axios from 'axios'

// 创建axios实例
const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 图像识别相关API
export const imageAPI = {
  // 上传图片进行识别
  recognizeImage(imageBase64, userId = 'anonymous') {
    const formData = new FormData()
    formData.append('imageBase64', imageBase64)
    formData.append('userId', userId)
    return request.post('/image/recognize', formData)
  },
  
  // 上传文件进行识别
  uploadImage(file, userId = 'anonymous') {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('userId', userId)
    return request.post('/image/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}

// 语音识别相关API
export const speechAPI = {
  // 语音识别
  recognizeSpeech(speechData) {
    return request.post('/speech/recognize', { speechData })
  }
}

// 文本搜索相关API
export const searchAPI = {
  // 文本搜索
  searchText(keyword) {
    return request.get('/search/text', { params: { keyword } })
  },
  
  // 获取热门搜索
  getPopular() {
    return request.get('/search/popular')
  },
  
  // 按分类搜索
  searchByCategory(category, keyword) {
    return request.get('/search/category', { params: { category, keyword } })
  }
}

// 记录相关API
export const recordAPI = {
  // 保存记录
  saveRecord(record) {
    return request.post('/record/save', record)
  },
  
  // 获取记录列表
  getRecords(userId, page = 0, size = 10) {
    return request.get('/record/list', { params: { userId, page, size } })
  },
  
  // 删除记录
  deleteRecord(id) {
    return request.delete(`/record/delete/${id}`)
  }
}

// 科普相关API
export const scienceAPI = {
  // 获取最新科普信息
  getLatest() {
    return request.get('/science/latest')
  },
  
  // 按分类获取科普信息
  getByCategory(category) {
    return request.get('/science/category', { params: { category } })
  },
  
  // 按地区获取科普信息
  getByRegion(region) {
    return request.get('/science/region', { params: { region } })
  },
  
  // 标记为已读
  markAsRead(id) {
    return request.post(`/science/mark-read/${id}`)
  }
}

// 垃圾投掷相关API
export const throwAPI = {
  // 投掷垃圾识别
  recognizeThrownGarbage(garbageName, userId = 'anonymous') {
    return request.post('/throw/recognize', null, { params: { garbageName, userId } })
  }
}

// 系统相关API
export const systemAPI = {
  // 清理缓存
  cleanCache() {
    return request.post('/system/clean-cache')
  },
  
  // 检查版本
  checkVersion() {
    return request.get('/system/version')
  },
  
  // 获取系统配置
  getConfig() {
    return request.get('/system/config')
  },
  
  // 更新置信度阈值
  updateThreshold(threshold) {
    return request.post('/system/update-threshold', null, { params: { threshold } })
  }
}