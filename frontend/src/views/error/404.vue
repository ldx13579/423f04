<template>
  <div class="error-page">
    <div class="error-content">
      <h1 class="error-code">404</h1>
      <h2 class="error-title">页面不存在</h2>
      <p class="error-desc">抱歉，您访问的页面不存在或已被移除</p>
      <el-button type="primary" size="large" @click="goHome">
        返回首页
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const goHome = () => {
  router.push('/home')
}
</script>

<style scoped lang="scss">
.error-page {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.error-content {
  text-align: center;
  
  .error-code {
    font-size: 120px;
    color: #409eff;
    margin: 0;
    line-height: 1;
  }
  
  .error-title {
    font-size: 32px;
    color: #303133;
    margin: 20px 0 10px;
  }
  
  .error-desc {
    font-size: 16px;
    color: #909399;
    margin-bottom: 40px;
  }
}
</style>
