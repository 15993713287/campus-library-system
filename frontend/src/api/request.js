import axios from 'axios'
import { ElMessage } from 'element-plus'

/**
 * 统一的 axios 实例
 * 1) 请求头自动带 token
 * 2) 响应统一处理：code != 200 弹错误提示；401 清除登录信息并回到登录页
 */
const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = token
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('realName')
      ElMessage.error(res.msg || '请重新登录')
      window.location.hash = '#/login'
      return Promise.reject(new Error(res.msg || '未登录'))
    }
    if (res.code !== 200) {
      ElMessage.error(res.msg || '操作失败')
      return Promise.reject(new Error(res.msg || '操作失败'))
    }
    return res
  },
  (error) => {
    ElMessage.error(error.message || '网络异常，请检查后端是否已启动')
    return Promise.reject(error)
  }
)

export default request
