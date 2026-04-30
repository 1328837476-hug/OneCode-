# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a monorepo containing:
- **Backend**: Java Spring Boot AI code generation platform (`supidan-ai-code-mother-backend`)
- **Frontend**: Vue 3 + TypeScript SPA (`supidan-ai-code-mother-frontend`)

## Backend (Java Spring Boot)

### Tech Stack
- Spring Boot 3.5.4, Java 21
- MyBatis-Flex for ORM
- LangChain4j 1.1.0 for AI/LLM integration (DeepSeek via Alibaba DashScope)
- Redis (Redisson client) for chat memory caching and rate limiting
- MySQL database
- Knife4j for API documentation (available at `/swagger-ui.html`)

### Environment Variables
- `DASH_SCOPE_API_KEY` - Alibaba DashScope API key for DeepSeek model

### Common Commands
```bash
# Navigate to backend
cd supidan-ai-code-mother-backend

# Build
./mvnw clean package

# Run
./mvnw spring-boot:run

# Run tests
./mvnw test

# Run single test
./mvnw test -Dtest=AiCodeGeneratorServiceTest

# Generate MyBatis-Flex code from database
# Edit TABLE_NAMES in src/main/java/com/supidan/supidanaicodemother/generater/MyBatisCodeGenerator.java
# Then run the main method
```

### Key Architecture Patterns

**AI Code Generation Flow:**
```
User Request → AppController → AiCodeGeneratorFacade
                                    ↓
                    AiCodeGenTypeRoutingService (intelligent type selection)
                                    ↓
                    AiCodenGeneratorService (LangChain4j, reactive Flux streaming)
                                    ↓
                    CodeparserExecutor → [HtmlCodeParser | MultiFileCodeParser]
                                    ↓
                    CodeFileSaverExecutor → [HtmlCodeFileSaverTemplate | MultiFileCodeFileSaverTemplate]
                                    ↓
                    VueProjectBuilder (for VUE_PROJECT type)
                                    ↓
                                  File System
```

**Streaming Response (SSE):** The AI generates code reactively via `Flux<String>`. Messages are typed JSON envelopes defined in `ai/message/`: `AiResponseMessage` (partial text), `ToolRequestMessage` (tool call initiated), `ToolExecutedMessage` (tool result). The `core/handler/` package processes these streams — `SimpleTextStreamHandler` for plain text, `JsonMessageStreamHandler` for structured JSON.

**AI Tools (Function Calling):** LangChain4j tools in `ai/tools/` give the LLM filesystem access during code generation: `FileWriteTool`, `FileReadTool`, `FileModifyTool`, `FileDeleteTool`, `FileDirReadTool`. Managed by `ToolManager` and registered per service instance.

**Intelligent Routing:** `AiCodeGenTypeRoutingService` uses an LLM with structured output to automatically select the best `CodeGenTypeEnum` based on the user's natural-language prompt (via `prompt/Codegen-routing-system-prompt.txt`).

**Auth System:**
- `@AuthCheck` annotation for role-based access control
- `AuthInterceptor` AOP aspect handles authorization (`aop/AuthInterceptor.java`)
- `UserConstant.ADMIN_ROLE` = "admin"

**Rate Limiting:**
- `@RateLimit` annotation in `ratelimiter/`
- Redisson-based distributed rate limiting (`ratelimiter/config/RedissonConfig.java`)

**Common Response Pattern:**
- `BaseResponse<T>` wrapper with code + message + data
- `ResultUtils` static helpers for constructing responses
- `ErrorCode` enum defines standard status codes (SUCCESS=20000, PARAMS_ERROR=40000, NOT_LOGIN_ERROR=40100, etc.)
- `GlobalExceptionHandler` catches `BusinessException` and returns structured error responses

**Key Infrastructure:**
- **Redis**: Chat memory store (`RedisChatMemoryStoreConfig`), cache manager (`RedisCacheManagerConfig`), rate limiting (`RedissonConfig`)
- **COS (Cloud Object Storage)**: `CosManager` for file storage, configured via `CosClientConfig`
- **Multiple AI models**: `StreamingChatModelConfig` (DeepSeek for code gen), `ReasoningStreamingChatModelConfig` (DeepSeek-R1 for reasoning), `RoutingAiModelConfig` (lightweight model for type routing)

### Code Generation Types
- `HTML`: Single HTML file generation
- `MULTI_FILE`: Multiple file project generation
- `VUE_PROJECT`: Full Vue project scaffolding with AI tool-assisted file operations

### Database Tables
- `user`: id, userAccount, userPassword, userName, userRole, vipExpireTime, shareCode, inviteUser
- `app`: id, appName, initPrompt, codeGenType, deployKey, deployedTime, priority, userId

### Important Files
- `src/main/resources/prompt/Coden-html-system-prompt.txt` - HTML generation prompt
- `src/main/resources/prompt/Coden-multi-file-system-prompt.txt` - Multi-file generation prompt
- `src/main/resources/prompt/Coden-vue-project-system-prompt.txt` - Vue project generation prompt
- `src/main/resources/prompt/Codegen-routing-system-prompt.txt` - Code gen type routing prompt
- `src/main/resources/application.yaml` - Main configuration (port 8123)
- `src/main/resources/application-local.yaml` - Local MySQL config

### Key Source Packages
| Package | Purpose |
|---------|---------|
| `ai/` | LangChain4j AI services, facade, routing, tools, message types |
| `core/parser/` | Code output parsers (HTML, multi-file) |
| `core/saver/` | Code file save strategies |
| `core/handler/` | SSE stream handlers (simple text, JSON) |
| `core/builder/` | Vue project scaffolding builder |
| `config/` | Spring configs for AI models, Redis, COS, CORS |
| `annotation/` | `@AuthCheck` |
| `aop/` | `AuthInterceptor` |
| `ratelimiter/` | `@RateLimit` annotation, Redisson config, rate limit aspect |
| `common/` | `BaseResponse`, `ResultUtils`, `PageRequest` |
| `exception/` | `BusinessException`, `ErrorCode`, `GlobalExceptionHandler` |
| `generater/` | MyBatis-Flex code generator (dev tool) |
| `genresult/` | Output directory for MyBatis code generator |
| `manager/` | `CosManager` for cloud storage |
| `crontab/` | `ScreenshotConfig` scheduled tasks |

## Frontend (Vue 3)

### Tech Stack
- Vue 3.5 + TypeScript 5.8
- Vite 7
- Ant Design Vue 4
- Pinia (state management)
- Vue Router 4
- `marked` for Markdown rendering, `highlight.js` for code highlighting

### Environment Configuration
- `.env.development` - Dev API base URL (default: `http://localhost:8123`)
- `.env.production` - Production API base URL

### Common Commands
```bash
# Navigate to frontend
cd supidan-ai-code-mother-frontend

# Install dependencies
npm install

# Development server
npm run dev

# Type check
npm run type-check

# Build for production
npm run build

# Build only (skip type check)
npm run build-only

# Preview production build
npm run preview

# Lint (auto-fix)
npm run lint

# Format (Prettier)
npm run format

# Generate API client from OpenAPI spec
npm run generate
```

### Frontend API Integration
- Frontend API base URL is configured via `VITE_API_BASE_URL` env variable
- Backend does NOT use `/api` prefix (requests go directly to endpoints like `/user/login`)
- Axios instance configured in `src/request.ts` with credentials and interceptors
- API clients in `src/api/` are auto-generated via `openapi2ts` (`npm run generate`)

### Key Routes
| Path | Component | Description |
|------|-----------|-------------|
| `/` | HomePage | Homepage with app creation |
| `/user/login` | UserLoginPage | Login |
| `/user/register` | UserRegisterPage | Registration |
| `/admin/UserManage` | UserManagePage | Admin user management |
| `/admin/AppManage` | AppManagePage | Admin app management |
| `/app/chat/:appId` | AppChatPage | AI code generation chat |
| `/app/edit/:appId` | AppEditPage | Edit application |

## Database Setup
Run `sql/creat_table.sql` to initialize the MySQL database `supidan_ai_code_mother`.

## API Documentation
Backend runs on port 8123. Access Knife4j docs at: `http://localhost:8123/swagger-ui.html`
