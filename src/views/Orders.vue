<template>
  <div class="min-h-screen gradient-bg py-8">
    <div class="max-w-4xl mx-auto">
      <div class="flex items-center justify-between mb-8">
        <h2 class="text-2xl font-bold text-gray-800">我的订单</h2>
        <div class="flex items-center space-x-2">
          <button 
            v-for="tab in tabs" 
            :key="tab.value"
            @click="activeTab = tab.value"
            :class="['px-4 py-2 rounded-lg text-sm font-medium transition-all duration-200', activeTab === tab.value ? 'bg-primary-500 text-white' : 'bg-white text-gray-600 hover:bg-gray-50']"
          >
            {{ tab.label }}
          </button>
        </div>
      </div>
      
      <div class="space-y-6">
        <div 
          v-for="order in filteredOrders" 
          :key="order.id"
          class="card animate-slide-up"
        >
          <div class="flex items-center justify-between p-4 border-b border-gray-100">
            <div>
              <span class="text-gray-800 font-semibold">订单号: {{ order.orderNo }}</span>
              <p class="text-sm text-gray-500 mt-1">创建时间: {{ formatDate(order.createdAt) }}</p>
            </div>
            <span :class="getStatusBadge(order.status)" class="badge">{{ order.statusDesc }}</span>
          </div>

          <div class="p-4">
            <div 
              v-for="item in order.items" 
              :key="item.id"
              class="flex items-center gap-4 py-4 border-b border-gray-50 last:border-b-0"
            >
              <div class="relative w-20 h-20 rounded-xl overflow-hidden">
                <img 
                  :src="getImageUrl(item)" 
                  :alt="item.productName"
                  class="w-full h-full object-cover"
                />
              </div>
              <div class="flex-1">
                <h4 class="font-semibold text-gray-800">{{ item.productName }}</h4>
                <p class="text-gray-500 text-sm mt-1">数量: {{ item.quantity }}</p>
              </div>
              <div class="text-right">
                <p class="text-gray-800 font-semibold">¥{{ (item.price * item.quantity).toFixed(2) }}</p>
                <p class="text-gray-400 text-sm">单价: ¥{{ item.price }}</p>
              </div>
            </div>
          </div>

          <div class="flex items-center justify-between p-4 bg-gray-50 rounded-b-xl">
            <div>
              <span class="text-gray-600">订单总额:</span>
              <span class="text-red-500 font-bold text-xl ml-2">¥{{ order.totalAmount.toFixed(2) }}</span>
            </div>
            <div class="flex space-x-3">
              <button 
                v-if="order.status === 1"
                @click="payOrder(order.id)" 
                class="btn-primary text-sm px-4 py-2"
              >立即支付</button>
              <button 
                v-if="order.status === 3"
                @click="confirmOrder(order.id)" 
                class="btn-primary text-sm px-4 py-2"
              >确认收货</button>
              <button 
                v-if="order.status === 1 || order.status === 2"
                @click="cancelOrder(order.id)" 
                class="btn-secondary text-sm px-4 py-2"
              >取消订单</button>
              <button 
                v-if="order.status === 4"
                @click="goToReview(order.id)" 
                class="btn-outline text-sm px-4 py-2"
              >去评价</button>
            </div>
          </div>
        </div>
      </div>

      <div v-if="filteredOrders.length === 0" class="card text-center py-16">
        <div class="w-20 h-20 bg-gray-100 rounded-full flex items-center justify-center mx-auto mb-4">
          <svg class="w-10 h-10 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2"></path>
          </svg>
        </div>
        <p class="text-gray-500 mb-4">暂无订单</p>
        <router-link to="/" class="btn-primary inline-flex items-center space-x-2">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 11H5m14 0a2 2 0 11-4 0 2 2 0 014 0zm-6 0a2 2 0 11-4 0 2 2 0 014 0z"></path>
          </svg>
          <span>去购物</span>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { orderAPI, paymentAPI, productAPI } from '../api'

const orders = ref([])
const activeTab = ref('all')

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
    return 'https://via.placeholder.com/100x100?text=No+Image'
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
  
  return 'https://via.placeholder.com/100x100?text=No+Image'
}

const tabs = [
  { label: '全部', value: 'all' },
  { label: '待付款', value: 'pending' },
  { label: '待发货', value: 'paid' },
  { label: '待收货', value: 'shipping' },
  { label: '已完成', value: 'completed' },
  { label: '已取消', value: 'cancelled' }
]

const filteredOrders = computed(() => {
  if (activeTab.value === 'all') return orders.value
  if (activeTab.value === 'pending') return orders.value.filter(o => o.status === 1)
  if (activeTab.value === 'paid') return orders.value.filter(o => o.status === 2)
  if (activeTab.value === 'shipping') return orders.value.filter(o => o.status === 3)
  if (activeTab.value === 'completed') return orders.value.filter(o => o.status === 4)
  if (activeTab.value === 'cancelled') return orders.value.filter(o => o.status === 5)
  return orders.value
})

const loadOrders = async () => {
  try {
    const response = await orderAPI.list({ page: 0, size: 20 })
    if (response.code === 200) {
      const ordersList = response.data.content || []
      
      // 为每个订单项加载商品详情，获取图片
      const ordersWithProduct = await Promise.all(
        ordersList.map(async (order) => {
          if (!order.items || order.items.length === 0) {
            return order
          }
          
          const itemsWithProduct = await Promise.all(
            order.items.map(async (item) => {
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
          
          return {
            ...order,
            items: itemsWithProduct
          }
        })
      )
      
      orders.value = ordersWithProduct
    }
  } catch (error) {
    console.error('Failed to load orders:', error)
  }
}

const payOrder = (orderId) => {
  window.location.href = `/payment/${orderId}`
}

const confirmOrder = async (orderId) => {
  if (!confirm('确认收货后订单将完成，确定继续吗？')) return
  
  try {
    const response = await orderAPI.updateStatus(orderId, 4)
    if (response.code === 200) {
      alert('已确认收货')
      loadOrders()
    } else {
      alert(response.message)
    }
  } catch (error) {
    alert('操作失败')
  }
}

const cancelOrder = async (orderId) => {
  if (!confirm('确定要取消订单吗？')) return
  try {
    const response = await orderAPI.updateStatus(orderId, 5)
    if (response.code === 200) {
      alert('订单已取消')
      loadOrders()
    } else {
      alert(response.message)
    }
  } catch (error) {
    alert('操作失败')
  }
}

const goToReview = (orderId) => {
  alert('评价功能开发中')
}

const getStatusBadge = (status) => {
  switch (status) {
    case 1: return 'badge-warning'
    case 2: return 'badge-primary'
    case 3: return 'badge-orange'
    case 4: return 'badge-success'
    case 5: return 'badge-danger'
    default: return 'bg-gray-100 text-gray-600'
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

onMounted(() => {
  loadOrders()
})
</script>
