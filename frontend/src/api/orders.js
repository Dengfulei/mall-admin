import http from './http'

export const getOrdersApi = (params) => http.get('/orders', { params })
export const getOrderDetailApi = (id) => http.get(`/orders/${id}`)
export const shipOrderApi = (id, data) => http.post(`/orders/${id}/ship`, data)
