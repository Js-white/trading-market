<template>
  <div class="flex items-center border-b border-gray-200 py-4">
    <img 
      :src="item.productImage ? 'http://localhost:8080' + item.productImage : 'https://via.placeholder.com/100x100'" 
      :alt="item.productName"
      class="w-20 h-20 object-cover rounded-lg"
    />
    <div class="flex-1 ml-4">
      <h4 class="font-semibold text-gray-800">{{ item.productName }}</h4>
      <p class="text-red-500 font-bold mt-1">¥{{ item.productPrice }}</p>
    </div>
    <div class="flex items-center space-x-4">
      <div class="flex items-center border border-gray-300 rounded-lg">
        <button @click="updateQuantity(item.quantity - 1)" class="px-3 py-1 hover:bg-gray-100 rounded-l-lg">-</button>
        <span class="px-4 py-1">{{ item.quantity }}</span>
        <button @click="updateQuantity(item.quantity + 1)" class="px-3 py-1 hover:bg-gray-100 rounded-r-lg">+</button>
      </div>
      <span class="text-gray-800 font-semibold">¥{{ (item.productPrice * item.quantity).toFixed(2) }}</span>
      <button @click="$emit('remove', item.productId)" class="text-red-500 hover:text-red-600">
        <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"></path>
        </svg>
      </button>
    </div>
  </div>
</template>

<script setup>
defineProps({
  item: {
    type: Object,
    required: true
  }
})

defineEmits(['update', 'remove'])

const updateQuantity = (quantity) => {
  if (quantity >= 0) {
    this.$emit('update', quantity)
  }
}
</script>