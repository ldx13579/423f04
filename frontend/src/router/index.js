import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/index.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/home/index.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'product',
        name: 'Product',
        component: () => import('@/views/product/index.vue'),
        meta: { title: '农产品商城' }
      },
      {
        path: 'product/:id',
        name: 'ProductDetail',
        component: () => import('@/views/product/detail.vue'),
        meta: { title: '商品详情' }
      },
      {
        path: 'cart',
        name: 'Cart',
        component: () => import('@/views/cart/index.vue'),
        meta: { title: '购物车', requiresAuth: true }
      },
      {
        path: 'order',
        name: 'Order',
        component: () => import('@/views/order/index.vue'),
        meta: { title: '我的订单', requiresAuth: true }
      },
      {
        path: 'order/create',
        name: 'CreateOrder',
        component: () => import('@/views/order/create.vue'),
        meta: { title: '创建订单', requiresAuth: true }
      },
      {
        path: 'order/:id',
        name: 'OrderDetail',
        component: () => import('@/views/order/detail.vue'),
        meta: { title: '订单详情', requiresAuth: true }
      },
      {
        path: 'address',
        name: 'Address',
        component: () => import('@/views/address/index.vue'),
        meta: { title: '收货地址', requiresAuth: true }
      },
      {
        path: 'user',
        name: 'UserCenter',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    meta: { requiresAuth: true, roles: ['ADMIN'] },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/admin/dashboard/index.vue'),
        meta: { title: '数据概览' }
      },
      {
        path: 'farmer',
        name: 'AdminFarmer',
        component: () => import('@/views/admin/farmer/index.vue'),
        meta: { title: '农户管理' }
      },
      {
        path: 'farmer/:id',
        name: 'AdminFarmerDetail',
        component: () => import('@/views/admin/farmer/detail.vue'),
        meta: { title: '农户详情' }
      },
      {
        path: 'product',
        name: 'AdminProduct',
        component: () => import('@/views/admin/product/index.vue'),
        meta: { title: '农产品管理' }
      },
      {
        path: 'product/audit',
        name: 'AdminProductAudit',
        component: () => import('@/views/admin/product/audit.vue'),
        meta: { title: '产品审核' }
      },
      {
        path: 'project',
        name: 'AdminProject',
        component: () => import('@/views/admin/project/index.vue'),
        meta: { title: '扶贫项目管理' }
      },
      {
        path: 'project/:id',
        name: 'AdminProjectDetail',
        component: () => import('@/views/admin/project/detail.vue'),
        meta: { title: '项目详情' }
      },
      {
        path: 'order',
        name: 'AdminOrder',
        component: () => import('@/views/admin/order/index.vue'),
        meta: { title: '订单管理' }
      },
      {
        path: 'order/:id',
        name: 'AdminOrderDetail',
        component: () => import('@/views/admin/order/detail.vue'),
        meta: { title: '订单详情' }
      },
      {
        path: 'category',
        name: 'AdminCategory',
        component: () => import('@/views/admin/category/index.vue'),
        meta: { title: '分类管理' }
      },
      {
        path: 'user',
        name: 'AdminUser',
        component: () => import('@/views/admin/user/index.vue'),
        meta: { title: '用户管理' }
      }
    ]
  },
  {
    path: '/farmer',
    component: () => import('@/layouts/FarmerLayout.vue'),
    redirect: '/farmer/dashboard',
    meta: { requiresAuth: true, roles: ['FARMER', 'ADMIN'] },
    children: [
      {
        path: 'dashboard',
        name: 'FarmerDashboard',
        component: () => import('@/views/farmer/dashboard/index.vue'),
        meta: { title: '数据概览' }
      },
      {
        path: 'info',
        name: 'FarmerInfo',
        component: () => import('@/views/farmer/info/index.vue'),
        meta: { title: '农户信息' }
      },
      {
        path: 'assistance',
        name: 'FarmerAssistance',
        component: () => import('@/views/farmer/assistance/index.vue'),
        meta: { title: '帮扶历史' }
      },
      {
        path: 'product',
        name: 'FarmerProduct',
        component: () => import('@/views/farmer/product/index.vue'),
        meta: { title: '我的产品' }
      },
      {
        path: 'product/add',
        name: 'FarmerProductAdd',
        component: () => import('@/views/farmer/product/form.vue'),
        meta: { title: '发布产品' }
      },
      {
        path: 'product/edit/:id',
        name: 'FarmerProductEdit',
        component: () => import('@/views/farmer/product/form.vue'),
        meta: { title: '编辑产品' }
      },
      {
        path: 'order',
        name: 'FarmerOrder',
        component: () => import('@/views/farmer/order/index.vue'),
        meta: { title: '订单管理' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 助农扶贫系统` : '助农扶贫系统'
  
  const userStore = useUserStore()
  const token = localStorage.getItem('token')
  
  if (to.meta.requiresAuth && !token) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }
  
  if (token && (to.path === '/login' || to.path === '/register')) {
    next({ path: '/' })
    return
  }
  
  if (to.meta.roles && to.meta.roles.length > 0) {
    const userRole = userStore.userInfo?.role
    if (!to.meta.roles.includes(userRole)) {
      next({ path: '/' })
      return
    }
  }
  
  next()
})

export default router
