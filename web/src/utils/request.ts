import axios, { type AxiosRequestConfig, type AxiosResponse, type InternalAxiosRequestConfig } from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

// 统一响应格式（对应后端 R.ok / R.fail）
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

// 创建 axios 实例
const service = axios.create({
  // 使用相对路径，让 Vite 开发代理接管（生产环境通过 nginx 反代 /api）
  baseURL: '/api',
  timeout: 15000,
})

// 请求拦截器
service.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    // 动态获取 store（避免循环依赖，在请求时才调用）
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers['Authorization'] = `Bearer ${userStore.token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  },
)

// 响应拦截器
service.interceptors.response.use(
  (response: AxiosResponse) => {
    const res = response.data
    // 业务状态码约定：0 或 200 表示成功
    if (res.code !== 0 && res.code !== 200) {
      ElMessage.error(res.message || '请求失败')

      // Token 失效（401）
      if (res.code === 401) {
        ElMessageBox.confirm('登录状态已过期，请重新登录', '提示', {
          confirmButtonText: '重新登录',
          cancelButtonText: '取消',
          type: 'warning',
        }).then(() => {
          const userStore = useUserStore()
          userStore.resetState()
          location.href = '/login'
        })
      }
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    // 成功：直接返回 data 字段，与泛型标注对齐
    return res.data
  },
  (error) => {
    const status = error.response?.status
    const msgMap: Record<number, string> = {
      400: '请求参数错误',
      401: '未授权，请重新登录',
      403: '拒绝访问',
      404: '请求地址不存在',
      500: '服务器内部错误',
    }
    ElMessage.error(msgMap[status] || error.message || '网络异常')
    return Promise.reject(error)
  },
)

export default service
