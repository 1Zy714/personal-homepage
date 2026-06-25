# API 接口文档

## 基础信息

- **Base URL**: `http://localhost:8080/api`
- **响应格式**:

```json
{
  "code": 200,
  "message": "success",
  "data": { ... }
}
```

- **认证方式**: Bearer Token (JWT)，在请求头中添加 `Authorization: Bearer <token>`

## 接口列表

### 认证

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | `/auth/login` | 用户登录 | 否 |

### 博客

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | `/blog` | 获取博客列表（分页） | 否 |
| GET | `/blog/{id}` | 获取博客详情 | 否 |
| POST | `/blog` | 创建博客 | 是 |
| PUT | `/blog/{id}` | 更新博客 | 是 |
| DELETE | `/blog/{id}` | 删除博客 | 是 |

**博客列表参数**:
- `page` (int, default=1): 页码
- `size` (int, default=10): 每页条数
- `category` (string, optional): 分类筛选

### 项目

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | `/projects` | 获取项目列表 | 否 |
| POST | `/projects` | 创建项目 | 是 |
| PUT | `/projects/{id}` | 更新项目 | 是 |
| DELETE | `/projects/{id}` | 删除项目 | 是 |

### 留言

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | `/contact` | 提交留言 | 否 |
| GET | `/contact` | 获取留言列表（分页） | 是 |

### 个人资料

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | `/profile` | 获取个人资料 | 否 |
| PUT | `/profile` | 更新个人资料 | 是 |