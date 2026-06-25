# 编码环境搭建指南

## 环境概览

根据 2024-06-24 检测，当前环境状态如下：

| 工具 | 版本 | 状态 |
|------|------|------|
| Node.js | v22.22.1 | ✅ 已安装 |
| npm | 10.9.4 | ✅ 已安装 |
| Java JDK | 21.0.11 (OpenJDK) | ✅ 已安装 |
| Maven | 3.8.7 | ✅ 已安装 |
| MySQL | 8.0.46 | ✅ 已安装 |
| Redis | 7.0.15 | ✅ 已安装 |
| RabbitMQ | 3.12.1 | ✅ 已安装 |
| Docker | — | ❌ 未安装 |
| Git | ✅ | ✅ 已安装 |

---

## 1. 项目依赖矩阵

```
┌─────────────────┬────────────────────┬──────────────────────────┐
│    组件         │  所需环境           │  配置文件                │
├─────────────────┼────────────────────┼──────────────────────────┤
│  前端 (client)  │ Node.js 18+        │  client/package.json     │
│                 │ npm 9+             │  client/.env             │
├─────────────────┼────────────────────┼──────────────────────────┤
│  后端 (server)  │ Java 21 JDK        │  server/pom.xml          │
│                 │ Maven 3.8+         │  server/application.yml  │
│                 │ MySQL 8.0+         │  server/sql/init.sql     │
│                 │ Redis 6+           │  RedisConfig.java        │
│                 │ RabbitMQ 3+        │  RabbitConfig.java       │
├─────────────────┼────────────────────┼──────────────────────────┤
│  可选           │ Docker 24+         │  用于容器化部署          │
│                 │ Docker Compose     │  一键启动所有服务        │
└─────────────────┴────────────────────┴──────────────────────────┘
```

---

## 2. 安装步骤（Ubuntu/Debian）

### 2.1 Java 21 JDK

```bash
# 安装 OpenJDK 21
sudo apt update
sudo apt install -y openjdk-21-jdk

# 验证安装
java -version
javac -version

# 配置 JAVA_HOME（加到 ~/.bashrc）
echo 'export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64' >> ~/.bashrc
echo 'export PATH=$JAVA_HOME/bin:$PATH' >> ~/.bashrc
source ~/.bashrc
```

### 2.2 Maven

```bash
sudo apt install -y maven

# 验证安装
mvn -version
```

### 2.3 MySQL 8.0

```bash
# 安装 MySQL
sudo apt install -y mysql-server

# 启动服务
sudo systemctl start mysql
sudo systemctl enable mysql

# 安全配置（设置 root 密码等）
sudo mysql_secure_installation

# 初始化数据库（使用项目提供的 SQL）
mysql -u root -p < server/sql/init.sql

# 验证
mysql --version
```

### 2.4 Redis

```bash
# 安装 Redis
sudo apt install -y redis-server

# 启动服务
sudo systemctl start redis-server
sudo systemctl enable redis-server

# 验证
redis-cli ping  # 应该返回 PONG
```

### 2.5 RabbitMQ

```bash
# 安装 RabbitMQ
sudo apt install -y rabbitmq-server

# 启动服务
sudo systemctl start rabbitmq-server
sudo systemctl enable rabbitmq-server

# 启用管理插件（可选，访问 http://localhost:15672）
sudo rabbitmq-plugins enable rabbitmq_management

# 验证
sudo rabbitmqctl status
```

### 2.6 Docker（可选 - 用于一键部署）

```bash
# 安装 Docker（推荐使用官方脚本）
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh

# 将当前用户加入 docker 组
sudo usermod -aG docker $USER

# 验证
docker --version
docker compose version
```

---

## 3. 快速启动项目

### 3.1 启动后端

```bash
# 1. 确保 MySQL、Redis、RabbitMQ 已启动

# 2. 初始化数据库
mysql -u root -p < server/sql/init.sql

# 3. 修改配置文件
#    server/src/main/resources/application.yml
#    修改 spring.datasource.password 为你的 MySQL 密码

# 4. 编译 & 运行
cd server
mvn clean install -DskipTests
mvn spring-boot:run

# 后端启动在 http://localhost:8080
# API 文档: http://localhost:8080/doc.html
```

### 3.2 启动前端

```bash
# 1. 安装依赖
cd client
npm install

# 2. 确保 .env 中 API 地址正确
#    VITE_API_BASE=http://localhost:8080/api

# 3. 启动开发服务器
npm run dev

# 前端启动在 http://localhost:5173
```

### 3.3 使用 Docker Compose（一键启动）

```bash
# 在项目根目录运行
docker compose up -d
```

---

## 4. 项目配置文件检查清单

### 后端配置 (`application.yml`)
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/personal_homepage?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
    username: root
    password: 你的MySQL密码    # ← 修改这里

  data:
    redis:
      host: localhost
      port: 6379

  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest

jwt:
  secret: YourJwtSecretKeyMustBeAtLeast256BitsLongForHS256Algorithm!
  expiration: 86400000
```

### 前端配置 (`.env`)
```
VITE_API_BASE=http://localhost:8080/api
```

---

## 5. 常见问题排查

| 问题 | 可能原因 | 解决方案 |
|------|---------|---------|
| 前端页面空白 | API 地址错误 | 检查 `.env` 中 `VITE_API_BASE` |
| 后端启动失败 8080 端口占用 | 端口冲突 | `lsof -i :8080` 查占用进程，`kill` 或改端口 |
| MySQL 连接失败 | 密码错误或服务未启动 | `sudo systemctl status mysql` 检查服务状态 |
| Redis 连接失败 | Redis 服务未启动 | `sudo systemctl start redis-server` |
| RabbitMQ 连接失败 | RabbitMQ 未启动 | `sudo systemctl start rabbitmq-server` |
| JWT 错误 | Secret 长度不足 | HS256 需要至少 256 bits（32 字节）的密钥 |
| Maven 依赖下载慢 | 镜像源问题 | 配置阿里云镜像到 `~/.m2/settings.xml` |

---

## 6. 推荐开发工具

| 工具 | 用途 |
|------|------|
| **VS Code** | 代码编辑器（已安装） |
| - Vue - Official | Vue 3 开发插件 |
| - Thunder Client | REST API 测试 |
| - ESLint | 代码规范检查 |
| **IntelliJ IDEA** | Java 开发（可选） |
| **DBeaver** | 数据库管理工具（可选） |
| **Postman** | API 调试工具（可选） |