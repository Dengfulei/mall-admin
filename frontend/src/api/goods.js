import http from './http'

export const getGoodsApi = (params) => http.get('/goods', { params })
export const createGoodsApi = (data) => http.post('/goods', data)
export const updateGoodsApi = (id, data) => http.put(`/goods/${id}`, data)
export const deleteGoodsApi = (id) => http.delete(`/goods/${id}`)
export const reviewGoodsApi = (id, data) => http.post(`/goods/${id}/review`, data)
export const toggleGoodsStatusApi = (id) => http.post(`/goods/${id}/toggle-status`)
