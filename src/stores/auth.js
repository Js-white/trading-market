import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authAPI } from '../api'

export const useAuthStore = defineStore('auth', () => {
  const user = ref(null)
  const token = ref(localStorage.getItem('token') || '')
  const isAuthenticated = computed(() => !!token.value)
  const isAdmin = computed(() => user.value?.roleName === 'ADMIN')

  const setUser = (userData) => {
    user.value = userData
  }

  const setToken = (newToken) => {
    token.value = newToken
    if (newToken) {
      localStorage.setItem('token', newToken)
    } else {
      localStorage.removeItem('token')
    }
  }

  const login = async (credentials) => {
    try {
      const response = await authAPI.login(credentials)
      if (response.code === 200) {
        setToken(response.data.token)
        setUser(response.data)
        localStorage.setItem('userId', response.data.id)
        localStorage.setItem('username', response.data.username)
        localStorage.setItem('role', response.data.roleName)
        return { success: true }
      }
      return { success: false, message: response.message }
    } catch (error) {
      return { success: false, message: error.response?.data?.message || '登录失败' }
    }
  }

  const register = async (userData) => {
    try {
      const response = await authAPI.register(userData)
      if (response.code === 200) {
        setToken(response.data.token)
        setUser(response.data)
        localStorage.setItem('userId', response.data.id)
        localStorage.setItem('username', response.data.username)
        localStorage.setItem('role', response.data.roleName)
        return { success: true }
      }
      return { success: false, message: response.message }
    } catch (error) {
      return { success: false, message: error.response?.data?.message || '注册失败' }
    }
  }

  const logout = () => {
    user.value = null
    setToken('')
    localStorage.removeItem('userId')
    localStorage.removeItem('username')
    localStorage.removeItem('role')
  }

  const fetchCurrentUser = async () => {
    if (!token.value) return
    try {
      const response = await authAPI.getCurrentUser()
      if (response.code === 200) {
        setUser(response.data)
      }
    } catch (error) {
      console.error('获取用户信息失败:', error)
    }
  }

  const updateProfile = async (profileData) => {
    try {
      const response = await authAPI.updateProfile(profileData)
      if (response.code === 200) {
        setUser(response.data)
        return { success: true }
      }
      return { success: false, message: response.message }
    } catch (error) {
      return { success: false, message: error.response?.data?.message || '更新失败' }
    }
  }

  // 从localStorage初始化
  if (token.value) {
    const userId = localStorage.getItem('userId')
    const username = localStorage.getItem('username')
    const role = localStorage.getItem('role')
    if (userId && username) {
      user.value = {
        id: parseInt(userId),
        username,
        roleName: role
      }
    }
  }

  return {
    user,
    token,
    isAuthenticated,
    isAdmin,
    setUser,
    setToken,
    login,
    register,
    logout,
    fetchCurrentUser,
    updateProfile
  }
})
