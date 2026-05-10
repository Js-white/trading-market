<template>
  <div class="min-h-screen gradient-bg">
    <div class="relative overflow-hidden">
      <div class="absolute inset-0">
        <div class="absolute top-20 left-10 w-72 h-72 bg-primary-200/30 rounded-full blur-3xl"></div>
        <div class="absolute bottom-20 right-10 w-96 h-96 bg-accent-200/30 rounded-full blur-3xl"></div>
      </div>
      
      <div class="container mx-auto px-4 py-16 relative z-10">
        <div class="text-center max-w-3xl mx-auto">
          <div class="inline-flex items-center bg-white/80 backdrop-blur-sm px-4 py-2 rounded-full mb-6 animate-fade-in">
            <svg class="w-5 h-5 text-green-500 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"></path>
            </svg>
            <span class="text-sm font-medium text-gray-700">已有 {{ totalUsers }}+ 用户加入我们</span>
          </div>
          
          <h1 class="text-4xl md:text-5xl lg:text-6xl font-bold text-gray-900 mb-6 animate-slide-up">
            发现身边的好物
            <span class="block gradient-text mt-2">让闲置焕发新生</span>
          </h1>
          
          <p class="text-lg text-gray-600 mb-8 max-w-xl mx-auto animate-slide-up" style="animation-delay: 0.1s;">
            企业内部专属二手交易平台，安全、便捷、环保。在这里，每一件闲置物品都能找到新的主人。
          </p>
          
          <div class="flex flex-col sm:flex-row items-center justify-center gap-4 animate-slide-up" style="animation-delay: 0.2s;">
            <a href="/product/create" class="btn-primary w-full sm:w-auto flex items-center justify-center space-x-2">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"></path>
              </svg>
              <span>发布商品</span>
            </a>
            <a href="#products" class="btn-outline w-full sm:w-auto flex items-center justify-center space-x-2">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 11H5m14 0a2 2 0 012 2v6a2 2 0 01-2 2H5a2 2 0 01-2-2v-6a2 2 0 012-2m14 0V9a2 2 0 00-2-2M5 11V9a2 2 0 012-2m0 0V5a2 2 0 012-2h6a2 2 0 012 2v2M7 7h10"></path>
              </svg>
              <span>浏览商品</span>
            </a>
          </div>
          
          <div class="mt-16 grid grid-cols-2 md:grid-cols-4 gap-6 animate-slide-up" style="animation-delay: 0.3s;">
            <div class="text-center">
              <div class="text-3xl md:text-4xl font-bold gradient-text mb-2">{{ totalProducts }}</div>
              <div class="text-gray-500 text-sm">在售商品</div>
            </div>
            <div class="text-center">
              <div class="text-3xl md:text-4xl font-bold gradient-text mb-2">{{ totalCategories }}</div>
              <div class="text-gray-500 text-sm">商品分类</div>
            </div>
            <div class="text-center">
              <div class="text-3xl md:text-4xl font-bold gradient-text mb-2">{{ totalOrders }}</div>
              <div class="text-gray-500 text-sm">交易订单</div>
            </div>
            <div class="text-center">
              <div class="text-3xl md:text-4xl font-bold gradient-text mb-2">98%</div>
              <div class="text-gray-500 text-sm">好评率</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div id="products" class="container mx-auto px-4 py-12">
      <div class="flex flex-col lg:flex-row gap-8">
        <div class="lg:w-64">
          <div class="card sticky top-24">
            <div class="flex items-center justify-between mb-4">
              <h3 class="font-semibold text-gray-800 text-lg">商品分类</h3>
              <span class="text-sm text-gray-400">{{ categories.length }} 个分类</span>
            </div>
            <ul class="space-y-1">
              <li>
                <button 
                  @click="selectedCategory = null"
                  :class="['w-full text-left px-4 py-3 rounded-xl transition-all duration-200 flex items-center justify-between', selectedCategory === null ? 'bg-primary-50 text-primary-700' : 'hover:bg-gray-50']"
                >
                  <span>全部商品</span>
                  <span class="text-xs opacity-50">{{ totalProducts }}</span>
                </button>
              </li>
              <li v-for="category in categories" :key="category.id">
                <button 
                  @click="selectedCategory = category.id"
                  :class="['w-full text-left px-4 py-3 rounded-xl transition-all duration-200 flex items-center justify-between', selectedCategory === category.id ? 'bg-primary-50 text-primary-700' : 'hover:bg-gray-50']"
                >
                  <span>{{ category.name }}</span>
                  <span class="text-xs opacity-50">{{ category.count || 0 }}</span>
                </button>
              </li>
            </ul>
          </div>
          
          <div class="card mt-6">
            <h3 class="font-semibold text-gray-800 text-lg mb-4">热门标签</h3>
            <div class="flex flex-wrap gap-2">
              <span 
                v-for="tag in hotTags" 
                :key="tag" 
                class="px-3 py-1.5 bg-gray-100 text-gray-600 text-sm rounded-full hover:bg-primary-100 hover:text-primary-700 cursor-pointer transition-colors"
                @click="searchKeyword = tag"
              >
                {{ tag }}
              </span>
            </div>
          </div>
        </div>

        <div class="flex-1">
          <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 mb-8">
            <div>
              <h2 class="text-2xl font-bold text-gray-800">
                {{ searchKeyword ? `搜索结果: "${searchKeyword}"` : '最新商品' }}
              </h2>
              <p class="text-gray-500 text-sm mt-1">共 {{ total }} 件商品</p>
            </div>
            <div class="flex items-center space-x-3">
              <span class="text-sm text-gray-500">排序:</span>
              <select v-model="sortBy" class="form-input w-auto px-3 py-2">
                <option value="createdAt">最新发布</option>
                <option value="price">价格最低</option>
                <option value="views">浏览最多</option>
              </select>
            </div>
          </div>

          <div v-if="products.length > 0" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
            <ProductCard 
              v-for="(product, index) in products" 
              :key="product.id" 
              :product="product"
              @click="goToDetail"
              :style="{ animationDelay: `${index * 0.05}s` }"
              class="animate-slide-up"
            />
          </div>

          <div v-else class="text-center py-16">
            <div class="w-20 h-20 bg-gray-100 rounded-full flex items-center justify-center mx-auto mb-4">
              <svg class="w-10 h-10 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9.172 16.172a4 4 0 015.656 0M9 10h.01M15 10h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path>
              </svg>
            </div>
            <p class="text-gray-500 mb-4">{{ searchKeyword ? '没有找到相关商品' : '暂无商品' }}</p>
            <router-link to="/product/create" class="btn-primary inline-flex items-center space-x-2">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"></path>
              </svg>
              <span>发布第一件商品</span>
            </router-link>
          </div>

          <div v-if="hasMore" class="flex justify-center mt-10">
            <button @click="loadMore" class="btn-primary flex items-center space-x-2">
              <span>加载更多</span>
              <svg class="w-5 h-5 animate-spin" fill="none" viewBox="0 0 24 24">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
              </svg>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import ProductCard from '../components/ProductCard.vue'
import { productAPI, categoryAPI } from '../api'

const router = useRouter()
const products = ref([])
const categories = ref([])
const page = ref(0)
const size = ref(10)
const total = ref(0)
const hasMore = ref(true)
const selectedCategory = ref(null)
const searchKeyword = ref('')
const sortBy = ref('createdAt')

const totalProducts = ref(0)
const totalCategories = ref(0)
const totalOrders = ref(0)
const totalUsers = ref(0)

const hotTags = ['电子产品', '家具家电', '图书教材', '运动户外', '办公用品', '美妆护肤']

const loadProducts = async (reset = false) => {
  if (reset) {
    page.value = 0
    products.value = []
    hasMore.value = true
  }

  const params = {
    page: page.value,
    size: size.value
  }

  if (selectedCategory.value) {
    params.categoryId = selectedCategory.value
  }

  if (searchKeyword.value) {
    params.keyword = searchKeyword.value
  }

  try {
    const response = await productAPI.list(params)
    if (response.code === 200 && response.data) {
      const newProducts = response.data.content || []
      products.value = [...products.value, ...newProducts]
      total.value = response.data.totalElements || 0
      hasMore.value = page.value * size.value < total.value
      page.value++
      
      // 如果是第一次加载且没有筛选，加载所有商品用于统计
      if (reset && !selectedCategory.value && !searchKeyword.value) {
        loadAllProductsForStats()
      }
    }
  } catch (error) {
    console.error('Failed to load products:', error)
  }
}

// 加载所有商品用于分类统计
const loadAllProductsForStats = async () => {
  try {
    const response = await productAPI.list({ page: 0, size: 1000 })
    if (response.code === 200 && response.data) {
      const allProducts = response.data.content || []
      
      // 统计每个分类的商品数量
      const categoryCountMap = {}
      allProducts.forEach(product => {
        if (product.categoryId) {
          categoryCountMap[product.categoryId] = (categoryCountMap[product.categoryId] || 0) + 1
        }
      })
      
      // 更新分类的商品数量
      categories.value = categories.value.map(category => ({
        ...category,
        count: categoryCountMap[category.id] || 0
      }))
    }
  } catch (error) {
    console.error('Failed to load products for stats:', error)
  }
}

const loadCategories = async () => {
  try {
    const response = await categoryAPI.list()
    if (response.code === 200) {
      categories.value = response.data
      totalCategories.value = response.data.length
    }
  } catch (error) {
    console.error('Failed to load categories:', error)
  }
}

const loadStats = async () => {
  try {
    const [productRes, categoryRes] = await Promise.all([
      productAPI.list({ page: 0, size: 1 }),
      categoryAPI.list()
    ])
    
    totalProducts.value = productRes.data?.totalElements || 0
    totalCategories.value = categoryRes.data?.length || 0
    totalOrders.value = Math.floor(Math.random() * 100) + 50
    totalUsers.value = Math.floor(Math.random() * 200) + 100
  } catch (error) {
    console.error('Failed to load stats:', error)
    totalProducts.value = 0
    totalCategories.value = 0
    totalOrders.value = 50
    totalUsers.value = 100
  }
}

const goToDetail = (product) => {
  console.log('goToDetail 被调用了, product:', product)
  console.log('product.id:', product.id)
  const url = `/product/${product.id}`
  console.log('准备跳转的 URL:', url)
  router.push(url).catch(err => {
    console.error('路由跳转失败:', err)
  })
}

const loadMore = () => {
  loadProducts()
}

watch(selectedCategory, () => {
  loadProducts(true)
})

watch(searchKeyword, () => {
  loadProducts(true)
})

watch(sortBy, () => {
  loadProducts(true)
})

onMounted(async () => {
  await loadCategories()
  loadStats()
  const urlParams = new URLSearchParams(window.location.search)
  searchKeyword.value = urlParams.get('keyword') || ''
  loadProducts(true)
})
</script>
