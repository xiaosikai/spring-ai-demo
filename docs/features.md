# Spring AI 功能学习手册

本项目基于 Spring AI 2.0 的 OpenAI starter，按「一个能力一个端点」的方式演示常用功能。入口目录是 `GET /api/ai/features`，主要实现位于 `AdvancedAiService`、`AdvancedAiController` 和 `LearningTools`。

## 学习前准备

```bash
export OPENAI_API_KEY=sk-your-key
mvn spring-boot:run
curl http://localhost:8080/api/ai/features
```

启动后打开 `http://localhost:8080`，页面下方是「Spring AI 功能实验台」。九个能力均有预填参数、执行按钮和结果区：JSON 自动格式化，图片直接渲染，语音生成播放器和下载链接，转写支持文件上传。建议先在页面验证，再用本文的 `curl` 命令观察接口协议。

`application.yml` 为不同能力配置了默认模型。SiliconFlow 是 OpenAI 兼容服务，但不是每个模型类型都开放；调用图像、语音、转写或审查前，请确认当前账号和模型可用。如果换成 OpenAI 或其他兼容服务商，同步调整 `base-url` 与模型名即可。

## 1. ChatClient 与多轮记忆

- 端点：`POST /api/ai/memory`
- 代码：`AdvancedAiService.chatWithMemory`
- 核心点：`ChatClient` 发起请求，`MessageChatMemoryAdvisor` 注入历史，`MessageWindowChatMemory` 保留最近 20 条。

```bash
curl -X POST http://localhost:8080/api/ai/memory \
  -H 'Content-Type: application/json' \
  -d '{"conversationId":"demo","message":"我叫小明，正在学习 Spring AI"}'

curl -X POST http://localhost:8080/api/ai/memory \
  -H 'Content-Type: application/json' \
  -d '{"conversationId":"demo","message":"我叫什么？"}'

curl http://localhost:8080/api/ai/memory/demo
```

`DELETE /api/ai/memory/demo` 可清空指定会话。当前记忆保存在进程内，重启后消失；生产环境应替换为 JDBC、Redis 等持久化 `ChatMemoryRepository`。

## 2. 结构化输出

- 端点：`POST /api/ai/structured`
- 代码：`AdvancedAiService.structuredOutput`
- 核心点：`call().entity(StudyPlan.class)` 让 Spring AI 生成并解析为 Java 对象。

```bash
curl -X POST http://localhost:8080/api/ai/structured \
  -H 'Content-Type: application/json' \
  -d '{"topic":"Spring AI","days":3}'
```

返回值是 `{topic,totalDays,stages}`，其中每个阶段包含 `day`、`title`、`keyPoints` 和 `exercise`。适合把自然语言转换为订单摘要、表单数据或业务对象。

## 3. Tool Calling

- 端点：`POST /api/ai/tool`
- 代码：`LearningTools` 与 `AdvancedAiService.toolCalling`
- 核心点：普通 Spring Bean 方法标记 `@Tool` 后传给 `tools()`，模型可按描述决定是否调用。

```bash
curl -X POST http://localhost:8080/api/ai/tool \
  -H 'Content-Type: application/json' \
  -d '{"question":"今天几号？另外计算 10000 元本金、5% 年利率、3 年复利终值"}'
```

示例工具包含日期查询和复利计算。工具本身运行在服务端，切勿把数据库密码、文件系统写权限等敏感能力暴露给模型。

## 4. Embedding

- 端点：`POST /api/ai/embedding`
- 代码：`AdvancedAiService.embed`
- 核心点：`EmbeddingModel` 将文本映射为向量，响应只返回输入与维度，避免在接口中泄露大数组。

```bash
curl -X POST http://localhost:8080/api/ai/embedding \
  -H 'Content-Type: application/json' \
  -d '{"inputs":["Spring AI 是什么？","今天天气很好"]}'
```

## 5. RAG 检索增强生成

- 端点：`POST /api/ai/rag`
- 代码：`AdvancedAiService.ingestDocuments` 与 `retrieveAugmentedAnswer`
- 核心点：文档和问题分别转向量，按余弦相似度排序，再将 Top-K 原文拼入系统提示。

```bash
curl -X POST http://localhost:8080/api/ai/rag \
  -H 'Content-Type: application/json' \
  -d '{"documents":["Spring AI 提供 ChatClient、ChatModel、EmbeddingModel 等抽象。","Spring Boot 用于创建独立服务。"],"question":"ChatClient 有什么作用？","topK":1}'
```

这里的向量库是教学用内存实现，用于看清检索流程；生产项目建议使用 Spring AI VectorStore 适配 PGVector、Redis、Milvus 或 Chroma，并加入文档切分、权限过滤和评估集。

## 6. 图片理解与文档解析

### 图片理解

- 端点：`POST /api/ai/vision`
- 代码：`AdvancedAiService.analyzeImage`
- 核心点：图片作为 `UserMessage` 的 `Media` 传入 `ChatModel`，并按请求切换到视觉模型。
- 页面：首页「简单对话」输入框支持直接粘贴截图或点击上传图片；发送后自动调用本接口。

```bash
curl -X POST http://localhost:8080/api/ai/vision \
  -F 'file=@image.png' \
  -F 'question=这张图片里有什么？'
```

### 文件解析

- 端点：`POST /api/ai/document`
- 代码：`AdvancedAiService.parseDocument` 与 `summarizeDocument`
- 核心点：`TikaDocumentReader` 支持 PDF、Office、HTML、文本等格式；`summarize=true` 时基于解析文本继续调用聊天模型。

```bash
curl -X POST http://localhost:8080/api/ai/document \
  -F 'file=@document.pdf' \
  -F 'summarize=true' \
  -F 'question=请总结关键结论'
```

## 7. 图像生成

- 端点：`POST /api/ai/image`
- 代码：`AdvancedAiService.generateImage`
- 核心点：`ImageModel` 接收 `ImagePrompt`，返回 URL 或 Base64 数据。

```bash
curl -X POST http://localhost:8080/api/ai/image \
  -H 'Content-Type: application/json' \
  -d '{"prompt":"一只正在阅读 Spring 文档的卡通猫"}'
```

## 8. 文本转语音

- 端点：`POST /api/ai/speech`
- 代码：`AdvancedAiService.synthesizeSpeech`
- 核心点：`TextToSpeechModel` 返回音频字节，控制器以 `audio/mpeg` 输出。

```bash
curl -X POST http://localhost:8080/api/ai/speech \
  -H 'Content-Type: application/json' \
  -d '{"text":"你好，欢迎学习 Spring AI"}' \
  --output speech.mp3
```

## 9. 语音转文字

- 端点：`POST /api/ai/transcription`
- 代码：`AdvancedAiService.transcribe`
- 核心点：上传音频文件，`TranscriptionModel` 输出文本。

```bash
curl -X POST http://localhost:8080/api/ai/transcription \
  -F 'file=@question.mp3'
```

## 10. 内容审查

- 端点：`POST /api/ai/moderation`
- 代码：`AdvancedAiService.moderate`
- 核心点：`ModerationModel` 返回是否违规、分类和分数。

```bash
curl -X POST http://localhost:8080/api/ai/moderation \
  -H 'Content-Type: application/json' \
  -d '{"input":"这是一段需要审查的文本"}'
```

## 11. 可观测性

- 端点：`GET /api/monitoring/stats`
- 代码：`ObservabilityService.getStatistics`
- 核心点：高级 AI 调用记录请求、错误和耗时，指标按模型与操作打标签；Prometheus 数据来自 `/actuator/prometheus`。

```bash
curl http://localhost:8080/api/monitoring/stats
```

## 推荐阅读顺序

1. `OpenAiConfig`：查看 ChatClient 与 ChatMemory 装配。
2. `ChatService`：理解 Prompt、SystemMessage 和业务封装。
3. `StreamingChatService`：理解 SSE 与流式响应。
4. `LearningTools`：理解本地工具暴露方式。
5. `AdvancedAiService`：对照本手册逐段阅读各模型接口。
6. `AdvancedAiController`：观察 REST 请求、响应和多媒体类型的边界。

## 验证

```bash
mvn test
```

测试覆盖功能目录、记忆消息转换、Embedding 结果、RAG 相似度排序、图像/语音/转写/审查模型调用，以及基础聊天请求结构。涉及 OpenAI 兼容 HTTP 的测试使用本地服务，不会消耗真实 API Key。
