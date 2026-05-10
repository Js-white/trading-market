<template>
  <div class="orders-page">
    <div class="page-header">
      <h1>订单管理</h1>
    </div>

    <div class="filter-bar">
      <div class="search-box">
        <input 
          v-model="searchKeyword" 
          type="text" 
          placeholder="搜索订单号..." 
          @keyup.enter="handleSearch"
        />
        <button @click="handleSearch">搜索</button>
      </div>

      <div class="status-filter">
        <select v-model="statusFilter" @change="handleFilter">
          <option value="">全部状态</option>
          <option value="1">待支付</option>
          <option value="2">已支付</option>
          <option value="3">发货中</option>
          <option value="4">已完成</option>
          <option value="5">已取消</option>
        </select>
      </div>

      <button @click="exportOrders" class="export-btn">导出 Excel</button>
    </div>

    <div class="table-container">
      <table class="orders-table">
        <thead>
          <tr>
            <th>订单号</th>
            <th>用户ID</th>
            <th>订单金额</th>
            <th>状态</th>
            <th>创建时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="order in orders" :key="order.id">
            <td>{{ order.orderNo }}</td>
            <td>{{ order.userId }}</td>
            <td>¥{{ order.totalAmount }}</td>
            <td>
              <span :class="['status-badge', getStatusClass(order.status)]">
                {{ getStatusText(order.status) }}
              </span>
            </td>
            <td>{{ formatDate(order.createdAt) }}</td>
            <td>
              <div class="action-btns">
                <button @click="viewOrder(order)" class="btn-view">查看</button>
                <button 
                  v-if="order.status === 2" 
                  @click="updateOrderStatus(order.id, 3)" 
                  class="btn-ship"
                >
                  发货
                </button>
                <button 
                  v-if="order.status === 3" 
                  @click="updateOrderStatus(order.id, 4)" 
                  class="btn-complete"
                >
                  完成
                </button>
              </div>
            </td>
          </tr>
          <tr v-if="orders.length === 0">
            <td colspan="6" class="empty-state">暂无订单数据</td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="pagination">
      <button :disabled="currentPage === 0" @click="changePage(currentPage - 1)">上一页</button>
      <span>第 {{ currentPage + 1 }} / {{ totalPages }} 页</span>
      <button :disabled="currentPage >= totalPages - 1" @click="changePage(currentPage + 1)">下一页</button>
    </div>

    <div v-if="selectedOrder" class="modal-overlay" @click="closeModal">
      <div class="modal" @click.stop>
        <div class="modal-header">
          <h3>订单详情</h3>
          <button @click="closeModal" class="close-btn">×</button>
        </div>
        <div class="modal-body">
          <div class="detail-row">
            <span class="label">订单号：</span>
            <span>{{ selectedOrder.orderNo }}</span>
          </div>
          <div class="detail-row">
            <span class="label">用户ID：</span>
            <span>{{ selectedOrder.userId }}</span>
          </div>
          <div class="detail-row">
            <span class="label">订单金额：</span>
            <span class="amount">¥{{ selectedOrder.totalAmount }}</span>
          </div>
          <div class="detail-row">
            <span class="label">订单状态：</span>
            <span :class="['status-badge', getStatusClass(selectedOrder.status)]">
              {{ getStatusText(selectedOrder.status) }}
            </span>
          </div>
          <div class="detail-row">
            <span class="label">创建时间：</span>
            <span>{{ formatDate(selectedOrder.createdAt) }}</span>
          </div>
          <div class="detail-row" v-if="selectedOrder.payTime">
            <span class="label">支付时间：</span>
            <span>{{ formatDate(selectedOrder.payTime) }}</span>
          </div>
          <div class="detail-row" v-if="selectedOrder.completeTime">
            <span class="label">完成时间：</span>
            <span>{{ formatDate(selectedOrder.completeTime) }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { adminAPI } from '../../api'

const orders = ref([])
const currentPage = ref(0)
const totalPages = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')
const statusFilter = ref('')
const selectedOrder = ref(null)

const getStatusText = (status) => {
  const statusMap = {
    1: '待支付',
    2: '已支付',
    3: '发货中',
    4: '已完成',
    5: '已取消'
  }
  return statusMap[status] || '未知'
}

const getStatusClass = (status) => {
  const classMap = {
    1: 'status-pending',
    2: 'status-paid',
    3: 'status-shipping',
    4: 'status-completed',
    5: 'status-cancelled'
  }
  return classMap[status] || ''
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const loadOrders = async () => {
  try {
    const response = await adminAPI.getOrders(currentPage.value, pageSize.value)
    if (response.code === 200) {
      orders.value = response.data.content || []
      totalPages.value = response.data.totalPages || 1
    }
  } catch (error) {
    console.error('加载订单失败:', error)
  }
}

const handleSearch = () => {
  currentPage.value = 0
  loadOrders()
}

const handleFilter = () => {
  currentPage.value = 0
  loadOrders()
}

const changePage = (page) => {
  currentPage.value = page
  loadOrders()
}

const viewOrder = (order) => {
  selectedOrder.value = order
}

const closeModal = () => {
  selectedOrder.value = null
}

const updateOrderStatus = async (orderId, status) => {
  if (!confirm(`确定要${status === 3 ? '发货' : '完成'}此订单吗？`)) return
  
  try {
    const response = await adminAPI.updateOrderStatus(orderId, status)
    if (response.code === 200) {
      alert('操作成功')
      loadOrders()
    } else {
      alert(response.message || '操作失败')
    }
  } catch (error) {
    console.error('更新订单状态失败:', error)
    alert('操作失败，请稍后重试')
  }
}

const exportOrders = async () => {
  try {
    const now = new Date()
    const response = await adminAPI.exportOrders(now.getMonth() + 1, now.getFullYear())
    
    const blob = new Blob([response], { 
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' 
    })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `orders_${now.getFullYear()}_${String(now.getMonth() + 1).padStart(2, '0')}.xlsx`
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    URL.revokeObjectURL(url)
  } catch (error) {
    console.error('导出失败:', error)
    alert('导出失败，请稍后重试')
  }
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.orders-page {
  max-width: 1400px;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.filter-bar {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
  align-items: center;
}

.search-box {
  display: flex;
  gap: 8px;
}

.search-box input {
  padding: 10px 16px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 14px;
  width: 240px;
}

.search-box button {
  padding: 10px 20px;
  background: #3B82F6;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
}

.status-filter select {
  padding: 10px 16px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 14px;
  background: white;
}

.export-btn {
  margin-left: auto;
  padding: 10px 20px;
  background: #10B981;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
}

.table-container {
  background: white;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.orders-table {
  width: 100%;
  border-collapse: collapse;
}

.orders-table th {
  background: #f8fafc;
  padding: 16px;
  text-align: left;
  font-weight: 600;
  color: #64748b;
  font-size: 14px;
  border-bottom: 1px solid #e2e8f0;
}

.orders-table td {
  padding: 16px;
  border-bottom: 1px solid #f1f5f9;
  color: #1e293b;
  font-size: 14px;
}

.status-badge {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.status-pending { background: #FEF3C7; color: #92400E; }
.status-paid { background: #DBEAFE; color: #1E40AF; }
.status-shipping { background: #E0E7FF; color: #3730A3; }
.status-completed { background: #D1FAE5; color: #065F46; }
.status-cancelled { background: #FEE2E2; color: #991B1B; }

.action-btns {
  display: flex;
  gap: 8px;
}

.action-btns button {
  padding: 6px 12px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 12px;
}

.btn-view {
  background: #E0E7FF;
  color: #3730A3;
}

.btn-ship {
  background: #FEF3C7;
  color: #92400E;
}

.btn-complete {
  background: #D1FAE5;
  color: #065F46;
}

.empty-state {
  text-align: center;
  padding: 40px;
  color: #94a3b8;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  margin-top: 24px;
}

.pagination button {
  padding: 8px 16px;
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
}

.pagination button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal {
  background: white;
  border-radius: 12px;
  width: 500px;
  max-width: 90%;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #e2e8f0;
}

.modal-header h3 {
  margin: 0;
  font-size: 18px;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #64748b;
}

.modal-body {
  padding: 24px;
}

.detail-row {
  display: flex;
  padding: 12px 0;
  border-bottom: 1px solid #f1f5f9;
}

.detail-row:last-child {
  border-bottom: none;
}

.label {
  color: #64748b;
  width: 100px;
  flex-shrink: 0;
}

.amount {
  color: #10B981;
  font-weight: 600;
}
</style>
