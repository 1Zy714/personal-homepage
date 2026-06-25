import axios from 'axios'
import type { ApiResult, PageData, BlogItem, BlogDetail, BlogQuery, Project, ContactForm, LoginForm, LoginResult, UserProfile } from '../types'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || 'http://localhost:8080/api',
  timeout: 10000,
})

// ---- Token 管理 ----
const TOKEN_KEY = 'token'

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token: string): void {
  localStorage.setItem(TOKEN_KEY, token)
}

export function removeToken(): void {
  localStorage.removeItem(TOKEN_KEY)
}

// 请求拦截器 - 自动添加 JWT token
api.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器 - 统一错误处理 & 401 自动跳转
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // token 过期或无效，清除本地 token
      removeToken()
      // 非登录页面跳转到登录页（如果存在）
      if (!window.location.pathname.includes('/auth')) {
        console.warn('Token expired, redirecting to login')
      }
    }
    const message = error.response?.data?.message || error.message || '请求失败'
    console.error('API Error:', message)
    return Promise.reject(error)
  },
)

export default api

// ---- API 方法 ----

// 获取完整响应数据（解包 ApiResult）
async function unwrap<T>(promise: Promise<{ data: ApiResult<T> }>): Promise<T> {
  const { data } = await promise
  if (data.code !== 200) {
    throw new Error(data.message || '请求失败')
  }
  return data.data
}

// 登录
export function login(form: LoginForm) {
  return api.post<ApiResult<LoginResult>>('/auth/login', form)
}

// 博客列表
export function getBlogList(params?: BlogQuery) {
  return api.get<ApiResult<PageData<BlogItem>>>('/blog', { params })
}

// 博客详情
export function getBlogDetail(id: number) {
  return api.get<ApiResult<BlogDetail>>(`/blog/${id}`)
}

// 项目列表
export function getProjectList() {
  return api.get<ApiResult<Project[]>>('/projects')
}

// 提交留言
export function submitContact(data: ContactForm) {
  return api.post<ApiResult<null>>('/contact', data)
}

// 个人资料
export function getProfile() {
  return api.get<ApiResult<UserProfile>>('/profile')
}