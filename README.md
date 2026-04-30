# 酥皮蛋 AI 代码生成平台

基于大语言模型（DeepSeek）的 AI 智能代码生成平台。用户输入自然语言需求描述，系统自动生成完整的前端代码，支持 HTML 单页、多文件项目和 Vue 工程三种模式，并支持后续通过对话持续修改和完善代码。

## 技术栈

### 后端
- **Java 21** + **Spring Boot 3.5.4**
- **LangChain4j 1.1.0** — AI/LLM 集成框架（对接 DeepSeek 模型）
- **MyBatis-Flex** — ORM 框架
- **MySQL** — 关系型数据库
- **Redis（Redisson）** — 聊天记忆缓存 + 分布式限流
- **Reactor（Flux）** — 响应式流式响应（SSE）
- **Knife4j** — API 文档生成

### 前端
- **Vue 3.5** + **TypeScript 5.8**
- **Vite 7** — 构建工具
- **Ant Design Vue 4** — UI 组件库
- **Pinia** — 状态管理
- **Vue Router 4** — 路由管理
- **marked** + **highlight.js** — Markdown 渲染与代码高亮

## 核心功能

### 1. 三种代码生成模式
| 模式 | 说明 |
|------|------|
| **HTML 原生模式** | 根据需求描述生成单个 HTML 文件 |
| **原生多文件模式** | 生成多文件项目（HTML/CSS/JS） |
| **Vue 工程模式** | 生成完整 Vue 项目工程，AI 可进行文件读写操作 |

### 2. AI 智能路由
系统会自动分析用户输入的需求，通过轻量模型智能选择最合适的代码生成类型，无需用户手动切换。

### 3. AI 工具调用（Function Calling）
在 Vue 工程模式下，AI 拥有文件系统操作能力（创建文件、读取文件、修改文件、删除文件、浏览目录），可像开发者一样自主完成项目搭建。

### 4. 流式实时响应（SSE）
代码生成过程采用 Server-Sent Events 实时推送给前端，用户可实时看到 AI 的生成过程和工具调用状态。

### 5. 用户与会员系统
- 用户注册/登录
- VIP 会员（邀请码 + 分享码机制）
- 管理员后台（用户管理、应用管理）

### 6. 应用管理
- 创建/编辑/删除应用
- 设置应用的初始化 Prompt
- 应用部署与分享

## 架构概览

```
┌─────────────────────────────────────────────────────────────┐
│                      Frontend (Vue 3)                       │
│  Ant Design Vue + Pinia + Vue Router + SSE EventSource     │
└──────────────────────────┬──────────────────────────────────┘
                           │ HTTP / SSE
┌──────────────────────────▼──────────────────────────────────┐
│                    Spring Boot Backend                      │
│                                                             │
│  Controller (App/User/ChatHistory)                          │
│        │                                                    │
│  AiCodeGeneratorFacade  ←──  统一入口                       │
│        │                                                    │
│        ├── AiCodeGenTypeRoutingService  ←── 智能类型路由     │
│        │                                                    │
│        ▼                                                    │
│  AiCodenGeneratorService  ←── LangChain4j (DeepSeek)        │
│        │                                                    │
│        ├── Tools (FileWrite/Read/Modify/Delete/DirRead)     │
│        │                                                    │
│        ▼                                                    │
│  Stream → Parser → Saver → File System                      │
│                                                             │
│  Auth: @AuthCheck + AuthInterceptor                         │
│  Rate Limit: @RateLimit + Redisson                          │
│  Cache: Redis (Chat Memory + Cache Manager)                 │
│  Storage: COS (Cloud Object Storage)                        │
└──────────────────────────┬──────────────────────────────────┘
                           │
              ┌────────────┴────────────┐
              │        MySQL            │    Redis
              └─────────────────────────┘
```

### 代码生成流程

```
用户输入需求 → AI 智能路由选择类型 → AI 流式生成代码（SSE）
    ↓
实时收集代码块
    ↓
CodeParser 解析 → [HTML | 多文件 | Vue工程]
    ↓
CodeFileSaver 保存到文件系统
    ↓
用户可在前端实时查看并与 AI 持续对话修改代码
```

## 快速开始

### 环境要求
- JDK 21+
- MySQL 8.0+
- Redis 7.0+
- Node.js 22+
- Maven 3.9+（项目自带 Maven Wrapper）

### 1. 初始化数据库

```bash
mysql -u root -p < sql/creat_table.sql
```

### 2. 配置环境变量

```bash
export DASH_SCOPE_API_KEY="你的阿里云 DashScope API Key"
```

### 3. 配置本地数据库连接

编辑 `src/main/resources/application-local.yaml`，填写你的 MySQL 和 Redis 连接信息。

### 4. 启动后端

```bash
cd supidan-ai-code-mother-backend
./mvnw spring-boot:run
```

后端运行在 `http://localhost:8123`，Swagger 文档地址：`http://localhost:8123/swagger-ui.html`

### 5. 启动前端

```bash
cd supidan-ai-code-mother-frontend
npm install
npm run dev
```

前端开发服务器运行在 `http://localhost:5173`

## 项目结构

```
supidan-ai-code-mother-backend/          # 项目根目录（Monorepo）
├── sql/                                 # 数据库初始化脚本
├── supidan-ai-code-mother-backend/      # 后端 Spring Boot 项目
│   └── src/main/java/.../
│       ├── ai/                          # AI 服务层（LangChain4j）
│       │   ├── message/                 # SSE 消息类型定义
│       │   ├── model/                   # AI 返回模型
│       │   └── tools/                   # AI 工具（文件操作）
│       ├── core/                        # 代码处理核心
│       │   ├── parser/                  # 代码解析器
│       │   ├── saver/                   # 代码保存器
│       │   ├── handler/                 # 流处理器
│       │   └── builder/                 # 工程构建器
│       ├── config/                      # Spring 配置
│       ├── controller/                  # REST 控制器
│       ├── service/                     # 业务服务层
│       ├── mapper/                      # MyBatis-Flex 数据访问层
│       ├── annotation/                  # 自定义注解（@AuthCheck）
│       ├── aop/                         # AOP 拦截器（AuthInterceptor）
│       ├── ratelimiter/                 # 限流模块（@RateLimit + Redisson）
│       ├── common/                      # 通用响应封装
│       ├── exception/                   # 异常处理
│       ├── manager/                     # 基础设施管理器（COS）
│       └── enums/                       # 枚举定义
├── supidan-ai-code-mother-frontend/     # 前端 Vue 3 项目
│   └── src/
│       ├── api/                         # 自动生成的 API 客户端
│       ├── components/                  # 通用组件
│       ├── pages/                       # 页面组件
│       ├── layouts/                     # 布局组件
│       ├── router/                      # 路由配置
│       ├── stores/                      # Pinia 状态管理
│       ├── request.ts                   # Axios 配置（拦截器）
│       └── access.ts                    # 路由权限控制
└── CLAUDE.md                            # Claude Code 指引文档
```

## API 文档

启动后端后访问：`http://localhost:8123/swagger-ui.html`

### 主要接口模块
- **用户管理** (`/user/*`) — 注册、登录、个人中心、管理后台
- **应用管理** (`/app/*`) — 增删改查、部署、代码生成聊天
- **对话历史** (`/chatHistory/*`) — 聊天记录查询

### 统一响应格式

```json
{
  "code": 20000,
  "message": "ok",
  "data": {}
}
```

状态码：`20000` 成功、`40000` 参数错误、`40100` 未登录、`40101` 无权限、`50000` 系统异常、`50002` 请求过于频繁。

## 开发指南

- 查看 `CLAUDE.md` 了解 AI 协作开发的详细指引
- 后端使用 MyBatis-Flex 代码生成器：编辑 `generater/MyBatisCodeGenerator.java` 中的 `TABLE_NAMES`，运行 main 方法即可生成 Mapper/Entity/Service 代码
- 前端 API 客户端通过 `npm run generate` 从 OpenAPI 规范自动生成
- 生成的文件保存在 `generated_code/` 目录下，以 `{appId}_{timestamp}` 格式命名
