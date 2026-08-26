# Spring AI 学习项目

这是一个完整的 Spring AI 学习项目，包含常用的 AI 对话功能和详细的学习文档。

## 🎯 项目目标

- 🌱 **Spring AI 入门** - 从零开始学习 Spring AI 框架
- 💬 **对话功能** - 实现各种类型的对话场景
- 📚 **学习导向** - 详细的中文注释和文档
- 🔧 **生产就绪** - 可直接运行的完整项目

## 📋 目录

- [快速开始](#快速开始)
- [项目结构](#项目结构)
- [核心概念](#核心概念)
- [API 使用指南](#api-使用指南)
- [配置说明](#配置说明)
- [学习路线](#学习路线)
- [常见问题](#常见问题)

## 🚀 快速开始

### 前置要求

- Java 17+
- Maven 3.6+
- OpenAI API Key（或兼容的 API）

### 1. 获取 API Key

```bash
# 方式一：使用环境变量（推荐）
export OPENAI_API_KEY=your-api-key-here

# 方式二：在 application.yml 中配置
spring:
  ai:
    openai:
      api-key: your-api-key-here
```

### 2. 构建项目

```bash
# 克隆或下载项目后，进入项目目录
cd springAiProject

# 构建项目
mvn clean install

# 跳过测试构建（如果你还没有配置 API Key）
mvn clean install -DskipTests
```

### 3. 运行项目

```bash
# 使用 Maven 运行
mvn spring-boot:run

# 或者打包后运行
mvn package && java -jar target/spring-ai-demo-1.0.0.jar
```

### 4. 测试 API

项目启动后，访问：`http://localhost:8080`

```bash
# 简单对话测试
curl -X POST http://localhost:8080/api/chat/simple \
  -H "Content-Type: application/json" \
  -d '{"message": "你好，介绍一下你自己"}'

# 角色扮演对话
curl -X POST http://localhost:8080/api/chat/roleplay \
  -H "Content-Type: application/json" \
  -d '{"role": "teacher", "question": "什么是Spring Boot？"}'

# 代码解释
curl -X POST http://localhost:8080/api/chat/code \
  -H "Content-Type: application/json" \
  -d '{"code": "public static void main(String[] args) {}", "language": "Java"}'
```

## 📁 项目结构

```
springAiProject/
├── pom.xml                                    # Maven 配置文件
├── README.md                                  # 项目文档（你正在阅读）
├── src/
│   ├── main/
│   │   ├── java/com/example/springai/
│   │   │   ├── SpringAiDemoApplication.java   # 主应用类
│   │   │   ├── config/
│   │   │   │   └── OpenAiConfig.java          # OpenAI 配置
│   │   │   ├── controller/
│   │   │   │   ├── ChatController.java        # 普通 API 控制器
│   │   │   │   └── StreamingChatController.java # 流式 API 控制器
│   │   │   ├── service/
│   │   │   │   ├── ChatService.java           # 聊天服务
│   │   │   │   └── StreamingChatService.java  # 流式聊天服务
│   │   │   └── model/                         # 数据模型（如果有）
│   │   └── resources/
│   │       └── application.yml                # 应用配置文件
│   └── test/
│       └── java/com/example/springai/          # 测试代码
└── docs/                                       # 额外的学习文档（可选）
```

## 🧠 核心概念

### 1. ChatClient - AI 客户端

```java
// ChatClient 是 Spring AI 的核心接口
private final ChatClient chatClient;

// 使用方式
Generation response = chatClient.call(userMessage);
String content = response.getContent();
```

**ChatClient 职责：**
- 管理 AI 模型的连接
- 处理请求和响应
- 提供统一的对话接口
- 支持流式和非流式响应

### 2. Message - 消息类型

```java
// 用户消息
Message userMessage = new UserMessage("用户的问题");

// 系统消息（设置 AI 行为）
Message systemMessage = new SystemMessage("你是一个友好的助手");

// 助手消息（历史对话）
Message assistantMessage = new AssistantMessage("AI 的回答");
```

**消息类型说明：**
- **UserMessage**: 用户的输入
- **SystemMessage**: 设置 AI 的角色和行为规则
- **AssistantMessage**: AI 的历史响应

### 3. Prompt - 完整提示

```java
// 单条消息的 Prompt
Prompt simplePrompt = new Prompt(userMessage);

// 多条消息的 Prompt（支持对话历史）
Prompt multiMessagePrompt = new Prompt(List.of(
    systemMessage,
    userMessage
));
```

### 4. PromptTemplate - 提示模板

```java
// 定义模板（使用变量占位符）
String template = "请用{style}的风格介绍{topic}";

// 创建并填充模板
PromptTemplate promptTemplate = new PromptTemplate(template);
Prompt prompt = promptTemplate.create(Map.of(
    "style", "幽默",
    "topic", "Java"
));
```

**模板优势：**
- 代码复用性
- 参数化提示词
- 结构化管理提示
- 易于维护和修改

## 🔌 API 使用指南

### 普通 REST API

#### 1. 简单对话

```http
POST /api/chat/simple
Content-Type: application/json

{
  "message": "你好，介绍一下 Spring AI"
}

响应：
"Spring AI 是 Spring 生态系统中用于构建 AI 应用的框架..."
```

#### 2. 模板化对话

```http
POST /api/chat/template
Content-Type: application/json

{
  "topic": "机器学习",
  "style": "幽默风趣"
}

响应：
"机器学习就是教电脑像人一样学习，但不需要给它买咖啡..."
```

#### 3. 角色扮演对话

```http
POST /api/chat/roleplay
Content-Type: application/json

{
  "role": "teacher",
  "question": "什么是 REST API？"
}

响应：
"很好问题！REST API 就像餐厅的服务员..."
```

#### 4. 代码解释

```http
POST /api/chat/code
Content-Type: application/json

{
  "code": "public static void main(String[] args) {}",
  "language": "Java"
}

响应：
"这是 Java 程序的入口方法..."
```

#### 5. 翻译

```http
POST /api/chat/translate
Content-Type: application/json

{
  "text": "Hello, world!",
  "targetLanguage": "中文"
}

响应：
"你好，世界！"
```

#### 6. 文本摘要

```http
POST /api/chat/summarize
Content-Type: application/json

{
  "text": "很长的文本内容...",
  "maxLength": 100
}

响应：
"简洁的摘要内容..."
```

### 流式 API

#### Server-Sent Events (SSE) 流式对话

```http
POST /api/chat/stream/simple
Content-Type: application/json

{
  "message": "讲一个有趣的故事"
}

响应：
Content-Type: text/event-stream

data: 从前
data: 有一个
data: 小村庄
...
```

#### 前端使用示例

```javascript
// 使用 EventSource 连接 SSE
const eventSource = new EventSource(
  '/api/chat/stream/simple?message=讲一个故事'
);

eventSource.onmessage = (event) => {
    console.log(event.data); // 逐字显示
    // 更新 UI 显示收到的内容
    updateDisplay(event.data);
};

eventSource.onerror = () => {
    eventSource.close();
};
```

#### 演示页面

访问：`http://localhost:8080/api/chat/stream/demo`

可以看到完整的流式聊天演示页面。

## ⚙️ 配置说明

### application.yml 配置详解

```yaml
spring:
  ai:
    openai:
      # OpenAI API 密钥（必需）
      api-key: ${OPENAI_API_KEY:your-api-key-here}

      # 模型配置
      chat:
        options:
          # 使用的模型
          model: gpt-3.5-turbo

          # 温度参数（0-2）
          # 0：更确定性的回答
          # 2：更有创造性的回答
          temperature: 0.7

          # 最大生成 token 数
          max-tokens: 1000

          # Top P 采样（0-1）
          top-p: 1.0

# 自定义 API 端点（如果使用兼容服务）
spring:
  ai:
    openai:
      base-url: https://api.openai.com  # 默认值
      # base-url: https://your-compatible-api.com  # 自定义端点
```

### 环境变量配置

```bash
# OpenAI API Key
export OPENAI_API_KEY=sk-your-key-here

# 可选：自定义 API 端点
export OPENAI_BASE_URL=https://api.openai.com

# 可选：设置默认模型
export OPENAI_MODEL=gpt-3.5-turbo

# 可选：设置温度参数
export OPENAI_TEMPERATURE=0.7
```

### 高级配置

如果你想使用兼容 OpenAI API 的其他服务（如 Azure、国内服务），可以这样配置：

```java
@Configuration
public class CustomOpenAiConfig {

    @Value("${custom.api.base-url}")
    private String baseUrl;

    @Value("${custom.api.key}")
    private String apiKey;

    @Bean
    public OpenAiApi openAiApi() {
        return new OpenAiApi(baseUrl, apiKey);
    }

    @Bean
    public ChatClient chatClient(OpenAiApi openAiApi) {
        OpenAiChatOptions options = OpenAiChatOptions.builder()
            .withModel("custom-model")
            .withTemperature(0.8F)
            .build();

        return new OpenAiChatClient(openAiApi, options);
    }
}
```

## 📚 学习路线

### 第一阶段：基础概念（1-2天）

1. **理解项目结构**
   - 阅读 `SpringAiDemoApplication.java`
   - 查看 `application.yml` 配置
   - 了解 Maven 依赖配置

2. **运行第一个示例**
   - 配置 API Key
   - 启动项目
   - 测试简单对话 API

3. **学习核心类**
   - `ChatClient` - AI 客户端
   - `Message` - 消息类型
   - `Prompt` - 提示构建
   - `Generation` - 响应处理

### 第二阶段：API 开发（3-5天）

1. **学习普通对话**
   - 研究 `ChatService.java`
   - 理解不同对话类型
   - 测试各个 API 端点

2. **学习流式响应**
   - 研究 `StreamingChatService.java`
   - 理解响应式编程概念
   - 实现 SSE 前端集成

3. **自定义功能**
   - 修改提示词模板
   - 添加新的对话类型
   - 实现自己的业务逻辑

### 第三阶段：高级特性（5-7天）

1. **提示工程**
   - 设计系统提示词
   - 优化对话效果
   - 处理长对话

2. **性能优化**
   - 实现响应缓存
   - 优化 token 使用
   - 批量处理请求

3. **生产部署**
   - 添加错误处理
   - 实现日志记录
   - 配置监控告警

### 第四阶段：扩展功能（持续）

- 图像生成（如果 API 支持）
- 函数调用
- 向量数据库集成
- RAG（检索增强生成）
- 多模型支持

## 🔍 代码示例详解

### 示例 1：最简单的对话

```java
@Service
public class SimpleChatExample {

    private final ChatClient chatClient;

    public SimpleChatExample(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public String chat(String userInput) {
        // 1. 创建用户消息
        Message message = new UserMessage(userInput);

        // 2. 调用 AI
        Generation response = chatClient.call(message);

        // 3. 返回结果
        return response.getContent();
    }
}
```

### 示例 2：带系统角色的对话

```java
public String chatWithRole(String systemPrompt, String userInput) {
    // 1. 创建系统消息（定义 AI 角色）
    Message systemMessage = new SystemMessage(systemPrompt);

    // 2. 创建用户消息
    Message userMessage = new UserMessage(userInput);

    // 3. 组合成完整的 Prompt
    Prompt prompt = new Prompt(List.of(systemMessage, userMessage));

    // 4. 调用 AI
    Generation response = chatClient.call(prompt);

    return response.getContent();
}

// 使用示例
String response = chatWithRole(
    "你是一位专业的 Java 老师",
    "什么是面向对象编程？"
);
```

### 示例 3：使用模板的对话

```java
public String chatWithTemplate(String name, String topic) {
    // 1. 定义提示模板
    String template = """
        你是一位 {name}。
        请用专业的角度介绍 {topic}。
        要求：
        - 内容准确
        - 通俗易懂
        - 举例说明
        """;

    // 2. 创建 PromptTemplate
    PromptTemplate promptTemplate = new PromptTemplate(template);

    // 3. 填充参数
    Prompt prompt = promptTemplate.create(Map.of(
        "name", name,
        "topic", topic
    ));

    // 4. 调用 AI
    Generation response = chatClient.call(prompt);

    return response.getContent();
}

// 使用示例
String response = chatWithTemplate("程序员", "设计模式");
```

### 示例 4：流式对话

```java
public void streamChat(String userInput, Consumer<String> handler) {
    // 1. 创建消息
    Message message = new UserMessage(userInput);
    Prompt prompt = new Prompt(message);

    // 2. 获取流式响应
    Flow.Publisher<String> publisher = streamingChatClient.stream(prompt);

    // 3. 订阅处理
    publisher.subscribe(new Flow.Subscriber<>() {
        @Override
        public void onSubscribe(Flow.Subscription subscription) {
            subscription.request(Long.MAX_VALUE); // 请求所有数据
        }

        @Override
        public void onNext(String item) {
            handler.accept(item); // 处理每个片段
        }

        @Override
        public void onError(Throwable throwable) {
            throwable.printStackTrace();
        }

        @Override
        public void onComplete() {
            System.out.println("完成！");
        }
    });
}
```

## ❓ 常见问题

### 1. API Key 相关问题

**Q: 如何获取 OpenAI API Key？**
A: 访问 [OpenAI Platform](https://platform.openai.com/api-keys) 创建 API Key。

**Q: 可以使用其他兼容的 API 吗？**
A: 可以！在配置中修改 `base-url` 即可使用兼容 OpenAI API 的服务。

**Q: API Key 安全性如何保证？**
A: 推荐使用环境变量，不要将 API Key 提交到版本控制系统。

### 2. 模型选择问题

**Q: 应该选择哪个模型？**
A:
- `gpt-3.5-turbo`: 性价比高，适合大多数场景
- `gpt-4`: 效果更好，成本更高
- 兼容模型: 根据你的 API 服务商选择

**Q: 如何控制回答的创造性？**
A: 调整 `temperature` 参数：
- `0.0-0.3`: 更确定，适合事实性回答
- `0.7-1.0`: 平衡创造性和准确性
- `1.0-2.0`: 更有创造性，适合创意写作

### 3. 性能和成本问题

**Q: 如何降低 API 成本？**
A:
- 使用更小的模型（如 gpt-3.5-turbo）
- 优化提示词，减少 token 使用
- 实现响应缓存
- 批量处理请求

**Q: 如何提高响应速度？**
A:
- 使用流式响应
- 减少 `max_tokens` 设置
- 优化网络连接
- 考虑使用 CDN

### 4. 技术问题

**Q: 如何处理很长的对话历史？**
A:
- 实现对话摘要
- 限制历史消息数量
- 使用向量数据库存储相关上下文

**Q: 如何实现错误处理？**
A:
```java
try {
    Generation response = chatClient.call(prompt);
    return response.getContent();
} catch (OpenAiApiException e) {
    // 处理 API 错误
    logger.error("API 调用失败", e);
    return "抱歉，服务暂时不可用。";
}
```

**Q: 如何添加日志记录？**
A:
```java
@Slf4j
@Service
public class ChatService {

    public String chat(String message) {
        log.info("收到用户消息: {}", message);

        Generation response = chatClient.call(userMessage);

        log.info("AI 响应: {}", response.getContent());
        return response.getContent();
    }
}
```

### 5. 部署问题

**Q: 如何部署到生产环境？**
A:
1. 使用环境变量管理敏感信息
2. 配置 HTTPS
3. 添加限流和监控
4. 实现健康检查
5. 配置自动重启

**Q: Docker 部署示例**
A:
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/spring-ai-demo-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

```bash
# 构建镜像
docker build -t spring-ai-demo .

# 运行容器
docker run -p 8080:8080 \
  -e OPENAI_API_KEY=your-key \
  spring-ai-demo
```

## 🛠️ 开发建议

### 1. 提示工程最佳实践

- **明确指令**: 清晰地表达你想要的输出格式
- **提供示例**: 给出期望的输入输出示例
- **分步指导**: 对于复杂任务，分解为步骤
- **角色设定**: 使用系统消息设定 AI 的角色

### 2. 代码组织建议

- **服务层分离**: 将 AI 调用封装在服务层
- **异常处理**: 统一处理 AI API 异常
- **日志记录**: 记录重要操作和错误
- **测试覆盖**: 编写单元测试和集成测试

### 3. 性能优化建议

- **连接池**: 复用 HTTP 连接
- **响应缓存**: 缓存常见问题的答案
- **异步处理**: 对于非关键路径使用异步
- **批处理**: 合并多个请求

## 📖 延伸学习

### 官方资源
- [Spring AI 官方文档](https://spring.io/projects/spring-ai)
- [OpenAI API 文档](https://platform.openai.com/docs)
- [Spring Boot 文档](https://spring.io/projects/spring-boot)

### 推荐阅读
- 提示工程指南
- 大语言模型应用开发
- 响应式编程实践
- Spring Boot 生产部署

## 🤝 贡献

这是一个学习项目，欢迎：
- 报告 Bug
- 提出改进建议
- 分享使用经验
- 贡献代码示例

## 📄 许可证

本项目仅用于学习和教学目的。

## 🎓 总结

通过这个项目，你将学会：

✅ Spring AI 的基本用法
✅ 如何集成 OpenAI API
✅ 构建各种对话场景
✅ 实现流式响应
✅ 生产环境部署
✅ 提示工程技巧

祝你学习愉快！🚀

---

**提示**: 建议按照学习路线逐步深入，每个阶段都动手实践，遇到问题查阅文档和代码注释。如有疑问，欢迎交流讨论！