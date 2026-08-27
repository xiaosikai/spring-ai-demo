# Spring AI 项目使用指南

## 启动

```bash
export OPENAI_API_KEY=sk-your-key
mvn spring-boot:run
```

默认地址为 `http://localhost:8080`。除文件上传和音频下载外，接口均使用 JSON。

## 基础聊天接口

### 1. 简单对话

```bash
curl -X POST http://localhost:8080/api/chat/simple \
  -H 'Content-Type: application/json' \
  -d '{"message":"什么是 Spring AI？"}'
```

### 2. 模板对话

```bash
curl -X POST http://localhost:8080/api/chat/template \
  -H 'Content-Type: application/json' \
  -d '{"topic":"机器学习","style":"通俗易懂"}'
```

### 3. 角色扮演

```bash
curl -X POST http://localhost:8080/api/chat/roleplay \
  -H 'Content-Type: application/json' \
  -d '{"role":"teacher","question":"什么是微服务？"}'
```

`role` 可选 `teacher`、`doctor`、`translator`、`programmer`。

### 4. 代码解释 / 翻译 / 摘要

```bash
curl -X POST http://localhost:8080/api/chat/code \
  -H 'Content-Type: application/json' \
  -d '{"code":"public void hello() {}","language":"Java"}'

curl -X POST http://localhost:8080/api/chat/translate \
  -H 'Content-Type: application/json' \
  -d '{"text":"Hello World","targetLanguage":"中文"}'

curl -X POST http://localhost:8080/api/chat/summarize \
  -H 'Content-Type: application/json' \
  -d '{"text":"很长的一段文本...","maxLength":100}'
```

### 5. 流式对话

```bash
curl -N 'http://localhost:8080/api/chat/stream/simple?message=讲一个故事&enableThinking=true'
```

SSE 事件包含 `reasoning`、`answer`、`error` 和 `done`。也可以使用 `POST /api/chat/stream/request` 传入 JSON。

## 高级功能接口

完整原理说明见 [features.md](features.md)。

推荐先在首页下方的「Spring AI 功能实验台」测试：每个能力都有预填参数和独立结果区；图像会直接显示，语音会生成播放器，语音转文字支持上传文件。以下命令适合接口级验证和自动化脚本。

### 1. 多轮记忆

```bash
curl -X POST http://localhost:8080/api/ai/memory \
  -H 'Content-Type: application/json' \
  -d '{"conversationId":"demo","message":"我叫小明"}'

curl -X POST http://localhost:8080/api/ai/memory \
  -H 'Content-Type: application/json' \
  -d '{"conversationId":"demo","message":"我叫什么？"}'

curl http://localhost:8080/api/ai/memory/demo
curl -X DELETE http://localhost:8080/api/ai/memory/demo
```

### 2. 结构化输出

```bash
curl -X POST http://localhost:8080/api/ai/structured \
  -H 'Content-Type: application/json' \
  -d '{"topic":"Spring AI","days":3}'
```

### 3. Tool Calling

```bash
curl -X POST http://localhost:8080/api/ai/tool \
  -H 'Content-Type: application/json' \
  -d '{"question":"今天几号？计算 10000 元本金、5% 年利率、3 年复利终值"}'
```

### 4. Embedding

```bash
curl -X POST http://localhost:8080/api/ai/embedding \
  -H 'Content-Type: application/json' \
  -d '{"inputs":["Spring AI 是什么？","今天天气很好"]}'
```

### 5. RAG

```bash
curl -X POST http://localhost:8080/api/ai/rag \
  -H 'Content-Type: application/json' \
  -d '{"documents":["Spring AI 提供 ChatClient 抽象。","Spring Boot 用于创建服务。"],"question":"ChatClient 是什么？","topK":1}'
```

### 6. 图像

```bash
curl -X POST http://localhost:8080/api/ai/image \
  -H 'Content-Type: application/json' \
  -d '{"prompt":"一只正在阅读 Spring 文档的卡通猫"}'
```

### 7. 语音

```bash
curl -X POST http://localhost:8080/api/ai/speech \
  -H 'Content-Type: application/json' \
  -d '{"text":"你好，欢迎学习 Spring AI"}' \
  --output speech.mp3

curl -X POST http://localhost:8080/api/ai/transcription \
  -F 'file=@speech.mp3'
```

### 7.1 图片与文件

```bash
curl -X POST http://localhost:8080/api/ai/vision \
  -F 'file=@image.png' \
  -F 'question=请描述图片'

curl -X POST http://localhost:8080/api/ai/document \
  -F 'file=@document.pdf' \
  -F 'summarize=true' \
  -F 'question=请总结文档'
```

### 8. 内容审查

```bash
curl -X POST http://localhost:8080/api/ai/moderation \
  -H 'Content-Type: application/json' \
  -d '{"input":"需要审查的文本"}'
```

## 模型配置

编辑 `src/main/resources/application.yml`：

```yaml
spring:
  ai:
    openai:
      api-key: ${OPENAI_API_KEY}
      base-url: ${SPRING_AI_OPENAI_BASE_URL:https://api.siliconflow.cn/v1}
      chat:
        model: ${SPRING_AI_OPENAI_CHAT_MODEL:Qwen/Qwen3.5-27B}
      embedding:
        model: ${SPRING_AI_OPENAI_EMBEDDING_MODEL:BAAI/bge-m3}
      image:
        model: ${SPRING_AI_OPENAI_IMAGE_MODEL:Kwai-Kolors/Kolors}
      audio:
        speech:
          model: ${SPRING_AI_OPENAI_AUDIO_SPEECH_MODEL:FunAudioLLM/CosyVoice2-0.5B}
        transcription:
          model: ${SPRING_AI_OPENAI_AUDIO_TRANSCRIPTION_MODEL:FunAudioLLM/SenseVoiceSmall}
      moderation:
        model: ${SPRING_AI_OPENAI_MODERATION_MODEL:text-moderation-latest}

app:
  ai:
    vision-model: ${APP_AI_VISION_MODEL:Qwen/Qwen3.5-27B}
```

所有模型都通过环境变量覆盖，上述值即默认值。切换服务商时同步确认对应模型是否开放；图像、语音、转写和审查能力不是所有 OpenAI 兼容服务都提供。

## 测试

```bash
mvn test
```

测试位于 `src/test/java/com/example/springai`，覆盖：

- 基础聊天请求结构
- 流式响应拆分
- ChatModel 配置
- 功能目录
- 记忆消息转换
- Embedding 结果
- RAG 余弦相似度排序
- 图像、语音、转写、审查模型调用

## 故障排查

| 现象 | 处理 |
|---|---|
| 401 或 Key 无效 | 检查 `OPENAI_API_KEY` 是否已导出 |
| 模型不存在 | 更新 `application.yml` 中对应模型 |
| 图像 / 语音失败 | 确认服务商是否开放该端点和模型 |
| 流式无响应 | 检查代理、超时和 `curl -N` |
| 记忆丢失 | 当前实现保存在进程内，重启后清空 |

### 日志级别

默认使用 `DEBUG` 便于本地学习。Docker 或长期运行环境可通过环境变量降噪：

```bash
LOGGING_LEVEL_APP=INFO
LOGGING_LEVEL_SPRING_AI=WARN
```

## 生产化建议

1. 使用 HTTPS、认证、授权和限流。
2. 将 ChatMemory 替换为持久化仓库。
3. 将内存 RAG 替换为 VectorStore 和文档管道。
4. 为输入长度、文件大小和 MIME 类型增加校验。
5. 保留并告警 `/actuator/prometheus` 中的 AI 指标。
