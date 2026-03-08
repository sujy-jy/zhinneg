<template>
  <div class="virtual-wallet">
    <el-page-header @back="goBack" content="绿色商城" />
    
    <!-- 用户钱包信息 -->
    <el-card class="wallet-card">
      <div class="wallet-header">
        <div class="wallet-info">
          <h3>我的环保钱包</h3>
          <p class="balance">环保币余额: <span class="amount">{{ walletInfo.balance || 0 }}</span></p>
          <div class="points-row">
            <p class="points">积分余额: <span class="amount">{{ totalPoints || 0 }}</span></p>
            <el-button type="primary" size="small" round @click="showExchangeDialog = true" style="margin-left: 10px;">
              积分兑换
            </el-button>
          </div>
          <p class="carbon">累计减碳量: <span class="amount">{{ formatCarbonReduction(totalCarbonReduction) }} kg</span></p>
        </div>
        <div class="wallet-icon">
          <el-icon :size="60" color="#67C23A"><Coin /></el-icon>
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
    <el-card class="ranking-card" v-if="!onlyWalletView">
      <template #header>
        <div class="card-header">
          <span><el-icon><Trophy /></el-icon> 绿色消费排行榜</span>
        </div>
      </template>
      <div class="ranking-list">
        <el-table :data="rankingList" style="width: 100%" stripe>
          <el-table-column prop="userId" label="用户ID" width="100" />
          <el-table-column prop="totalPoints" label="消费积分" width="120">
            <template #default="scope">
              <el-tag type="success">{{ scope.row.totalPoints }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="totalCarbonReduction" label="减碳量(kg)">
            <template #default="scope">
              {{ formatCarbonReduction(scope.row.totalCarbonReduction) }}
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>
    
    <!-- 商品列表 -->
    <el-card class="products-card" v-if="!onlyWalletView">
      <template #header>
        <div class="card-header">
          <span><el-icon><ShoppingBag /></el-icon> 绿色商品</span>
        </div>
      </template>
      <div class="products-search">
        <el-form :inline="true" @submit.prevent>
          <el-form-item label="商品名">
            <el-input v-model="searchName" placeholder="输入商品名" clearable />
          </el-form-item>
          <el-form-item label="品牌">
            <el-input v-model="searchBrand" placeholder="输入品牌" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="searchProducts">搜索</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      <div class="products-grid">
        <el-card 
          v-for="product in products" 
          :key="product.id" 
          class="product-card"
          @click="showProductDetail(product)"
        >
          <div class="product-content">
            <div class="product-image">
              <img :src="product.imageUrl || defaultProductImage" :alt="product.name" />
            </div>
            <div class="product-info">
              <h4>{{ product.name }}</h4>
              <p class="product-description">{{ product.description }}</p>
              <div class="product-details">
                <div class="price">价格: <span class="amount">{{ product.price }}</span> 环保币</div>
                <div class="points">积分奖励: <span class="amount">{{ product.price * (product.pointsRatio || 3) }}</span></div>
                <div class="carbon">减碳量: <span class="amount">{{ formatCarbonReduction(product.carbonReduction) }} kg</span></div>
              </div>
            </div>
          </div>
        </el-card>
      </div>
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
          <div class="detail-item">
            <label>减碳量:</label>
            <span>{{ formatCarbonReduction(selectedProduct.carbonReduction) }} kg</span>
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
    <el-card class="products-card" v-if="!onlyWalletView">
      <template #header>
        <div class="card-header">
          <span><el-icon><Document /></el-icon> 交易记录</span>
        </div>
      </template>
      <el-table :data="transactions" style="width: 100%" size="small">
        <el-table-column prop="date" label="日期" width="140" />
        <el-table-column prop="productName" label="商品" />
        <el-table-column prop="amount" label="环保币" width="100" />
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Coin, Trophy, ShoppingBag, SuccessFilled, Document } from '@element-plus/icons-vue'
import { virtualWalletAPI } from '@/api/garbage'

export default {
  name: 'VirtualWallet',
  components: {
    Coin,
    Trophy,
    ShoppingBag,
    SuccessFilled,
    Document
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
    const totalCarbonReduction = ref(0)
    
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
      // 当收到环保币更新事件时，重新加载钱包信息
      loadWalletInfo()
    }
    
    // 返回上一页
    const goBack = () => {
      router.go(-1)
    }
    
    // 格式化碳减排量显示
    const formatCarbonReduction = (value) => {
      if (value === null || value === undefined) {
        return '0.00'
      }
      
      // 如果是对象，尝试提取数值
      if (typeof value === 'object') {
        const numericValue = value.value || value.amount || value.total || 0
        return parseFloat(numericValue).toFixed(2)
      }
      
      // 如果是字符串，尝试转换为数字
      if (typeof value === 'string') {
        const numericValue = parseFloat(value)
        return isNaN(numericValue) ? '0.00' : numericValue.toFixed(2)
      }
      
      // 如果是数字，直接格式化
      if (typeof value === 'number') {
        return value.toFixed(2)
      }
      
      // 其他情况返回默认值
      return '0.00'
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
    
    // 获取商品列表
    const loadProducts = async () => {
      try {
        const response = await virtualWalletAPI.getAllProducts()
        const list = response.data || response
        products.value = list || []
        allProducts.value = list || []
      } catch (error) {
        console.error('获取商品列表失败:', error)
        ElMessage.error('获取商品列表失败')
      }
    }
    const searchProducts = async () => {
      try {
        const name = (searchName.value || '').toLowerCase()
        const brand = (searchBrand.value || '').toLowerCase()
        if (!name && !brand) {
          products.value = allProducts.value
        } else {
          products.value = (allProducts.value || []).filter(p => {
            const n = String(p.name || '').toLowerCase()
            const b = String(p.brand || '').toLowerCase()
            return (!name || n.includes(name)) && (!brand || b.includes(brand))
          })
        }
      } catch (error) {
        console.error('搜索商品失败:', error)
        ElMessage.error('搜索商品失败')
      }
    }
    const resetSearch = async () => {
      searchName.value = ''
      searchBrand.value = ''
      await loadProducts()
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

    // 获取总减碳量
    const loadTotalCarbonReduction = async () => {
      try {
        const response = await virtualWalletAPI.getTotalCarbonReduction()
        // 处理后端返回的数字类型数据
        const carbonData = response.data !== undefined ? response.data : response
        totalCarbonReduction.value = typeof carbonData === 'number' ? carbonData : 0
      } catch (error) {
        console.error('获取总减碳量失败:', error)
        ElMessage.error('获取总减碳量失败')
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
          await loadTotalCarbonReduction()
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
      await loadWalletInfo()
      const rec = route.query?.recommend
      if (rec) {
        searchName.value = String(rec)
        await searchProducts()
      } else {
        await loadProducts()
      }
      await loadRanking()
      await loadTotalPoints()
      await loadTotalCarbonReduction()
      await loadTransactions()
      window.addEventListener('ecoCoinUpdate', handleEcoCoinUpdate)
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
      totalCarbonReduction,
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
      formatCarbonReduction,
      searchProducts,
      resetSearch,
      showExchangeDialog,
      exchangePointsValue,
      confirmExchange
    }
  }
}
</script>

<style scoped>
.virtual-wallet {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: 100vh;
}

.wallet-card,
.ranking-card,
.products-card {
  margin-bottom: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.wallet-card :deep(.el-card__body) {
  padding: 20px;
}

.wallet-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.wallet-info h3 {
  margin: 0 0 15px 0;
  color: #303133;
}

.wallet-info p {
  margin: 8px 0;
  font-size: 16px;
}

.wallet-info .amount {
  font-weight: bold;
  color: #67C23A;
}

.wallet-icon {
  background: linear-gradient(135deg, #67C23A 0%, #95de64 100%);
  border-radius: 50%;
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.ranking-card :deep(.card-header) {
  display: flex;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
  color: #303133;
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

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.products-search {
  margin-bottom: 15px;
}

.product-card {
  cursor: pointer;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12) !important;
}

.product-content {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.product-image {
  height: 200px;
  overflow: hidden;
  border-radius: 8px;
  margin-bottom: 15px;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-info h4 {
  margin: 0 0 10px 0;
  color: #303133;
  font-size: 18px;
}

.product-description {
  color: #606266;
  font-size: 14px;
  margin-bottom: 15px;
  flex-grow: 1;
}

.product-details {
  border-top: 1px solid #ebeef5;
  padding-top: 15px;
}

.product-details > div {
  margin-bottom: 8px;
  font-size: 14px;
}

.product-details .amount {
  font-weight: bold;
  color: #67C23A;
}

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
</style>