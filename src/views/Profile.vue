<template>
  <div class="min-h-screen gradient-bg py-8">
    <div class="container mx-auto px-4 max-w-4xl">
      <div class="card">
        <div class="flex items-center gap-4 mb-6">
          <div class="w-20 h-20 rounded-full bg-gradient-to-br from-primary-500 to-primary-700 flex items-center justify-center text-white text-2xl font-bold">
            {{ userInitial }}
          </div>
          <div>
            <h2 class="text-2xl font-bold text-gray-800">{{ user?.nickname || user?.username }}</h2>
            <p class="text-gray-500">@{{ user?.username }}</p>
          </div>
        </div>

        <div class="grid grid-cols-3 gap-4 mb-8">
          <div class="text-center p-4 bg-gray-50 rounded-xl">
            <div class="text-2xl font-bold text-primary-600">{{ stats.productCount || 0 }}</div>
            <div class="text-sm text-gray-500">发布商品</div>
          </div>
          <div class="text-center p-4 bg-gray-50 rounded-xl">
            <div class="text-2xl font-bold text-green-600">{{ stats.orderCount || 0 }}</div>
            <div class="text-sm text-gray-500">成交订单</div>
          </div>
          <div class="text-center p-4 bg-gray-50 rounded-xl">
            <div class="text-2xl font-bold text-orange-600">{{ stats.favoriteCount || 0 }}</div>
            <div class="text-sm text-gray-500">收藏商品</div>
          </div>
        </div>

        <div class="border-t pt-6">
          <h3 class="text-lg font-semibold text-gray-800 mb-4">编辑资料</h3>
          <form @submit.prevent="handleUpdate" class="space-y-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">昵称</label>
              <input 
                v-model="formData.nickname" 
                type="text" 
                class="form-input"
                placeholder="请输入昵称"
              />
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">邮箱</label>
              <input 
                v-model="formData.email" 
                type="email" 
                class="form-input"
                placeholder="请输入邮箱"
              />
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">手机号</label>
              <input 
                v-model="formData.phone" 
                type="text" 
                class="form-input"
                placeholder="请输入手机号"
              />
            </div>
            <div class="flex gap-3 pt-4">
              <button type="submit" class="btn-primary flex-1" :disabled="loading">
                {{ loading ? '保存中...' : '保存修改' }}
              </button>
            </div>
          </form>
        </div>

        <div class="border-t pt-6 mt-6">
          <h3 class="text-lg font-semibold text-gray-800 mb-4">快捷操作</h3>
          <div class="grid grid-cols-2 gap-4">
            <router-link to="/product/create" class="flex items-center gap-3 p-4 bg-gray-50 rounded-xl hover:bg-gray-100 transition-colors">
              <div class="w-10 h-10 bg-primary-100 rounded-lg flex items-center justify-center">
                <svg class="w-5 h-5 text-primary-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"></path>
                </svg>
              </div>
              <span class="font-medium text-gray-700">发布商品</span>
            </router-link>
            <router-link to="/my-products" class="flex items-center gap-3 p-4 bg-gray-50 rounded-xl hover:bg-gray-100 transition-colors">
              <div class="w-10 h-10 bg-green-100 rounded-lg flex items-center justify-center">
                <svg class="w-5 h-5 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4"></path>
                </svg>
              </div>
              <span class="font-medium text-gray-700">我的商品</span>
            </router-link>
            <router-link to="/favorites" class="flex items-center gap-3 p-4 bg-gray-50 rounded-xl hover:bg-gray-100 transition-colors">
              <div class="w-10 h-10 bg-red-100 rounded-lg flex items-center justify-center">
                <svg class="w-5 h-5 text-red-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z"></path>
                </svg>
              </div>
              <span class="font-medium text-gray-700">我的收藏</span>
            </router-link>
            <router-link to="/orders" class="flex items-center gap-3 p-4 bg-gray-50 rounded-xl hover:bg-gray-100 transition-colors">
              <div class="w-10 h-10 bg-orange-100 rounded-lg flex items-center justify-center">
                <svg class="w-5 h-5 text-orange-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2"></path>
                </svg>
              </div>
              <span class="font-medium text-gray-700">我的订单</span>
            </router-link>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { authAPI } from '../api'

const router = useRouter()
const authStore = useAuthStore()

const user = computed(() => authStore.user)
const loading = ref(false)

const formData = ref({
  nickname: '',
  email: '',
  phone: ''
})

const stats = ref({
  productCount: 0,
  orderCount: 0,
  favoriteCount: 0
})

const userInitial = computed(() => {
  const name = user.value?.nickname || user.value?.username || ''
  return name.charAt(0).toUpperCase()
})

const loadStats = async () => {
  try {
    const response = await fetch('http://localhost:8080/api/admin/stats')
    const data = await response.json()
    if (data.code === 200) {
      stats.value = data.data
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

const handleUpdate = async () => {
  loading.value = true
  try {
    const result = await authStore.updateProfile(formData.value)
    if (result.success) {
      alert('更新成功！')
    } else {
      alert(result.message || '更新失败')
    }
  } catch (error) {
    alert('更新失败')
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  if (!authStore.isAuthenticated) {
    router.push('/login')
    return
  }
  
  if (!authStore.user?.email) {
    await authStore.fetchCurrentUser()
  }
  
  if (authStore.user) {
    formData.value = {
      nickname: authStore.user.nickname || '',
      email: authStore.user.email || '',
      phone: authStore.user.phone || ''
    }
  }
  
  loadStats()
})
</script>
