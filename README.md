# 古诗词英文学习库生成工具 V3

一个 AI 驱动的内部内容生产工具，服务于古诗词网站的编辑人员。

## 技术栈

- **前端**: Vue 3 + TypeScript + Element Plus
- **后端**: Spring Boot 3 + Java 17
- **数据库**: MySQL 8.0
- **LLM**: OpenAI GPT-4 / Azure OpenAI

## 功能特性

- 📝 单首诗歌编辑 - 完整的内容编辑界面
- 🤖 AI 自动生成 - 拼音、翻译、文化贴士、生词
- ✅ LLM 自动审核 - 多维度评分和建议
- 📦 批量生成 - 快速生成大量诗歌
- 📚 书籍目录获取 - 智能获取书籍标题列表
- 👥 诗人与标签管理
- ⚙️ 系统设置与日志

## 快速开始

### 1. 数据库准备

```bash
# 创建数据库
mysql -u root -p < backend/docs/database.sql
```

### 2. 后端启动

```bash
cd backend

# 方式1: Maven 运行
mvn spring-boot:run

# 方式2: 打包后运行
mvn package
java -jar target/chinese-poetry-english-tool-1.0.0.jar
```

后端地址: http://localhost:8080

### 3. 前端启动

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端地址: http://localhost:3000

### 4. 配置 LLM (可选)

设置环境变量:
```bash
# Linux/Mac
export OPENAI_API_KEY=your-api-key

# Windows
set OPENAI_API_KEY=your-api-key
```

或在 `application.yml` 中配置:
```yaml
llm:
  api-key: ${OPENAI_API_KEY:}
```

### 5. 登录

- 用户名: admin
- 密码: admin123

## 项目结构

```
chinese-poetry-english-tool/
├── backend/                 # Spring Boot 后端
│   ├── src/main/java/com/poetry/
│   │   ├── controller/     # API 控制器
│   │   ├── service/        # 业务逻辑
│   │   ├── mapper/         # 数据访问
│   │   ├── model/          # 实体类
│   │   ├── dto/            # 数据传输对象
│   │   ├── config/         # 配置类
│   │   └── exception/      # 异常处理
│   ├── src/main/resources/
│   │   └── application.yml # 配置文件
│   └── docs/
│       └── database.sql    # 数据库脚本
│
└── frontend/               # Vue3 前端
    ├── src/
    │   ├── views/          # 页面组件
    │   ├── components/     # 公共组件
    │   ├── api/            # API 接口
    │   ├── stores/         # 状态管理
    │   └── router/         # 路由配置
    └── vite.config.ts
```

## API 文档

### 诗歌

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/poems | 获取诗歌列表 |
| GET | /api/poems/{id} | 获取诗歌详情 |
| POST | /api/poems | 创建诗歌 |
| PUT | /api/poems/{id} | 更新诗歌 |
| DELETE | /api/poems/{id} | 删除诗歌 |
| POST | /api/poems/{id}/review | 提交审核 |
| POST | /api/poems/{id}/publish | 发布诗歌 |

### 批量任务

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/batch/generate | 批量生成 |
| POST | /api/batch/review | 批量审核 |
| GET | /api/batch/task/{id} | 获取任务进度 |

### 书籍目录

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/books/titles | 生成书籍目录 |
| GET | /api/books/titles/task/{id} | 获取生成进度 |

## 开发说明

### 前端开发

```bash
# 启动开发服务器
npm run dev

# 构建生产版本
npm run build
```

### 后端开发

```bash
# 运行测试
mvn test

# 打包
mvn package
```

## 界面预览

- **仪表盘**: 概览卡片、快捷操作、最近更新
- **诗歌编辑**: 左侧编辑、右侧预览、AI 辅助
- **批量生成**: 步骤引导、进度展示
- **LLM 审核**: 评分展示、详细建议

## License

MIT
