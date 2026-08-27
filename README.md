# Spring AI 全功能学习项目

基于 **Java 17、Spring Boot 4.1.1、Spring AI 2.0** 的学习型示例服务。项目把 Spring AI 常用能力拆成可独立运行的 REST 示例，配套中文文档、Web 实验台和本地化测试。
![img.png](img.png)
![img_1.png](img_1.png)
## 功能总览

| 能力 | 端点 | 主要代码 |
|---|---|---|
| 普通对话 | `POST /api/chat/simple` | `ChatService` |
| Prompt 模板 | `POST /api/chat/template` | `ChatService` |
| 角色扮演 | `POST /api/chat/roleplay` | `ChatService` |
| 代码解释 / 翻译 / 摘要 | `POST /api/chat/code\|translate\|summarize` | `ChatService` |
| SSE 流式对话 | `GET /api/chat/stream/simple` | `StreamingChatService` |
| 多轮记忆 | `POST /api/ai/memory` | `AdvancedAiService` |
| 结构化输出 | `POST /api/ai/structured` | `AdvancedAiService` |
| Tool Calling | `POST /api/ai/tool` | `LearningTools` |
| Embedding | `POST /api/ai/embedding` | `AdvancedAiService` |
| RAG | `POST /api/ai/rag` | `AdvancedAiService` |
| 图片理解 | `POST /api/ai/vision` | `AdvancedAiService` |
| 文件解析与摘要 | `POST /api/ai/document` | `AdvancedAiService` |
| 图像生成 | `POST /api/ai/image` | `AdvancedAiService` |
| 文本转语音 | `POST /api/ai/speech` | `AdvancedAiService` |
| 语音转文字 | `POST /api/ai/transcription` | `AdvancedAiService` |
| 内容审查 | `POST /api/ai/moderation` | `AdvancedAiService` |
| 可观测性 | `GET /api/monitoring/stats`、`GET /actuator/**` | `ObservabilityService` |

启动后访问 `GET /api/ai/features` 可获取机器可读的功能目录。

## 快速开始

### 1. 准备环境

- Java 17+
- Maven 3.6+
- 任意 OpenAI 兼容服务商的 API Key（默认示例为 SiliconFlow）

```bash
export OPENAI_API_KEY=sk-your-key
```

不要把 Key 写入 `application.yml` 或提交到 Git。

### 2. 构建与启动

```bash
mvn clean package
mvn spring-boot:run
```

打包运行：

```bash
java -jar target/spring-ai-demo-1.0.0.jar
```

应用默认监听 `http://localhost:8080`：

- Web 演示与功能实验台：`http://localhost:8080`
- 机器可读功能目录：`http://localhost:8080/api/ai/features`
- 健康检查：`http://localhost:8080/actuator/health`

### 3. 立即测试

```bash
curl -X POST http://localhost:8080/api/chat/simple \
  -H 'Content-Type: application/json' \
  -d '{"message":"用一句话介绍 Spring AI"}'

curl -X POST http://localhost:8080/api/ai/structured \
  -H 'Content-Type: application/json' \
  -d '{"topic":"Spring AI","days":3}'

curl -X POST http://localhost:8080/api/ai/rag \
  -H 'Content-Type: application/json' \
  -d '{"documents":["Spring AI 提供 ChatClient 抽象。"],"question":"ChatClient 是什么？","topK":1}'
```

完整接口调用示例见 `docs/api-guide.md`。

### 4. Docker 部署

复制环境变量示例并填入真实 Key：

```bash
cp .env.example .env
```

首次使用或代码变更后，构建镜像并启动：

```bash
docker compose up --build -d
```

### 构建与启动分开执行

`--build` 每次都会触发镜像构建。Docker 有分层缓存：`pom.xml` 未变时不会重新下载依赖，只重新编译变更代码，通常几十秒内完成；`pom.xml` 变化后才会重新拉取依赖，耗时较长。

日常启动不建议带 `--build`。镜像已存在时，直接启动容器：

```bash
docker compose up -d
```

也可以显式拆成两步：

```bash
docker build -t spring-ai-demo:1.0.0 .   # 只构建镜像
docker compose up -d                     # 只启动容器，不重新构建
```

停止的容器再次启动：

```bash
docker compose start
```

查看日志与停止服务：

```bash
docker compose logs -f
docker compose down
```

镜像使用多阶段构建，运行阶段基于 JRE 17，以非 root 用户启动，并通过 `/actuator/health` 提供容器健康检查。默认只暴露 `health,info,metrics,prometheus` 四个 Actuator 端点，避免泄露环境变量与运行时日志配置。`.env` 已被 Git 忽略，不要提交。

## 项目结构

```text
src/main/java/com/example/springai/
├── SpringAiDemoApplication.java   # 启动类
├── config/                        # ChatClient、ChatMemory、指标装配
├── controller/                    # REST 端点
├── service/                       # 业务逻辑与 Spring AI 调用
└── tools/                         # @Tool 本地工具示例

src/main/resources/
├── application.yml                # 模型与服务配置
└── static/index.html              # 演示页面与功能实验台

src/test/java/                     # 本地化测试，不消耗真实 API
```

架构分层、模块关系与数据流详见 `docs/architecture.md`。

## 文档导航

| 文档 | 内容 |
|---|---|
| `docs/architecture.md` | 项目架构与模块关系（vibecoding 基准文档） |
| `docs/coding-standards.md` | 编码规范与依赖约定（vibecoding 基准文档） |
| `docs/api-guide.md` | 全部 REST 接口调用指南与常见问题 |
| `docs/features.md` | Spring AI 九大高级功能学习手册 |
| `docs/contributing.md` | 贡献流程与开发约定 |
| `docs/security.md` | 安全策略与报告渠道 |
| `AGENTS.md` | AI Agent 操作手册 |

## 常用命令

```bash
mvn test             # 运行本地化测试，不消耗真实 API
mvn clean package    # 构建并运行测试
mvn spring-boot:run  # 启动开发服务
```

测试不会调用真实外部 API：聊天和流式测试会在本地启动 OpenAI 兼容 HTTP 服务；高级功能测试使用 Mock 验证模型调用、RAG 排序和响应组装。

## 安全提醒

- API Key 只通过环境变量或密钥管理系统注入。
- Tool Calling 只暴露最小权限的确定性方法。
- 对外部输入做长度和内容控制，生产环境建议在入口增加校验、限流和审计。
- 不要把用户数据或企业文档提交到学习用内存知识库。

## 许可证

本项目采用 [MIT License](LICENSE) 开源。
