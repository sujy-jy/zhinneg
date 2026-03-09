<template>
  <div class="virtual-wallet">
    <!-- 装饰性背景元素 -->
    <div class="eco-bg-pattern"></div>
    <div class="eco-leaf leaf-1"></div>
    <div class="eco-leaf leaf-2"></div>
    <div class="eco-leaf leaf-3"></div>
    <div class="eco-circle circle-1"></div>
    <div class="eco-circle circle-2"></div>
    
    <el-page-header @back="goBack" content="绿色商城" class="custom-page-header" />
    
    <!-- 用户钱包信息 -->
    <el-card class="wallet-card eco-card-gradient">
      <div class="wallet-header">
        <div class="wallet-info">
          <h3><el-icon class="eco-icon"><Coin /></el-icon> 我的环保钱包</h3>
          <div class="wallet-stats">
            <div class="stat-item">
              <span class="stat-label">环保币余额</span>
              <span class="stat-value eco-coin">{{ walletInfo.balance || 0 }}</span>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <span class="stat-label">积分余额</span>
              <span class="stat-value eco-points">{{ totalPoints || 0 }}</span>
              <el-button type="success" size="small" round @click="showExchangeDialog = true" class="exchange-btn">
                兑换
              </el-button>
            </div>
          </div>
        </div>
        <div class="wallet-icon eco-pulse">
          <el-icon :size="50" color="#fff"><Coin /></el-icon>
        </div>
      </div>
    </el-card>
    
    <!-- 积分兑换对话框 -->
    <el-dialog v-model="showExchangeDialog" title="积分兑换环保币" width="400px" align-center>
      <div class="exchange-dialog-content">
        <div class="exchange-info">
          <p>当前积分余额: <span class="amount">{{ totalPoints || 0 }}</span></p>
          <p class="exchange-rate">兑换比例: <span class="highlight">10</span> 积分 = <span class="highlight">1</span> 环保币</p>
        </div>
        
        <el-form label-position="top">
          <el-form-item label="请输入要兑换的积分数量">
            <el-input-number 
              v-model="exchangePointsValue" 
              :min="10" 
              :step="10" 
              :max="totalPoints" 
              style="width: 100%"
              controls-position="right"
            />
          </el-form-item>
        </el-form>
        
        <div class="exchange-result">
          <p>预计获得环保币: <span class="amount gain">+{{ Math.floor(exchangePointsValue / 10) }}</span></p>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showExchangeDialog = false">取消</el-button>
          <el-button type="primary" @click="confirmExchange" :disabled="exchangePointsValue > totalPoints || exchangePointsValue < 10">
            确认兑换
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 绿色消费排行榜 -->
    <el-card class="ranking-card eco-card" v-if="!onlyWalletView">
      <template #header>
        <div class="card-header eco-header" @click="rankingCollapsed = !rankingCollapsed" style="cursor: pointer;">
          <div class="header-title">
            <div class="eco-badge">
              <el-icon><Trophy /></el-icon>
            </div>
            <span>绿色消费排行榜</span>
          </div>
          <div class="header-actions">
            <el-tag type="success" effect="plain" round size="small">Top 10</el-tag>
            <el-icon class="collapse-icon" :class="{ rotated: !rankingCollapsed }">
              <ArrowDown />
            </el-icon>
          </div>
        </div>
      </template>
      <div class="ranking-list" v-show="!rankingCollapsed">
        <el-table :data="rankingList" style="width: 100%" :header-cell-class-name="'eco-table-header'" stripe>
          <el-table-column type="index" label="排名" width="80" align="center">
            <template #default="scope">
              <div class="rank-badge" :class="{ 'top-three': scope.$index < 3 }">
                {{ scope.$index + 1 }}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="userId" label="环保达人" min-width="120" />
          <el-table-column prop="totalPoints" label="消费积分" width="120" align="center">
            <template #default="scope">
              <el-tag type="success" effect="dark" round size="small">{{ scope.row.totalPoints }}</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>
    
    <!-- 商品列表 -->
    <el-card class="products-card eco-card" v-if="!onlyWalletView">
      <template #header>
        <div class="card-header eco-header">
          <div class="header-title">
            <div class="eco-badge green">
              <el-icon><ShoppingBag /></el-icon>
            </div>
            <span>绿色商品</span>
          </div>
          <el-tag type="success" effect="dark" round>
            <el-icon><Orange /></el-icon> 环保精选
          </el-tag>
        </div>
      </template>
      <div class="products-search eco-search">
        <el-form :inline="true" @submit.prevent>
          <el-form-item>
            <el-input 
              v-model="searchName" 
              placeholder="搜索环保商品..." 
              clearable
              prefix-icon="Search"
              class="eco-input"
            />
          </el-form-item>
          <el-form-item>
            <el-input 
              v-model="searchBrand" 
              placeholder="品牌筛选" 
              clearable
              prefix-icon="Filter"
              class="eco-input"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="success" @click="searchProducts" class="eco-btn-primary">
              <el-icon><Search /></el-icon> 搜索
            </el-button>
            <el-button @click="resetSearch" class="eco-btn-default">
              <el-icon><Refresh /></el-icon> 重置
            </el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 加载状态 -->
      <div class="loading-overlay" v-if="loading">
        <el-skeleton :rows="3" animated />
        <el-skeleton :rows="3" animated />
        <el-skeleton :rows="3" animated />
      </div>
      
      <div class="products-grid" v-else>
        <el-card 
          v-for="(product, index) in products" 
          :key="product.id" 
          class="product-card eco-product-card"
          :style="{ animationDelay: index * 0.1 + 's' }"
          @click="showProductDetail(product)"
        >

          <div class="product-content">
            <div class="product-image eco-image-wrapper">
              <img :src="product.imageUrl || defaultProductImage" :alt="product.name" />
              <div class="image-overlay">
                <el-icon :size="32" color="#fff"><View /></el-icon>
              </div>
            </div>
            <div class="product-info">
              <h4>{{ product.name }}</h4>
              <p class="product-description">{{ product.description }}</p>
              <div class="product-details eco-details">
                <div class="price-tag">
                  <span class="price-label">环保币</span>
                  <span class="price-value">{{ product.price }}</span>
                </div>
                <div class="eco-benefits">
                  <el-tag type="warning" effect="plain" round size="small">
                    <el-icon><Star /></el-icon> +{{ product.price * (product.pointsRatio || 3) }} 积分
                  </el-tag>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </div>
      
      <!-- 分页组件 -->
      <div class="eco-pagination" v-if="totalProducts > 0">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[8, 16, 24, 32]"
          :total="totalProducts"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
        />
      </div>
      
      <!-- 无商品提示 -->
      <el-empty v-if="!loading && products.length === 0" description="暂无商品" :image-size="100" />
    </el-card>
    
    <!-- 商品详情对话框 -->
    <el-dialog v-model="showProductDialog" :title="selectedProduct?.name" width="500px">
      <div class="product-detail" v-if="selectedProduct">
        <div class="detail-image">
          <img :src="selectedProduct.imageUrl || defaultProductImage" :alt="selectedProduct.name" />
        </div>
        <div class="detail-info">
          <p class="description">{{ selectedProduct.description }}</p>
          <div class="detail-item">
            <label>价格:</label>
            <span>{{ selectedProduct.price }} 环保币</span>
          </div>
          <div class="detail-item">
            <label>积分奖励:</label>
            <span>{{ selectedProduct.price * (selectedProduct.pointsRatio || 3) }} 积分</span>
          </div>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showProductDialog = false">取消</el-button>
          <el-button 
            type="primary" 
            @click="purchaseProduct(selectedProduct.id)"
            :disabled="!walletInfo || walletInfo.balance < selectedProduct.price"
          >
            立即购买
          </el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 购买确认对话框 -->
    <el-dialog v-model="showPurchaseDialog" title="虚拟支付确认" width="400px">
      <div class="purchase-confirm" v-if="selectedProduct">
        <p>确认购买 {{ selectedProduct.name }} 吗？</p>
        <p>需扣除 <span class="amount">{{ selectedProduct.price }}</span> 环保币</p>
        <p>将获得 <span class="amount">{{ selectedProduct.price * (selectedProduct.pointsRatio || 3) }}</span> 积分</p>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showPurchaseDialog = false">取消</el-button>
          <el-button type="primary" @click="confirmPurchase">确认支付</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 购买成功提示 -->
    <el-dialog v-model="showSuccessDialog" title="购买成功" width="400px">
      <div class="purchase-success">
        <el-icon :size="60" color="#67C23A"><SuccessFilled /></el-icon>
        <p>购买 {{ purchasedProduct?.name }} 成功！</p>
        <p>已扣除 {{ purchasedProduct?.price }} 环保币</p>
        <p>获得 {{ purchasedProduct ? purchasedProduct.price * (purchasedProduct.pointsRatio || 3) : 0 }} 积分</p>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button type="primary" @click="showSuccessDialog = false">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 交易记录 -->
    <el-card class="products-card eco-card eco-transactions" v-if="!onlyWalletView">
      <template #header>
        <div class="card-header eco-header" @click="transactionsCollapsed = !transactionsCollapsed" style="cursor: pointer;">
          <div class="header-title">
            <div class="eco-badge blue">
              <el-icon><Document /></el-icon>
            </div>
            <span>交易记录</span>
          </div>
          <div class="header-actions">
            <el-tag type="info" effect="plain" round size="small">最近10笔</el-tag>
            <el-icon class="collapse-icon" :class="{ rotated: !transactionsCollapsed }">
              <ArrowDown />
            </el-icon>
          </div>
        </div>
      </template>
      <el-table v-show="!transactionsCollapsed" 
        :data="transactions" 
        style="width: 100%" 
        size="small"
        :header-cell-class-name="'eco-table-header'"
        class="eco-transaction-table"
      >
        <el-table-column prop="date" label="日期" width="140">
          <template #default="scope">
            <div class="date-cell">
              <el-icon><Calendar /></el-icon>
              {{ scope.row.date }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="productName" label="环保商品">
          <template #default="scope">
            <div class="product-cell">
              <el-icon color="#67C23A"><Goods /></el-icon>
              {{ scope.row.productName }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="环保币" width="120" align="right">
          <template #default="scope">
            <span class="transaction-amount">-{{ scope.row.amount }}</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Coin, Trophy, ShoppingBag, SuccessFilled, Document, Search, Refresh, View, Star, Calendar, Goods, Filter, Orange, CircleCheck, ArrowDown } from '@element-plus/icons-vue'
import { virtualWalletAPI } from '@/api/garbage'

export default {
  name: 'VirtualWallet',
  components: {
    Coin,
    Trophy,
    ShoppingBag,
    SuccessFilled,
    Document,
    Search,
    Refresh,
    View,
    Star,
    Calendar,
    Goods,
    Filter,
    Orange,
    CircleCheck,
    ArrowDown
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    
    // 数据响应式变量
    const walletInfo = ref({})
    const products = ref([])
    const allProducts = ref([])
    const transactions = ref([])
    const rankingList = ref([])
    const totalPoints = ref(0)
    
    // 折叠状态
    const rankingCollapsed = ref(true)
    const transactionsCollapsed = ref(true)
    
    // 分页相关变量
    const currentPage = ref(1)
    const pageSize = ref(8)
    const totalProducts = ref(0)
    const loading = ref(false)
    
    // 对话框控制变量
    const showProductDialog = ref(false)
    const showPurchaseDialog = ref(false)
    const showSuccessDialog = ref(false)
    const showExchangeDialog = ref(false)
    const exchangePointsValue = ref(10)
    
    // 当前选中商品
    const selectedProduct = ref(null)
    const purchasedProduct = ref(null)
    
    // 默认商品图片
    const defaultProductImage = ref('/images/default-product.jpg')
    const searchName = ref('')
    const searchBrand = ref('')
    
    // 环保币更新事件监听器
    const handleEcoCoinUpdate = (event) => {
      // 当收到环保币更新事件时，重新加载钱包信息和相关数据
      loadWalletInfo()
      loadTotalPoints()
    }
    
    // 返回上一页
    const goBack = () => {
      router.go(-1)
    }
    

    
    // 仅钱包视图
    const onlyWalletView = computed(() => route.query?.view === 'wallet')

    // 获取钱包信息
    const loadWalletInfo = async () => {
      try {
        const response = await virtualWalletAPI.getWallet()
        walletInfo.value = response.data || response
      } catch (error) {
        console.error('获取钱包信息失败:', error)
        ElMessage.error('获取钱包信息失败')
      }
    }
    
    // 获取商品列表（前端分页）
    const loadProducts = async () => {
      loading.value = true
      try {
        const response = await virtualWalletAPI.getAllProducts()
        const list = response.data || response
        allProducts.value = list || []
        totalProducts.value = allProducts.value.length
        paginateProducts()
      } catch (error) {
        console.error('获取商品列表失败:', error)
        ElMessage.error('获取商品列表失败')
        allProducts.value = []
        products.value = []
        totalProducts.value = 0
      } finally {
        loading.value = false
      }
    }
    
    // 前端分页处理
    const paginateProducts = () => {
      const start = (currentPage.value - 1) * pageSize.value
      const end = start + pageSize.value
      products.value = allProducts.value.slice(start, end)
    }
    const searchProducts = async () => {
      currentPage.value = 1
      loading.value = true
      try {
        const name = (searchName.value || '').toLowerCase().trim()
        const brand = (searchBrand.value || '').toLowerCase().trim()
        
        if (!name && !brand) {
          await loadProducts(1)
        } else {
          const response = await virtualWalletAPI.getAllProducts()
          const allList = (response.data || response) || []
          const filteredList = (allList || []).filter(p => {
            const n = String(p.name || '').toLowerCase()
            const b = String(p.brand || '').toLowerCase()
            return (!name || n.includes(name)) && (!brand || b.includes(brand))
          })
          products.value = filteredList
          totalProducts.value = filteredList.length
        }
      } catch (error) {
        console.error('搜索商品失败:', error)
        ElMessage.error('搜索商品失败')
      } finally {
        loading.value = false
      }
    }
    const resetSearch = async () => {
      searchName.value = ''
      searchBrand.value = ''
      currentPage.value = 1
      await loadProducts(1)
    }
    
    // 分页变化处理
    const handlePageChange = async (page) => {
      await loadProducts(page)
      document.querySelector('.products-card')?.scrollIntoView({ behavior: 'smooth' })
    }
    
    // 每页数量变化处理
    const handleSizeChange = async (size) => {
      pageSize.value = size
      currentPage.value = 1
      await loadProducts(1)
    }
    
    // 获取排行榜
    const loadRanking = async () => {
      try {
        const response = await virtualWalletAPI.getGreenConsumptionRanking(10)
        rankingList.value = response.data || response
      } catch (error) {
        console.error('获取排行榜失败:', error)
        ElMessage.error('获取排行榜失败')
      }
    }
    const loadTransactions = async () => {
      try {
        const response = await virtualWalletAPI.getUserTransactions(0, 10)
        transactions.value = (response.data && response.data.content) || response.data || response
      } catch (error) {
        console.error('获取交易记录失败:', error)
      }
    }
    
    // 获取总积分
    const loadTotalPoints = async () => {
      try {
        const response = await virtualWalletAPI.getTotalPoints()
        // 处理后端返回的数字类型数据
        const pointsData = response.data !== undefined ? response.data : response
        totalPoints.value = typeof pointsData === 'number' ? pointsData : 0
      } catch (error) {
        console.error('获取总积分失败:', error)
        ElMessage.error('获取总积分失败')
      }
    }


    
    // 显示商品详情
    const showProductDetail = (product) => {
      selectedProduct.value = product
      showProductDialog.value = true
    }
    
    // 购买商品
    const purchaseProduct = (productId) => {
      const product = products.value.find(p => p.id === productId)
      if (product) {
        selectedProduct.value = product
        showProductDialog.value = false
        showPurchaseDialog.value = true
      }
    }
    
    // 确认购买
    const confirmPurchase = async () => {
      if (!selectedProduct.value) return
      
      try {
        showPurchaseDialog.value = false
        const balance = (walletInfo.value && walletInfo.value.balance) || 0
        if (balance < selectedProduct.value.price) {
          ElMessage.warning('环保币不足，请先获取环保币')
          return
        }
        const response = await virtualWalletAPI.purchaseProduct(selectedProduct.value.id)
        const result = response.data || response
        
        if (result) {
          purchasedProduct.value = selectedProduct.value
          showSuccessDialog.value = true
          
          // 重新加载数据
          await loadWalletInfo()
          await loadTotalPoints()
          await loadRanking()
          await loadTransactions()
        } else {
          ElMessage.error('购买失败')
        }
      } catch (error) {
        console.error('购买失败:', error)
        ElMessage.error('购买失败: ' + (error.response?.data?.errorMsg || error.message))
      }
    }

    // 确认兑换
    const confirmExchange = async () => {
      if (exchangePointsValue.value > (totalPoints.value || 0)) {
        ElMessage.warning('积分不足')
        return
      }
      if (exchangePointsValue.value < 10) {
        ElMessage.warning('最少兑换10积分')
        return
      }
      
      try {
        await virtualWalletAPI.exchangePoints(exchangePointsValue.value)
        ElMessage.success('兑换成功')
        showExchangeDialog.value = false
        // 刷新数据
        await loadWalletInfo()
        await loadTotalPoints()
      } catch (error) {
        console.error('兑换失败:', error)
        ElMessage.error('兑换失败: ' + (error.response?.data?.errorMsg || error.message))
      }
    }
    
    // 初始化数据
    onMounted(async () => {
      loading.value = true
      await loadWalletInfo()
      const rec = route.query?.recommend
      if (rec) {
        searchName.value = String(rec)
        await searchProducts()
      } else {
        await loadProducts(1)
      }
      await loadRanking()
      await loadTotalPoints()
      await loadTransactions()
      window.addEventListener('ecoCoinUpdate', handleEcoCoinUpdate)
      loading.value = false
    })
    
    // 移除事件监听器
    onUnmounted(() => {
      window.removeEventListener('ecoCoinUpdate', handleEcoCoinUpdate)
    })
    
    return {
      walletInfo,
      products,
      transactions,
      rankingList,
      totalPoints,
      currentPage,
      pageSize,
      totalProducts,
      loading,
      rankingCollapsed,
      transactionsCollapsed,
      showProductDialog,
      showPurchaseDialog,
      showSuccessDialog,
      selectedProduct,
      purchasedProduct,
      defaultProductImage,
      searchName,
      searchBrand,
      goBack,
      showProductDetail,
      purchaseProduct,
      confirmPurchase,
      onlyWalletView,
      searchProducts,
      resetSearch,
      showExchangeDialog,
      exchangePointsValue,
      confirmExchange,
      handlePageChange,
      handleSizeChange
    }
  }
}
</script>

<style scoped>
/* 绿色环保主题样式 */
.virtual-wallet {
  padding: 20px;
  background: linear-gradient(135deg, #E8F5E9 0%, #C8E6C9 50%, #A5D6A7 100%);
  min-height: 100vh;
  position: relative;
  overflow-x: hidden;
  font-family: 'PingFang SC', 'Helvetica Neue', Helvetica, 'microsoft yahei', arial, STHeiTi, sans-serif;
}

/* 装饰性背景图案 */
.eco-bg-pattern {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: 
    radial-gradient(circle at 20% 80%, rgba(76, 175, 80, 0.08) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(129, 199, 132, 0.08) 0%, transparent 50%),
    radial-gradient(circle at 40% 40%, rgba(165, 214, 167, 0.05) 0%, transparent 40%);
  pointer-events: none;
  z-index: 0;
}

/* 装饰性叶子 */
.eco-leaf {
  position: fixed;
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.15) 0%, rgba(129, 199, 132, 0.1) 100%);
  border-radius: 0 50% 0 50%;
  transform: rotate(45deg);
  pointer-events: none;
  z-index: 0;
  animation: float 6s ease-in-out infinite;
}

.eco-leaf.leaf-1 {
  top: 10%;
  right: 5%;
  animation-delay: 0s;
}

.eco-leaf.leaf-2 {
  top: 40%;
  left: 3%;
  width: 40px;
  height: 40px;
  animation-delay: 2s;
}

.eco-leaf.leaf-3 {
  bottom: 20%;
  right: 8%;
  width: 50px;
  height: 50px;
  animation-delay: 4s;
}

@keyframes float {
  0%, 100% { transform: rotate(45deg) translateY(0); }
  50% { transform: rotate(45deg) translateY(-10px); }
}

/* 装饰性圆形 */
.eco-circle {
  position: fixed;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.1) 0%, rgba(129, 199, 132, 0.05) 100%);
  pointer-events: none;
  z-index: 0;
}

.eco-circle.circle-1 {
  width: 300px;
  height: 300px;
  top: -100px;
  left: -100px;
}

.eco-circle.circle-2 {
  width: 200px;
  height: 200px;
  bottom: 10%;
  right: -50px;
}

/* 页面头部 */
.custom-page-header {
  position: relative;
  z-index: 1;
  margin-bottom: 20px;
}

.custom-page-header :deep(.el-page-header__left) {
  color: #2E7D32;
}

.custom-page-header :deep(.el-page-header__content) {
  color: #1B5E20;
  font-weight: 600;
  font-size: 18px;
}

/* 通用卡片样式 */
.eco-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 4px 20px rgba(76, 175, 80, 0.1);
  position: relative;
  z-index: 1;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
}

.eco-card :deep(.el-card__header) {
  border-bottom: 1px solid rgba(76, 175, 80, 0.1);
  padding: 16px 20px;
}

/* 卡片头部样式 */
.eco-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 18px;
  font-weight: 600;
  color: #2E7D32;
}

/* 环保徽章 */
.eco-badge {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: linear-gradient(135deg, #FFECB3 0%, #FFE082 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #F57C00;
  font-size: 18px;
}

.eco-badge.green {
  background: linear-gradient(135deg, #C8E6C9 0%, #A5D6A7 100%);
  color: #2E7D32;
}

.eco-badge.blue {
  background: linear-gradient(135deg, #B3E5FC 0%, #81D4FA 100%);
  color: #0277BD;
}

/* 钱包卡片特殊样式 */
.eco-card-gradient {
  background: linear-gradient(135deg, #ffffff 0%, #f1f8e9 100%);
  border-left: 4px solid #4CAF50;
}

/* 钱包统计区域 */
.wallet-stats {
  display: flex;
  align-items: center;
  gap: 24px;
  flex-wrap: wrap;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-label {
  font-size: 12px;
  color: #81C784;
  font-weight: 500;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
}

.stat-value.eco-coin {
  color: #FF8F00;
}

.stat-value.eco-points {
  color: #4CAF50;
}

.stat-value.eco-carbon {
  color: #2E7D32;
}

.stat-divider {
  width: 1px;
  height: 40px;
  background: linear-gradient(180deg, transparent 0%, rgba(76, 175, 80, 0.3) 50%, transparent 100%);
}

.exchange-btn {
  margin-top: 4px;
}

.wallet-icon {
  background: linear-gradient(135deg, #66BB6A 0%, #43A047 100%);
  border-radius: 50%;
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 15px rgba(76, 175, 80, 0.4);
}

.eco-pulse {
  animation: ecoPulse 2s ease-in-out infinite;
}

@keyframes ecoPulse {
  0%, 100% { transform: scale(1); box-shadow: 0 4px 15px rgba(76, 175, 80, 0.4); }
  50% { transform: scale(1.05); box-shadow: 0 6px 25px rgba(76, 175, 80, 0.6); }
}

.eco-icon {
  color: #4CAF50;
  margin-right: 8px;
}

/* 卡片基础样式 */
.wallet-card,
.ranking-card,
.products-card {
  margin-bottom: 20px;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(76, 175, 80, 0.1);
  border: none;
}

.wallet-card :deep(.el-card__body) {
  padding: 24px;
}

.wallet-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.wallet-info h3 {
  margin: 0 0 20px 0;
  color: #1B5E20;
  font-size: 20px;
  display: flex;
  align-items: center;
}

/* 排行榜样式 */
.rank-badge {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: #E0E0E0;
  color: #757575;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 14px;
  margin: 0 auto;
}

.rank-badge.top-three {
  background: linear-gradient(135deg, #FFD700 0%, #FFA000 100%);
  color: #fff;
}

.rank-badge.top-three:nth-child(2) {
  background: linear-gradient(135deg, #C0C0C0 0%, #9E9E9E 100%);
}

.rank-badge.top-three:nth-child(3) {
  background: linear-gradient(135deg, #CD7F32 0%, #8D6E63 100%);
}

.carbon-badge {
  color: #4CAF50;
  font-weight: 600;
}

.eco-table-header {
  background: #f1f8e9 !important;
  color: #2E7D32 !important;
  font-weight: 600 !important;
}

.ranking-card :deep(.card-header) {
  display: flex;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.ranking-card :deep(.card-header .header-actions),
.products-card :deep(.card-header .header-actions) {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-left: auto;
}

.ranking-card :deep(.card-header .collapse-icon),
.products-card :deep(.card-header .collapse-icon) {
  font-size: 16px;
  color: #909399;
  transition: transform 0.3s ease;
}

.ranking-card :deep(.card-header .collapse-icon.rotated),
.products-card :deep(.card-header .collapse-icon.rotated) {
  transform: rotate(180deg);
}

.ranking-card :deep(.card-header .el-icon) {
  margin-right: 10px;
  color: #67C23A;
}

.products-card :deep(.card-header) {
  display: flex;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.products-card :deep(.card-header .el-icon) {
  margin-right: 10px;
  color: #67C23A;
}

/* 搜索区域样式 */
.eco-search :deep(.el-input__wrapper) {
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(76, 175, 80, 0.1);
}

.eco-input :deep(.el-input__inner) {
  border-radius: 10px;
}

.eco-btn-primary {
  border-radius: 10px;
  background: linear-gradient(135deg, #66BB6A 0%, #43A047 100%);
  border: none;
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.3);
  transition: all 0.3s ease;
}

.eco-btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(76, 175, 80, 0.4);
}

.eco-btn-default {
  border-radius: 10px;
  border: 1px solid rgba(76, 175, 80, 0.3);
  color: #4CAF50;
  transition: all 0.3s ease;
}

.eco-btn-default:hover {
  background: rgba(76, 175, 80, 0.05);
  border-color: #4CAF50;
}

/* 商品网格 - 4列布局 */
.products-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

@media (max-width: 1400px) {
  .products-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 992px) {
  .products-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 576px) {
  .products-grid {
    grid-template-columns: 1fr;
  }
}

/* 加载骨架屏 */
.loading-overlay {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.loading-overlay :deep(.el-skeleton__item) {
  padding: 20px;
  background: #fff;
  border-radius: 16px;
}

/* 分页样式 */
.eco-pagination {
  display: flex;
  justify-content: center;
  margin-top: 30px;
  padding: 20px 0;
}

.eco-pagination :deep(.el-pagination) {
  --el-pagination-bg-color: #f5f7fa;
  --el-pagination-hover-color: #4CAF50;
}

.eco-pagination :deep(.el-pagination button),
.eco-pagination :deep(.el-pager li) {
  border-radius: 8px;
  margin: 0 4px;
}

.eco-pagination :deep(.el-pager li.is-active) {
  background: linear-gradient(135deg, #66BB6A 0%, #43A047 100%) !important;
  color: #fff !important;
}

.eco-pagination :deep(.el-pagination__sizes) {
  margin-right: 20px;
}

.eco-pagination :deep(.el-select .el-input__wrapper) {
  border-radius: 8px;
}

.eco-pagination :deep(.el-pagination__total) {
  color: #666;
  font-size: 14px;
}

.products-search {
  margin-bottom: 20px;
}

/* 商品卡片 */
.eco-product-card {
  border-radius: 16px;
  overflow: hidden;
  border: none;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  animation: fadeInUp 0.6s ease forwards;
  opacity: 0;
  position: relative;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.eco-product-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 30px rgba(76, 175, 80, 0.2);
}

.eco-product-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  background: linear-gradient(135deg, #66BB6A 0%, #43A047 100%);
  color: #fff;
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 4px;
  z-index: 2;
  box-shadow: 0 2px 8px rgba(76, 175, 80, 0.3);
}

.eco-image-wrapper {
  height: 180px;
  overflow: hidden;
  border-radius: 12px;
  margin-bottom: 15px;
  position: relative;
}

.eco-image-wrapper img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.eco-product-card:hover .eco-image-wrapper img {
  transform: scale(1.08);
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
  border-radius: 12px;
}

.eco-product-card:hover .image-overlay {
  opacity: 1;
}

.product-info h4 {
  margin: 0 0 10px 0;
  color: #1B5E20;
  font-size: 18px;
  font-weight: 600;
}

.product-description {
  color: #666;
  font-size: 14px;
  margin-bottom: 15px;
  flex-grow: 1;
  line-height: 1.5;
}

/* 价格和环保信息 */
.eco-details {
  border-top: 1px solid rgba(76, 175, 80, 0.15);
  padding-top: 15px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price-tag {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.price-label {
  font-size: 11px;
  color: #81C784;
}

.price-value {
  font-size: 24px;
  font-weight: 700;
  color: #FF8F00;
  line-height: 1;
}

.eco-benefits {
  display: flex;
  gap: 8px;
}

/* 交易记录样式 */
.eco-transactions {
  margin-bottom: 40px;
}

.eco-transaction-table :deep(.el-table__header th) {
  background: #f1f8e9;
  color: #2E7D32;
  font-weight: 600;
}

.date-cell {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #666;
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

.transaction-amount {
  color: #FF8F00;
  font-weight: 600;
  font-size: 15px;
}

/* 详情弹窗样式优化 */
.detail-image {
  text-align: center;
  margin-bottom: 20px;
}

.detail-image img {
  max-width: 100%;
  max-height: 200px;
  border-radius: 8px;
}

.detail-info .description {
  color: #606266;
  margin-bottom: 20px;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  font-size: 16px;
}

.detail-item label {
  font-weight: bold;
  color: #303133;
}

.purchase-confirm p {
  text-align: center;
  margin: 15px 0;
  font-size: 16px;
}

.purchase-confirm .amount {
  font-weight: bold;
  color: #67C23A;
}

.purchase-success {
  text-align: center;
}

.purchase-success .el-icon {
  margin-bottom: 20px;
}

.purchase-success p {
  margin: 10px 0;
  font-size: 16px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.points-row {
  display: flex;
  align-items: center;
  margin: 8px 0;
}

.exchange-dialog-content {
  padding: 10px;
}

.exchange-info {
  margin-bottom: 20px;
  background: #f0f9eb;
  padding: 15px;
  border-radius: 8px;
}

.exchange-info p {
  margin: 5px 0;
  font-size: 14px;
  color: #606266;
}

.exchange-rate .highlight {
  color: #67C23A;
  font-weight: bold;
  font-size: 16px;
}

.exchange-result {
  margin-top: 20px;
  text-align: right;
  font-size: 16px;
}

.exchange-result .gain {
  color: #67C23A;
  font-weight: bold;
  font-size: 20px;
}

/* 兑换对话框样式优化 */
.exchange-dialog-content {
  padding: 10px;
}

.exchange-info {
  margin-bottom: 20px;
  background: linear-gradient(135deg, #f1f8e9 0%, #e8f5e9 100%);
  padding: 20px;
  border-radius: 12px;
  border: 1px solid rgba(76, 175, 80, 0.2);
}

.exchange-info p {
  margin: 8px 0;
  font-size: 14px;
  color: #555;
}

.exchange-rate {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed rgba(76, 175, 80, 0.3);
}

.exchange-rate .highlight {
  color: #4CAF50;
  font-weight: bold;
  font-size: 18px;
}

.exchange-result {
  margin-top: 20px;
  text-align: right;
  font-size: 16px;
  padding: 15px;
  background: rgba(255, 243, 224, 0.5);
  border-radius: 10px;
}

/* 响应式优化 */
@media (max-width: 768px) {
  .virtual-wallet {
    padding: 12px;
  }
  
  .wallet-stats {
    gap: 16px;
  }
  
  .stat-divider {
    display: none;
  }
  
  .wallet-icon {
    width: 60px;
    height: 60px;
  }
  
  .products-grid {
    grid-template-columns: 1fr;
  }
  
  .eco-search .el-form-item {
    margin-bottom: 10px;
    width: 100%;
  }
  
  .eco-search :deep(.el-input) {
    width: 100% !important;
  }
}

/* 滚动条美化 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: rgba(76, 175, 80, 0.05);
  border-radius: 4px;
}

::-webkit-scrollbar-thumb {
  background: rgba(76, 175, 80, 0.3);
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: rgba(76, 175, 80, 0.5);
}
</style>
