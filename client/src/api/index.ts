import axios from 'axios'
import type { ApiResult, PageData, BlogItem, BlogDetail, BlogQuery, BlogForm, Project, ProjectQuery, ProjectStats, ProjectForm, ContactForm, ContactItem, LoginForm, LoginResult, UserProfile, AiChatRequest, AiChatResponse, TimestampRequest, TimestampResponse, ExcelExtractResponse, SqlExecuteResponse } from '../types'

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

// 项目列表
export function getProjectList() {
  return api.get<ApiResult<Project[]>>('/projects')
}

// 项目详情
export function getProjectDetail(id: number) {
  return api.get<ApiResult<Project>>(`/projects/${id}`)
}

// 创建项目
export function createProject(data: ProjectForm) {
  return api.post<ApiResult<Project>>('/projects', data)
}

// 更新项目
export function updateProject(id: number, data: ProjectForm) {
  return api.put<ApiResult<Project>>(`/projects/${id}`, data)
}

// 删除项目
export function deleteProject(id: number) {
  return api.delete<ApiResult<null>>(`/projects/${id}`)
}

// 分页搜索项目
export function searchProjects(params?: ProjectQuery) {
  return api.get<ApiResult<PageData<Project>>>('/projects/page', { params })
}

// 项目统计
export function getProjectStats() {
  return api.get<ApiResult<ProjectStats>>('/projects/stats')
}

// 导出项目
export function exportProjects() {
  return api.get('/projects/export', { responseType: 'blob' })
}

// 导入项目
export function importProjects(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return api.post<ApiResult<string>>('/projects/import', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}

// 提交留言
export function submitContact(data: ContactForm) {
  return api.post<ApiResult<null>>('/contact', data)
}

// 留言列表
export function getContactList(page = 1, size = 10) {
  return api.get<ApiResult<PageData<ContactItem>>>('/contact', { params: { page, size } })
}

// 个人资料
export function getProfile() {
  return api.get<ApiResult<UserProfile>>('/profile')
}

// 更新个人资料
export function updateProfile(data: Partial<UserProfile>) {
  return api.put<ApiResult<UserProfile>>('/profile', data)
}

// 博客列表
export function getBlogList(params?: BlogQuery) {
  return api.get<ApiResult<PageData<BlogItem>>>('/blog', { params })
}

// 博客详情
export function getBlogDetail(id: number) {
  return api.get<ApiResult<BlogDetail>>(`/blog/${id}`)
}

// 创建博客
export function createBlog(data: BlogForm) {
  return api.post<ApiResult<BlogDetail>>('/blog', data)
}

// 更新博客
export function updateBlog(id: number, data: BlogForm) {
  return api.put<ApiResult<BlogDetail>>(`/blog/${id}`, data)
}

// 删除博客
export function deleteBlog(id: number) {
  return api.delete<ApiResult<null>>(`/blog/${id}`)
}

// AI 助手
export function sendAiMessage(data: AiChatRequest) {
  return api.post<ApiResult<AiChatResponse>>('/ai/chat', data)
}

// ---- 工具 ----

// 时间戳转换
export function convertTimestamp(data: TimestampRequest) {
  return api.post<ApiResult<TimestampResponse>>('/tools/timestamp', data)
}

// MD 文档转换
export function convertDocument(file: File, targetFormat: string) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('targetFormat', targetFormat)
  return api.post('/tools/convert', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    responseType: 'blob',
  })
}

// Excel 提取
export function extractExcel(
  file: File,
  includeColumns: string,
  rowRange?: string,
  formatTemplate?: string,
  sheetName?: string,
) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('includeColumns', includeColumns)
  if (rowRange) formData.append('rowRange', rowRange)
  if (formatTemplate) formData.append('formatTemplate', formatTemplate)
  if (sheetName) formData.append('sheetName', sheetName)
  return api.post<ApiResult<ExcelExtractResponse>>('/tools/excel/extract', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}
// SQL 执行
export function executeSql(data: { sql: string; params?: Record<string, string> }) {
  return api.post<ApiResult<SqlExecuteResponse>>('/tools/sql/execute', data)
}

// 文件上传（返回文件ID，供 AI 工具处理）
export interface UploadResponse {
  fileId: string
  originalName: string
  size: number
}

export function uploadFile(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return api.post<ApiResult<UploadResponse>>('/tools/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}
