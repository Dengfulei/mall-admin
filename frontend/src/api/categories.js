import http from './http'

export const getCategoriesApi = () => http.get('/categories')
export const createCategoryApi = (data) => http.post('/categories', data)
export const updateCategoryApi = (id, data) => http.put(`/categories/${id}`, data)
export const deleteCategoryApi = (id) => http.delete(`/categories/${id}`)
