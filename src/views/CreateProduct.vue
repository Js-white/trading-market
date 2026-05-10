<template>
  <div class="min-h-screen gradient-bg py-8">
    <div class="max-w-2xl mx-auto">
      <div class="flex items-center justify-between mb-8">
        <h2 class="text-2xl font-bold text-gray-800">发布商品</h2>
        <router-link to="/" class="text-gray-600 hover:text-primary-600 transition-colors">
          <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 19l-7-7m0 0l7-7m-7 7h18"></path>
          </svg>
        </router-link>
      </div>
      
      <form @submit.prevent="handleSubmit" enctype="multipart/form-data">
        <div class="card mb-4">
          <div class="flex items-center justify-between mb-4">
            <label class="text-sm font-medium text-gray-700">商品图片</label>
            <span class="text-xs text-gray-400">支持多张图片上传</span>
          </div>
          <div class="flex flex-wrap gap-3">
            <div 
              v-for="(img, index) in images" 
              :key="index"
              class="relative w-24 h-24 rounded-xl overflow-hidden group"
            >
              <img :src="img" class="w-full h-full object-cover" />
              <button 
                type="button" 
                @click="removeImage(index)" 
                class="absolute inset-0 bg-black/50 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center"
              >
                <svg class="w-6 h-6 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"></path>
                </svg>
              </button>
            </div>
            <label class="w-24 h-24 border-2 border-dashed border-gray-200 rounded-xl flex flex-col items-center justify-center cursor-pointer hover:border-primary-400 hover:bg-primary-50 transition-all">
              <svg class="w-8 h-8 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"></path>
              </svg>
              <span class="text-xs text-gray-400 mt-1">添加图片</span>
              <input type="file" accept="image/*" class="hidden" @change="handleImageUpload" multiple />
            </label>
          </div>
        </div>

        <div class="card mb-4">
          <label class="block text-sm font-medium text-gray-700 mb-2">商品标题</label>
          <input 
            v-model="form.title" 
            type="text" 
            class="form-input" 
            placeholder="请输入商品标题"
            required
          />
        </div>

        <div class="card mb-4">
          <label class="block text-sm font-medium text-gray-700 mb-2">价格设置</label>
          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="text-xs text-gray-500 mb-1 block">售价 *</label>
              <div class="relative">
                <span class="absolute left-2 top-1/2 transform -translate-y-1/2 text-gray-400">¥</span>
                <input 
                  v-model.number="form.price" 
                  type="number" 
                  step="0.01"
                  class="form-input pl-12" 
                  placeholder="0.00"
                  required
                />
              </div>
            </div>
            <div>
              <label class="text-xs text-gray-500 mb-1 block">原价（选填）</label>
              <div class="relative">
                <span class="absolute left-2 top-1/2 transform -translate-y-1/2 text-gray-400">¥</span>
                <input 
                  v-model.number="form.originalPrice" 
                  type="number" 
                  step="0.01"
                  class="form-input pl-12" 
                  placeholder="0.00"
                />
              </div>
            </div>
          </div>
        </div>

        <div class="card mb-4">
          <label class="block text-sm font-medium text-gray-700 mb-2">商品分类</label>
          <select v-model="form.categoryId" class="form-input">
            <option value="">请选择分类</option>
            <option v-for="category in categories" :key="category.id" :value="category.id">
              {{ category.name }}
            </option>
          </select>
        </div>

        <div class="card mb-4">
          <label class="block text-sm font-medium text-gray-700 mb-2">库存数量</label>
          <input 
            v-model.number="form.stock" 
            type="number" 
            min="1"
            class="form-input" 
            placeholder="请输入库存数量"
          />
        </div>

        <div class="card mb-4">
          <label class="block text-sm font-medium text-gray-700 mb-2">商品描述</label>
          <textarea 
            v-model="form.description" 
            class="form-textarea" 
            rows="5"
            placeholder="请描述商品的新旧程度、使用情况等..."
          ></textarea>
        </div>

        <div class="card mb-6">
          <label class="block text-sm font-medium text-gray-700 mb-2">联系方式</label>
          <input 
            v-model="form.contactInfo" 
            type="text" 
            class="form-input" 
            placeholder="请输入您的联系方式（如手机号、微信等）"
          />
        </div>

        <button 
          type="submit" 
          class="btn-primary w-full flex items-center justify-center space-x-2"
          :disabled="isLoading"
        >
          <svg v-if="isLoading" class="w-5 h-5 animate-spin" fill="none" viewBox="0 0 24 24">
            <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
            <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
          </svg>
          <span>{{ isLoading ? '发布中...' : '发布商品' }}</span>
        </button>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import { productAPI, categoryAPI } from '../api'

const form = reactive({
  title: '',
  price: '',
  originalPrice: '',
  categoryId: '',
  stock: 1,
  description: '',
  contactInfo: ''
})

const images = ref([])
const imageFiles = ref([])
const categories = ref([])
const isLoading = ref(false)

const loadCategories = async () => {
  try {
    const response = await categoryAPI.list()
    if (response.code === 200) {
      categories.value = response.data
    }
  } catch (error) {
    console.error('Failed to load categories:', error)
  }
}

const handleImageUpload = (event) => {
  const files = event.target.files
  for (let i = 0; i < files.length; i++) {
    const file = files[i]
    const reader = new FileReader()
    reader.onload = (e) => {
      images.value.push(e.target.result)
      imageFiles.value.push(file)
    }
    reader.readAsDataURL(file)
  }
}

const removeImage = (index) => {
  images.value.splice(index, 1)
  imageFiles.value.splice(index, 1)
}

const handleSubmit = async () => {
  isLoading.value = true
  const formData = new FormData()
  
  // 添加商品数据（JSON格式）
  const requestData = {
    title: form.title,
    price: form.price,
    originalPrice: form.originalPrice,
    categoryId: form.categoryId ? parseInt(form.categoryId) : null,
    stock: form.stock,
    description: form.description,
    contactInfo: form.contactInfo
  }
  
  // 使用 Blob 并指定正确的 Content-Type，让 Spring 能正确解析
  const requestBlob = new Blob([JSON.stringify(requestData)], { type: 'application/json' })
  formData.append('request', requestBlob)
  
  // 只在有图片时才添加
  if (imageFiles.value.length > 0) {
    imageFiles.value.forEach((file, index) => {
      formData.append('images', file)
    })
  }

  console.log('=== 提交数据调试信息 ===')
  console.log('1. 表单数据:', requestData)
  console.log('2. 图片数量:', imageFiles.value.length)
  console.log('3. FormData 内容:')
  for (let [key, value] of formData.entries()) {
    console.log(`   ${key}:`, value instanceof File ? `文件: ${value.name}` : value)
  }
  console.log('4. Token:', localStorage.getItem('token') ? '存在' : '不存在')
  console.log('========================')

  try {
    console.log('准备发送请求...')
    
    // 使用项目的 axios 实例，自动携带 JWT Token
    const response = await productAPI.create(formData)
    
    console.log('=== 响应调试信息 ===')
    console.log('1. 响应体:', response)
    console.log('====================')
    
    if (response.code === 200) {
      alert('发布成功')
      window.location.href = '/'
    } else {
      alert(response.message || '发布失败')
    }
  } catch (error) {
    console.error('=== 错误调试信息 ===')
    console.error('1. 错误类型:', error.name)
    console.error('2. 错误消息:', error.message)
    console.error('3. 完整错误:', error)
    console.error('====================')
    alert('发布失败: ' + (error.response?.data?.message || error.message))
  } finally {
    isLoading.value = false
  }
}

onMounted(() => {
  loadCategories()
})
</script>
