<template>
  <nav class="bg-white/80 backdrop-blur-lg sticky top-0 z-50 shadow-soft transition-all duration-300">
    <div class="container mx-auto px-4">
      <div class="flex justify-between items-center h-16">
        <div class="flex items-center space-x-2">
          <div class="w-10 h-10 bg-gradient-to-br from-primary-500 to-accent-500 rounded-xl flex items-center justify-center shadow-md">
            <svg class="w-6 h-6 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 3h2l.4 2M7 13h10l4-8H5.4M7 13L5.4 5M7 13l-2.293 2.293c-.63.63-.184 1.707.707 1.707H17m0 0a2 2 0 100 4 2 2 0 000-4zm-8 2a2 2 0 11-4 0 2 2 0 014 0z"></path>
            </svg>
          </div>
          <router-link to="/" class="text-xl font-bold gradient-text">闲置市场</router-link>
        </div>
        
        <div class="hidden md:flex items-center space-x-1">
          <router-link 
            to="/" 
            class="nav-link"
            :class="{ 'active': currentPath === '/' }"
          >首页</router-link>
          <router-link 
            to="/product/create" 
            v-if="isLoggedIn" 
            class="nav-link"
            :class="{ 'active': currentPath === '/product/create' }"
          >发布商品</router-link>
          <router-link 
            to="/cart" 
            v-if="isLoggedIn" 
            class="nav-link relative"
            :class="{ 'active': currentPath === '/cart' }"
          >
            购物车
            <span v-if="cartCount > 0" class="absolute -top-1 -right-1 w-5 h-5 bg-red-500 text-white text-xs rounded-full flex items-center justify-center">
              {{ cartCount }}
            </span>
          </router-link>
          <router-link 
            to="/orders" 
            v-if="isLoggedIn" 
            class="nav-link"
            :class="{ 'active': currentPath === '/orders' }"
          >我的订单</router-link>
          <router-link 
            to="/my-products" 
            v-if="isLoggedIn" 
            class="nav-link"
            :class="{ 'active': currentPath === '/my-products' }"
          >我的商品</router-link>
          <router-link 
            to="/favorites" 
            v-if="isLoggedIn" 
            class="nav-link"
            :class="{ 'active': currentPath === '/favorites' }"
          >我的收藏</router-link>
          <router-link 
            to="/admin" 
            v-if="isAdmin" 
            class="nav-link"
            :class="{ 'active': currentPath === '/admin' }"
          >管理后台</router-link>
        </div>

        <div class="flex items-center space-x-4">
          <div class="relative hidden sm:block w-72">
            <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
              <svg class="w-5 h-5 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"></path>
              </svg>
            </div>
            <input 
              v-model="searchKeyword"
              type="text" 
              placeholder="搜索商品..." 
              class="w-full pl-10 pr-4 py-2.5 bg-gray-50 border border-gray-200 rounded-full focus:outline-none focus:ring-2 focus:ring-primary-500 focus:border-transparent transition-all duration-200 hover:bg-white"
              @keyup.enter="handleSearch"
            />
            <button @click="handleSearch" class="absolute right-2 top-1/2 transform -translate-y-1/2 text-gray-400 hover:text-primary-500 transition-colors">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"></path>
              </svg>
            </button>
          </div>

          <div v-if="isLoggedIn" class="flex items-center space-x-3">
            <router-link 
              to="/profile"
              class="hidden sm:flex items-center space-x-2 hover:bg-gray-50 px-2 py-1.5 rounded-lg transition-colors"
            >
              <div class="w-8 h-8 bg-gradient-to-br from-primary-100 to-accent-100 rounded-full flex items-center justify-center">
                <svg class="w-5 h-5 text-primary-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"></path>
                </svg>
              </div>
              <span class="text-gray-700 font-medium">{{ username }}</span>
            </router-link>
            <button 
              @click="logout" 
              class="text-gray-500 hover:text-red-500 transition-colors flex items-center space-x-1 px-3 py-2 rounded-lg hover:bg-gray-100"
            >
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1"></path>
              </svg>
              <span class="hidden sm:inline">退出</span>
            </button>
          </div>
          <div v-else class="flex items-center space-x-2">
            <router-link to="/login" class="text-gray-600 hover:text-primary-600 transition-colors px-3 py-2 rounded-lg hover:bg-gray-50">登录</router-link>
            <router-link to="/register" class="btn-primary text-sm px-4 py-2 rounded-full">注册</router-link>
          </div>
        </div>
      </div>
    </div>
  </nav>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'

const searchKeyword = ref('')
const cartCount = ref(0)

const currentPath = computed(() => window.location.pathname)
const isLoggedIn = computed(() => localStorage.getItem('token') !== null)
const username = computed(() => localStorage.getItem('username') || '')
const isAdmin = computed(() => localStorage.getItem('role') === 'ADMIN')

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    window.location.href = `/search?keyword=${encodeURIComponent(searchKeyword.value)}`
  }
}

const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userId')
  localStorage.removeItem('username')
  localStorage.removeItem('role')
  window.location.href = '/login'
}

const updateCartCount = async () => {
  if (isLoggedIn.value) {
    try {
      const response = await fetch('http://localhost:8080/api/cart', {
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('token')}`
        }
      })
      const data = await response.json()
      if (data.code === 200) {
        cartCount.value = data.data.reduce((sum, item) => sum + item.quantity, 0)
      }
    } catch (error) {
      console.error('Failed to load cart count:', error)
    }
  }
}

onMounted(() => {
  updateCartCount()
})

onUnmounted(() => {})
</script>

<style scoped>
.nav-link {
  @apply px-4 py-2 rounded-lg text-gray-600 hover:text-primary-600 hover:bg-primary-50 transition-all duration-200 font-medium;
}

.nav-link.active {
  @apply bg-primary-100 text-primary-700;
}
</style>
