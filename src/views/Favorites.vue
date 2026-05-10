<template>
  <div class="min-h-screen gradient-bg py-8">
    <div class="container mx-auto px-4">
      <div class="flex items-center justify-between mb-8">
        <div>
          <h2 class="text-2xl font-bold text-gray-800">我的收藏</h2>
          <p class="text-gray-500 mt-1">共 {{ favorites.length }} 件商品</p>
        </div>
        <button 
          v-if="favorites.length > 0" 
          @click="clearFavorites" 
          class="text-sm text-gray-500 hover:text-red-500 transition-colors"
        >
          清空收藏
        </button>
      </div>

      <div v-if="favorites.length > 0" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
        <div 
          v-for="item in favorites" 
          :key="item.id" 
          class="card group cursor-pointer"
          @click="goToDetail(item.productId)"
        >
          <div class="relative">
            <img 
              :src="getImageUrl(item)" 
              :alt="item.productTitle"
              class="w-full h-48 object-cover rounded-t-xl"
            />
            <button 
              @click.stop="removeFavorite(item.productId)"
              class="absolute top-3 right-3 w-8 h-8 bg-white rounded-full shadow-md flex items-center justify-center hover:bg-red-50 hover:text-red-500 transition-colors"
            >
              <svg class="w-4 h-4 text-red-500" fill="currentColor" viewBox="0 0 24 24">
                <path d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z"></path>
              </svg>
            </button>
            <span 
              v-if="item.productStatus !== 1"
              class="absolute top-3 left-3 px-2 py-1 bg-gray-800 text-white text-xs rounded-full"
            >
              已售出
            </span>
          </div>
          <div class="p-4">
            <h3 class="font-semibold text-gray-800 truncate group-hover:text-primary-600 transition-colors">{{ item.productTitle }}</h3>
            <div class="mt-2 flex items-center justify-between">
              <span class="text-red-500 font-bold text-lg">¥{{ item.productPrice?.toFixed(2) }}</span>
              <span class="text-xs text-gray-400">{{ formatDate(item.createdAt) }}</span>
            </div>
          </div>
        </div>
      </div>

      <div v-else class="card text-center py-16">
        <div class="w-20 h-20 bg-gray-100 rounded-full flex items-center justify-center mx-auto mb-4">
          <svg class="w-10 h-10 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z"></path>
          </svg>
        </div>
        <p class="text-gray-500 mb-4">暂无收藏商品</p>
        <router-link to="/" class="btn-primary inline-flex items-center gap-2">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 11H5m14 0a2 2 0 012 2v6a2 2 0 01-2 2H5a2 2 0 01-2-2v-6a2 2 0 012-2m14 0V9a2 2 0 00-2-2M5 11V9a2 2 0 012-2m0 0V5a2 2 0 012-2h6a2 2 0 012 2v2M7 7h10"></path>
          </svg>
          去逛逛
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { favoriteAPI, productAPI } from '../api'

const router = useRouter()
const favorites = ref([])

// 获取图片 URL
const getImageUrl = (item) => {
  let img = null
  
  if (item.images) {
    img = item.images
  } else if (item.image) {
    img = item.image
  } else if (item.productImages) {
    img = item.productImages
  } else if (item.productImage) {
    img = item.productImage
  }
  
  if (!img) {
    return 'https://via.placeholder.com/400x300?text=No+Image'
  }
  
  if (Array.isArray(img) && img.length > 0) {
    const firstImg = img[0]
    if (firstImg.startsWith('http://') || firstImg.startsWith('https://')) {
      return firstImg
    }
    return `http://localhost:8080${firstImg}`
  }
  
  if (typeof img === 'string' && (img.startsWith('http://') || img.startsWith('https://'))) {
    return img
  }
  
  if (typeof img === 'string') {
    return `http://localhost:8080${img}`
  }
  
  return 'https://via.placeholder.com/400x300?text=No+Image'
}

const loadFavorites = async () => {
  try {
    const response = await favoriteAPI.list({ page: 0, size: 100 })
    if (response.code === 200) {
      const items = response.data.content || []
      
      // 为每个收藏项加载商品详情，获取图片
      const itemsWithProduct = await Promise.all(
        items.map(async (item) => {
          try {
            const productResponse = await productAPI.detail(item.productId)
            if (productResponse.code === 200) {
              const product = productResponse.data
              return {
                ...item,
                product: product,
                images: product.images,
                image: product.image
              }
            }
          } catch (err) {
            console.error(`加载商品 ${item.productId} 详情失败:`, err)
          }
          return item
        })
      )
      
      favorites.value = itemsWithProduct
    }
  } catch (error) {
    console.error('加载收藏失败:', error)
  }
}

const removeFavorite = async (productId) => {
  if (!confirm('确定要取消收藏吗？')) return
  try {
    const response = await favoriteAPI.remove(productId)
    if (response.code === 200) {
      favorites.value = favorites.value.filter(item => item.productId !== productId)
    }
  } catch (error) {
    console.error('取消收藏失败:', error)
  }
}

const clearFavorites = async () => {
  if (!confirm('确定要清空收藏吗？')) return
  try {
    const response = await favoriteAPI.clear()
    if (response.code === 200) {
      favorites.value = []
    }
  } catch (error) {
    console.error('清空收藏失败:', error)
  }
}

const goToDetail = (productId) => {
  router.push(`/product/${productId}`)
}

const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN')
}

onMounted(() => {
  loadFavorites()
})
</script>
