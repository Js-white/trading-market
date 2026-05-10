<template>
  <div class="dashboard">
    <div class="page-header">
      <h1>数据概览</h1>
      <p class="subtitle">实时掌握业务动态</p>
    </div>

    <div class="stats-grid">
      <div class="stat-card users">
        <div class="stat-icon"></div>
        <div class="stat-content">
          <p class="stat-label">总用户数</p>
          <p class="stat-value">{{ dashboardData.totalUsers || 0 }}</p>
          <p class="stat-trend">今日新增 +{{ dashboardData.todayNewUsers || 0 }}</p>
        </div>
      </div>

      <div class="stat-card sales">
        <div class="stat-icon">💰</div>
        <div class="stat-content">
          <p class="stat-label">总销售额</p>
          <p class="stat-value">¥{{ formatNumber(dashboardData.totalSales) }}</p>
          <p class="stat-trend">今日 ¥{{ formatNumber(dashboardData.todaySales) }}</p>
        </div>
      </div>

      <div class="stat-card orders">
        <div class="stat-icon">📋</div>
        <div class="stat-content">
          <p class="stat-label">总订单数</p>
          <p class="stat-value">{{ dashboardData.totalOrders || 0 }}</p>
          <p class="stat-trend">今日 +{{ dashboardData.todayOrders || 0 }}</p>
        </div>
      </div>

      <div class="stat-card products">
        <div class="stat-icon">🛍️</div>
        <div class="stat-content">
          <p class="stat-label">在售商品</p>
          <p class="stat-value">{{ dashboardData.totalProducts || 0 }}</p>
          <p class="stat-trend">持续更新中</p>
        </div>
      </div>
    </div>

    <div class="charts-grid">
      <div class="chart-card">
        <h3 class="chart-title">近7天订单趋势</h3>
        <div ref="orderChart" class="chart-container"></div>
      </div>

      <div class="chart-card">
        <h3 class="chart-title">近7天销售额趋势</h3>
        <div ref="salesChart" class="chart-container"></div>
      </div>
    </div>

    <div class="charts-grid">
      <div class="chart-card">
        <h3 class="chart-title">品类销售占比</h3>
        <div ref="categoryChart" class="chart-container"></div>
      </div>

      <div class="chart-card">
        <h3 class="chart-title">销量 Top 10</h3>
        <div class="top-products">
          <div v-for="(product, index) in dashboardData.topProducts" :key="product.id" class="product-item">
            <span :class="['rank', getRankClass(index)]">{{ index + 1 }}</span>
            <span class="product-name">{{ product.name }}</span>
            <span class="product-sales">{{ product.sales }} 件</span>
            <span class="product-amount">¥{{ formatNumber(product.amount) }}</span>
          </div>
          <div v-if="!dashboardData.topProducts || dashboardData.topProducts.length === 0" class="empty-state">
            暂无销售数据
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { adminAPI } from '../../api'

const orderChart = ref(null)
const salesChart = ref(null)
const categoryChart = ref(null)

const dashboardData = reactive({
  totalUsers: 0,
  todayNewUsers: 0,
  totalSales: 0,
  todaySales: 0,
  totalOrders: 0,
  todayOrders: 0,
  totalProducts: 0,
  labels: [],
  orderCounts: [],
  salesAmounts: [],
  categoryData: [],
  topProducts: []
})

const formatNumber = (num) => {
  if (!num) return '0'
  return Number(num).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

const getRankClass = (index) => {
  if (index === 0) return 'rank-gold'
  if (index === 1) return 'rank-silver'
  if (index === 2) return 'rank-bronze'
  return 'rank-normal'
}

const loadDashboardData = async () => {
  try {
    const response = await adminAPI.chartData()
    if (response.code === 200) {
      const data = response.data
      
      dashboardData.totalUsers = data.totalUsers || 0
      dashboardData.todayNewUsers = data.todayNewUsers || 0
      dashboardData.totalSales = data.totalSales || 0
      dashboardData.todaySales = data.todaySales || 0
      dashboardData.totalOrders = data.totalOrders || 0
      dashboardData.todayOrders = data.todayOrders || 0
      dashboardData.totalProducts = data.totalProducts || 0
      dashboardData.labels = data.labels || []
      dashboardData.orderCounts = data.orderCounts || []
      dashboardData.salesAmounts = data.salesAmounts || []
      dashboardData.categoryData = data.categoryData || []
      dashboardData.topProducts = data.topProducts || []
      
      nextTick(() => {
        renderOrderChart()
        renderSalesChart()
        renderCategoryChart()
      })
    }
  } catch (error) {
    console.error('加载数据失败:', error)
  }
}

const renderOrderChart = () => {
  if (!orderChart.value) return
  
  const chart = echarts.init(orderChart.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: dashboardData.labels,
      axisLine: { lineStyle: { color: '#94a3b8' } }
    },
    yAxis: {
      type: 'value',
      axisLine: { lineStyle: { color: '#94a3b8' } },
      splitLine: { lineStyle: { color: '#e2e8f0' } }
    },
    series: [{
      name: '订单数',
      type: 'line',
      data: dashboardData.orderCounts,
      smooth: true,
      lineStyle: { color: '#3B82F6', width: 3 },
      itemStyle: { color: '#3B82F6' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(59, 130, 246, 0.3)' },
          { offset: 1, color: 'rgba(59, 130, 246, 0.05)' }
        ])
      }
    }]
  })
}

const renderSalesChart = () => {
  if (!salesChart.value) return
  
  const chart = echarts.init(salesChart.value)
  chart.setOption({
    tooltip: { 
      trigger: 'axis',
      formatter: (params) => {
        return `${params[0].name}<br/>销售额: ¥${formatNumber(params[0].value)}`
      }
    },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: dashboardData.labels,
      axisLine: { lineStyle: { color: '#94a3b8' } }
    },
    yAxis: {
      type: 'value',
      axisLabel: { formatter: '¥{value}' },
      axisLine: { lineStyle: { color: '#94a3b8' } },
      splitLine: { lineStyle: { color: '#e2e8f0' } }
    },
    series: [{
      name: '销售额',
      type: 'bar',
      data: dashboardData.salesAmounts,
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#10B981' },
          { offset: 1, color: '#059669' }
        ]),
        borderRadius: [4, 4, 0, 0]
      }
    }]
  })
}

const renderCategoryChart = () => {
  if (!categoryChart.value) return
  
  const chart = echarts.init(categoryChart.value)
  const colors = ['#3B82F6', '#10B981', '#F59E0B', '#EF4444', '#8B5CF6', '#EC4899', '#06B6D4', '#84CC16']
  
  chart.setOption({
    tooltip: { 
      trigger: 'item',
      formatter: '{b}: ¥{c} ({d}%)'
    },
    legend: { 
      bottom: 0,
      textStyle: { color: '#64748b' }
    },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 16, fontWeight: 'bold' }
      },
      data: dashboardData.categoryData.map((item, index) => ({
        name: item.name,
        value: item.value,
        itemStyle: { color: colors[index % colors.length] }
      }))
    }]
  })
}

onMounted(() => {
  loadDashboardData()
})
</script>

<style scoped>
.dashboard {
  max-width: 1400px;
}

.page-header {
  margin-bottom: 32px;
}

.page-header h1 {
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 8px 0;
}

.subtitle {
  color: #64748b;
  margin: 0;
  font-size: 14px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: white;
  border-radius: 12px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  transition: transform 0.2s, box-shadow 0.2s;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  font-size: 40px;
  width: 64px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
}

.users .stat-icon { background: #EFF6FF; }
.sales .stat-icon { background: #ECFDF5; }
.orders .stat-icon { background: #FFF7ED; }
.products .stat-icon { background: #F5F3FF; }

.stat-content {
  flex: 1;
}

.stat-label {
  color: #64748b;
  font-size: 14px;
  margin: 0 0 4px 0;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 4px 0;
}

.stat-trend {
  color: #10B981;
  font-size: 12px;
  margin: 0;
}

.charts-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.chart-card {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 16px 0;
}

.chart-container {
  height: 300px;
}

.top-products {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.product-item {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background: #f8fafc;
  border-radius: 8px;
  gap: 12px;
}

.rank {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  flex-shrink: 0;
}

.rank-gold { background: #FCD34D; color: #92400E; }
.rank-silver { background: #E5E7EB; color: #374151; }
.rank-bronze { background: #FDBA74; color: #9A3412; }
.rank-normal { background: #E2E8F0; color: #64748b; }

.product-name {
  flex: 1;
  color: #1e293b;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-sales {
  color: #64748b;
  font-size: 13px;
}

.product-amount {
  color: #10B981;
  font-weight: 600;
  font-size: 14px;
}

.empty-state {
  text-align: center;
  padding: 40px;
  color: #94a3b8;
}
</style>
