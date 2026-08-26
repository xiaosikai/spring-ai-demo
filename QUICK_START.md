# 🚀 Spring AI 项目快速开始

## 一分钟启动指南

### 1. 配置 API Key
```bash
export OPENAI_API_KEY=your-actual-key-here
```

### 2. 启动项目
```bash
mvn spring-boot:run
```

### 3. 访问界面
打开浏览器访问：`http://localhost:8080`

## 项目特性

✅ **完整功能**
- 💬 普通对话
- 🎭 角色扮演 (老师/医生/程序员/翻译)
- 💻 代码解释
- 🌐 多语言翻译
- 📝 文本摘要
- ⚡ 流式响应

✅ **丰富文档**
- 详细的中文注释
- 完整的 README
- 使用指南
- 测试用例
- 演示页面

✅ **生产就绪**
- REST API
- 错误处理
- 配置管理
- Docker 支持

## 立即体验

### 方式一：Web界面（推荐）
访问 `http://localhost:8080`，使用漂亮的聊天界面

### 方式二：API调用
```bash
curl -X POST http://localhost:8080/api/chat/simple \
  -H "Content-Type: application/json" \
  -d '{"message": "你好，介绍一下 Spring AI"}'
```

### 方式三：流式响应
```bash
curl -N http://localhost:8080/api/chat/stream/simple?message=讲一个有趣的故事
```

## 学习资源

📚 **详细文档**: 查看 `README.md`  
📖 **使用指南**: 查看 `USAGE_GUIDE.md`  
💡 **代码示例**: 所有代码都有详细中文注释

## 项目结构

```
springAiProject/
├── 📄 README.md              # 完整项目文档
├── 📄 USAGE_GUIDE.md         # 使用指南
├── ⚙️ pom.xml               # Maven配置
├── src/
│   ├── main/
│   │   ├── java/            # 后端代码
│   │   │   ├── SpringAiDemoApplication.java
│   │   │   ├── config/      # 配置类
│   │   │   ├── controller/  # API控制器
│   │   │   └── service/    # 业务服务
│   │   └── resources/
│   │       ├── application.yml
│   │       └── static/
│   │           └── index.html  # Web界面
│   └── test/               # 测试代码
└── .gitignore
```

## 下一步

1. **体验功能**: 访问 Web 界面测试各种对话功能
2. **阅读文档**: 学习 Spring AI 核心概念
3. **查看代码**: 所有代码都有详细的中文注释
4. **运行测试**: 了解如何测试 AI 功能
5. **自定义扩展**: 基于项目添加你的功能

## 技术栈

- **Spring Boot 3.2.1** - 基础框架
- **Spring AI 1.0.0-M4** - AI集成框架
- **OpenAI API** - AI模型服务
- **Java 17** - 编程语言
- **Maven** - 项目构建
- **SSE** - 流式响应

## 常见问题

**Q: 如何获取 OpenAI API Key？**
A: 访问 https://platform.openai.com/api-keys 创建

**Q: 可以使用其他兼容的 API 吗？**
A: 可以！修改 `application.yml` 中的 `base-url` 即可

**Q: 项目需要什么环境？**
A: Java 17+, Maven 3.6+

**Q: 如何部署？**
A: 参考 README.md 中的部署章节

## 支持

遇到问题？查看：
1. `README.md` - 详细文档
2. `USAGE_GUIDE.md` - 使用指南
3. 代码中的中文注释
4. Spring AI 官方文档

---

**开始你的 AI 开发之旅！🎉**