import { defineStore } from 'pinia'
import { authApi } from '@/api'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null')
  }),
  
  getters: {
    isLoggedIn: (state) => !!state.token,
    role: (state) => state.userInfo?.role || '',
    username: (state) => state.userInfo?.username || '',
    realName: (state) => state.userInfo?.realName || ''
  },
  
  actions: {
    async login(loginForm) {
      const res = await authApi.login(loginForm)
      const { token, ...userInfo } = res.data
      
      this.token = token
      this.userInfo = userInfo
      
      localStorage.setItem('token', token)
      localStorage.setItem('userInfo', JSON.stringify(userInfo))
      
      return res
    },
    
    async logout() {
      try {
        await authApi.logout()
      } catch (e) {
        console.error('退出登录请求失败:', e)
      }
      
      this.token = ''
      this.userInfo = null
      
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    },
    
    async getUserInfo() {
      const res = await authApi.getUserInfo()
      this.userInfo = res.data
      localStorage.setItem('userInfo', JSON.stringify(res.data))
      return res
    },
    
    setUserInfo(userInfo) {
      this.userInfo = userInfo
      localStorage.setItem('userInfo', JSON.stringify(userInfo))
    },
    
    setToken(token) {
      this.token = token
      localStorage.setItem('token', token)
    }
  }
})
