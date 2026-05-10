import axios from 'axios'

const instance = axios.create({
  baseURL: '/api',
  timeout: 10000
})

instance.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
}, error => {
  return Promise.reject(error)
})

instance.interceptors.response.use(response => {
  return response.data
}, error => {
  if (error.response && error.response.status === 401) {
    localStorage.removeItem('token')
    localStorage.removeItem('userId')
    localStorage.removeItem('username')
    localStorage.removeItem('role')
    window.location.href = '/login'
  }
  return Promise.reject(error)
})

export const authAPI = {
  login: (data) => instance.post('/auth/login', data),
  register: (data) => instance.post('/auth/register', data),
  getCurrentUser: () => instance.get('/auth/me'),
  updateProfile: (data) => instance.put('/auth/profile', data)
}

export const productAPI = {
  list: (params) => instance.get('/products', { params }),
  detail: (id) => instance.get(`/products/${id}`),
  create: (data) => instance.post('/products', data),
  update: (id, data) => instance.put(`/products/${id}`, data),
  updateStatus: (id, status) => instance.put(`/products/${id}/status`, null, { params: { status } }),
  delete: (id) => instance.delete(`/products/${id}`),
  myProducts: (params) => instance.get('/products/my', { params })
}

export const categoryAPI = {
  list: () => instance.get('/categories')
}

export const commentAPI = {
  list: (productId, params) => instance.get(`/comments/product/${productId}`, { params }),
  create: (data) => instance.post('/comments', data)
}

export const cartAPI = {
  list: () => instance.get('/cart'),
  add: (data) => instance.post('/cart', data),
  update: (itemId, quantity) => instance.put(`/cart/${itemId}`, null, { params: { quantity } }),
  remove: (productId) => instance.delete(`/cart/${productId}`)
}

export const orderAPI = {
  create: () => instance.post('/orders'),
  list: (params) => instance.get('/orders', { params }),
  detail: (id) => instance.get(`/orders/${id}`),
  updateStatus: (id, status) => instance.put(`/orders/${id}/status`, null, { params: { status } })
}

export const paymentAPI = {
  create: (orderId) => instance.post(`/payment/create/${orderId}`),
  pay: (payNo) => instance.post('/payment/pay', null, { params: { payNo } }),
  detail: (orderId) => instance.get(`/payment/order/${orderId}`)
}

export const favoriteAPI = {
  list: (params) => instance.get('/favorites', { params }),
  check: (productId) => instance.get(`/favorites/check/${productId}`),
  add: (productId) => instance.post(`/favorites/${productId}`),
  remove: (productId) => instance.delete(`/favorites/${productId}`),
  clear: () => instance.delete('/favorites')
}

export const adminAPI = {
  chartData: () => instance.get('/admin/chart-data'),
  getOrders: (page, size) => instance.get('/admin/orders', { params: { page, size } }),
  updateOrderStatus: (id, status) => instance.put(`/admin/orders/${id}/status`, null, { params: { status } }),
  exportOrders: (month, year) => instance.get('/admin/export/orders', {
    params: { month, year },
    responseType: 'blob'
  })
}

export default instance