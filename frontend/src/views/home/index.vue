<template>
  <div class="home-container">
    <div class="banner-section">
      <div class="banner-content">
        <h1>助农扶贫系统</h1>
        <p>连接城乡，助力乡村振兴</p>
        <div class="banner-actions">
          <el-button type="primary" size="large" @click="goToProduct">
            浏览农产品
          </el-button>
          <el-button size="large" @click="goToProject">
            了解扶贫项目
          </el-button>
        </div>
      </div>
    </div>
    
    <div class="feature-section">
      <div class="section-title">
        <h2>系统功能</h2>
        <p>全方位助力乡村振兴</p>
      </div>
      <div class="feature-list">
        <div class="feature-item">
          <el-icon :size="48"><Goods /></el-icon>
          <h3>农产品商城</h3>
          <p>优质农产品，产地直供，新鲜直达</p>
        </div>
        <div class="feature-item">
          <el-icon :size="48"><OfficeBuilding /></el-icon>
          <h3>扶贫项目</h3>
          <p>项目立项、资金拨付、进度追踪</p>
        </div>
        <div class="feature-item">
          <el-icon :size="48"><User /></el-icon>
          <h3>农户档案</h3>
          <p>贫困等级、帮扶历史全方位管理</p>
        </div>
        <div class="feature-item">
          <el-icon :size="48"><Document /></el-icon>
          <h3>订单管理</h3>
          <p>全流程订单状态跟踪与管理</p>
        </div>
      </div>
    </div>
    
    <div class="product-section">
      <div class="section-title">
        <h2>热销农产品</h2>
        <p>精选优质农产品</p>
      </div>
      <el-row :gutter="20" v-loading="loading">
        <el-col :span="6" v-for="product in hotProducts" :key="product.id">
          <el-card class="product-card" shadow="hover" @click="goToProductDetail(product.id)">
            <img :src="product.coverImage || 'https://picsum.photos/300/200'" class="product-image" />
            <div class="product-info">
              <h4 class="product-name line-clamp-2">{{ product.name }}</h4>
              <div class="product-origin">
                <el-icon><Location /></el-icon>
                <span>{{ product.origin }}</span>
              </div>
              <div class="product-price">
                <span class="price">¥{{ product.price }}</span>
                <span class="unit">/{{ product.unit || '斤' }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <div class="recommend-section">
      <div class="section-title">
        <h2>推荐商品</h2>
        <p>优质推荐，值得信赖</p>
      </div>
      <el-row :gutter="20" v-loading="loading">
        <el-col :span="6" v-for="product in recommendProducts" :key="product.id">
          <el-card class="product-card" shadow="hover" @click="goToProductDetail(product.id)">
            <img :src="product.coverImage || 'https://picsum.photos/300/200'" class="product-image" />
            <div class="product-info">
              <h4 class="product-name line-clamp-2">{{ product.name }}</h4>
              <div class="product-price">
                <span class="price">¥{{ product.price }}</span>
                <span class="unit">/{{ product.unit || '斤' }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { productApi } from '@/api'

const router = useRouter()

const loading = ref(false)
const hotProducts = ref([])
const recommendProducts = ref([])

const fetchProducts = async () => {
  loading.value = true
  try {
    const [hotRes, recommendRes] = await Promise.all([
      productApi.getHot(8),
      productApi.getRecommend(8)
    ])
    hotProducts.value = hotRes.data || []
    recommendProducts.value = recommendRes.data || []
  } catch (error) {
    console.error('获取商品数据失败:', error)
  } finally {
    loading.value = false
  }
}

const goToProduct = () => {
  router.push('/product')
}

const goToProject = () => {
  router.push('/home')
}

const goToProductDetail = (id) => {
  router.push(`/product/${id}`)
}

onMounted(() => {
  fetchProducts()
})
</script>

<style scoped lang="scss">
.home-container {
  padding: -20px -40px;
  margin: -20px -40px;
}

.banner-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 100px 40px;
  text-align: center;
  
  .banner-content {
    max-width: 800px;
    margin: 0 auto;
    
    h1 {
      color: #fff;
      font-size: 48px;
      margin-bottom: 20px;
    }
    
    p {
      color: rgba(255, 255, 255, 0.8);
      font-size: 20px;
      margin-bottom: 40px;
    }
    
    .banner-actions {
      .el-button {
        margin: 0 10px;
      }
    }
  }
}

.feature-section,
.product-section,
.recommend-section {
  padding: 60px 40px;
  background-color: #fff;
  
  &:nth-child(even) {
    background-color: #f5f7fa;
  }
}

.section-title {
  text-align: center;
  margin-bottom: 40px;
  
  h2 {
    font-size: 32px;
    color: #303133;
    margin-bottom: 10px;
  }
  
  p {
    color: #909399;
    font-size: 16px;
  }
}

.feature-list {
  display: flex;
  justify-content: space-around;
  flex-wrap: wrap;
  
  .feature-item {
    text-align: center;
    width: 200px;
    padding: 30px 20px;
    
    .el-icon {
      color: #409eff;
      margin-bottom: 20px;
    }
    
    h3 {
      font-size: 18px;
      color: #303133;
      margin-bottom: 10px;
    }
    
    p {
      color: #909399;
      font-size: 14px;
    }
  }
}

.product-card {
  cursor: pointer;
  transition: transform 0.3s ease;
  
  &:hover {
    transform: translateY(-5px);
  }
  
  .product-image {
    width: 100%;
    height: 180px;
    object-fit: cover;
    border-radius: 4px;
  }
  
  .product-info {
    padding: 10px 0;
    
    .product-name {
      font-size: 14px;
      color: #303133;
      margin-bottom: 8px;
      min-height: 40px;
    }
    
    .product-origin {
      display: flex;
      align-items: center;
      color: #909399;
      font-size: 12px;
      margin-bottom: 8px;
      
      .el-icon {
        margin-right: 4px;
      }
    }
    
    .product-price {
      .price {
        color: #f56c6c;
        font-size: 18px;
        font-weight: 600;
      }
      
      .unit {
        color: #909399;
        font-size: 12px;
      }
    }
  }
}
</style>
