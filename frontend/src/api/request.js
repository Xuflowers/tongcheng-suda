import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

// 统一 Axios 实例：自动带 token、统一解包 Result、统一错误提示
const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 200) {
      return res
    }
    ElMessage.error(res.message || '操作失败')
    if (res.code === 401) {
      localStorage.clear()
      router.push('/login')
    }
    return Promise.reject(new Error(res.message))
  },
  (error) => {
    ElMessage.error(error.response?.data?.message || '网络异常，请稍后重试')
    return Promise.reject(error)
  }
)

// 登录态尚未接入后端账号模块，暂以本地保存的账号 ID 作为请求身份
export function currentUserHeader() {
  return { 'X-User-Id': localStorage.getItem('userId') || '' }
}

export default request
