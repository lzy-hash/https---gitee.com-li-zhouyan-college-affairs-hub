import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const service = axios.create({
  baseURL: '/api',
  timeout: 30000
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    console.error('Request error:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data
    
    if (res && res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      
      if (res.code === 401) {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        router.push('/login')
      }
      
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    
    return res
  },
  error => {
    console.error('Response error:', error)
    
    if (error.response) {
      const { status, data } = error.response
      
      // 尝试从响应中获取错误消息
      let errorMessage = '请求失败'
      if (data && typeof data === 'object') {
        errorMessage = data.message || data.msg || `请求失败 (${status})`
      } else if (typeof data === 'string') {
        // 尝试从 HTML 中提取错误消息
        if (data.includes('Full authentication')) {
          errorMessage = '请先登录'
        } else {
          errorMessage = `请求失败 (${status})`
        }
      }
      
      switch (status) {
        case 401:
          // 401 可能是登录失败或 token 过期
          if (!router.currentRoute.value.path.startsWith('/login')) {
            ElMessage.error('登录已过期，请重新登录')
            localStorage.removeItem('token')
            localStorage.removeItem('userInfo')
            router.push('/login')
          }
          break
        case 403:
          ElMessage.error('没有权限访问该资源')
          break
        case 404:
          ElMessage.error('请求的资源不存在')
          break
        case 500:
          ElMessage.error('服务器内部错误')
          break
        default:
          ElMessage.error(errorMessage)
      }
    } else if (error.code === 'ECONNABORTED') {
      ElMessage.error('请求超时，请稍后重试')
    } else if (error.message && error.message.includes('Network Error')) {
      ElMessage.error('无法连接到服务器，请确保后端服务已启动')
    } else {
      ElMessage.error(error.message || '网络连接失败')
    }
    
    return Promise.reject(error)
  }
)

export default service
