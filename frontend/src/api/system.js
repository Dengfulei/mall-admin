import http from './http'

export const getConfigsApi = () => http.get('/system/configs')
export const saveConfigApi = (data) => http.post('/system/configs', data)
export const getLogsApi = (params) => http.get('/system/logs', { params })
