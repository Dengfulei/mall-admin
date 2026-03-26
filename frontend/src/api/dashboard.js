import http from './http'

export const getDashboardApi = () => http.get('/dashboard/overview')
