package com.example.springai.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Timer;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;


/**
 * 聊天服务类 - 封装各种对话功能
 *
 * 这个类展示了 Spring AI 的核心功能：
 * - 简单文本对话
 * - 模板化对话
 * - 系统角色设置
 * - 多轮对话
 *
 * Spring AI 的核心概念：
 * 1. ChatClient - 主要的客户端接口，用于与 AI 模型交互
 * 2. Message - 表示对话中的消息（用户消息、助手消息、系统消息）
 * 3. Prompt - 包含一组消息的完整提示
 * 4. Generation - AI 模型的响应结果
 */
@Service
public class ChatService {

    private final ChatClient chatClient;
    private final ObservabilityService observabilityService;
    private final ChatModel chatModel; // 添加底层ChatModel
    private final String systemPrompt;

    /**
     * 构造函数注入依赖 - 包含可观测性服务和ChatModel
     */
    @Autowired
    public ChatService(
        ChatClient chatClient,
        ObservabilityService observabilityService,
        ChatModel chatModel,
        @Value("${spring.ai.openai.chat.system-prompt:}") String systemPrompt
    ) {
        this.chatClient = chatClient;
        this.observabilityService = observabilityService;
        this.chatModel = chatModel;
        this.systemPrompt = systemPrompt;
    }

    /**
     * 简单对话 - 最基础的用法
     *
     * @param userInput 用户的输入文本
     * @return AI 的响应文本
     */
    public String simpleChat(String userInput) {
        System.out.println("=== ChatService.simpleChat 开始 ===");
        System.out.println("用户输入: " + userInput);

        long startTime = System.currentTimeMillis();
        String modelName = "Qwen/Qwen3.5-27B"; // 从配置中获取
        int maxRetries = 2; // 最大重试次数
        int attempt = 0;

        while (attempt <= maxRetries) {
            try {
                attempt++;
                System.out.println("开始调用AI API... (尝试 " + attempt + "/" + (maxRetries + 1) + ")");

                // 使用ChatClient调用（和你正常项目相同的方式）
                String response = null;

                var promptSpec = chatClient.prompt();
                if (!systemPrompt.isBlank()) {
                    promptSpec.system(systemPrompt);
                }

                response = promptSpec
                    .user(userInput)
                    .call()
                    .content();

                System.out.println("ChatClient调用成功，响应长度: " + (response != null ? response.length() : "null"));

                System.out.println("最终响应内容，长度: " + (response != null ? response.length() : "null"));
                if (response != null && !response.isEmpty()) {
                    System.out.println("响应内容: " + response);
                } else {
                    System.out.println("响应内容: [空响应]");
                }

                // 记录可观测性指标
                long duration = System.currentTimeMillis() - startTime;
                observabilityService.recordAiRequest(modelName, "simpleChat", duration, true);

                System.out.println("响应时间: " + duration + "ms");
                System.out.println("=== ChatService.simpleChat 结束 ===");

                if (response == null || response.isEmpty()) {
                    System.err.println("警告：AI返回了空响应 (尝试 " + attempt + ")");
                    if (attempt <= maxRetries) {
                        System.err.println("等待2秒后重试...");
                        Thread.sleep(2000);
                        continue;
                    }
                    return "AI返回了空响应，请稍后重试或检查API配置";
                }

                return response;

            } catch (Exception e) {
                System.err.println("=== ChatService.simpleChat 出错 (尝试 " + attempt + ") ===");
                System.err.println("错误类型: " + e.getClass().getName());
                System.err.println("错误信息: " + e.getMessage());

                if (e.getMessage() != null && e.getMessage().startsWith("401")) {
                    long duration = System.currentTimeMillis() - startTime;
                    observabilityService.recordAiRequest(modelName, "simpleChat", duration, false);
                    throw new IllegalStateException("OpenAI 兼容 API Key 无效：请重新创建 Key，并在启动应用前配置 OPENAI_API_KEY", e);
                }

                if (attempt <= maxRetries) {
                    System.err.println("等待2秒后重试...");
                    try {
                        Thread.sleep(2000);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                    continue;
                }

                // 记录错误指标
                long duration = System.currentTimeMillis() - startTime;
                observabilityService.recordAiRequest(modelName, "simpleChat", duration, false);

                e.printStackTrace();
                throw new RuntimeException("AI调用失败: " + e.getMessage(), e);
            }
        }

        return "请求重试次数已用尽，请稍后重试";
    }

    /**
     * 使用 Prompt 模板的对话 - 更灵活的方式
     *
     * PromptTemplate 允许你定义模板，然后在运行时填充参数
     * 这样可以更好地组织提示词结构
     *
     * @param topic 对话主题
     * @param style 风格要求
     * @return AI 的响应文本
     */
    public String templateChat(String topic, String style) {
        // 定义提示模板
        // 使用 {变量名} 作为占位符
        String template = """
            请用 {style} 的风格，介绍一下 {topic}。
            要求：
            1. 内容准确且有趣
            2. 篇适中（不超过200字）
            3. 用通俗易懂的语言
            """;

        // 创建 PromptTemplate 并填充参数
        PromptTemplate promptTemplate = new PromptTemplate(template);
        Prompt prompt = promptTemplate.create(Map.of(
            "topic", topic,
            "style", style
        ));

        // 新版本API使用 prompt() 方法
        return chatClient.prompt(prompt)
            .call()
            .content();
    }

    /**
     * 带系统角色的对话 - 控制 AI 的行为
     *
     * 系统消息用于设置 AI 的角色、行为规则和约束条件
     * 这对于创建特定类型的对话（如客服、老师、翻译等）非常重要
     *
     * @param systemPrompt 系统提示词，定义 AI 的角色和行为
     * @param userMessage 用户的实际消息
     * @return AI 的响应文本
     */
    public String chatWithSystemRole(String systemPrompt, String userMessage) {
        // 创建系统消息和用户消息
        Message systemMessage = new SystemMessage(systemPrompt);
        Message userMsg = new UserMessage(userMessage);

        // 创建包含多条消息的 Prompt
        Prompt prompt = new Prompt(List.of(systemMessage, userMsg));

        // 新版本API使用 prompt() 方法
        return chatClient.prompt(prompt)
            .call()
            .content();
    }

    /**
     * 角色扮演对话 - 创建特定角色的对话体验
     *
     * @param role 角色（如"老师"、"医生"、"翻译"等）
     * @param question 用户的问题
     * @return AI 的响应文本
     */
    public String rolePlayChat(String role, String question) {
        // 根据角色构建系统提示
        String systemPrompt = switch (role.toLowerCase()) {
            case "teacher" -> "你是一位经验丰富的老师，擅长用简单易懂的方式解释复杂的概念。";
            case "doctor" -> "你是一位专业医生，提供健康建议但强调不能替代实际医疗诊断。";
            case "translator" -> "你是一位专业翻译，精通多种语言，能准确传达语境和含义。";
            case "programmer" -> "你是一位资深程序员，擅长解释技术问题，注重代码质量和最佳实践。";
            default -> "你是一位友好的助手，尽力帮助用户解决问题。";
        };

        return chatWithSystemRole(systemPrompt, question);
    }

    /**
     * 代码解释器 - 专门用于解释代码
     *
     * @param code 需要解释的代码
     * @param language 编程语言
     * @return 代码解释
     */
    public String explainCode(String code, String language) {
        String systemPrompt = String.format(
            "你是一位 %s 编程专家，擅长用清晰的方式解释代码。" +
            "请解释以下代码的功能、逻辑和可能的改进建议。",
            language
        );

        String userPrompt = String.format("请解释这段代码：\n```%s\n%s\n```", language, code);

        return chatWithSystemRole(systemPrompt, userPrompt);
    }

    /**
     * 翻译助手 - 多语言翻译
     *
     * @param text 要翻译的文本
     * @param targetLanguage 目标语言
     * @return 翻译结果
     */
    public String translate(String text, String targetLanguage) {
        String systemPrompt = "你是一位专业翻译，能够准确传达原文的含义、语气和语境。";

        String userPrompt = String.format("请将以下文本翻译成 %s：\n%s", targetLanguage, text);

        return chatWithSystemRole(systemPrompt, userPrompt);
    }

    /**
     * 文本摘要 - 生成文章或长文本的摘要
     *
     * @param text 原始文本
     * @param maxLength 摘要的最大长度
     * @return 摘要文本
     */
    public String summarize(String text, int maxLength) {
        String systemPrompt = "你是一位专业编辑，擅长提取要点并生成简洁准确的摘要。";

        String userPrompt = String.format(
            "请为以下文本生成一个不超过 %d 字的摘要：\n%s",
            maxLength, text
        );

        return chatWithSystemRole(systemPrompt, userPrompt);
    }
}
