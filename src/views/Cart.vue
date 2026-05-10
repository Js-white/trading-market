<template>
  <div class="min-h-screen gradient-bg py-8">
    <div class="max-w-4xl mx-auto">
      <div class="flex items-center justify-between mb-8">
        <div>
          <h2 class="text-2xl font-bold text-gray-800">我的购物车</h2>
          <p class="text-gray-500 text-sm mt-1">共 {{ totalCount }} 件商品</p>
        </div>
        <button 
          v-if="cartItems.length > 0"
          @click="clearCart" 
          class="text-sm text-gray-500 hover:text-red-500 transition-colors flex items-center space-x-1"
        >
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"></path>
          </svg>
          <span>清空购物车</span>
        </button>
      </div>
      
      <div v-if="cartItems.length > 0" class="space-y-4">
        <div 
          v-for="item in cartItems" 
          :key="item.id"
          class="card animate-slide-up"
        >
          <div class="flex items-center gap-4">
            <div class="relative w-24 h-24 rounded-xl overflow-hidden flex-shrink-0">
              <img 
                :src="getImageUrl(item)" 
                :alt="item.productName"
                class="w-full h-full object-cover"
              />
            </div>
            
            <div class="flex-1">
              <h4 class="font-semibold text-gray-800 hover:text-primary-600 cursor-pointer transition-colors">
                {{ item.productName }}
              </h4>
              <p class="text-gray-500 text-sm mt-1">库存: {{ item.stock }} 件</p>
              <div class="flex items-center justify-between mt-3">
                <span class="text-red-500 font-bold text-lg">¥{{ item.productPrice }}</span>
                
                <div class="flex items-center space-x-4">
                  <div class="flex items-center bg-gray-100 rounded-xl">
                    <button 
                      @click="updateQuantity(item.id, item.quantity - 1)" 
                      class="px-4 py-2 hover:bg-gray-200 rounded-l-xl transition-colors"
                    >
                      <svg class="w-5 h-5 text-gray-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M20 12H4"></path>
                      </svg>
                    </button>
                    <span class="px-4 py-2 font-medium text-gray-800 min-w-[40px] text-center">{{ item.quantity }}</span>
                    <button 
                      @click="updateQuantity(item.id, item.quantity + 1)" 
                      class="px-4 py-2 hover:bg-gray-200 rounded-r-xl transition-colors"
                    >
                      <svg class="w-5 h-5 text-gray-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"></path>
                      </svg>
                    </button>
                  </div>
                  
                  <span class="text-gray-800 font-semibold">¥{{ (item.productPrice * item.quantity).toFixed(2) }}</span>
                  
                  <button 
                    @click="removeItem(item.productId)" 
                    class="p-2 text-gray-400 hover:text-red-500 hover:bg-red-50 rounded-lg transition-all"
                  >
                    <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"></path>
                    </svg>
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-else class="card text-center py-16">
        <div class="w-20 h-20 bg-gray-100 rounded-full flex items-center justify-center mx-auto mb-4">
          <svg class="w-10 h-10 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 3h2l.4 2M7 13h10l4-8H5.4M7 13L5.4 5M7 13l-2.293 2.293c-.63.63-.184 1.707.707 1.707H17m0 0a2 2 0 100 4 2 2 0 000-4zm-8 2a2 2 0 11-4 0 2 2 0 014 0z"></path>
          </svg>
        </div>
        <p class="text-gray-500 mb-4">购物车为空</p>
        <router-link to="/" class="btn-primary inline-flex items-center space-x-2">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 11H5m14 0a2 2 0 11-4 0 2 2 0 014 0zm-6 0a2 2 0 11-4 0 2 2 0 014 0z"></path>
          </svg>
          <span>去逛逛</span>
        </router-link>
      </div>

      <div v-if="cartItems.length > 0" class="card mt-6 bg-gray-50">
        <div class="flex flex-col sm:flex-row items-center justify-between gap-4">
          <div class="flex items-center space-x-6">
            <div>
              <span class="text-gray-600">已选 {{ totalCount }} 件商品</span>
            </div>
            <div class="hidden sm:block w-px h-8 bg-gray-200"></div>
            <div>
              <span class="text-gray-600">合计:</span>
              <span class="text-red-500 font-bold text-2xl ml-2">¥{{ totalPrice.toFixed(2) }}</span>
            </div>
          </div>
          <button @click="createOrder" class="btn-primary flex items-center space-x-2">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 3h2l.4 2M7 13h10l4-8H5.4M7 13L5.4 5M7 13l-2.293 2.293c-.63.63-.184 1.707.707 1.707H17m0 0a2 2 0 100 4 2 2 0 000-4zm-8 2a2 2 0 11-4 0 2 2 0 014 0z"></path>
            </svg>
            <span>去结算</span>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { cartAPI, orderAPI, productAPI } from '../api'

const router = useRouter()
const cartItems = ref([])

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
  
  console.log('getImageUrl - item:', item)
  console.log('getImageUrl - 使用的图片:', img)
  
  if (!img) {
    return 'https://via.placeholder.com/100x100?text=No+Image'
  }
  
  if (Array.isArray(img) && img.length > 0) {
    const firstImg = img[0]
    console.log('getImageUrl - 数组图片，取第一张:', firstImg)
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
  
  return 'https://via.placeholder.com/100x100?text=No+Image'
}

const totalCount = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + (item.quantity || 0), 0)
})

const totalPrice = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + (item.productPrice || 0) * (item.quantity || 0), 0)
})

const loadCart = async () => {
  try {
    const response = await cartAPI.list()
    console.log('购物车完整响应:', response)
    if (response.code === 200) {
      const items = response.data || []
      console.log('购物车数据项:', items)
      
      // 为每个购物车项加载商品详情，获取图片
      const itemsWithProduct = await Promise.all(
        items.map(async (item) => {
          try {
            const productResponse = await productAPI.detail(item.productId)
            if (productResponse.code === 200) {
              const product = productResponse.data
              console.log(`商品 ${item.productId} 详情:`, product)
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
      
      cartItems.value = itemsWithProduct
      
      cartItems.value.forEach((item, index) => {
        console.log(`购物车项 ${index} (含商品详情):`, item)
        console.log(`购物车项 ${index} 的所有字段:`, Object.keys(item))
      })
    }
  } catch (error) {
    console.error('Failed to load cart:', error)
    cartItems.value = []
  }
}

const updateQuantity = async (itemId, quantity) => {
  if (quantity <= 0) {
    await removeItemByItemId(itemId)
    return
  }
  
  try {
    const response = await cartAPI.update(itemId, quantity)
    if (response.code === 200) {
      loadCart()
    }
  } catch (error) {
    console.error('Failed to update cart:', error)
    alert('更新购物车失败')
  }
}

const removeItem = async (productId) => {
  try {
    const response = await cartAPI.remove(productId)
    if (response.code === 200) {
      loadCart()
    }
  } catch (error) {
    console.error('Failed to remove item:', error)
    alert('移除商品失败')
  }
}

const removeItemByItemId = async (itemId) => {
  const item = cartItems.value.find(i => i.id === itemId)
  if (item && item.productId) {
    await removeItem(item.productId)
  }
}

const clearCart = async () => {
  if (!confirm('确定要清空购物车吗？')) return
  try {
    for (const item of cartItems.value) {
      if (item.productId) {
        await cartAPI.remove(item.productId)
      }
    }
    loadCart()
  } catch (error) {
    console.error('Failed to clear cart:', error)
    alert('清空购物车失败')
  }
}

const createOrder = async () => {
  try {
    const response = await orderAPI.create()
    if (response.code === 200) {
      alert('订单创建成功')
      router.push('/orders')
    } else {
      alert(response.message || '创建订单失败')
    }
  } catch (error) {
    console.error('Failed to create order:', error)
    alert('创建订单失败')
  }
}

onMounted(() => {
  loadCart()
})
</script>
