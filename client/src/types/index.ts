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
  sortOrder: number
  status: number       // 0-hidden, 1-visible
  codeLines: number
  featured: boolean
  createdAt: string
  updatedAt: string
}

export interface ProjectQuery {
  keyword?: string
  techStack?: string
  status?: number
  featured?: boolean
  page?: number
  size?: number
}

export interface TechStackStat {
  techStack: string
  count: number
}

export interface ProjectStats {
  totalProjects: number
  visibleCount: number
  hiddenCount: number
  featuredCount: number
  totalCodeLines: number
  techStackStats: TechStackStat[]
}

// ---- 博客 ----
export interface BlogForm {
  title: string
  summary?: string
  content: string
  coverImage?: string
  category?: string
  tags?: string
  status?: number
}

// ---- 项目 ----
export interface ProjectForm {
  name: string
  description?: string
  coverImage?: string
  techStack?: string
  demoUrl?: string
  githubUrl?: string
  sortOrder?: number
  status?: number
  codeLines?: number
  featured?: boolean
}

// ---- 留言 ----
export interface ContactForm {
  name: string
  email: string
  message: string
}

export interface ContactItem {
  id: number
  name: string
  email: string
  message: string
  isRead: number       // 0-unread, 1-read
  createdAt: string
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

// ---- AI 助手 ----
export interface ChatMessage {
  role: 'user' | 'assistant'
  content: string
}

export interface AiChatRequest {
  message: string
  history?: ChatMessage[]
}

export interface AiChatResponse {
  reply: string
  history: ChatMessage[]
}

// ---- 工具 ----

export interface TimestampRequest {
  value: string
  type: 'timestamp_to_date' | 'date_to_timestamp'
  format?: string
}

export interface TimestampResponse {
  originalValue: string
  unit: string
  date: string
  iso: string
  timestampMs: number
  timestampSec: number
}

export interface ExcelExtractResponse {
  rows: number
  columns: string[]
  result: string[]
  raw: string[][]
}

// ---- SQL 执行 ----
export interface SqlExecuteRequest {
  sql: string
  params?: Record<string, string>
}

export interface SqlParamInfo {
  name: string
}

export interface SqlStatementResult {
  originalSql: string
  comment: string
  executedSql: string
  hasUnresolvedParams: boolean
  unresolvedParams: string[]
  durationMs: number
  columns: string[]
  rows: Record<string, any>[]
  affectedRows: number
  query: boolean
  error: string
}

export interface SqlExecuteResponse {
  params: SqlParamInfo[]
  statementCount: number
  results: SqlStatementResult[]
}