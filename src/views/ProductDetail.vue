<template>
  <div class="min-h-screen gradient-bg py-8">
    <div v-if="product" class="max-w-6xl mx-auto">
      <div class="card mb-6">
        <div class="flex flex-col lg:flex-row gap-8">
          <div class="lg:w-1/2">
            <div class="relative aspect-square rounded-2xl overflow-hidden mb-4">
              <img 
                :src="getImageUrl(currentImage)" 
                :alt="product.title"
                class="w-full h-full object-cover"
              />
              <div v-if="product.status === 2" class="absolute top-4 left-4 badge badge-danger">已售出</div>
            </div>
            
            <div v-if="imageList.length > 1" class="flex space-x-3">
              <button
                v-for="(img, index) in imageList" 
                :key="index"
                @click="currentImage = img"
                :class="['w-20 h-20 rounded-xl overflow-hidden flex-shrink-0 transition-all duration-200', currentImage === img ? 'ring-2 ring-primary-500 ring-offset-2' : 'opacity-60 hover:opacity-100']"
              >
                <img :src="getImageUrl(img)" :alt="`图片${index + 1}`" class="w-full h-full object-cover" />
              </button>
            </div>
          </div>

          <div class="lg:w-1/2">
            <div class="flex items-start justify-between mb-4">
              <div>
                <div v-if="product.status === 2" class="inline-block badge badge-danger mb-2">已售出</div>
                <h1 class="text-2xl md:text-3xl font-bold text-gray-800">{{ product.title }}</h1>
              </div>
              <button 
                @click="toggleFavorite" 
                :class="[
                  'w-10 h-10 rounded-full flex items-center justify-center transition-all duration-200',
                  isFavorited ? 'bg-red-100 text-red-500' : 'bg-gray-100 text-gray-400 hover:bg-gray-200'
                ]"
              >
                <svg 
                  :class="['w-5 h-5', isFavorited ? 'fill-current' : '']"
                  fill="none" stroke="currentColor" viewBox="0 0 24 24"
                >
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z"></path>
                </svg>
              </button>
            </div>
            
            <div class="flex items-baseline space-x-3 mb-4">
              <span class="text-red-500 font-bold text-3xl">¥{{ product.price }}</span>
              <span v-if="product.originalPrice" class="text-gray-400 line-through">¥{{ product.originalPrice }}</span>
              <span v-if="product.originalPrice" class="badge badge-warning">省 ¥{{ (product.originalPrice - product.price).toFixed(0) }}</span>
            </div>
            
            <p class="text-gray-600 mb-6 leading-relaxed">{{ product.description }}</p>
            
            <div class="flex flex-wrap gap-3 mb-6">
              <span class="badge badge-primary">{{ product.categoryName }}</span>
              <span :class="product.status === 1 ? 'badge badge-success' : 'badge badge-danger'">{{ product.statusDesc }}</span>
              <span class="badge bg-gray-100 text-gray-600">库存: {{ product.stock }}</span>
            </div>

            <div class="card bg-gray-50 mb-6">
              <div class="flex items-center space-x-4 p-4">
                <div class="w-12 h-12 bg-gradient-to-br from-primary-100 to-accent-100 rounded-full flex items-center justify-center">
                  <svg class="w-7 h-7 text-primary-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4.4 0 11-8 0 4.4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"></path>
                  </svg>
                </div>
                <div class="flex-1">
                  <p class="font-semibold text-gray-800">{{ product.userName }}</p>
                  <p class="text-sm text-gray-500">{{ product.contactInfo }}</p>
                </div>
                <button class="btn-outline flex items-center space-x-2 text-sm">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z"></path>
                  </svg>
                  <span>联系卖家</span>
                </button>
              </div>
            </div>

            <div class="flex space-x-4">
              <button 
                v-if="product.status === 1"
                @click="addToCart" 
                class="btn-primary flex-1 flex items-center justify-center space-x-2"
              >
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 3h2l.4 2M7 13h10l4-8H5.4M7 13L5.4 5M7 13l-2.293 2.293c-.63.63-.184 1.707.707 1.707H17m0 0a2.2 0 100 4 2.2 0 000-4zm-8 2a2.2 0 11-4 0 2.2 0 014 0z"></path>
                </svg>
                <span>加入购物车</span>
              </button>
              <button 
                v-if="product.status === 1"
                @click="buyNow" 
                class="btn-danger flex-1 flex items-center justify-center space-x-2"
              >
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 3h2l.4 2M7 13h10l4-8H5.4M7 13L5.4 5M7 13l-2.293 2.293c-.63.63-.184 1.707.707 1.707H17m0 0a2.2 0 100 4 2.2 0 000-4zm-8 2a2.2 0 11-4 0 2.2 0 014 0z"></path>
                </svg>
                <span>立即购买</span>
              </button>
              <button 
                v-if="isOwner && product.status === 1"
                @click="markSold" 
                class="btn-secondary flex-1 flex items-center justify-center space-x-2"
              >
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"></path>
                </svg>
                <span>标记已售出</span>
              </button>
            </div>
          </div>
        </div>
      </div>

      <div class="card">
        <div class="flex items-center justify-between mb-6">
          <h2 class="text-xl font-bold text-gray-800">商品评论</h2>
          <span class="text-sm text-gray-500">{{ comments.length }} 条评论</span>
        </div>
        
        <div v-if="isLoggedIn" class="card bg-gray-50 mb-6 p-4">
          <textarea 
            v-model="commentContent" 
            class="form-textarea w-full"
            rows="3"
            placeholder="写下你的评论..."
          ></textarea>
          <button @click="submitComment" class="btn-primary mt-3 flex items-center space-x-2">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 19l9 2-9-18-9 18 9-2zm0 0v-8"></path>
            </svg>
            <span>发表评论</span>
          </button>
        </div>

        <div class="space-y-4">
          <div 
            v-for="(comment, index) in comments" 
            :key="comment.id" 
            class="border-b border-gray-100 pb-4 last:border-0"
            :class="{ 'animate-slide-up': true }"
            :style="{ animationDelay: `${index * 0.1}s` }"
          >
            <div class="flex items-start space-x-4">
              <div class="w-10 h-10 bg-gradient-to-br from-primary-100 to-accent-100 rounded-full flex items-center justify-center flex-shrink-0">
                <svg class="w-6 h-6 text-primary-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4.4 0 11-8 0 4.4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"></path>
                </svg>
              </div>
              <div class="flex-1">
                <div class="flex items-center justify-between mb-2">
                  <p class="font-semibold text-gray-800">{{ comment.userName }}</p>
                  <p class="text-sm text-gray-400">{{ formatDate(comment.createdAt) }}</p>
                </div>
                <p class="text-gray-600">{{ comment.content }}</p>
              </div>
            </div>
          </div>
        </div>

        <div v-if="comments.length === 0" class="text-center py-12">
          <div class="w-16 h-16 bg-gray-100 rounded-full flex items-center justify-center mx-auto mb-4">
            <svg class="w-8 h-8 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z"></path>
            </svg>
          </div>
          <p class="text-gray-500">暂无评论，快来发表第一条评论吧</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { productAPI, commentAPI, cartAPI, orderAPI, favoriteAPI } from '../api'

const route = useRoute()
const router = useRouter()
const product = ref(null)
const currentImage = ref('')
const comments = ref([])
const commentContent = ref('')
const isFavorited = ref(false)

const isLoggedIn = computed(() => localStorage.getItem('token') !== null)
const userId = computed(() => localStorage.getItem('userId'))
const isOwner = computed(() => product.value && userId.value && product.value.userId.toString() === userId.value)

const imageList = computed(() => {
  if (!product.value || !product.value.images) {
    return []
  }
  if (Array.isArray(product.value.images)) {
    return product.value.images
  }
  if (typeof product.value.images === 'string') {
    if (product.value.images.includes(',')) {
      return product.value.images.split(',').map(img => img.trim()).filter(img => img)
    }
    return [product.value.images]
  }
  return []
})

const getImageUrl = (img) => {
  if (!img) {
    return 'https://via.placeholder.com/600x600?text=No+Image'
  }
  if (typeof img === 'string' && (img.startsWith('http://') || img.startsWith('https://'))) {
    return img
  }
  return `http://localhost:8080${img}`
}

const loadProduct = async () => {
  const id = route.params.id
  try {
    const response = await productAPI.detail(id)
    if (response.code === 200) {
      product.value = response.data
      const imgs = imageList.value
      if (imgs.length > 0) {
        currentImage.value = imgs[0]
      }
      if (isLoggedIn.value) {
        checkFavorite(id)
      }
    }
  } catch (error) {
    console.error('加载商品失败:', error)
  }
}

const checkFavorite = async (productId) => {
  try {
    const response = await favoriteAPI.check(productId)
    if (response.code === 200) {
      isFavorited.value = response.data
    }
  } catch (error) {
    console.error('检查收藏失败:', error)
  }
}

const toggleFavorite = async () => {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  try {
    if (isFavorited.value) {
      await favoriteAPI.remove(product.value.id)
      isFavorited.value = false
    } else {
      await favoriteAPI.add(product.value.id)
      isFavorited.value = true
    }
  } catch (error) {
    console.error('切换收藏失败:', error)
  }
}

const loadComments = async () => {
  const id = route.params.id
  try {
    const response = await commentAPI.list(id, { page: 0, size: 20 })
    if (response.code === 200) {
      comments.value = response.data.content || []
    }
  } catch (error) {
    console.error('加载评论失败:', error)
  }
}

const addToCart = async () => {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  try {
    console.log('添加购物车请求:', { productId: product.value.id, quantity: 1 })
    const response = await cartAPI.add({ productId: Number(product.value.id), quantity: 1 })
    console.log('添加购物车响应:', response)
    if (response.code === 200) {
      alert('已添加到购物车')
    } else {
      alert(response.message || '添加失败')
    }
  } catch (error) {
    console.error('添加购物车错误:', error)
    alert('添加失败: ' + (error.response?.data?.message || error.message))
  }
}

const buyNow = async () => {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  try {
    console.log('立即购买 - 添加购物车:', { productId: product.value.id, quantity: 1 })
    const cartResponse = await cartAPI.add({ productId: Number(product.value.id), quantity: 1 })
    console.log('添加购物车响应:', cartResponse)
    
    if (cartResponse.code !== 200) {
      alert(cartResponse.message || '添加购物车失败')
      return
    }
    
    console.log('立即购买 - 创建订单')
    const orderResponse = await orderAPI.create()
    console.log('创建订单响应:', orderResponse)
    
    if (orderResponse.code === 200) {
      const orderId = orderResponse.data.id
      router.push(`/payment/${orderId}`)
    } else {
      alert(orderResponse.message || '创建订单失败')
    }
  } catch (error) {
    console.error('立即购买错误:', error)
    alert('购买失败: ' + (error.response?.data?.message || error.message))
  }
}

const markSold = async () => {
  try {
    const response = await productAPI.updateStatus(product.value.id, 2)
    if (response.code === 200) {
      product.value.status = 2
      product.value.statusDesc = '已售出'
      alert('已标记为已售出')
    } else {
      alert(response.message)
    }
  } catch (error) {
    alert('操作失败')
  }
}

const submitComment = async () => {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  if (!commentContent.value.trim()) {
    alert('请输入评论内容')
    return
  }
  
  try {
    const response = await commentAPI.create({
      productId: product.value.id,
      content: commentContent.value
    })
    if (response.code === 200) {
      comments.value.unshift(response.data)
      commentContent.value = ''
    } else {
      alert(response.message)
    }
  } catch (error) {
    alert('评论失败')
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

onMounted(() => {
  loadProduct()
  loadComments()
})
</script>
