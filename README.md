# 智链大模型中转与管理平台

面向多模型接入、计量计费、鉴权与运营管理的统一 API 中转平台。提供 OpenAI 兼容接口，统一代理多家模型厂商，对外提供标准调用入口。

## 功能特性

### 核心能力

- **OpenAI 兼容网关**：统一代理 DeepSeek、通义千问等多个模型厂商接口，对外暴露标准 `/v1/chat/completions` 端点
- **双通道鉴权**：JWT (用户登录) + API Key (程序调用) 双通道鉴权体系，覆盖 Web 控制台和 API 调用两种场景
- **计量计费**：按模型 Token 粒度实时扣费，支持余额账本、消费流水、费用统计
- **多租户管理**：用户 Portal 与管理员后台双端控制台

### 管理后台

- 供应商渠道配置（base URL、API Key、模型列表）
- 模型定价管理（input/output 每百万 Token 单价）
- API Key 管理与额度控制
- 全量调用日志与用户用量看板

### 用户 Portal

- API Key 自助创建与管理
- 余额查询与充值记录
- 调用日志实时查看
- 各模型用量统计图表

## 技术架构

```
                    ┌─────────────────────────────┐
                    │     OpenAI 兼容 API 网关      │
                    │   POST /v1/chat/completions   │
                    └─────────────┬───────────────┘
                                  │
                    ┌─────────────▼───────────────┐
                    │       鉴权中间件              │
                    │   JWT (Web) / API Key (API)  │
                    └─────────────┬───────────────┘
                                  │
              ┌───────────────────┼───────────────────┐
              │                   │                   │
    ┌─────────▼────────┐ ┌───────▼───────┐ ┌─────────▼────────┐
    │  DeepSeek Channel │ │ Qwen Channel  │ │  Custom Channel  │
    └──────────────────┘ └───────────────┘ └──────────────────┘
                                  │
                    ┌─────────────▼───────────────┐
                    │      计量计费 + 日志          │
                    │   MySQL + Redis              │
                    └─────────────────────────────┘
```

## 技术栈

| 层级 | 技术选型 |
|------|----------|
| 后端框架 | Spring Boot 3.3 + Gradle |
| ORM | MyBatis-Plus |
| 数据库 | MySQL 8.0 |
| 缓存 | Redis |
| 鉴权 | JWT + API Key 双通道 |
| 前端 | Vue 3 + Vite + TypeScript |
| 容器化 | Docker + Docker Compose |

## 项目结构

```
llm-relay-platform/
├── llm-relay-server/          # Spring Boot 后端
│   └── src/main/java/com/zhaohb/llmrelayserver/
│       ├── controller/         # REST API 层
│       │   ├── RelayController  # OpenAI 兼容转发接口
│       │   ├── AuthController   # 登录/注册
│       │   ├── ApiKeyController # API Key 管理
│       │   ├── AccountController     # 账户/余额
│       │   ├── RequestLogController  # 调用日志
│       │   ├── ProviderChannelController  # 渠道管理
│       │   ├── ModelPricingController     # 定价管理
│       │   └── MetricsController    # 用量统计
│       ├── service/            # 业务逻辑层
│       ├── security/           # JWT + API Key 鉴权
│       ├── model/              # DTO/Entity/VO
│       └── config/             # Spring 配置
├── llm-relay-web/              # Vue 3 前端
│   └── src/
│       ├── views/              # 页面（登录/管理/用户Portal）
│       ├── components/         # 公共组件
│       ├── api/                # 后端 API 封装
│       └── router/             # 路由配置
└── docker-compose.yml
```

## 快速开始

### 环境要求

- JDK 17+
- MySQL 8.0
- Redis 7
- Node.js 18+

### 1. 数据库初始化

```sql
CREATE DATABASE llm_relay CHARACTER SET utf8mb4;
-- 启动后自动执行 schema.sql 建表
```

### 2. 启动后端

```bash
cd llm-relay-server
./gradlew bootRun
# 服务启动在 http://localhost:8080
```

### 3. 启动前端

```bash
cd llm-relay-web
npm install
npm run dev
# 前端启动在 http://localhost:5173
```

### 4. Docker 一键部署

```bash
docker-compose up -d
```

## API 示例

```bash
# 使用 API Key 调用
curl -X POST http://localhost:8080/api/relay/chat/completions \
  -H "Authorization: Bearer sk-your-api-key" \
  -H "Content-Type: application/json" \
  -d '{
    "model": "deepseek-chat",
    "messages": [{"role": "user", "content": "Hello"}]
  }'
```

## License

MIT
