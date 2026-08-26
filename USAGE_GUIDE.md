# Spring AI 项目使用指南

## 快速启动指南

### 第一步：配置 API Key

在运行项目之前，你需要配置 OpenAI API Key。

#### 方式一：环境变量（推荐）

```bash
# Linux/Mac
export OPENAI_API_KEY=sk-your-actual-key-here

# Windows CMD
set OPENAI_API_KEY=sk-your-actual-key-here

# Windows PowerShell
$env:OPENAI_API_KEY="sk-your-actual-key-here"
```

#### 方式二：修改配置文件

编辑 `src/main/resources/application.yml`：

```yaml
spring:
  ai:
    openai:
      api-key: sk-your-actual-key-here  # 替换为你的真实 API Key
```

### 第二步：启动项目

```bash
# 方式一：使用 Maven 启动
mvn spring-boot:run

# 方式二：打包后启动
mvn clean package
java -jar target/spring-ai-demo-1.0.0.jar
```

### 第三步：访问演示页面

打开浏览器访问：`http://localhost:8080`

你将看到一个美观的聊天界面，可以直接测试各种功能。

## API 接口说明

### 1. 简单对话

```bash
curl -X POST http://localhost:8080/api/chat/simple \
  -H "Content-Type: application/json" \
  -d '{"message": "你好，介绍一下 Spring AI"}'
```

### 2. 角色扮演对话

```bash
curl -X POST http://localhost:8080/api/chat/roleplay \
  -H "Content-Type: application/json" \
  -d '{"role": "teacher", "question": "什么是微服务？"}'
```

### 3. 代码解释

```bash
curl -X POST http://localhost:8080/api/chat/code \
  -H "Content-Type: application/json" \
  -d '{"code": "public void hello() {}", "language": "Java"}'
```

### 4. 翻译

```bash
curl -X POST http://localhost:8080/api/chat/translate \
  -H "Content-Type: application/json" \
  -d '{"text": "Hello World", "targetLanguage": "中文"}'
```

### 5. 文本摘要

```bash
curl -X POST http://localhost:8080/api/chat/summarize \
  -H "Content-Type: application/json" \
  -d '{"text": "很长的文本内容...", "maxLength": 100}'
```

### 6. 流式对话（Server-Sent Events）

```bash
curl -N http://localhost:8080/api/chat/stream/simple?message=讲一个故事
```

## 项目结构说明

```
src/main/java/com/example/springai/
├── SpringAiDemoApplication.java      # 主应用类
├── config/
│   └── OpenAiConfig.java             # OpenAI 配置类
├── controller/
│   ├── HomeController.java           # 首页控制器
│   ├── ChatController.java           # 聊天 API 控制器
│   └── StreamingChatController.java  # 流式聊天控制器
└── service/
    ├── ChatService.java              # 聊天服务
    └── StreamingChatService.java     # 流式聊天服务
```

## 功能说明

### 💬 简单对话
基础的 AI 对话功能，适合问答、对话等场景。

### 🎭 角色扮演
设定 AI 的角色身份，提供更专业的回答：
- **老师**: 教学风格的解释
- **医生**: 健康相关建议
- **程序员**: 技术问题解答
- **翻译**: 多语言翻译

### 💻 代码解释
解析代码功能，适合学习编程和代码审查。

### 🌐 翻译助手
支持多语言翻译，保持语境和含义。

### 📝 文本摘要
生成长文本的简洁摘要，节省阅读时间。

### ⚡ 流式响应
实时显示 AI 回答，提升用户体验。

## 常见使用场景

### 1. 学习辅导
```bash
curl -X POST http://localhost:8080/api/chat/roleplay \
  -H "Content-Type: application/json" \
  -d '{"role": "teacher", "question": "解释什么是递归"}'
```

### 2. 代码学习
```bash
curl -X POST http://localhost:8080/api/chat/code \
  -H "Content-Type: application/json" \
  -d '{"code": "def fib(n): return n if n <= 1 else fib(n-1) + fib(n-2)", "language": "Python"}'
```

### 3. 快速翻译
```bash
curl -X POST http://localhost:8080/api/chat/translate \
  -H "Content-Type: application/json" \
  -d '{"text": "Good morning", "targetLanguage": "日语"}'
```

### 4. 内容摘要
```bash
curl -X POST http://localhost:8080/api/chat/summarize \
  -H "Content-Type: application/json" \
  -d '{"text": "长篇文章内容...", "maxLength": 200}'
```

## 开发建议

### 添加新功能

1. 在 `ChatService` 中添加新方法
2. 在 `ChatController` 中添加对应的 API 端点
3. 添加相应的测试用例

### 自定义模型配置

修改 `application.yml`：

```yaml
spring:
  ai:
    openai:
      chat:
        options:
          model: gpt-4          # 改用 GPT-4
          temperature: 0.8       # 提高创造性
          max-tokens: 2000      # 增加响应长度
```

### 错误处理

在生产环境中，建议添加：

1. **异常处理**: 处理 API 调用失败的情况
2. **重试机制**: 使用 Spring Retry 实现自动重试
3. **限流保护**: 防止 API 调用过于频繁
4. **日志记录**: 记录重要的操作和错误

## 测试指南

### 运行测试

```bash
# 设置 API Key 后运行测试
export OPENAI_API_KEY=your-key
mvn test

# 跳过测试构建
mvn clean install -DskipTests
```

### 测试说明

项目包含完整的测试用例，位于 `src/test/java/com/example/springai/service/ChatServiceTest.java`

测试涵盖：
- 基础对话功能
- 各种高级功能
- 性能测试
- 并发测试

## 部署建议

### Docker 部署

```dockerfile
FROM openjdk:17-jdk-slim
COPY target/spring-ai-demo-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### 环境配置

生产环境建议：
1. 使用环境变量管理 API Key
2. 配置 HTTPS
3. 添加监控和日志
4. 设置资源限制
5. 实现健康检查

## 扩展学习

查看 `README.md` 获取更详细的学习资料：
- Spring AI 核心概念
- 完整的 API 文档
- 学习路线规划
- 最佳实践建议

## 获取帮助

如果遇到问题：
1. 检查 API Key 配置
2. 查看项目 README.md
3. 检查 Spring Boot 日志
4. 验证网络连接

祝你学习愉快！🚀