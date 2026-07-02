# 🏠 个人主页 - 前后端分离项目

一个基于 **Vue 3 + Spring Boot + Spring Cloud** 的前后端分离个人主页项目。

---

## 📋 技术栈

### 前端 (Frontend)

| 技术 | 用途 |
|------|------|
| **Vue 3** | 前端框架（Composition API） |
| **TypeScript** | 类型安全 |
| **Vite** | 构建工具（快速开发/打包） |
| **Vue Router** | 前端路由 |
| **Pinia** | 状态管理 |
| **Axios** | HTTP 请求 |
| **SCSS / Tailwind CSS** | 样式方案（可选） |

### 后端 (Backend)

| 技术 | 用途 |
|------|------|
| **Java 21** | 编程语言 |
| **Spring Boot 3.x** | 应用框架 |
| **Spring Cloud** | 微服务治理 |
| **MySQL** | 数据库 |
| **MyBatis-Plus** | ORM 框架 |
| **Spring Security + JWT** | 身份认证 |
| **Redis** | 缓存 |
| **RabbitMQ** | 消息队列 |
| **Maven** | 构建工具 |

---

## 🗂️ 项目结构

```
personal-homepage/
├── client/                    # 前端项目（Vue 3）
│   ├── public/                # 静态资源
│   ├── src/
│   │   ├── assets/            # 样式、图片
│   │   ├── components/        # 公共组件
│   │   │   ├── NavBar.vue     # 导航栏
│   │   │   ├── Footer.vue     # 页脚
│   │   │   └── Loading.vue    # 加载动画
│   │   ├── views/             # 页面
│   │   │   ├── Home.vue       # 首页/个人简介
│   │   │   ├── Projects.vue   # 项目作品集
│   │   │   ├── Blog.vue       # 博客列表
│   │   │   ├── BlogPost.vue   # 博客详情
│   │   │   ├── Skills.vue     # 技能展示
│   │   │   └── Contact.vue    # 联系/留言
│   │   ├── router/            # 路由配置
│   │   │   └── index.ts
│   │   ├── stores/            # Pinia 状态管理
│   │   │   └── app.ts
│   │   ├── api/               # API 请求封装
│   │   │   └── index.ts
│   │   ├── App.vue            # 根组件
│   │   └── main.ts            # 入口文件
│   ├── index.html
│   ├── vite.config.ts
│   ├── tsconfig.json
│   └── package.json
│
├── server/                    # 后端项目（Spring Boot + Spring Cloud）
│   ├── pom.xml                # Maven 依赖管理
│   ├── src/
│   │   └── main/
│   │       ├── java/com/personal/
│   │       │   ├── PersonalHomepageApplication.java  # 启动类
│   │       │   │
│   │       │   ├── config/               # 配置类
│   │       │   │   ├── SecurityConfig.java    # Spring Security 配置
│   │       │   │   ├── CorsConfig.java        # 跨域配置
│   │       │   │   ├── SwaggerConfig.java     # API 文档
│   │       │   │   ├── RedisConfig.java       # Redis 缓存配置
│   │       │   │   └── RabbitConfig.java      # RabbitMQ 消息队列配置
│   │       │   │
│   │       │   ├── controller/           # 控制器（API 接口）
│   │       │   │   ├── AuthController.java    # 登录认证
│   │       │   │   ├── BlogController.java    # 博客 CRUD
│   │       │   │   ├── ProjectController.java # 项目 CRUD
│   │       │   │   ├── ContactController.java # 留言
│   │       │   │   └── ProfileController.java # 个人资料
│   │       │   │
│   │       │   ├── service/              # 服务层
│   │       │   │   ├── BlogService.java       # 博客服务接口
│   │       │   │   ├── ProjectService.java    # 项目服务接口
│   │       │   │   ├── ContactService.java    # 留言服务接口
│   │       │   │   └── impl/                 # 服务实现类
│   │       │   │       ├── BlogServiceImpl.java
│   │       │   │       ├── ProjectServiceImpl.java
│   │       │   │       └── ContactServiceImpl.java
│   │       │   │
│   │       │   ├── mapper/               # MyBatis-Plus Mapper 层
│   │       │   │   ├── BlogMapper.java
│   │       │   │   ├── ProjectMapper.java
│   │       │   │   ├── ContactMapper.java
│   │       │   │   └── UserMapper.java
│   │       │   │
│   │       │   ├── entity/               # 数据库实体
│   │       │   │   ├── Blog.java
│   │       │   │   ├── Project.java
│   │       │   │   ├── Contact.java
│   │       │   │   └── User.java         # 管理员用户
│   │       │   │
│   │       │   ├── dto/                  # 数据传输对象
│   │       │   │   ├── BlogDTO.java
│   │       │   │   └── LoginDTO.java
│   │       │   │
│   │       │   ├── mq/                   # 消息队列
│   │       │   │   ├── producer/             # 消息生产者
│   │       │   │   │   └── ContactProducer.java  # 留言消息发送
│   │       │   │   └── consumer/             # 消息消费者
│   │       │   │       └── ContactConsumer.java  # 留言消息处理（通知、日志记录）
│   │       │   │
│   │       │   └── common/               # 公共工具
│   │       │       ├── Result.java            # 统一返回格式
│   │       │       ├── JwtUtil.java           # JWT 工具类
│   │       │       └── GlobalExceptionHandler.java # 全局异常处理
│   │       │
│   │       └── resources/
│   │           ├── application.yml        # 主配置
│   │           ├── application-dev.yml    # 开发环境配置
│   │           └── application-prod.yml   # 生产环境配置
│   │
│   └── sql/                    # 数据库初始化脚本
│       └── init.sql
│
└── README.md                  # 项目说明文档
```

---

## 🎨 页面功能规划

| 页面 | 路由 | 功能 |
|------|------|------|
| **首页** | `/` | 个人简介、头像、一句话介绍、社交链接 |
| **项目** | `/projects` | 项目作品集展示（卡片布局） |
| **博客** | `/blog` | 文章列表，支持分类和标签 |
| **博客详情** | `/blog/:id` | Markdown 渲染的文章详情 |
| **技能** | `/skills` | 技能标签、熟练度进度条 |
| **联系** | `/contact` | 留言表单（姓名、邮箱、消息） |
| **后台管理** | `/admin` | 登录后可管理博客、项目、留言 |

---

## 🚀 开发指南

### 环境要求

- **前端：** Node.js >= 18, npm >= 8
- **后端：** JDK 21, Maven >= 3.8
- **数据库：** MySQL 8.0+
- **缓存：** Redis 6.0+

### 快速启动

```bash
# 0. 创建数据库
mysql -u root -p -e "CREATE DATABASE personal_homepage CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 1. 启动后端
cd server
mvn spring-boot:run    # 后端运行在 http://localhost:8080

# 2. 新开终端，启动前端
cd client
npm install
npm run dev            # 前端运行在 http://localhost:5173
```

### 构建打包

```bash
# 打包前端
cd client
npm run build          # 输出到 client/dist/

# 打包后端（生成 jar）
cd server
mvn clean package      # 输出到 server/target/personal-homepage.jar

# 运行 jar
java -jar target/personal-homepage.jar
```

---

## 📦 API 接口设计

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | `/api/profile` | 获取个人资料 | 公开 |
| PUT | `/api/profile` | 更新个人资料 | 管理员 |
| GET | `/api/projects` | 获取项目列表 | 公开 |
| POST | `/api/projects` | 新增项目 | 管理员 |
| PUT | `/api/projects/:id` | 编辑项目 | 管理员 |
| DELETE | `/api/projects/:id` | 删除项目 | 管理员 |
| GET | `/api/blog` | 获取博客列表 | 公开 |
| GET | `/api/blog/:id` | 获取博客详情 | 公开 |
| POST | `/api/blog` | 发布文章 | 管理员 |
| PUT | `/api/blog/:id` | 编辑文章 | 管理员 |
| DELETE | `/api/blog/:id` | 删除文章 | 管理员 |
| POST | `/api/contact` | 提交留言 | 公开 |
| GET | `/api/contact` | 查看留言 | 管理员 |
| POST | `/api/auth/login` | 管理员登录 | 公开 |

### 数据源配置

在 `server/src/main/resources/application.yml` 中配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/personal_homepage?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
    driver-class-name: com.mysql.cj.jdbc.Driver

  # Redis 缓存配置
  data:
    redis:
      host: localhost
      port: 6379
      database: 0

  # RabbitMQ 消息队列配置
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest
    virtual-host: /

# MyBatis-Plus 配置
mybatis-plus:
  configuration:
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
    map-underscore-to-camel-case: true
  global-config:
    db-config:
      id-type: auto
```

---

## 🛠️ 技术亮点

- **前后端分离**：Vue 3 通过 Axios 调用 Spring Boot REST API
- **Java 21 + Spring Boot 3**：最新的 LTS Java 版本 + 现代化微服务框架
- **Spring Cloud 就绪**：可扩展为微服务架构（服务注册、配置中心、网关等）
- **MyBatis-Plus ORM**：简化数据库操作，代码生成器快速生成 Mapper
- **Redis 缓存**：热点数据（博客列表、项目列表）缓存到 Redis，提升访问速度
- **RabbitMQ 消息队列**：异步处理留言通知、访客日志记录，降低请求响应时间
- **生产者-消费者模式**：ContactProducer 发送消息 → ContactConsumer 异步处理邮件通知和日志持久化
- **Markdown 支持**：博客文章支持 Markdown 格式
- **后台管理**：JWT 登录验证，管理博客/项目/留言
- **Swagger API 文档**：自动生成 API 文档，方便前后端联调
- **统一异常处理**：全局异常拦截，统一返回格式

---

## 📝 开发计划

- [ ] 项目初始化（前端 Vite + 后端 Spring Boot 脚手架搭建）
- [ ] 数据库设计 + 初始化脚本
- [ ] 后端 API 开发（博客、项目、留言、登录）
- [ ] 前端页面开发（首页、项目、博客、技能、联系）
- [ ] 后台管理功能
- [ ] 样式美化与响应式适配
- [ ] 部署上线

## 项目优化
1. 前后端转发,通过前端router进行页面跳转，请求统一跳转到网关(SpringCloud gateway)，网关进行权限验证，然后转发给后端服务。
2. 网关服务通过nacos 进行服务注册，服务注册成功后，网关服务会自动获取服务列表，然后进行路由配置。
3. 路由配置存储在redis中，服务启动时，会从redis中获取路由配置，然后进行路由配置。
