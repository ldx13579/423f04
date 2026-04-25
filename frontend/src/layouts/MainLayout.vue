<template>
  <el-container class="main-layout">
    <el-header>
      <div class="header-left">
        <router-link to="/home" class="logo">
          <el-icon :size="28"><Farm /></el-icon>
          <span class="logo-text">助农扶贫系统</span>
        </router-link>
      </div>
      <div class="header-center">
        <router-link to="/home" class="nav-item">首页</router-link>
        <router-link to="/product" class="nav-item">农产品商城</router-link>
        <router-link to="/cart" class="nav-item cart-item">
          购物车
          <el-badge :value="cartCount" :hidden="cartCount === 0" class="cart-badge" />
        </router-link>
      </div>
      <div class="header-right">
        <template v-if="isLoggedIn">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-icon :size="18"><User /></el-icon>
              <span class="username">{{ realName || username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="user">
                  <el-icon><User /></el-icon>
                  个人中心
                </el-dropdown-item>
                <el-dropdown-item command="order">
                  <el-icon><Document /></el-icon>
                  我的订单
                </el-dropdown-item>
                <el-dropdown-item command="address">
                  <el-icon><Location /></el-icon>
                  收货地址
                </el-dropdown-item>
                <el-dropdown-item divided command="logout" class="logout-item">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <router-link to="/login" class="login-link">登录</router-link>
          <span class="divider">|</span>
          <router-link to="/register" class="register-link">注册</router-link>
        </template>
      </div>
    </el-header>
    <el-main>
      <router-view />
    </el-main>
    <el-footer class="main-footer">
      <div class="footer-content">
        <p>助农扶贫系统 - 助力乡村振兴</p>
        <p class="copyright">Copyright © 2024 助农扶贫系统</p>
      </div>
    </el-footer>
  </el-container>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { cartApi } from '@/api'

const router = useRouter()
const userStore = useUserStore()

const cartCount = ref(0)

const isLoggedIn = computed(() => userStore.isLoggedIn)
const username = computed(() => userStore.username)
const realName = computed(() => userStore.realName)

const fetchCartCount = async () => {
  if (isLoggedIn.value) {
    try {
      const res = await cartApi.getCount()
      cartCount.value = res.data
    } catch (e) {
      console.error('获取购物车数量失败:', e)
    }
  }
}

const handleCommand = (command) => {
  switch (command) {
    case 'user':
      router.push('/user')
      break
    case 'order':
      router.push('/order')
      break
    case 'address':
      router.push('/address')
      break
    case 'logout':
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        await userStore.logout()
        router.push('/login')
      }).catch(() => {})
      break
  }
}

onMounted(() => {
  fetchCartCount()
})
</script>

<style scoped lang="scss">
.main-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.el-header {
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 0 40px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 60px;
}

.header-left {
  .logo {
    display: flex;
    align-items: center;
    color: #409eff;
    text-decoration: none;
    
    .logo-text {
      margin-left: 8px;
      font-size: 18px;
      font-weight: 600;
    }
  }
}

.header-center {
  display: flex;
  align-items: center;
  
  .nav-item {
    padding: 8px 20px;
    color: #606266;
    text-decoration: none;
    font-size: 15px;
    transition: color 0.3s;
    
    &:hover, &.router-link-active {
      color: #409eff;
    }
    
    &.cart-item {
      position: relative;
      
      .cart-badge {
        position: absolute;
        top: 2px;
        right: 5px;
      }
    }
  }
}

.header-right {
  display: flex;
  align-items: center;
  
  .user-info {
    display: flex;
    align-items: center;
    cursor: pointer;
    color: #606266;
    
    .username {
      margin: 0 5px;
    }
  }
  
  .login-link, .register-link {
    color: #606266;
    text-decoration: none;
    padding: 5px 10px;
    
    &:hover {
      color: #409eff;
    }
  }
  
  .divider {
    color: #dcdfe6;
    margin: 0 5px;
  }
}

.el-main {
  flex: 1;
  padding: 20px 40px;
  background-color: #f5f7fa;
}

.main-footer {
  background-color: #303133;
  color: #909399;
  text-align: center;
  padding: 30px 0;
  
  .footer-content {
    p {
      margin: 5px 0;
    }
    
    .copyright {
      font-size: 12px;
      color: #606266;
    }
  }
}

.logout-item {
  color: #f56c6c;
}
</style>
