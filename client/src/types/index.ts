// ---- API 响应结构 ----
export interface ApiResult<T = unknown> {
  code: number
  message: string
  data: T
}

export interface PageData<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

// ---- 博客 ----
export interface BlogItem {
  id: number
  title: string
  summary: string
  category: string
  tags: string
  createdAt: string
  viewCount: number
}

export interface BlogDetail extends BlogItem {
  content: string
}

export interface BlogQuery {
  page?: number
  size?: number
  category?: string
}

// ---- 项目 ----
export interface Project {
  id: number
  name: string
  description: string
  coverImage: string
  techStack: string
  demoUrl: string
  githubUrl: string
}

// ---- 留言 ----
export interface ContactForm {
  name: string
  email: string
  message: string
}

// ---- 用户/登录 ----
export interface LoginForm {
  username: string
  password: string
}

export interface LoginResult {
  token: string
}

export interface UserProfile {
  id: number
  nickname: string
  avatar: string
  bio: string
  email: string
  socialLinks: string
}