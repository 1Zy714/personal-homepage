# 前端技术栈

## 核心框架

- **Vue 3 (Composition API + `<script setup>`)** - 前端框架
- **TypeScript ~6.0** - 类型安全
- **Vite 8.1** - 构建工具
- **vue-tsc 3.3** - TypeScript 类型检查

## 状态管理与路由

- **Pinia 3** - 状态管理（Composition API 风格）
- **Vue Router 4** - 前端路由（history 模式）

## HTTP 请求

- **Axios 1.18** - HTTP 客户端
  - 请求拦截器自动注入 JWT Token
  - 响应拦截器统一错误处理（401 自动清除 Token）
  - 基于环境变量的 API 地址配置

## 项目结构

```
client/
├── src/
│   ├── api/           # API 层（axios 实例 + 所有接口方法）
│   ├── components/    # 公共组件（NavBar, Footer）
│   ├── router/        # 路由配置
│   ├── stores/        # Pinia 状态管理
│   ├── types/         # TypeScript 类型定义
│   └── views/         # 页面视图（Home, Blog, BlogPost, Projects, Skills, Contact, NotFound）
├── .env               # 环境变量
└── vite.config.ts     # Vite 配置
```

## 页面路由

| 路径 | 页面 | 说明 |
|------|------|------|
| `/` | Home | 首页，展示个人资料和快速导航 |
| `/projects` | Projects | 项目作品集 |
| `/blog` | Blog | 博客文章列表（分页）|
| `/blog/:id` | BlogPost | 博客文章详情 |
| `/skills` | Skills | 技能展示 |
| `/contact` | Contact | 联系表单 |
| `/:pathMatch(.*)*` | NotFound | 404 页面 |