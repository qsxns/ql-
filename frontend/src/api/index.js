import axios from 'axios'

const api = axios.create({ baseURL: '/api', timeout: 10000 })

// ---- 用户 ----
export const register = (data) => api.post('/user/register', data)
export const login = (data) => api.post('/user/login', data)
export const getUser = (id) => api.get(`/user/${id}`)

// ---- 商家 & 菜单 ----
export const getMerchant = (id) => api.get(`/merchant/${id}`)
export const getMenu = (merchantId) => api.get(`/merchant/${merchantId}/menu`)
export const getMenuItem = (id) => api.get(`/merchant/menu-item/${id}`)

// ---- 订单 ----
export const placeOrder = (data) => api.post('/order/place', data)
export const cancelOrder = (id, userId) => api.put(`/order/${id}/cancel?userId=${userId}`)
export const merchantAccept = (id) => api.put(`/order/${id}/accept`)
export const merchantPrepare = (id) => api.put(`/order/${id}/prepare`)
export const riderAccept = (id, riderId) => api.put(`/order/${id}/rider-accept?riderId=${riderId}`)
export const startDelivery = (id, riderId) => api.put(`/order/${id}/delivering?riderId=${riderId}`)
export const confirmDelivered = (id, riderId) => api.put(`/order/${id}/delivered?riderId=${riderId}`)
export const getOrder = (id) => api.get(`/order/${id}/track`)
export const getOrdersByUser = (userId) => api.get(`/order/user/${userId}`)
export const getOrdersByMerchant = (merchantId) => api.get(`/order/merchant/${merchantId}`)
export const getOrdersByRider = (riderId) => api.get(`/order/rider/${riderId}`)

// ---- 骑手 ----
export const getAvailableRiders = () => api.get('/rider/available')
export const getRider = (id) => api.get(`/rider/${id}`)

// ---- 消息 ----
export const getNotifications = (userId) => api.get(`/message/user/${userId}`)
export const markAsRead = (id) => api.put(`/message/${id}/read`)
