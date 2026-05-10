<template>
  <div class="min-h-screen gradient-bg py-8">
    <div class="container mx-auto px-4">
      <div class="flex items-center justify-between mb-8">
        <div>
          <h2 class="text-2xl font-bold text-gray-800">我的商品</h2>
          <p class="text-gray-500 mt-1">共 {{ products.length }} 件商品</p>
        </div>
        <router-link to="/product/create" class="btn-primary flex items-center gap-2">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"></path>
          </svg>
          发布商品
        </router-link>
      </div>

      <div v-if="products.length > 0" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
        <div v-for="product in products" :key="product.id" class="card">
          <div class="relative">
            <img 
              :src="getFirstImage(product.images)" 
              :alt="product.title"
              class="w-full h-48 object-cover rounded-t-xl"
            />
            <span 
              :class="[
                'absolute top-3 left-3 px-2 py-1 text-white text-xs rounded-full',
                product.status === 1 ? 'bg-green-500' : 'bg-gray-500'
              ]"
            >
              {{ product.statusDesc }}
            </span>
          </div>
          <div class="p-4">
            <h3 class="font-semibold text-gray-800 truncate">{{ product.title }}</h3>
            <div class="mt-2 flex items-center justify-between">
              <span class="text-red-500 font-bold text-lg">¥{{ product.price?.toFixed(2) }}</span>
              <span class="text-xs text-gray-400">{{ product.views }} 浏览</span>
            </div>
            <div class="mt-4 flex gap-2">
              <router-link 
                :to="`/product/${product.id}`" 
                class="flex-1 text-center py-2 text-sm text-primary-600 bg-primary-50 rounded-lg hover:bg-primary-100 transition-colors"
              >
                查看详情
              </router-link>
              <button 
                @click="toggleStatus(product)" 
                class="px-3 py-2 text-sm text-gray-600 bg-gray-100 rounded-lg hover:bg-gray-200 transition-colors"
              >
                {{ product.status === 1 ? '下架' : '上架' }}
              </button>
              <button 
                @click="deleteProduct(product.id)" 
                class="px-3 py-2 text-sm text-red-600 bg-red-50 rounded-lg hover:bg-red-100 transition-colors"
              >
                删除
              </button>
            </div>
          </div>
        </div>
      </div>

      <div v-else class="card text-center py-16">
        <div class="w-20 h-20 bg-gray-100 rounded-full flex items-center justify-center mx-auto mb-4">
          <svg class="w-10 h-10 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4"></path>
          </svg>
        </div>
        <p class="text-gray-500 mb-4">暂无发布商品</p>
        <router-link to="/product/create" class="btn-primary inline-flex items-center gap-2">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"></path>
          </svg>
          发布第一件商品
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { productAPI } from '../api'

const products = ref([])

// 获取第一张图片
const getFirstImage = (images) => {
  if (!images) return 'https://via.placeholder.com/400x300?text=No+Image'
  let img
  if (Array.isArray(images) && images.length > 0) {
    img = images[0]
  } else if (typeof images === 'string') {
    if (images.includes(',')) {
      img = images.split(',')[0].trim()
    } else {
      img = images
    }
  }
  if (!img) return 'https://via.placeholder.com/400x300?text=No+Image'
  if (typeof img === 'string' && (img.startsWith('http://') || img.startsWith('https://'))) {
    return img
  }
  return `http://localhost:8080${img}`
}

const loadProducts = async () => {
  try {
    const response = await productAPI.myProducts({ page: 0, size: 100 })
    if (response.code === 200) {
      products.value = response.data.content || []
    }
  } catch (error) {
    console.error('加载商品失败:', error)
  }
}

const toggleStatus = async (product) => {
  const newStatus = product.status === 1 ? 2 : 1
  const confirmMsg = newStatus === 1 ? '确定要上架吗？' : '确定要下架吗？'
  if (!confirm(confirmMsg)) return

  try {
    const response = await productAPI.updateStatus(product.id, newStatus)
    if (response.code === 200) {
      product.status = newStatus
      product.statusDesc = newStatus === 1 ? '在售' : '已售出'
    }
  } catch (error) {
    console.error('更新状态失败:', error)
  }
}

const deleteProduct = async (productId) => {
  if (!confirm('确定要删除吗？')) return
  try {
    const response = await productAPI.delete(productId)
    if (response.code === 200) {
      products.value = products.value.filter(p => p.id !== productId)
    }
  } catch (error) {
    console.error('删除失败:', error)
  }
}

onMounted(() => {
  loadProducts()
})
</script>
