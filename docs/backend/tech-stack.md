# 后端技术栈

## 核心框架

- **Spring Boot 3.3.0** - 应用框架
- **Java 21** - 运行环境

## 数据访问

- **MyBatis-Plus 3.5.7** - ORM 框架，简化 CRUD
- **MySQL 8.0** - 关系型数据库
- **Redis** - 缓存（博客列表/详情，TTL 30分钟）

## 安全与认证

- **Spring Security** - 权限框架
- **JWT (jjwt 0.12.5)** - 无状态 Token 认证
- **BCrypt** - 密码加密

## 消息队列

- **RabbitMQ** - 异步处理留言通知

## API 文档

- **Knife4j 4.5.0** - Swagger/OpenAPI 3.0 接口文档

## 项目结构

```
server/
├── src/main/java/com/personal/
│   ├── common/          # 通用工具（Result, JwtUtil, GlobalExceptionHandler, MyMetaObjectHandler）
│   ├── config/          # 配置类（CORS, MyBatis-Plus, Redis, RabbitMQ, Security, Swagger）
│   ├── controller/      # 控制器层
│   ├── dto/             # 数据传输对象（含校验注解）
│   ├── entity/          # 数据库实体
│   ├── mapper/          # MyBatis-Plus Mapper 接口
│   ├── mq/              # 消息队列（producer + consumer）
│   └── service/         # 业务逻辑层（接口 + 实现）
└── src/main/resources/
    ├── application.yml       # 主配置文件
    ├── application-dev.yml   # 开发环境配置
    └── application-prod.yml  # 生产环境配置