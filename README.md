# 🏠 个人主页 — 前后端分离全栈项目

一个基于 **Vue 3 + Spring Boot 3 + Spring Cloud** 的现代化个人主页系统，集博客、项目展示、技能展示和留言功能于一体。

---

## 📐 系统架构

```
┌─────────────────────────────────────────────────────────────┐
│                        Client Layer                          │
│  ┌──────────────────────────────────────────────────────┐   │
│  │            Vue 3 SPA (Vite + TypeScript)             │   │
│  │  ┌──────────┐ ┌──────────┐ ┌──────────────────────┐ │   │
│  │  │ Vue      │ │ Pinia    │ │ Axios                │ │   │
│  │  │ Router   │ │ (State)  │ │ (HTTP Client + JWT)  │ │   │
│  │  └──────────┘ └──────────┘ └──────────────────────┘ │   │
│  └──────────────────────────────────────────────────────┘   │
│                          │  REST API (JSON)                  │
│                          │  http://localhost:8080/api/*      │
│                          ▼                                   │
│  ┌──────────────────────────────────────────────────────┐   │
│  │          Nginx (生产环境反向代理 + 静态资源)            │   │
│  └──────────────────────────────────────────────────────┘   │
└──────────────────────────┬──────────────────────────────────┘
                           │
┌──────────────────────────▼──────────────────────────────────┐
│                       Server Layer                           │
│  ┌──────────────────────────────────────────────────────┐   │
│  │         Spring Boot 3.3 (Java 21 + Maven)            │   │
│  │                                                      │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────────────┐   │   │
│  │  │Controller│─▶│ Service  │─▶│ Mapper (MyBatis)  │   │   │
│  │  │  (REST)  │  │  (Biz)   │  │  (MyBatis-Plus)  │   │   │
│  │  └──────────┘  └──────────┘  └────────┬─────────┘   │   │
│  │        │              │                │             │   │
│  │        ▼              ▼                ▼             │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────────────┐   │   │
│  │  │  DTO     │  │RabbitMQ  │  │     MySQL 8.0    │   │   │
│  │  │(DataObj) │  │ 异步消息 │  │   (持久化存储)    │   │   │
│  │  └──────────┘  └──────────┘  └──────────────────┘   │   │
│  │        │              │                              │   │
│  │        ▼              │                              │   │
│  │  ┌──────────┐         │                              │   │
│  │  │  Redis   │◀────────┘                              │   │
│  │  │  (缓存)  │                                        │   │
│  │  └──────────┘                                        │   │
│  └──────────────────────────────────────────────────────┘   │
│                                                              │
│  Cross-Cutting: Spring Security + JWT | GlobalExceptionHandler│
│                 Swagger/Knife4j API Docs | CORS               │
└──────────────────────────────────────────────────────────────┘
```

### 请求生命周期

```
浏览器 ─▶ Vue Router ─▶ View 组件 ─▶ Pinia Store ─▶ Axios
                                                        │
                                              Bearer JWT Token
                                                        │
                                                        ▼
                                              Spring Boot
                                        ┌───────────────────┐
                                        │  CorsFilter       │
                                        │  JwtAuthFilter    │
                                        │  Controller       │
                                        │  Service          │
                                        │  MyBatis-Plus     │
                                        │  ───▶ MySQL       │
                                        │  ───▶ Redis Cache  │
                                        │  ───▶ RabbitMQ    │
                                        └───────────────────┘
                                                        │
                                              JSON Response
                                                        │
                    ◀─────── Axios Response Interceptor ──┘
```

---

## 🛠️ 技术选型

### 前端 (Frontend)

| 技术 | 版本 | 选型理由 |
|------|------|----------|
| **Vue 3** | ^3.5 | Composition API + 更好的 TypeScript 支持，生态成熟 |
| **TypeScript** | ~6.0 | 全量类型安全，减少运行时错误 |
| **Vite** | ^8.1 | 极速 HMR (<100ms)，原生 ES module 构建 |
| **Vue Router** | ^4.6 | SPA 路由，支持 History 模式、嵌套路由、导航守卫 |
| **Pinia** | ^3.0 | Vue 3 官方状态管理，比 Vuex 更轻量、完整 TypeScript 推导 |
| **Axios** | ^1.18 | 拦截器机制（自动注入 JWT + 401 处理），请求/响应统一封装 |
| **vue-tsc** | ^3.3 | 类型检查，构建时确保类型安全 |

### 后端 (Backend)

| 技术 | 版本 | 选型理由 |
|------|------|----------|
| **Java 21** | 21 LTS | 虚拟线程(Virtual Threads)、模式匹配、Record 等现代特性 |
| **Spring Boot 3.3** | 3.3.0 | Jakarta EE 迁移、AOT 编译支持、GraalVM 原生镜像就绪 |
| **Spring Cloud 2023** | 2023.0.2 | 为未来微服务扩展预留（服务注册、配置中心、网关） |
| **MyBatis-Plus** | 3.5.7 | 非侵入式增强，自动分页、条件构造器、代码生成器 |
| **MySQL 8.0** | — | InnoDB 事务支持，utf8mb4 全 Unicode 字符集 |
| **Redis** | 6.0+ | 热点数据缓存，降低数据库压力 |
| **RabbitMQ** | — | 异步解耦（如留言通知、访客日志），生产者-消费者模式 |
| **Spring Security** | 6.x | JWT 无状态认证，BCrypt 密码加密，接口级权限控制 |
| **Knife4j/Swagger** | 4.5.0 | OpenAPI 3 规范，自动生成 API 文档，在线调试 |
| **Lombok** | — | 消除样板代码 (@Data, @Builder, @Slf4j) |
| **Maven** | 3.8+ | 依赖管理和构建生命周期 |

---

## 📁 项目结构

```
personal-homepage/
│
├── client/                          # 前端 — Vue 3 + TypeScript SPA
│   ├── index.html                   # HTML 入口
│   ├── vite.config.ts               # Vite 构建配置
│   ├── tsconfig.json                # TypeScript 编译配置
│   ├── package.json                 # 依赖声明
│   └── src/
│       ├── main.ts                  # 应用入口 (挂载 Pinia + Router)
│       ├── App.vue                  # 根组件 (布局: NavBar + RouterView + Footer)
│       ├── router/
│       │   └── index.ts             # 路由定义 (6 个页面 + 404)
│       ├── stores/
│       │   └── app.ts               # Pinia store (全局状态: 个人资料)
│       ├── api/
│       │   └── index.ts             # Axios 封装 (JWT 拦截器 + API 方法)
│       ├── types/
│       │   └── index.ts             # TypeScript 类型定义
│       ├── components/              # 公共组件
│       │   ├── NavBar.vue
│       │   ├── Footer.vue
│       │   └── Loading.vue
│       └── views/                   # 页面视图
│           ├── Home.vue             # 首页 — 个人简介
│           ├── Projects.vue         # 项目作品集
│           ├── Blog.vue             # 博客列表
│           ├── BlogPost.vue         # 博客详情 (Markdown)
│           ├── Skills.vue           # 技能展示
│           ├── Contact.vue          # 联系/留言表单
│           └── NotFound.vue         # 404 页面
│
├── server/                          # 后端 — Spring Boot REST API
│   ├── pom.xml                      # Maven 依赖 (Spring Boot 3.3 + Cloud 2023)
│   └── src/main/
│       ├── java/com/personal/
│       │   ├── PersonalHomepageApplication.java   # Spring Boot 启动类
│       │   ├── config/                            # 配置层
│       │   │   ├── SecurityConfig.java            # Spring Security + JWT 过滤器链
│       │   │   ├── CorsConfig.java                # 跨域配置 (允许所有源)
│       │   │   ├── SwaggerConfig.java             # Knife4j API 文档配置
│       │   │   ├── RedisConfig.java               # Redis 缓存配置
│       │   │   ├── RabbitConfig.java              # RabbitMQ 队列配置
│       │   │   └── MyBatisPlusConfig.java         # MyBatis-Plus 分页插件
│       │   ├── controller/                        # 控制器层 (REST API)
│       │   │   ├── AuthController.java            # POST /api/auth/login
│       │   │   ├── BlogController.java            # CRUD /api/blog
│       │   │   ├── ProjectController.java         # CRUD /api/projects
│       │   │   ├── ContactController.java         # POST /api/contact
│       │   │   └── ProfileController.java         # GET/PUT /api/profile
│       │   ├── service/                           # 服务层 (业务逻辑)
│       │   │   ├── BlogService.java
│       │   │   ├── ProjectService.java
│       │   │   ├── ContactService.java
│       │   │   └── impl/
│       │   │       ├── BlogServiceImpl.java
│       │   │       ├── ProjectServiceImpl.java
│       │   │       └── ContactServiceImpl.java
│       │   ├── mapper/                            # MyBatis Mapper (数据访问)
│       │   │   ├── BlogMapper.java
│       │   │   ├── ProjectMapper.java
│       │   │   ├── ContactMapper.java
│       │   │   └── UserMapper.java
│       │   ├── entity/                            # 数据库实体
│       │   │   ├── Blog.java
│       │   │   ├── Project.java
│       │   │   ├── Contact.java
│       │   │   └── User.java
│       │   ├── dto/                               # 数据传输对象
│       │   │   ├── BlogDTO.java
│       │   │   └── LoginDTO.java
│       │   ├── mq/                                # 消息队列 (RabbitMQ)
│       │   │   ├── producer/
│       │   │   │   └── ContactProducer.java       # 留言消息生产者
│       │   │   └── consumer/
│       │   │       └── ContactConsumer.java       # 留言消息消费者 (异步处理)
│       │   └── common/                            # 公共工具
│       │       ├── Result.java                    # 统一 API 响应格式
│       │       ├── JwtUtil.java                   # JWT Token 工具类
│       │       └── GlobalExceptionHandler.java    # 全局异常处理
│       └── resources/
│           ├── application.yml                    # 主配置 (MySQL/Redis/RabbitMQ)
│           ├── application-dev.yml                # 开发环境配置
│           └── application-prod.yml               # 生产环境配置 (环境变量注入)
│
└── docs/                              # 项目文档
    ├── architecture/                  # 架构设计文档
    ├── backend/                       # 后端接口文档
    └── frontend/                      # 前端开发指南
```

---

## 🗄️ 数据模型

### 实体关系

```
┌───────────────┐     ┌───────────────┐     ┌───────────────┐     ┌───────────────┐
│     User      │     │     Blog      │     │   Project     │     │   Contact     │
├───────────────┤     ├───────────────┤     ├───────────────┤     ├───────────────┤
│ id (PK)       │     │ id (PK)       │     │ id (PK)       │     │ id (PK)       │
│ username      │     │ title         │     │ name          │     │ name          │
│ password(BCr) │     │ summary       │     │ description   │     │ email         │
│ nickname      │     │ content(MD)   │     │ cover_image   │     │ message       │
│ avatar        │     │ category      │     │ tech_stack    │     │ is_read       │
│ email         │     │ tags          │     │ demo_url      │     │ created_at    │
│ bio           │     │ view_count    │     │ github_url    │     └───────────────┘
│ social_links  │     │ status        │     │ sort_order    │
│ created_at    │     │ created_at    │     │ status        │
│ updated_at    │     │ updated_at    │     │ created_at    │
└───────────────┘     └───────────────┘     │ updated_at    │
                                            └───────────────┘
```

### API 接口一览

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| **GET** | `/api/profile` | 获取个人资料 | 公开 |
| **PUT** | `/api/profile` | 更新个人资料 | 管理员 |
| **GET** | `/api/projects` | 获取项目列表 | 公开 |
| **POST** | `/api/projects` | 新增项目 | 管理员 |
| **PUT** | `/api/projects/:id` | 编辑项目 | 管理员 |
| **DELETE** | `/api/projects/:id` | 删除项目 | 管理员 |
| **GET** | `/api/blog` | 获取博客列表 (分页) | 公开 |
| **GET** | `/api/blog/:id` | 获取博客详情 | 公开 |
| **POST** | `/api/blog` | 发布文章 | 管理员 |
| **PUT** | `/api/blog/:id` | 编辑文章 | 管理员 |
| **DELETE** | `/api/blog/:id` | 删除文章 | 管理员 |
| **POST** | `/api/contact` | 提交留言 | 公开 |
| **GET** | `/api/contact` | 查看留言列表 | 管理员 |
| **POST** | `/api/auth/login` | 管理员登录 (返回 JWT) | 公开 |

> API 文档地址（开发环境）：[http://localhost:8080/doc.html](http://localhost:8080/doc.html) (Knife4j)

---

## 🚀 快速启动（开发环境）

### 环境要求

| 依赖 | 最低版本 |
|------|----------|
| **Node.js** | ⩾ 18 |
| **npm** | ⩾ 8 |
| **JDK** | 21 (LTS) |
| **Maven** | ⩾ 3.8 |
| **MySQL** | 8.0+ |
| **Redis** | 6.0+ |
| **RabbitMQ** | (可选，留言功能需要) |

### 1. 启动基础设施

```bash
# MySQL
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS personal_homepage CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
mysql -u root -p personal_homepage < server/sql/init.sql

# Redis
redis-server

# RabbitMQ (可选)
rabbitmq-server
```

### 2. 启动后端

```bash
cd server
mvn spring-boot:run
# → http://localhost:8080
# → API 文档: http://localhost:8080/doc.html
```

> 默认管理员账号：`admin` / `admin123`

### 3. 启动前端

```bash
cd client
npm install
npm run dev
# → http://localhost:5173
```

### 4. 验证

```
后端健康检查:  curl http://localhost:8080/api/profile
前端页面:       http://localhost:5173
```

---

## 📦 生产部署

### 构建

```bash
# 1. 构建前端（输出到 client/dist/）
cd client
npm run build

# 2. 构建后端（生成可执行 JAR）
cd server
mvn clean package -DskipTests
# → server/target/personal-homepage-1.0.0.jar
```

### 部署方式

#### 方式一：独立部署（前后端分离）

```bash
# 设置生产环境变量
export DB_PASSWORD=your_secure_password
export REDIS_HOST=your-redis-host
export REDIS_PASSWORD=your-redis-password
export RABBITMQ_HOST=your-rabbitmq-host
export RABBITMQ_USER=guest
export RABBITMQ_PASS=guest

# 启动后端（激活 prod 配置）
java -jar server/target/personal-homepage-1.0.0.jar \
  --spring.profiles.active=prod

# 前端静态文件部署到 Nginx
cp -r client/dist/* /var/www/html/
```

#### 方式二：Nginx 反向代理 + 静态资源托管（推荐）

```nginx
# /etc/nginx/sites-available/personal-homepage
server {
    listen 80;
    server_name your-domain.com;

    # 前端 SPA
    root /var/www/personal-homepage;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    # API 反向代理到后端
    location /api/ {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }

    # Swagger 文档
    location /doc.html {
        proxy_pass http://127.0.0.1:8080/doc.html;
    }
}
```

#### 方式三：Docker Compose（一站式部署）

```yaml
# docker-compose.yml
version: "3.8"
services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: ${DB_PASSWORD}
      MYSQL_DATABASE: personal_homepage
    volumes:
      - ./server/sql/init.sql:/docker-entrypoint-initdb.d/init.sql
      - mysql-data:/var/lib/mysql

  redis:
    image: redis:7-alpine

  rabbitmq:
    image: rabbitmq:3-management-alpine

  backend:
    build: ./server
    ports:
      - "8080:8080"
    environment:
      SPRING_PROFILES_ACTIVE: prod
      DB_PASSWORD: ${DB_PASSWORD}
      REDIS_HOST: redis
      RABBITMQ_HOST: rabbitmq

  frontend:
    image: nginx:alpine
    ports:
      - "80:80"
    volumes:
      - ./client/dist:/usr/share/nginx/html
      - ./nginx.conf:/etc/nginx/conf.d/default.conf
    depends_on:
      - backend
```

---

## ⚙️ 核心设计亮点

### 1. 统一响应格式
```json
{
  "code": 200,
  "message": "success",
  "data": { ... }
}
```
全局统一 `Result<T>` 封装，前端 Axios 拦截器自动解包。

### 2. JWT 无状态认证
- 登录成功发放 JWT Token（HS256 签名，24h 过期）
- Axios 请求拦截器自动注入 `Authorization: Bearer <token>`
- 401 响应拦截器自动清除过期 token

### 3. 异步消息解耦
```
ContactController → ContactProducer → RabbitMQ → ContactConsumer → 邮件通知/日志
```
留言提交后立即返回，耗时操作异步处理，提升 API 响应速度。

### 4. Redis 缓存
- 热点数据（博客列表、项目列表）缓存到 Redis
- 降低数据库查询压力，缓存穿透/雪崩防护

### 5. 多环境配置
| 环境 | 配置文件 | 特点 |
|------|----------|------|
| dev | `application-dev.yml` | 硬编码密码，SQL 日志输出，调试方便 |
| prod | `application-prod.yml` | 环境变量注入密码，关闭 SQL 日志 |

### 6. 全局异常处理
`@RestControllerAdvice` 统一拦截参数校验、类型不匹配、运行时异常等，避免 500 错误堆栈泄露。

---

## 📄 开发计划

- [x] 项目初始化（Vite + Spring Boot 脚手架）
- [x] 数据库设计 + 初始化脚本
- [x] 后端 API 开发（博客/项目/留言/登录）
- [x] 前端页面开发（首页/项目/博客/技能/联系）
- [ ] 后台管理功能
- [ ] 样式美化与响应式适配
- [ ] Docker Compose 部署
- [ ] HTTPS + 自定义域名
- [ ] CI/CD 流水线

---

## 📝 License

MIT
