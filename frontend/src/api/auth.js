import http from './http'

export const loginApi = (data) => http.post('/auth/login', data)
