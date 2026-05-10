<template>
  <div class="product-card cursor-pointer group" @click="$emit('click', product)">
    <div class="relative overflow-hidden rounded-xl">
      <div class="relative aspect-[4/3]">
        <img 
          :src="getImageUrl(product.images)" 
          :alt="product.title"
          class="w-full h-full object-cover transition-transform duration-500 group-hover:scale-110"
        />
        <div class="absolute inset-0 bg-gradient-to-t from-black/60 via-transparent to-transparent opacity-0 group-hover:opacity-100 transition-opacity duration-300"></div>
        
        <div class="absolute top-3 left-3 flex flex-col gap-2">
          <span v-if="product.status === 2" class="badge badge-danger animate-fade-in">已售出</span>
          <span v-else-if="product.discount" class="badge badge-warning animate-fade-in">-{{ product.discount }}%</span>
        </div>

        <div class="absolute bottom-3 left-3 right-3 opacity-0 group-hover:opacity-100 transform translate-y-4 group-hover:translate-y-0 transition-all duration-300">
          <button 
            @click.stop="$emit('quickView', product)" 
            class="w-full bg-white/90 backdrop-blur-sm text-gray-800 py-2.5 rounded-lg font-medium hover:bg-white transition-colors flex items-center justify-center space-x-2"
          >
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0zM10 7v3m0 0v3m0-3h3m-3 0H7"></path>
            </svg>
            <span>快速预览</span>
          </button>
        </div>
      </div>
    </div>
    
    <div class="p-5">
      <div class="flex items-center gap-2 mb-2">
        <span class="text-xs text-primary-600 font-medium bg-primary-50 px-2.5 py-1 rounded-full">{{ product.categoryName }}</span>
        <span class="text-xs text-gray-400">{{ formatDate(product.createdAt) }}</span>
      </div>
      
      <h3 class="text-lg font-semibold text-gray-800 mb-2 line-clamp-2 group-hover:text-primary-600 transition-colors">
        {{ product.title }}
      </h3>
      
      <div class="flex items-center justify-between mb-3">
        <div class="flex items-baseline gap-2">
          <span class="text-red-500 font-bold text-xl">¥{{ product.price }}</span>
          <span v-if="product.originalPrice" class="text-gray-400 text-sm line-through">¥{{ product.originalPrice }}</span>
        </div>
        <div class="flex items-center text-gray-400 text-sm">
          <svg class="w-4 h-4 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"></path>
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"></path>
          </svg>
          {{ product.views }}
        </div>
      </div>
      
      <div class="flex items-center justify-between pt-3 border-t border-gray-100">
        <div class="flex items-center space-x-2">
          <div class="w-7 h-7 bg-gradient-to-br from-primary-100 to-accent-100 rounded-full flex items-center justify-center">
            <svg class="w-4 h-4 text-primary-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"></path>
            </svg>
          </div>
          <span class="text-sm text-gray-500">{{ product.userName }}</span>
        </div>
        <div class="flex items-center text-gray-400">
          <svg class="w-4 h-4 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z"></path>
          </svg>
          <span class="text-sm">{{ product.commentCount || 0 }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  product: {
    type: Object,
    required: true
  }
})

defineEmits(['click', 'quickView'])

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const now = new Date()
  const diff = now - date
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  
  if (days === 0) return '今天'
  if (days === 1) return '昨天'
  if (days < 7) return `${days}天前`
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

const getImageUrl = (img) => {
  if (!img) {
    return 'https://via.placeholder.com/400x300?text=No+Image'
  }
  if (typeof img === 'string' && (img.startsWith('http://') || img.startsWith('https://'))) {
    return img
  }
  if (Array.isArray(img) && img.length > 0) {
    const firstImg = img[0]
    if (firstImg.startsWith('http://') || firstImg.startsWith('https://')) {
      return firstImg
    }
    return `http://localhost:8080${firstImg}`
  }
  if (typeof img === 'string') {
    return `http://localhost:8080${img}`
  }
  return 'https://via.placeholder.com/400x300?text=No+Image'
}
</script>

<style scoped>
.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
