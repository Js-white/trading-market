<template>
  <div class="payment-container">
    <div v-if="isLoading" class="loading-container">
      <div class="loading-spinner"></div>
      <p>加载中...</p>
    </div>
    
    <div v-else class="payment-card">
      <div class="payment-header">
        <h2>支付订单</h2>
        <div class="order-info">
          <p>订单号：<span class="order-no">{{ orderInfo.orderNo || paymentInfo.orderNo }}</span></p>
          <p>支付金额：<span class="amount">¥{{ paymentInfo.amount || 0 }}</span></p>
        </div>
      </div>

      <div class="payment-status" v-if="paymentInfo.status">
        <div class="status-badge" :class="getStatusClass(paymentInfo.status)">
          {{ getStatusText(paymentInfo.status) }}
        </div>
      </div>

      <div class="payment-methods" v-if="paymentInfo.status === 1">
        <h3>选择支付方式</h3>
        <div class="method-list">
          <div 
            class="method-item" 
            :class="{ active: selectedMethod === 'mock' }"
            @click="selectedMethod = 'mock'"
          >
            <div class="method-icon">💳</div>
            <div class="method-info">
              <div class="method-name">模拟支付</div>
              <div class="method-desc">测试环境专用</div>
            </div>
          </div>
        </div>
      </div>

      <div class="payment-actions" v-if="paymentInfo.status === 1">
        <button 
          class="pay-btn" 
          :disabled="!selectedMethod || isPaying"
          @click="handlePay"
        >
          {{ isPaying ? '支付中...' : '确认支付' }}
        </button>
        <button class="cancel-btn" @click="handleCancel">取消支付</button>
      </div>

      <div class="payment-success" v-if="paymentInfo.status === 2">
        <div class="success-icon">✅</div>
        <h3>支付成功！</h3>
        <p>您的订单已支付成功，商家将尽快为您发货</p>
        <button class="view-order-btn" @click="goToOrder">查看订单</button>
      </div>

      <div class="payment-countdown" v-if="paymentInfo.status === 1">
        <p>请在 <span class="countdown">{{ countdown }}</span> 内完成支付</p>
        <p class="expire-hint">超时订单将自动取消</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { paymentAPI, orderAPI } from '../api'

const route = useRoute()
const router = useRouter()

const orderId = ref(route.params.orderId)
const orderInfo = reactive({
  orderNo: '',
  totalAmount: 0
})
const paymentInfo = reactive({
  id: null,
  orderId: null,
  orderNo: '',
  payNo: '',
  amount: 0,
  status: null,
  payMethod: '',
  payUrl: ''
})
const selectedMethod = ref('mock')
const isPaying = ref(false)
const countdown = ref('15:00')
const isLoading = ref(true)
let countdownTimer = null

const getStatusText = (status) => {
  const statusMap = {
    1: '待支付',
    2: '已支付',
    3: '已取消'
  }
  return statusMap[status] || '未知'
}

const getStatusClass = (status) => {
  const classMap = {
    1: 'status-pending',
    2: 'status-success',
    3: 'status-cancelled'
  }
  return classMap[status] || ''
}

const loadPaymentInfo = async () => {
  try {
    console.log('加载支付信息，订单ID:', orderId.value)
    
    // 先尝试获取支付信息
    let response
    try {
      response = await paymentAPI.detail(orderId.value)
      console.log('支付信息响应:', response)
    } catch (error) {
      console.log('获取支付信息失败，尝试创建支付记录')
      response = null
    }
    
    // 如果支付记录不存在，先创建支付记录
    if (!response || response.code === 404 || !response.data) {
      console.log('支付记录不存在，创建支付记录...')
      try {
        const createResponse = await paymentAPI.create(orderId.value)
        console.log('创建支付记录响应:', createResponse)
        
        if (createResponse.code === 200) {
          response = createResponse
        } else {
          alert(createResponse.message || '创建支付记录失败')
          router.push('/orders')
          return
        }
      } catch (error) {
        console.error('创建支付记录失败:', error)
        alert('创建支付记录失败，请重试')
        router.push('/orders')
        return
      }
    }
    
    if (response && response.code === 200) {
      Object.assign(paymentInfo, response.data)
      orderInfo.orderNo = response.data.orderNo || ''
      orderInfo.totalAmount = response.data.amount || 0
      
      console.log('支付信息:', paymentInfo)
      
      if (paymentInfo.status === 1) {
        startCountdown()
      }
    } else {
      alert('加载支付信息失败')
      router.push('/orders')
    }
  } catch (error) {
    console.error('加载支付信息失败:', error)
    alert('加载支付信息失败，请重试')
    router.push('/orders')
  } finally {
    isLoading.value = false
  }
}

const startCountdown = () => {
  let totalSeconds = 15 * 60
  
  countdownTimer = setInterval(() => {
    totalSeconds--
    
    if (totalSeconds <= 0) {
      clearInterval(countdownTimer)
      countdown.value = '00:00'
      loadPaymentInfo()
      return
    }
    
    const minutes = Math.floor(totalSeconds / 60)
    const seconds = totalSeconds % 60
    countdown.value = `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`
  }, 1000)
}

const handlePay = async () => {
  if (!selectedMethod.value || isPaying.value) return
  
  isPaying.value = true
  
  try {
    console.log('开始支付，payNo:', paymentInfo.payNo)
    const response = await paymentAPI.pay(paymentInfo.payNo)
    console.log('支付响应:', response)
    
    if (response.code === 200) {
      Object.assign(paymentInfo, response.data)
      if (countdownTimer) {
        clearInterval(countdownTimer)
      }
    } else {
      alert(response.message || '支付失败')
    }
  } catch (error) {
    console.error('支付失败:', error)
    alert('支付失败，请稍后重试')
  } finally {
    isPaying.value = false
  }
}

const handleCancel = async () => {
  if (!confirm('确定要取消支付吗？')) return
  
  try {
    const response = await orderAPI.updateStatus(orderId.value, 5)
    
    if (response.code === 200) {
      alert('订单已取消')
      router.push('/orders')
    } else {
      alert(response.message || '取消失败')
    }
  } catch (error) {
    console.error('取消订单失败:', error)
    alert('取消失败，请稍后重试')
  }
}

const goToOrder = () => {
  router.push(`/orders/${orderId.value}`)
}

onMounted(() => {
  loadPaymentInfo()
})

onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
})
</script>

<style scoped>
.payment-container {
  min-height: calc(100vh - 80px);
  background: #f5f5f5;
  padding: 20px;
}

.payment-card {
  max-width: 600px;
  margin: 0 auto;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.payment-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 30px;
}

.payment-header h2 {
  margin: 0 0 20px 0;
  font-size: 24px;
}

.order-info p {
  margin: 10px 0;
  font-size: 16px;
}

.order-no {
  font-family: monospace;
  font-size: 18px;
}

.amount {
  font-size: 28px;
  font-weight: bold;
  color: #ffd700;
}

.payment-status {
  padding: 20px;
  text-align: center;
}

.status-badge {
  display: inline-block;
  padding: 8px 24px;
  border-radius: 20px;
  font-size: 16px;
  font-weight: bold;
}

.status-pending {
  background: #fff3cd;
  color: #856404;
}

.status-success {
  background: #d4edda;
  color: #155724;
}

.status-cancelled {
  background: #f8d7da;
  color: #721c24;
}

.payment-methods {
  padding: 20px 30px;
}

.payment-methods h3 {
  margin: 0 0 15px 0;
  font-size: 18px;
}

.method-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.method-item {
  display: flex;
  align-items: center;
  padding: 15px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.method-item:hover {
  border-color: #667eea;
}

.method-item.active {
  border-color: #667eea;
  background: #f0f4ff;
}

.method-icon {
  font-size: 32px;
  margin-right: 15px;
}

.method-info {
  flex: 1;
}

.method-name {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 5px;
}

.method-desc {
  font-size: 14px;
  color: #666;
}

.payment-actions {
  padding: 20px 30px;
  display: flex;
  gap: 15px;
}

.pay-btn {
  flex: 1;
  padding: 15px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
  transition: opacity 0.3s;
}

.pay-btn:hover:not(:disabled) {
  opacity: 0.9;
}

.pay-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.cancel-btn {
  padding: 15px 30px;
  background: white;
  color: #666;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.cancel-btn:hover {
  border-color: #ff4757;
  color: #ff4757;
}

.payment-success {
  padding: 40px 30px;
  text-align: center;
}

.success-icon {
  font-size: 64px;
  margin-bottom: 20px;
}

.payment-success h3 {
  margin: 0 0 10px 0;
  font-size: 24px;
  color: #155724;
}

.payment-success p {
  margin: 0 0 30px 0;
  color: #666;
}

.view-order-btn {
  padding: 15px 40px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
}

.payment-countdown {
  padding: 20px 30px;
  background: #fff3cd;
  text-align: center;
}

.payment-countdown p {
  margin: 5px 0;
  color: #856404;
}

.countdown {
  font-size: 24px;
  font-weight: bold;
  font-family: monospace;
}

.expire-hint {
  font-size: 14px;
  color: #856404;
}
</style>
