# 项目上下文 — 个人主页 (Personal Homepage)

> 本文档为 AI Agent 提供项目上下文信息，使其能快速理解项目架构、配置和关键决策，无需逐个读取源文件。

---

## 1. 项目概览

| 项目 | 说明 |
|------|------|
| **名称** | personal-homepage |
| **类型** | 前后端分离的个人主页系统 |
| **功能** | 博客管理、项目作品集、技能展示、留言联系、管理员登录 |
| **仓库** | `origin: https://1Zy714@github.com/1Zy714/personal-homepage.git` |

---

## 2. 技术栈速览

### 前端 (client/)

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue 3 | ^3.5 | Composition API SPA |
| TypeScript | ~6.0 | 类型安全 |
| Vite | ^8.1 | 构建工具，`host: '0.0.0.0'` 允许局域网访问 |
| Vue Router | ^4.6 | History 模式路由 |
| Pinia | ^3.0 | 状态管理 |
| Axios | ^1.18 | HTTP 客户端，JWT 拦截器 |

### 后端 (server/)

| 技术 | 版本 | 用途 |
|------|------|------|
| Java 21 | 21 LTS | Virtual Threads，Records |
| Spring Boot | 3.3.0 | Web 框架，`server.address: 0.0.0.0` |
| MyBatis-Plus | 3.5.7 | ORM，自动分页 |
| MySQL | 8.0+ | 持久化存储，utf8mb4 |
| Redis | 6.0+ | 缓存（博客列表/详情） |
| RabbitMQ | - | 异步消息（留言处理） |
| Spring Security | 6.x | JWT 无状态认证 |
| Knife4j | 4.5.0 | API 文档 |

---

## 3. 关键配置

### 3.1 配置文件

| 文件 | 用途 | 关键内容 |
|------|------|----------|
| `server/src/main/resources/application.yml` | **主配置** | 端口 8080、MySQL(3306)、Redis(6379)、RabbitMQ(5672)、JWT |
| `server/src/main/resources/application-dev.yml` | 开发环境 | 密码硬编码 `root`，SQL 日志 debug |
| `server/src/main/resources/application-prod.yml` | 生产环境 | 密码用环境变量 `${DB_PASSWORD}` 注入，关闭 SQL 日志 |

### 3.2 核心配置值

```yaml
# application.yml (主配置)
server:
  port: 8080
  address: 0.0.0.0           # ← 允许其他设备访问

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/personal_homepage?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
  data:
    redis:
      host: localhost
      port: 6379
  rabbitmq:
    host: localhost
    port: 5672

jwt:
  secret: YourJwtSecretKeyMustBeAtLeast256BitsLongForHS256Algorithm!
  expiration: 86400000  # 24 小时
```

### 3.3 多环境切换

- **启动命令**：`mvn spring-boot:run`（默认 dev）
- **生产环境**：`mvn spring-boot:run -Dspring-boot.run.profiles=prod`
- **JAR 启动**：`java -jar app.jar --spring.profiles.active=prod`

### 3.4 前端 API 地址

`client/src/api/index.ts` 第 5 行：
```typescript
const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || 'http://localhost:8080/api',
})
```
- 默认指向 `localhost:8080/api`
- **局域网访问时需设置环境变量**：`VITE_API_BASE=http://<服务器IP>:8080/api`

---

## 4. 项目结构

```
personal-homepage/
├── client/                          # 前端 Vue 3 SPA
│   ├── vite.config.ts               # ← 已配置 host: '0.0.0.0'
│   ├── src/
│   │   ├── main.ts                  # 入口
│   │   ├── App.vue                  # 根组件 (NavBar + RouterView + Footer)
│   │   ├── router/index.ts          # 6 个路由 + 404
│   │   ├── stores/app.ts            # Pinia store (全局状态)
│   │   ├── api/index.ts             # Axios 封装 + JWT 拦截器
│   │   ├── types/index.ts           # TypeScript 类型定义
│   │   ├── components/              # NavBar, Footer, Loading
│   │   └── views/                   # Home, Projects, Blog, BlogPost, Skills, Contact, NotFound
│
├── server/                          # 后端 Spring Boot
│   ├── pom.xml                      # Maven 依赖
│   └── src/main/
│       ├── java/com/personal/
│       │   ├── PersonalHomepageApplication.java
│       │   ├── config/              # Security, Cors, Swagger, Redis, Rabbit, MyBatisPlus
│       │   ├── controller/          # Auth, Blog, Project, Contact, Profile
│       │   ├── service/             # + impl 实现层
│       │   ├── mapper/              # MyBatis Mapper
│       │   ├── entity/              # Blog, Project, Contact, User
│       │   ├── dto/                 # BlogDTO, LoginDTO, ContactDTO, ProjectDTO
│       │   ├── mq/producer+consumer # RabbitMQ 留言异步处理
│       │   └── common/              # Result, JwtUtil, GlobalExceptionHandler, MyMetaObjectHandler
│       └── resources/
│           ├── application.yml      # 主配置 (端口 8080, 地址 0.0.0.0)
│           ├── application-dev.yml  # 开发环境
│           └── application-prod.yml # 生产环境
│
└── docs/
    ├── architecture/overview.md     # 架构总览
    ├── agent-mcp-context.md         # Agent/MCP/Context 概念说明
    ├── project-context.md           # ← 本文件 (项目上下文)
    ├── backend/                     # 后端文档
    └── frontend/                    # 前端文档
```

---

## 5. API 接口一览

| 方法 | 路径 | 说明 | 认证 | 备注 |
|------|------|------|------|------|
| POST | `/api/auth/login` | 管理员登录 | ❌ 公开 | 返回 JWT Token |
| GET | `/api/profile` | 获取个人资料 | ❌ 公开 | - |
| PUT | `/api/profile` | 更新个人资料 | ✅ 管理员 | - |
| GET | `/api/projects` | 项目列表 | ❌ 公开 | - |
| POST | `/api/projects` | 新增项目 | ✅ 管理员 | - |
| PUT | `/api/projects/:id` | 编辑项目 | ✅ 管理员 | - |
| DELETE | `/api/projects/:id` | 删除项目 | ✅ 管理员 | - |
| GET | `/api/blog` | 博客列表(分页) | ❌ 公开 | 支持 `page`, `size`, `category`, `tag` 参数 |
| GET | `/api/blog/:id` | 博客详情 | ❌ 公开 | 含 Markdown 内容 |
| POST | `/api/blog` | 发布文章 | ✅ 管理员 | - |
| PUT | `/api/blog/:id` | 编辑文章 | ✅ 管理员 | - |
| DELETE | `/api/blog/:id` | 删除文章 | ✅ 管理员 | - |
| POST | `/api/contact` | 提交留言 | ❌ 公开 | 异步 RabbitMQ 处理 |
| GET | `/api/contact` | 留言列表 | ✅ 管理员 | - |

> API 文档：`http://localhost:8080/doc.html` (Knife4j/Swagger)

---

## 6. 数据库模型

| 表 | 关键字段 | 备注 |
|----|----------|------|
| **user** | id, username, password(BCrypt), nickname, avatar, bio, social_links | 管理员账号，默认 `admin/admin123` |
| **blog** | id, title, summary, content(Markdown), category, tags, view_count, status | 支持分类/标签筛选 |
| **project** | id, name, description, cover_image, tech_stack, demo_url, github_url, sort_order | 支持排序 |
| **contact** | id, name, email, message, is_read | 留言需审核标记 |

> 初始化 SQL：`server/sql/init.sql`

---

## 7. 核心设计决策

### 7.1 安全架构

```
客户端 (Axios) → CorsFilter → JwtAuthFilter → Controller → Service → Mapper
     │              │              │
     │        允许所有来源      Bearer Token     SecurityConfig.java:
     │         (CORS *)        解析 + 验证       .requestMatchers("/api/auth/**").permitAll()
     │                                            .requestMatchers("/api/blog/**").permitAll()
     │                                            .anyRequest().authenticated()
     ▼
  Axios 响应拦截器
  401 自动清除 Token
```

- **CORS**：`CorsConfig.java` 设置 `AllowedOriginPatterns: ["*"]`，允许所有来源
- **密码加密**：BCrypt (Spring Security `PasswordEncoder`)
- **JWT**：HS256 签名，24h 过期，jjwt 0.12.5

### 7.2 异步消息流

```
ContactController → ContactProducer → RabbitMQ Queue → ContactConsumer → 日志/通知
     │                    │                                │
  立即返回             发送消息                          异步处理
```

### 7.3 缓存策略

- **Redis 缓存**：博客列表和博客详情
- **目的**：降低 MySQL 查询压力

### 7.4 统一响应格式

```json
// com.personal.common.Result<T>
{
  "code": 200,       // 成功
  "message": "success",
  "data": { ... }
}

// 错误时
{
  "code": 400,       // 或 401, 403, 404, 500
  "message": "参数错误",
  "data": null
}
```

前端 Axios 拦截器自动解包，统一在 `api/index.ts` 的 `unwrap()` 函数处理。

---

## 8. 启动方式

### 8.1 开发环境

```bash
# 1. 启动基础设施
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS personal_homepage CHARACTER SET utf8mb4"
mysql -u root -p personal_homepage < server/sql/init.sql
redis-server
rabbitmq-server   # 可选

# 2. 启动后端 (http://localhost:8080)
cd server && mvn spring-boot:run

# 3. 启动前端 (http://localhost:5173)
cd client && npm install && npm run dev
```

### 8.2 局域网访问

```bash
# 后端：已配置 server.address: 0.0.0.0 (直接访问 http://<IP>:8080)
# 前端：已配置 host: '0.0.0.0'

# 启动前端时需要设置 API 地址为服务器 IP
cd client && VITE_API_BASE=http://<服务器IP>:8080/api npm run dev
```

> 其他设备访问地址：`http://<服务器IP>:5173`

### 8.3 生产构建

```bash
# 前端构建
cd client && npm run build    # 输出到 client/dist/

# 后端构建
cd server && mvn clean package -DskipTests  # 输出 JAR

# 启动
java -jar server/target/personal-homepage-1.0.0.jar --spring.profiles.active=prod
```

---

## 9. 编码与提交规范

### 9.1 编码规范

| 层面 | 编码 | 说明 |
|------|------|------|
| **所有源文件** | UTF-8 | Java (.java)、TypeScript (.ts/.vue)、配置文件 (.yml/.xml) 均使用 UTF-8 编码 |
| **MySQL 数据库** | utf8mb4 | 建库语句 `CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci`，支持完整 Unicode（含 Emoji） |
| **数据库连接** | UTF-8 | JDBC URL 已指定 `characterEncoding=utf-8` |
| **HTTP 响应** | UTF-8 | Spring Boot 默认 UTF-8，JSON 序列化使用 UTF-8 |

### 9.2 Git 提交规范

- **提交信息语言**：主要使用中文
- **提交信息格式**：简洁明了，概括修改内容
- **示例**：
  ```
  配置前后端监听 0.0.0.0 以支持局域网其他设备访问
  修复博客列表分页参数传递问题
  新增留言管理后台页面
  ```

### 9.3 Maven 项目编码

```xml
<!-- 已在 pom.xml 中通过 spring-boot-starter-parent 隐式配置 -->
<project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
<project.reporting.outputEncoding>UTF-8</project.reporting.outputEncoding>
```

---

## 11. 安全注意事项

| 事项 | 说明 |
|------|------|
| **JWT Secret** | `application.yml` 中的 `jwt.secret` 是示例值，生产环境必须更换 |
| **数据库密码** | dev 环境硬编码 `root`，prod 环境用环境变量 `${DB_PASSWORD}` |
| **Redis** | dev 无密码，prod 需设置 `${REDIS_PASSWORD}` |
| **CORS** | 开发阶段 `AllowCredentials: true + OriginPatterns: ["*"]` 可接受 |
| **公网暴露** | 建议使用 Nginx 反向代理 + HTTPS，避免直接暴露 Spring Boot |

---

## 12. 常用路径速查

| 路径 | 说明 |
|------|------|
| `client/vite.config.ts` | Vite 配置 (host, port, proxy) |
| `client/src/api/index.ts` | Axios 实例 + 所有 API 方法 |
| `client/src/router/index.ts` | 路由定义 |
| `client/src/stores/app.ts` | Pinia 全局 store |
| `client/src/types/index.ts` | TypeScript 类型定义 |
| `server/src/main/resources/application.yml` | 主配置 |
| `server/src/main/java/com/personal/config/CorsConfig.java` | CORS 配置 |
| `server/src/main/java/com/personal/config/SecurityConfig.java` | 安全配置 + JWT 过滤器 |
| `server/src/main/java/com/personal/config/SwaggerConfig.java` | API 文档配置 |
| `server/src/main/java/com/personal/common/Result.java` | 统一响应格式 |
| `server/src/main/java/com/personal/common/JwtUtil.java` | JWT 工具类 |
| `server/src/main/java/com/personal/common/GlobalExceptionHandler.java` | 全局异常处理 |
| `server/sql/init.sql` | 数据库初始化脚本 |