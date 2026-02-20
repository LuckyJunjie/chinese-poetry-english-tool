# 古诗词英文学习库生成工具 V3 - 开发计划

## 项目概述
- **项目名称**: Chinese Poetry English Learning Tool V3
- **技术栈**: Vue3+TypeScript (前端) + Spring Boot+Java (后端) + MySQL
- **类型**: AI驱动的内部内容生产工具

## 开发阶段

### 阶段一：后端基础架构 (SubAgent: Backend)
1. 创建Spring Boot项目结构
2. 设计数据库模型
3. 实现基础API
4. LLM集成服务

### 阶段二：前端基础架构 (SubAgent: Frontend)
1. 创建Vue3+TS项目
2. 实现页面路由
3. 基础组件开发
4. 状态管理

### 阶段三：核心功能 (SubAgents: Backend + Frontend)
1. 诗歌编辑模块
2. LLM自动审核模块
3. 批量生成模块
4. 批量审核模块

### 阶段四：高级功能 (SubAgents: All)
1. 书籍目录生成Agent
2. 诗人与标签管理
3. 管理员设置
4. 仪表盘

### 阶段五：测试与集成 (SubAgent: QA)
1. 单元测试
2. 集成测试
3. E2E测试

## 目录结构

```
chinese-poetry-english-tool/
├── backend/                 # Spring Boot后端
│   ├── src/main/java/
│   │   └── com/poetry/
│   │       ├── controller/
│   │       ├── service/
│   │       ├── repository/
│   │       ├── model/
│   │       ├── dto/
│   │       └── config/
│   └── src/main/resources/
│       └── application.yml
├── frontend/                # Vue3前端
│   ├── src/
│   │   ├── views/
│   │   ├── components/
│   │   ├── stores/
│   │   ├── api/
│   │   └── router/
│   └── vite.config.ts
└── docs/                   # 文档
    ├── API.md
    └── DATABASE.md
```

## 状态
- 创建时间: 2026-02-20 22:27
- 状态: ✅ 已完成

## 完成情况

### ✅ 后端 (Spring Boot)
- [x] 项目结构 (pom.xml)
- [x] 实体模型 (Poem, Poet, Tag, BatchTask, TitleGenTask, User)
- [x] Mapper 接口
- [x] DTO 数据传输对象
- [x] Service 层 (PoemService, LlmService, BatchService, BookService)
- [x] Controller 层 (Poem, Batch, Book, Dashboard, Poet, Tag)
- [x] 配置文件 (application.yml)
- [x] 数据库脚本 (database.sql)

### ✅ 前端 (Vue3 + TypeScript)
- [x] 项目配置 (package.json, vite.config.ts, tsconfig.json)
- [x] 主应用 (App.vue, main.ts)
- [x] 路由 (router/index.ts)
- [x] 状态管理 (stores/app.ts)
- [x] API 接口 (api/index.ts, api/types.ts)
- [x] 页面组件
  - [x] Dashboard.vue - 仪表盘
  - [x] PoemList.vue - 诗歌列表
  - [x] PoemEdit.vue - 诗歌编辑
  - [x] BatchGenerate.vue - 批量生成
  - [x] BatchReview.vue - 批量审核
  - [x] BookTitles.vue - 书籍目录
  - [x] PoetManage.vue - 诗人管理
  - [x] TagManage.vue - 标签管理
  - [x] Settings.vue - 系统设置
- [x] 样式 (styles/main.scss)
