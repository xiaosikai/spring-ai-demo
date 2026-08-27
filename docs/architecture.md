# 项目架构

> vibecoding 基准文档 · 项目说明。本文描述项目背景、架构分层、模块关系与数据流，是理解本项目的第一入口。

## 1. 项目背景与目标

本项目是一个基于 **Java 17、Spring Boot 4.1.1、Spring AI 2.0** 的学习型示例服务，目标是把 Spring AI 的常用能力拆成可独立运行、可独立测试的 REST 示例，便于系统学习和对照源码。

项目通过 OpenAI 兼容协议默认接入 SiliconFlow，也可切换到其他兼容服务商。外部示例包括普通对话、流式输出、多轮记忆、结构化输出、Tool Calling、Embedding、RAG、图像、语音、转写、内容审查与可观测性。

## 2. 架构分层

```text
HTTP 客户端 / 前端实验台
        │
        ▼
controller/   REST 端点：参数绑定、校验、协议转换，不承载业务逻辑
        │
        ▼
service/      业务编排：组织 Prompt、调用 Spring AI 抽象、组装响应
        │
        ├──► tools/        本地 @Tool 方法（日期、复利计算）
        ├──► config/       ChatClient、ChatMemory、Micrometer 装配
        └──► OpenAI 兼容 API（SiliconFlow 等）
```

分层原则：

- **Controller 薄**：只做 HTTP 协议与业务对象的转换。
- **Service 专注**：承载提示词组织、模型调用与结果组装。
- **配置集中**：模型 Bean、记忆与指标统一在 `config/` 装配，业务代码依赖抽象。
- **教学边界清晰**：内存记忆与内存 RAG 刻意保持简单，生产化路径见下文。

## 3. 模块与文件职责

| 模块 | 核心文件 | 职责 |
|---|---|---|
| 启动与提示 | `SpringAiDemoApplication` | 应用入口、启动后端点提示 |
| 基础聊天 | `ChatController`、`ChatService` | 简单对话、模板、角色、代码解释、翻译、摘要 |
| 流式输出 | `StreamingChatController`、`StreamingChatService` | SSE 事件拆分与推送 |
| 高级 AI | `AdvancedAiController`、`AdvancedAiService` | 记忆、结构化输出、Embedding、RAG、多媒体、审查 |
| 本地工具 | `tools/LearningTools` | 供 Tool Calling 调用的确定性方法 |
| 配置装配 | `config/OpenAiConfig`、`config/ObservabilityConfig` | ChatClient、ChatMemory、指标 |
| 可观测性 | `ObservabilityController`、`ObservabilityService` | 自定义统计与 Prometheus 指标 |
| Web 演示 | `static/index.html` | 基础聊天与九大功能实验台 |
| 测试 | `src/test/java/...` | 本地化测试，不消耗真实 API |

## 4. 关键数据流

### 4.1 基础对话

1. `ChatController` 接收 JSON 请求。
2. `ChatService` 构造 `SystemMessage`、`UserMessage` 或 `PromptTemplate`。
3. 通过 `ChatClient` 调用 OpenAI 兼容接口。
4. 返回文本内容给客户端。

### 4.2 流式对话

1. 客户端发起 `GET /api/chat/stream/simple` 或 POST JSON 请求。
2. `StreamingChatService` 调用模型流式接口。
3. 服务端将响应拆分为 `reasoning`、`answer`、`error`、`done` SSE 事件。
4. 前端按事件类型逐步渲染思考过程与答案。

### 4.3 高级能力

1. `AdvancedAiController` 绑定 JSON 或 multipart 请求。
2. `AdvancedAiService` 按能力选择对应 Spring AI 抽象（`EmbeddingModel`、`ImageModel`、`TextToSpeechModel`、`TranscriptionModel`、`ModerationModel` 等）。
3. 需要记忆时通过 `MessageChatMemoryAdvisor` 注入最近 20 条历史。
4. 需要检索时将文档与问题分别向量化，按余弦相似度取 Top-K 拼入提示词。
5. 每次调用记录请求、错误与耗时指标，暴露给 Actuator / Prometheus。

## 5. 依赖关系

- `spring-boot-starter-web`：REST API 与 SSE。
- `spring-ai-starter-model-openai`：OpenAI 兼容协议接入。
- `spring-ai-tika-document-reader`：PDF / Office / HTML 等文档解析。
- `spring-boot-starter-actuator` + `micrometer-registry-prometheus`：健康检查与指标。
- `spring-boot-starter-test`：JUnit / Mockito 本地化测试。
- Lombok 仅用于减少样板代码，不引入业务逻辑。

依赖调整原则：优先使用 Spring AI 官方抽象，避免直接绑定某一服务商 SDK；新增依赖必须说明用途与替代方案。

## 6. 教学边界与生产化方向

| 当前实现 | 教学取舍 | 生产化方向 |
|---|---|---|
| 会话记忆存于进程内 | 便于理解 Advisor 机制 | JDBC / Redis 等 `ChatMemoryRepository` |
| RAG 向量存于内存 | 便于看清检索全流程 | PGVector / Redis / Milvus / Chroma 等 VectorStore |
| 接口默认无认证 | 降低学习门槛 | 认证、授权、限流、请求体限制 |
| 文件直接解析 | 演示 Tika 能力 | 大小、MIME、页数与病毒扫描校验 |
| 指标本地暴露 | 演示可观测性 | 接入告警、追踪与看板 |

## 7. 推荐阅读顺序

1. `config/OpenAiConfig`：理解 `ChatClient` 与 `ChatMemory` 装配。
2. `service/ChatService`：理解 Prompt、SystemMessage 与业务封装。
3. `service/StreamingChatService`：理解 SSE 与流式事件。
4. `tools/LearningTools`：理解本地工具暴露方式。
5. `service/AdvancedAiService`：对照 `docs/features.md` 逐段理解各模型抽象。
6. `controller/AdvancedAiController`：理解 REST 与多媒体响应边界。
7. `src/test`：学习如何用本地服务和 Mock 测试 AI 应用。
