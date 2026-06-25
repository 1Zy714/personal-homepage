# 项目架构概述

## 整体架构

个人主页项目采用前后端分离架构：

```
┌─────────────────────┐      HTTP/REST       ┌──────────────────────┐
│   前端 (Vue 3)      │ ◄───────────────────► │  后端 (Spring Boot)  │
│                     │    JSON API           │                      │
│  - Vue 3            │                       │  - Spring Boot 3.3   │
│  - TypeScript       │                       │  - MyBatis-Plus      │
│  - Pinia 状态管理   │                       │  - JWT 认证          │
│  - Vue Router       │                       │  - Redis 缓存        │
│  - Axios HTTP       │                       │  - RabbitMQ 消息队列 │
└─────────────────────┘                       └──────────────────────┘
```

## 前端架构

- **入口**: `client/src/main.ts`
- **路由**: `client/src/router/` (Vue Router 4, history 模式)
- **状态管理**: `client/src/stores/` (Pinia)
- **API 层**: `client/src/api/` (Axios 封装，类型安全)
- **类型定义**: `client/src/types/` (完整的 TypeScript 接口)
- **视图**: `client/src/views/` (6个页面)

## 后端架构

- **入口**: `server/src/main/java/com/personal/PersonalHomepageApplication.java`
- **分层**: Controller → Service → Mapper (MyBatis-Plus)
- **认证**: JWT Token (jjwt 0.12.5)，Spring Security 过滤器链
- **缓存**: Redis (博客列表和详情缓存)
- **消息队列**: RabbitMQ (留言异步处理)
- **API 文档**: Knife4j (Swagger/OpenAPI 3.0)

## 数据库

- MySQL 8.0+ (utf8mb4 字符集)
- 表结构: `blog`, `project`, `contact`, `user`

## 数据流

1. 用户访问前端页面 → Vue Router 分发到对应视图
2. 视图通过 API 层 (Axios) 发送 HTTP 请求
3. 后端 Controller 接收 → Service 处理 → Mapper 查询数据库
4. 响应返回 → 前端渲染页面