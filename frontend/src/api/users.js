import http from './http'

export const getUsersApi = () => http.get('/users')
export const createUserApi = (data) => http.post('/users', data)
export const updateUserApi = (id, data) => http.put(`/users/${id}`, data)
export const toggleUserApi = (id) => http.post(`/users/${id}/toggle-enabled`)
