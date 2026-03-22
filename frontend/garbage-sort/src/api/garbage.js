import axios from 'axios'

// 创建axios实例
const request = axios.create({
  baseURL: '/api',
  timeout: 60000, // 增加超时时间到 60 秒
  withCredentials: true // 添加这一行以携带cookie
})

// 添加请求拦截器
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token;
    }
    return config;
  },
  error => {
    return Promise.reject(error);
  }
)

// 添加响应拦截器
request.interceptors.response.use(
  response => response,
  error => {
    if (error.response && error.response.status === 401) {
      console.warn('登录已过期或未授权，请重新登录');
      localStorage.removeItem('isLoggedIn');
      localStorage.removeItem('username');
      localStorage.removeItem('userId');
      localStorage.removeItem('role');
      localStorage.removeItem('communityId');
      localStorage.removeItem('token');
      
      // 如果当前不在登录页，则跳转到登录页
      if (!window.location.hash.includes('#/login')) {
        window.location.href = '/#/login';
      }
    } else if (error.response && error.response.status === 403) {
      console.warn('无权访问该资源');
      // 可以选择提示或跳转
    }
    return Promise.reject(error);
  }
)

// 图像识别相关API
export const imageAPI = {
  // 上传图片进行识别
  recognizeImage(imageBase64, userId = 'anonymous') {
    // 检查Base64字符串长度（大约相当于文件大小）
    if (imageBase64.length > 50 * 1024 * 1024 * 4 / 3) { // 约50MB的Base64大小
      throw new Error('图片文件过大，请选择小于50MB的图片');
    }
    
    const formData = new FormData()
    formData.append('imageBase64', imageBase64)
    formData.append('userId', userId)
    return request.post('/image/recognize', formData)
  },
  
  // 上传文件进行识别
  uploadImage(file, userId = 'anonymous') {
    // 检查文件大小
    if (file.size > 50 * 1024 * 1024) { // 50MB
      throw new Error('图片文件过大，请选择小于50MB的图片');
    }
    
    const formData = new FormData()
    formData.append('file', file)
    formData.append('userId', userId)
    return request.post('/image/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}

// 记录相关API
export const recordAPI = {
  // 保存垃圾分类记录
  saveRecord(record) {
    return request.post('/records/save', record, {
      withCredentials: true // 确保携带cookie/session信息
    })
  },
  
  // 获取用户的识别记录
  getRecordsByUserId(userId, page = 0, size = 10) {
    return request.get(`/records/user/${userId}`, {
      params: { page, size },
      withCredentials: true // 确保携带cookie/session信息
    })
  },
  
  // 删除识别记录
  deleteRecord(recordId) {
    return request.delete(`/records/${recordId}`, {
      withCredentials: true // 确保携带cookie/session信息
    })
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
    return request.get(`/science/category/${encodeURIComponent(category)}`)
  },
  
  // 按地区获取科普信息
  getByRegion(region) {
    return request.get(`/science/region/${encodeURIComponent(region)}`)
  },
  
  // 标记为已读
  markAsRead(id) {
    return request.post(`/science/mark-read/${id}`)
  },
  
  // 发布文章（管理员）
  publish(article) {
    return request.post('/science/publish', article)
  },
  
  // 搜索文章
  search(keyword) {
    return request.get('/science/search', { params: { keyword } })
  },
  
  // 热门文章
  trending() {
    return request.get('/science/trending')
  },
  
  // 点赞文章
  like(id) {
    return request.post(`/science/like/${id}`)
  }
  ,
  // 最新政策（地区化）
  latestPolicy(region) {
    return request.get('/science/policy/latest', { params: { region } })
  },
  // 地区分类标准
  regionStandards(region) {
    return request.get('/science/standards', { params: { region } })
  }
}

export const cityDisposalAPI = {
  listCityDisposals(city) {
    return request.get('/science/city-disposal/list', { params: { city } })
  },
  getCityDisposal(city, garbageType) {
    return request.get('/science/city-disposal', { params: { city, garbageType } })
  }
}

// 垃圾投掷相关API
export const throwAPI = {
  // 投掷垃圾识别
  recognizeThrownGarbage(garbageName, userId = 'anonymous') {
    return request.post('/throw/recognize', null, { params: { garbageName, userId } })
  },
  
  // 获取所有垃圾信息
  getAllGarbageItems() {
    return request.get('/throw/garbage-list')
  }
}

// 碳足迹相关
export const carbonAPI = {
  // 获取碳足迹数据
  getCarbonFootprint(userId = 'anonymous') {
    return request.get('/carbon/footprint', { params: { userId } })
  },
  
  // 手动添加碳减排记录
  addCarbonRecord(userId = 'anonymous', garbageName, weight) {
    return request.post('/carbon/add', null, { params: { userId, garbageName, weight } })
  }
}

// 垃圾盲盒相关API
export const blindBoxAPI = {
  // 开始游戏
  startGame(userId = 'anonymous', difficulty = 1) {
    return request.get('/blindbox/start', { params: { userId, difficulty } })
  },
  
  // 回答问题
  answerQuestion(userId = 'anonymous', questionId, answer) {
    return request.post('/blindbox/answer', null, { params: { userId, questionId, answer } })
  },
  
  // 获取用户徽章
  getUserBadges(userId = 'anonymous') {
    return request.get('/blindbox/badges', { params: { userId } })
  },
  
  // 获取错题本
  getWrongAnswers(userId = 'anonymous') {
    return request.get('/blindbox/wrong-answers', { params: { userId } })
  },
  
  // 添加环保币到用户账户（需要后端支持）
  addEcoCoins(userId = 'anonymous', coins) {
    return request.post('/blindbox/add-eco-coins', null, { params: { userId, coins } })
  }
}

// 垃圾信息相关API
export const garbageAPI = {
  // 获取最常见的未知垃圾统计
  getUnknownGarbageStatistics(limit = 10) {
    return request.get('/garbage-info/unknown-statistics', { params: { limit } })
  },
  
  // 估算垃圾的碳减排系数
  estimateCarbonReduction(garbageName) {
    return request.get('/garbage-info/estimate-carbon', { params: { garbageName } })
  }
}

// 用户相关API
export const userAPI = {
  // 注册
  register(userData) {
    return request.post('/user/register', userData)
  },
  
  // 登录
  login(userData) {
    return request.post('/user/login', userData)
  },
  
  // 登出
  logout() {
    return request.post('/user/logout')
  },
  
  // 检查登录状态
  checkStatus() {
    return request.get('/user/status')
  },
  
  // 更新用户信息
  updateProfile(userId, profile) {
    return request.put(`/user/${userId}`, profile)
  },

  // 申请加入社区
  applyJoinCommunity(data) {
    return request.post('/user/apply-community', data)
  },

  // 查询用户社区状态
  getCommunityStatus() {
    return request.get('/user/community-status')
  },

  // 退出社区
  leaveCommunity() {
    return request.post('/user/leave-community')
  },

  // 创建家庭
  createFamily(data) {
    return request.post('/user/family/create', data)
  },

  // 加入家庭
  joinFamily(data) {
    return request.post('/user/family/join', data)
  }
}

// 区域化相关API
export const regionalAPI = {
  // 获取区域化信息
  getRegionalInfo(regionName, userId = 'anonymous') {
    return request.get('/regional/info', { params: { regionName, userId } });
  },
  
  // 创建预约
  createAppointment(userId, disposalPointId, appointmentTime, garbageType) {
    return request.post('/regional/appointment', null, { 
      params: { userId, disposalPointId, appointmentTimeStr: appointmentTime, garbageType } 
    });
  },
  
  // 取消预约
  cancelAppointment(appointmentId) {
    return request.delete(`/regional/appointment/${appointmentId}`);
  },

  getPendingAppointmentsForAdmin() {
    return request.get('/regional/appointments/pending');
  },

  approveAppointment(id) {
    return request.post(`/regional/appointments/${id}/approve`);
  },

  rejectAppointment(id) {
    return request.post(`/regional/appointments/${id}/reject`);
  },

  completeAppointment(id) {
    return request.post(`/regional/appointments/${id}/complete`);
  }
}

// 社区相关API
export const communityAPI = {
  // 获取所有社区列表
  getAllCommunities() {
    return request.get('/community/list')
  },
  
  // 获取社区信息
  getCommunityInfo(communityName) {
    return request.get('/community/info', { params: { communityName } })
  },
  
  // 获取我的社区
  getMyCommunity() {
    return request.get('/community/my')
  },
  
  // 获取社区排名
  getCommunityRanking(month) {
    return request.get('/community/ranking', { params: { month } })
  },

  getActivities(communityId, page = 0, size = 10) {
    return request.get('/community/activities', { params: { communityId, page, size } })
  },

  getAnnouncements(communityId, page = 0, size = 10) {
    return request.get('/community/announcements', { params: { communityId, page, size } })
  },

  signupActivity(activityId) {
    return request.post('/community/activity/signup', null, { params: { activityId } })
  },

  cancelSignup(activityId) {
    return request.delete(`/community/activity/signup/${activityId}`)
  },

  getSignupStatus(activityId) {
    return request.get('/community/activity/signup-status', { params: { activityId } })
  },
  
  checkInActivity(activityId, proofUrl) {
    return request.post('/community/activity/check-in', null, { params: { activityId, proofUrl } })
  }
}

// 社区管理员API
export const communityAdminAPI = {
  // 获取待审核记录
  getPendingRecords(communityId, page = 0, size = 10) {
    return request.get('/community/admin/records', { 
      params: { communityId, page, size } 
    })
  },
  
  // 审核记录
  auditRecord(recordId, approved, reason = '', correctedCategory = '', correctedName = '') {
    return request.post('/community/admin/audit', {
      recordId, approved, reason, correctedCategory, correctedName
    })
  },
  
  // --- 积分商品管理 ---
  createProduct(product) {
    return request.post('/community/admin/product', product)
  },
  updateProduct(id, product) {
    return request.put(`/community/admin/product/${id}`, product)
  },
  deleteProduct(id) {
    return request.delete(`/community/admin/product/${id}`)
  },
  getProducts(page = 0, size = 10) {
    return request.get('/community/admin/products', { params: { page, size } })
  },

  // --- 设备管理 ---
  createDevice(device) {
    return request.post('/community/admin/device', device)
  },
  updateDevice(id, device) {
    return request.put(`/community/admin/device/${id}`, device)
  },
  deleteDevice(id) {
    return request.delete(`/community/admin/device/${id}`)
  },
  getDevices(communityId) {
    return request.get('/community/admin/devices', { params: { communityId } })
  },
  
  // 发布公告
  createAnnouncement(communityId, title, content, isTop = false) {
    return request.post('/community/admin/announcement', {
      communityId, title, content, isTop
    })
  },
  
  // 获取公告列表
  getAnnouncements(communityId, page = 0, size = 10) {
    return request.get('/community/admin/announcements', {
      params: { communityId, page, size }
    })
  },
  
  // 发布活动
  createActivity(activity) {
    return request.post('/community/admin/activity', activity)
  },
  
  // 获取活动列表
  getActivities(communityId, page = 0, size = 10) {
    return request.get('/community/admin/activities', {
      params: { communityId, page, size }
    })
  },

  updateActivity(id, activity) {
    return request.put(`/community/admin/activity/${id}`, activity)
  },

  deleteActivity(activityId, communityId) {
    return request.delete(`/community/admin/activity/${activityId}`, {
      params: { communityId }
    })
  },
  
  // 获取待审核的活动打卡
  getPendingActivityCheckIns(communityId) {
    return request.get('/community/admin/activity/check-ins', { params: { communityId } })
  },
  
  // 审核活动打卡
  auditActivityCheckIn(signupId, approved, rejectReason = '') {
    return request.post('/community/admin/activity/check-in/audit', {
      signupId, approved, rejectReason
    })
  },

  // 获取社区详情
  getCommunityById(communityId) {
    return request.get(`/community/${communityId}`)
  },

  // --- 成员管理 ---
  // 获取社区成员列表
  getCommunityMembers(communityId, page = 0, size = 10) {
    return request.get('/community/admin/members', {
      params: { communityId, page, size }
    })
  },

  // 获取待审核成员列表
  getPendingMembers(communityId) {
    return request.get('/community/admin/members/pending', {
      params: { communityId }
    })
  },

  // 审核成员申请
  auditMember(memberId, approved, remark = '') {
    return request.post('/community/admin/members/audit', {
      memberId, approved, remark
    })
  },

  // 移除社区成员
  removeMember(communityId, userId) {
    return request.delete(`/community/admin/members/${userId}`, {
      params: { communityId }
    })
  },

  // 获取待审核成员数量
  getPendingMemberCount(communityId) {
    return request.get('/community/admin/members/pending-count', {
      params: { communityId }
    })
  }
}

// 超级管理员API
export const superAdminAPI = {
  // 获取社区列表
  getCommunities(page = 0, size = 10) {
    return request.get('/super/admin/communities', {
      params: { page, size }
    })
  },
  
  // 创建/更新社区
  saveCommunity(community) {
    return request.post('/super/admin/community', community)
  },
  
  // 获取全局统计
  getGlobalStats() {
    return request.get('/super/admin/stats')
  },
  
  // 分配社区管理员
  assignCommunityAdmin(communityId, username, password, phone) {
    return request.post('/super/admin/assign-admin', { communityId, username, password, phone })
  },
  
  // 获取垃圾分类标准
  getGarbageStandards(page = 0, size = 10) {
    return request.get('/super/admin/standards', { params: { page, size } })
  },
  
  // 保存垃圾分类标准
  saveGarbageStandard(info) {
    return request.post('/super/admin/standard', info)
  },
  
  // 删除垃圾分类标准
  deleteGarbageStandard(id) {
    return request.delete(`/super/admin/standard/${id}`)
  },
  
  // 获取AI模型配置
  getAiConfig() {
    return request.get('/super/admin/ai-config')
  },
  
  // 更新AI模型配置
  updateAiConfig(config) {
    return request.post('/super/admin/ai-config', config)
  },
  
  // 获取热力图数据
  getHeatmapData() {
    return request.get('/super/admin/heatmap-data')
  },

  // 获取社区成员统计
  getCommunityMemberStats() {
    return request.get('/super/admin/community/member-stats')
  },

  // 获取指定社区的成员列表
  getCommunityMembers(communityId, page = 0, size = 10) {
    return request.get(`/super/admin/community/${communityId}/members`, {
      params: { page, size }
    })
  },
  
  // 获取图表数据
  getChartData(type = 'day') {
    return request.get('/super/admin/stats/chart', { params: { type } })
  },
  
  // 初始化管理员
  initAdmins() {
    return request.post('/super/admin/init-admins')
  },
  
  // 分配管理员 (兼容)
  assignAdmin(data) {
    return request.post('/super/admin/assign-admin', data)
  }
}

// 导出request供其他文件使用环保商品相关API
 

// 回收相关API
export const recyclingAPI = {
  // 获取垃圾回收信息
  getGarbageRecyclingInfo(garbageName) {
    return request.get('/recycling/info', { params: { garbageName } });
  },
  
  // 提交回收凭证
  submitRecyclingReceipt(receiptData) {
    return request.post('/recycling/receipt', receiptData);
  },
  
  // 获取用户回收凭证列表
  getUserRecyclingReceipts() {
    return request.get('/recycling/receipts');
  },
  
  // 获取所有垃圾信息
  getAllGarbageItems() {
    return request.get('/throw/garbage-list');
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

// 虚拟钱包相关API
export const virtualWalletAPI = {
  // 获取用户虚拟钱包信息
  getWallet() {
    return request.get('/virtual-wallet/wallet')
  },
  
  // 增加钱包环保币
  addBalance(amount) {
    return request.post('/virtual-wallet/add-balance', null, { params: { amount } })
  },

  // 增加用户环保积分
  addPoints(points, source = '游戏奖励') {
    return request.post('/records/add-points', null, { params: { points, source } })
  },
  
  // 获取所有绿色商品
  getAllProducts() {
    return request.get('/virtual-wallet/products')
  },

  // 获取绿色商品（分页）
  getProductsByPage(page = 0, size = 8) {
    return request.get('/virtual-wallet/products', { params: { page, size } })
  },
  
  // 虚拟购买商品
  purchaseProduct(productId) {
    return request.post(`/virtual-wallet/purchase/${productId}`)
  },
  
  // 获取用户交易记录
  getUserTransactions(page = 0, size = 10) {
    return request.get('/virtual-wallet/transactions', { params: { page, size } })
  },
  
  // 获取绿色消费排行榜
  getGreenConsumptionRanking(limit = 10) {
    return request.get('/virtual-wallet/ranking', { params: { limit } })
  },
  
  // 获取用户总消费积分
  getTotalPoints() {
    return request.get('/virtual-wallet/total-points')
  },
  
  // 获取用户总减碳量
  getTotalCarbonReduction() {
    return request.get('/virtual-wallet/total-carbon-reduction')
  },
  
  // 积分兑换环保币
  exchangePoints(points) {
    return request.post('/virtual-wallet/exchange-points', null, { params: { points } })
  }
}

// 智能问答相关API
export const aiChatAPI = {
  // 发送问题并获取回答
  askQuestion(question, userId = 'anonymous') {
    // AI问答可能需要更长的超时时间
    return request.post('/ai/chat', { question, userId }, { timeout: 30000 });
  }
}

// 等级权益相关API
export const levelAPI = {
  // 获取所有等级配置
  getAllLevelConfigs() {
    return request.get('/level/configs')
  },

  // 获取用户等级信息
  getUserLevelInfo() {
    return request.get('/level/info')
  },

  // 获取用户等级统计
  getUserLevelStats() {
    return request.get('/level/stats')
  },

  // 获取用户积分记录
  getUserPointsRecords(page = 0, size = 20) {
    return request.get('/level/points-records', { params: { page, size } })
  },

  // 手动触发等级检查
  checkLevelUpgrade() {
    return request.post('/level/check-upgrade')
  },

  // 初始化默认等级配置（管理员）
  initDefaultLevels() {
    return request.post('/level/init-defaults')
  }
}

// 权益商品相关API
export const rewardAPI = {
  // 获取所有可用商品
  getAllRewards() {
    return request.get('/rewards/list')
  },

  // 分页获取所有可用商品
  getAllRewardsPaged(page = 0, size = 10) {
    return request.get('/rewards/list/page', { params: { page, size } })
  },

  // 获取用户可兑换的商品列表
  getAvailableRewards() {
    return request.get('/rewards/available')
  },

  // 分页获取用户可兑换的商品
  getAvailableRewardsPaged(page = 0, size = 8) {
    return request.get('/rewards/available/page', { params: { page, size } })
  },

  // 根据类型获取商品
  getRewardsByType(type) {
    return request.get(`/rewards/type/${type}`)
  },

  // 根据类型获取用户可兑换的商品
  getRewardsByTypeForUser(type) {
    return request.get(`/rewards/type/${type}/available`)
  },

  // 获取商品详情
  getRewardDetail(rewardId) {
    return request.get(`/rewards/${rewardId}`)
  },

  // 获取商品详情（带用户状态）
  getRewardDetailForUser(rewardId) {
    return request.get(`/rewards/${rewardId}/detail`)
  },

  // 兑换商品
  exchangeReward(rewardId) {
    return request.post(`/rewards/${rewardId}/exchange`)
  },

  // 检查是否可以兑换商品
  checkCanExchange(rewardId) {
    return request.get(`/rewards/${rewardId}/check`)
  },

  // 获取用户的兑换记录
  getUserExchangeRecords() {
    return request.get('/rewards/exchanges')
  },

  // 分页获取用户的兑换记录
  getUserExchangeRecordsPaged(page = 0, size = 10) {
    return request.get('/rewards/exchanges/page', { params: { page, size } })
  },

  // 初始化默认商品（管理员）
  initDefaultRewards() {
    return request.post('/rewards/init-defaults')
  }
}
export const upcycleAPI = {
  list(params = {}) {
    return request.get('/upcycle/projects', { params });
  },
  detail(id) {
    return request.get(`/upcycle/projects/${id}`);
  },
  like(id) {
    return request.post(`/upcycle/projects/${id}/like`);
  },
  unlike(id) {
    return request.delete(`/upcycle/projects/${id}/like`);
  },
  submitCompletion(data) {
    return request.post('/upcycle/submissions', null, { params: data });
  },
  adminPending(params = {}) {
    return request.get('/upcycle/admin/pending', { params });
  },
  approve(id) {
    return request.post(`/upcycle/projects/${id}/approve`);
  },
  reject(id) {
    return request.post(`/upcycle/projects/${id}/reject`);
  },
  adminSubmissions(params = {}) {
    return request.get('/upcycle/admin/submissions', { params });
  },
  commentsAll(params = {}) {
    return request.get('/upcycle/comments', { params });
  },
  createProject(payload) {
    return request.post('/upcycle/projects', payload);
  },
  updateProject(id, payload) {
    return request.put(`/upcycle/projects/${id}`, payload);
  },
  submitProject(id) {
    return request.post(`/upcycle/projects/${id}/submit`);
  },
  getComments(id) {
    return request.get(`/upcycle/projects/${id}/comments`);
  },
  addComment(id, content) {
    return request.post(`/upcycle/projects/${id}/comments`, null, { params: { content } });
  },
  collect(id) {
    return request.post(`/upcycle/projects/${id}/collect`);
  },
  uncollect(id) {
    return request.delete(`/upcycle/projects/${id}/collect`);
  },
  uploadImage(file) {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/upload', formData, { headers: { 'Content-Type': 'multipart/form-data' } })
  }
}

// 人员审核与管理API
export const personAPI = {
  // 获取待审核列表
  getPendingMembers(communityId, params = {}) {
    return request.get('/person/audit/pending', { params: { communityId, ...params } })
  },
  
  // 审核成员
  auditMember(data) {
    return request.post('/person/audit', data)
  },
  
  // 获取成员列表
  getMembers(communityId, params = {}) {
    return request.get('/person/members', { params: { communityId, ...params } })
  },
  
  // 更新成员信息
  updateMember(data) {
    return request.put('/person/member', data)
  },
  
  // 换房
  changeRoom(data) {
    return request.post('/person/member/change-room', data)
  },
  
  // 退房
  checkOut(data) {
    return request.post('/person/member/check-out', data)
  },
  
  // 冻结/解冻
  freezeMember(data) {
    return request.post('/person/member/freeze', data)
  },
  
  // 获取房间列表
  getRooms(communityId, status) {
    return request.get('/person/rooms', { params: { communityId, status } })
  },
  
  // 初始化房间
  initRooms(communityId) {
    return request.post('/person/rooms/init', null, { params: { communityId } })
  }
}

// 社区设置API
export const communitySettingsAPI = {
  getSettings(communityId) {
    return request.get('/community/settings', { params: { communityId } })
  },
  saveSettings(data) {
    return request.post('/community/settings', data)
  }
}

// 每日签到API
export const checkInAPI = {
  // 用户签到
  checkIn() {
    return request.post('/checkin')
  },
  
  // 获取签到状态
  getStatus() {
    return request.get('/checkin/status')
  },
  
  // 获取签到历史
  getHistory() {
    return request.get('/checkin/history')
  }
}

// 区域政策管理API（超级管理员）
export const adminRegionAPI = {
  getAllRegions() {
    return request.get('/admin/regions')
  },
  
  getRegionById(id) {
    return request.get(`/admin/regions/${id}`)
  },
  
  createRegion(region) {
    return request.post('/admin/regions', region)
  },
  
  updateRegion(id, region) {
    return request.put(`/admin/regions/${id}`, region)
  },
  
  deleteRegion(id) {
    return request.delete(`/admin/regions/${id}`)
  },
  
  updateRegionStatus(id, status) {
    return request.put(`/admin/regions/${id}/status`, { status })
  },
  
  getRegionPolicies(regionId) {
    return request.get(`/admin/regions/${regionId}/policies`)
  },
  
  saveRegionPolicies(regionId, policies) {
    return request.post(`/admin/regions/${regionId}/policies`, policies)
  },
  
  updatePolicyDocument(regionId, policyDocument, policyVersion) {
    return request.put(`/admin/regions/${regionId}/policy-document`, { policyDocument, policyVersion })
  }
}

// 投放点管理API（管理员）
export const adminDisposalPointAPI = {
  getAllDisposalPoints(page = 0, size = 10) {
    return request.get('/admin/disposal-points', { params: { page, size } })
  },
  
  getDisposalPointById(id) {
    return request.get(`/admin/disposal-points/${id}`)
  },
  
  getDisposalPointsByRegion(regionId) {
    return request.get(`/admin/disposal-points/region/${regionId}`)
  },
  
  createDisposalPoint(point) {
    return request.post('/admin/disposal-points', point)
  },
  
  updateDisposalPoint(id, point) {
    return request.put(`/admin/disposal-points/${id}`, point)
  },
  
  deleteDisposalPoint(id) {
    return request.delete(`/admin/disposal-points/${id}`)
  },
  
  updateDisposalPointStatus(id, status) {
    return request.put(`/admin/disposal-points/${id}/status`, { status })
  },
  
  updateDisposalPointTypes(id, types) {
    return request.post(`/admin/disposal-points/${id}/types`, types)
  },
  
  getDisposalPointLogs(id) {
    return request.get(`/admin/disposal-points/${id}/logs`)
  }
}

// 社区管理员API
export const communityAdminAPI2 = {
  getDashboard() {
    return request.get('/community/dashboard')
  },
  
  getDisposalPoints() {
    return request.get('/community/disposal-points')
  },
  
  createDisposalPoint(point) {
    return request.post('/community/disposal-points', point)
  },
  
  updateDisposalPointStatus(id, status) {
    return request.put(`/community/disposal-points/${id}/status`, { status })
  },
  
  getAppointments(page = 0, size = 10, status = null) {
    return request.get('/community/appointments', { params: { page, size, status } })
  },
  
  confirmAppointment(id) {
    return request.put(`/community/appointments/${id}/confirm`)
  },
  
  completeAppointment(id, actualWeight) {
    return request.put(`/community/appointments/${id}/complete`, { actualWeight })
  },
  
  cancelAppointment(id) {
    return request.put(`/community/appointments/${id}/cancel`)
  },
  
  getStatistics(startDate, endDate) {
    return request.get('/community/statistics', { params: { startDate, endDate } })
  },
  
  getCommunityInfo() {
    return request.get('/community/my-community')
  },
  
  // 区域政策管理
  getRegions() {
    return request.get('/community/regions')
  },
  
  getRegionById(id) {
    return request.get(`/community/regions/${id}`)
  },
  
  createRegion(region) {
    return request.post('/community/regions', region)
  },
  
  updateRegion(id, region) {
    return request.put(`/community/regions/${id}`, region)
  },
  
  updateRegionStatus(id, status) {
    return request.put(`/community/regions/${id}/status`, { status })
  },
  
  getRegionPolicies(regionId) {
    return request.get(`/community/regions/${regionId}/policies`)
  },
  
  saveRegionPolicies(regionId, policies) {
    return request.post(`/community/regions/${regionId}/policies`, policies)
  }
}

// 区域政策公开API（用户查看）
export const regionPublicAPI = {
  getRegionPolicy(regionName) {
    return request.get(`/regions/${encodeURIComponent(regionName)}/policy`)
  },
  
  getActiveRegions() {
    return request.get('/regions/active')
  }
}

// 识别反馈相关API（历史学习机制）
export const feedbackAPI = {
  // 提交识别反馈
  submitFeedback(data) {
    return request.post('/feedback/submit', data)
  },
  
  // 获取用户的反馈历史
  getUserFeedbackHistory(userId, page = 0, size = 10) {
    return request.get(`/feedback/history/${userId}`, { params: { page, size } })
  },
  
  // 获取特定垃圾的反馈统计
  getGarbageFeedbackStats(garbageName) {
    return request.get('/feedback/stats/garbage', { params: { garbageName } })
  },
  
  // 获取全局准确率统计
  getGlobalAccuracyStats() {
    return request.get('/feedback/stats/global')
  },
  
  // 获取学习优化建议
  getLearningSuggestions() {
    return request.get('/feedback/suggestions')
  },
  
  // 获取需要优化的垃圾列表
  getGarbageForOptimization(minSamples = 3, errorThreshold = 0.3) {
    return request.get('/feedback/optimization-list', { params: { minSamples, errorThreshold } })
  },
  
  // 获取用户的反馈准确率
  getUserFeedbackAccuracy(userId) {
    return request.get(`/feedback/accuracy/${userId}`)
  },
  
  // 标记反馈为已处理（管理员）
  markFeedbackAsProcessed(feedbackId) {
    return request.post(`/feedback/mark-processed/${feedbackId}`)
  },
  
  // 获取未处理反馈数量（管理员）
  getUnprocessedCount() {
    return request.get('/feedback/unprocessed-count')
  }
}

export default request;
