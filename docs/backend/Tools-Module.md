# 工具模块（Tools Module）

## 概述

工具模块提供了三个日常开发辅助工具，作为个人主页的一个独立页面访问。所有工具均在后端处理，前端负责上传和展示结果。

---

## 功能列表

| 工具 | 路径 | 说明 |
|------|------|------|
| ⏱ 时间戳转换 | `POST /api/tools/timestamp` | 时间戳与日期双向转换 |
| 📄 文档格式转换 | `POST /api/tools/convert` | Markdown 转 Word / PDF / PPT |
| 📊 Excel 数据提取 | `POST /api/tools/excel/extract` | 从 Excel 提取指定行列，按模板格式输出 |
| 📎 文件上传 | `POST /api/tools/upload` | 上传文件返回 fileId，供 AI 工具处理 |

---

## 一、时间戳转换

### 接口

```
POST /api/tools/timestamp
Content-Type: application/json
```

### 请求参数

```json
{
  "value": "1733049600000",
  "type": "timestamp_to_date"
}
```

| 参数 | 类型 | 说明 |
|------|------|------|
| `value` | string | 时间戳（毫秒）或日期字符串 |
| `type` | string | `timestamp_to_date` 或 `date_to_timestamp` |

### 响应

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "timestamp": 1733049600000,
    "date": "2024-12-01 18:40:00",
    "iso": "2024-12-01T18:40:00+08:00"
  }
}
```

### 支持的日期格式

- `yyyy-MM-dd HH:mm:ss`（如 `2024-12-01 18:40:00`）
- `yyyy-MM-dd`（如 `2024-12-01`，自动补 00:00:00）
- ISO 8601 格式

### 兼容性

秒级时间戳（10 位）自动转为毫秒级（13 位）。

---

## 二、文档格式转换

### 接口

```
POST /api/tools/convert
Content-Type: multipart/form-data
```

### 请求参数

| 参数 | 类型 | 说明 |
|------|------|------|
| `file` | File | Markdown 文件（.md） |
| `targetFormat` | string | `docx` / `pdf` / `pptx` |

### 响应

文件下载（`application/octet-stream`），文件名自动从源文件派生。

### 实现原理

```
Markdown 文件
    │
    ▼
commonmark (Parser)
    │
    ▼
AST (Abstract Syntax Tree)
    │
    ├──→ docx: Apache POI XWPFDocument
    │      (段落、标题、列表、代码块、分隔线)
    │
    ├──→ pdf: OpenPDF (iText 分支)
    │      (标题字号分级、段落)
    │
    └──→ pptx: Apache POI XMLSlideShow
           (文本框 + 文本内容)
```

### 技术依赖

| 库 | 版本 | 用途 |
|----|------|------|
| `org.commonmark:commonmark` | 0.22.0 | MD 解析为 AST |
| `org.apache.poi:poi-ooxml` | 5.3.0 | 生成 .docx 和 .pptx |
| `com.github.librepdf:openpdf` | 2.0.3 | 生成 .pdf |

---

## 三、Excel 数据提取

### 接口

```
POST /api/tools/excel/extract
Content-Type: multipart/form-data
```

### 请求参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|:----:|------|
| `file` | File | ✅ | Excel 文件（.xlsx / .xls） |
| `includeColumns` | string | ✅ | 要提取的列字母，逗号分隔：`A,B,C` |
| `sheetName` | string | ❌ | Sheet 名称，默认第一个 Sheet |
| `rowRange` | string | ❌ | 行范围，如 `2-100`（1-based，默认全部） |
| `formatTemplate` | string | ❌ | 输出模板，如 `{{A}},{{B}}`（默认原始值） |

### 响应

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "rows": 99,
    "columns": ["A", "B", "C"],
    "result": [
      "val1,val2,val3",
      "val4,val5,val6"
    ],
    "raw": [
      ["标题1", "标题2", "标题3"],
      ["val1", "val2", "val3"]
    ]
  }
}
```

### formatTemplate 说明

使用 `{{列字母}}` 占位符定义输出格式：

| 模板 | 输入行 | 输出 |
|------|--------|------|
| `{{A}},{{B}},{{C}}` | A="张三", B="25", C="北京" | `张三,25,北京` |
| `{{A}} - {{B}}: {{C}}` | 同上 | `张三 - 25: 北京` |
| `{{A}}\t{{B}}` | 同上 | `张三\t25` |

### 支持的数据类型

| Excel 类型 | 处理方式 |
|-----------|---------|
| 文本 | 原样输出 |
| 数字 | 整数去小数位，小数保留 |
| 日期 | 格式化为 `yyyy-MM-dd HH:mm:ss` |
| 布尔 | 输出 `true` / `false` |
| 公式 | 优先取计算结果 |

---

## 四、文件上传（AI 聊天集成）

### 接口

```
POST /api/tools/upload
Content-Type: multipart/form-data
```

### 请求参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|:----:|------|
| `file` | File | ✅ | 任意文件类型（AI 可处理 .md / .xlsx） |

### 响应

```json
{
  "code": 200,
  "data": {
    "fileId": "a33277dd-7a5",
    "originalName": "test.md",
    "size": 16
  }
}
```

### AI 聊天中直接使用

AI 聊天框支持文件上传，上传后 AI 自动识别文件类型并处理：

| 用户操作 | AI 行为 |
|---------|---------|
| 上传 `.md` 文件 + "转为 Word" | 调用 `processDocument` 工具，转为 docx |
| 上传 `.md` 文件 + "转为 PDF" | 调用 `processDocument` 工具，转为 pdf |
| 上传 `.xlsx` 文件 + "提取 A,B 列" | 调用 `extractExcelData` 工具，提取数据 |
| 上传 `.xlsx` 文件 + 自定义模板 | 调用 `extractExcelData` 工具，按模板格式化 |
| "将 1733049600000 转为日期" | 调用 `convertTimestamp` 工具，直接返回结果 |

无需跳转到 `/tools` 页面，AI 直接在聊天中完成处理。

### 临时文件说明

- 上传文件保存在系统临时目录，**30 分钟后自动清理**
- 文件 ID 只在清理前有效
- 每个对话中上传的文件可在后续消息中继续引用

---

## 后端架构

```
controller/ToolsController.java       ← REST API 入口
service/ToolsService.java             ← 业务接口
service/impl/ToolsServiceImpl.java    ← 业务实现
dto/tools/
├── TimestampRequest.java
├── TimestampResponse.java
├── ExcelExtractRequest.java
└── ExcelExtractResponse.java
```

所有接口均已在 `SecurityConfig` 中配置为 `permitAll()`，无需登录即可使用。

---

## 前端架构

```
views/Tools.vue                       ← 工具页面（三个 tab）
api/index.ts                          ← API 调用方法
router/index.ts                       ← /tools 路由
components/NavBar.vue                 ← "工具"导航项
```

### 页面布局

```
┌──────────────────────────────────────────────┐
│  工具                                        │
│  日常开发辅助工具                              │
├──────────────────────────────────────────────┤
│  [⏱ 时间戳转换] [📄 文档转换] [📊 Excel 提取]  │
├──────────────────────────────────────────────┤
│                                              │
│  选中 Tab 对应的表单和结果区域                   │
│                                              │
└──────────────────────────────────────────────┘
```
