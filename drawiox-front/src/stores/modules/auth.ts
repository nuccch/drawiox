import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/modules/auth'

interface User {
  id: number
  userId: number
  userName: string
  nickName: string
  email: string
  roles: string[]
  avatar?: string
}

interface LoginParams {
  userName: string
  password: string
}

interface RegisterParams {
  userName: string
  nickName: string
  email: string
  password: string
  password2: string
}

export const useAuthStore = defineStore('auth', () => {
  // 状态
  const token = ref<string>(localStorage.getItem('token') || '')
  const user = ref<User | null>(null)
  const loading = ref(false)

  // 计算属性
  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => user.value?.roles?.includes('admin') || false)

  // 方法
  const setToken = (newToken: string) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const setUser = (userData: User) => {
    user.value = userData
    localStorage.setItem('user', JSON.stringify(userData))
  }

  const clearAuth = () => {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  const login = async (params: LoginParams) => {
    loading.value = true
    try {
      const response = await authApi.login(params)
      
      console.log('登录响应:', response)
      
      if (response && response.data) {
        // 后端返回的结构是 { status, msg, data }
        // data 字段包含实际的登录信息 { token, nickName, userName }
        const loginData = response.data.data
        
        if (loginData && loginData.token) {
          const { token: accessToken, nickName, userName } = loginData
          
          setToken(accessToken)
          setUser({
            id: 0,
            userId: 0,
            userName,
            nickName,
            email: '',
            roles: ['user']
          })

          return { success: true, data: user.value }
        }
      }
      
      return { success: false, message: '登录失败' }
    } catch (error: any) {
      console.error('登录失败:', error)
      const message = error?.response?.data?.msg || error?.message || '登录失败'
      return { success: false, message }
    } finally {
      loading.value = false
    }
  }

  const register = async (params: RegisterParams) => {
    loading.value = true
    try {
      const response = await authApi.register({
        userName: params.userName,
        nickName: params.nickName,
        email: params.email,
        password: params.password
      })
      
      if (String(response?.data?.status) === '200') {
        return { success: true, message: response.data.msg || '注册成功' }
      }
      
      return { success: false, message: response?.data?.msg || '注册失败' }
    } catch (error: any) {
      console.error('注册失败:', error)
      const message = error?.response?.data?.msg || error?.message || '注册失败'
      return { success: false, message }
    } finally {
      loading.value = false
    }
  }

  const logout = async () => {
    try {
      await authApi.logout()
      clearAuth()
      return { success: true }
    } catch (error: any) {
      console.error('登出失败:', error)
      // 即使API调用失败，也清除本地token
      clearAuth()
      return { success: false }
    }
  }

  const getUserInfo = async () => {
    try {
      const response = await authApi.getUserInfo()
      
      if (response && response.data) {
        setUser(response.data.data)
        return { success: true, data: response.data.data }
      }
      
      return { success: false }
    } catch (error: any) {
      console.error('获取用户信息失败:', error)
      // 如果获取用户信息失败，清除token
      clearAuth()
      return { success: false }
    }
  }

  // 初始化时恢复用户信息
  const initAuth = () => {
    const savedUser = localStorage.getItem('user')
    if (savedUser) {
      try {
        user.value = JSON.parse(savedUser)
      } catch (error) {
        console.error('解析用户信息失败:', error)
        clearAuth()
      }
    }
  }

  // 初始化
  initAuth()

  return {
    // 状态
    token,
    user,
    loading,
    // 计算属性
    isLoggedIn,
    isAdmin,
    // 方法
    setToken,
    setUser,
    clearAuth,
    login,
    register,
    logout,
    getUserInfo,
    initAuth
  }
})