package com.example.springai.controller;

import com.example.springai.service.ChatService;
import org.springframework.web.bind.annotation.*;

/**
 * 聊天控制器 - 提供 REST API 接口
 *
 * 这个控制器提供了多个端点来演示 Spring AI 的不同功能：
 * - POST /api/chat/simple - 简单对话
 * - POST /api/chat/template - 模板化对话
 * - POST /api/chat/roleplay - 角色扮演对话
 * - POST /api/chat/code - 代码解释
 * - POST /api/chat/translate - 翻译
 * - POST /api/chat/summarize - 文本摘要
 *
 * 使用示例：
 * curl -X POST http://localhost:8080/api/chat/simple \
 *   -H "Content-Type: application/json" \
 *   -d '{"message": "你好，介绍一下你自己"}'
 */
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * 简单对话接口
     *
     * @param request 包含 message 字段的请求体
     * @return AI 的响应
     */
    @PostMapping("/simple")
    public String simpleChat(@RequestBody ChatRequest request) {
        System.out.println("=== ChatController.simpleChat 开始 ===");
        System.out.println("接收到的请求: " + request.getMessage());

        try {
            String response = chatService.simpleChat(request.getMessage());
            System.out.println("=== ChatController.simpleChat 结束，返回响应 ===");
            System.out.println("响应长度: " + response.length() + " 字符");
            return response;
        } catch (Exception e) {
            System.err.println("=== ChatController.simpleChat 出错 ===");
            System.err.println("错误信息: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    /**
     * 模板化对话接口
     *
     * @param request 包含 topic 和 style 字段
     * @return AI 的响应
     */
    @PostMapping("/template")
    public String templateChat(@RequestBody TemplateChatRequest request) {
        return chatService.templateChat(request.getTopic(), request.getStyle());
    }

    /**
     * 角色扮演对话接口
     *
     * @param request 包含 role 和 question 字段
     * @return AI 的响应
     */
    @PostMapping("/roleplay")
    public String rolePlayChat(@RequestBody RolePlayRequest request) {
        return chatService.rolePlayChat(request.getRole(), request.getQuestion());
    }

    /**
     * 代码解释接口
     *
     * @param request 包含 code 和 language 字段
     * @return 代码解释
     */
    @PostMapping("/code")
    public String explainCode(@RequestBody CodeExplanationRequest request) {
        return chatService.explainCode(request.getCode(), request.getLanguage());
    }

    /**
     * 翻译接口
     *
     * @param request 包含 text 和 targetLanguage 字段
     * @return 翻译结果
     */
    @PostMapping("/translate")
    public String translate(@RequestBody TranslateRequest request) {
        return chatService.translate(request.getText(), request.getTargetLanguage());
    }

    /**
     * 文本摘要接口
     *
     * @param request 包含 text 和 maxLength 字段
     * @return 摘要文本
     */
    @PostMapping("/summarize")
    public String summarize(@RequestBody SummarizeRequest request) {
        return chatService.summarize(request.getText(), request.getMaxLength());
    }

    // ==================== 请求 DTO 类 ====================

    /**
     * 基础聊天请求
     */
    public static class ChatRequest {
        private String message;
        private boolean enableThinking = true;

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public boolean isEnableThinking() {
            return enableThinking;
        }

        public void setEnableThinking(boolean enableThinking) {
            this.enableThinking = enableThinking;
        }
    }

    /**
     * 模板化聊天请求
     */
    public static class TemplateChatRequest {
        private String topic;
        private String style;

        public String getTopic() {
            return topic;
        }

        public void setTopic(String topic) {
            this.topic = topic;
        }

        public String getStyle() {
            return style;
        }

        public void setStyle(String style) {
            this.style = style;
        }
    }

    /**
     * 角色扮演请求
     */
    public static class RolePlayRequest {
        private String role;
        private String question;

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public String getQuestion() {
            return question;
        }

        public void setQuestion(String question) {
            this.question = question;
        }
    }

    /**
     * 代码解释请求
     */
    public static class CodeExplanationRequest {
        private String code;
        private String language;

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getLanguage() {
            return language;
        }

        public void setLanguage(String language) {
            this.language = language;
        }
    }

    /**
     * 翻译请求
     */
    public static class TranslateRequest {
        private String text;
        private String targetLanguage;

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }

        public String getTargetLanguage() {
            return targetLanguage;
        }

        public void setTargetLanguage(String targetLanguage) {
            this.targetLanguage = targetLanguage;
        }
    }

    /**
     * 文本摘要请求
     */
    public static class SummarizeRequest {
        private String text;
        private int maxLength = 100; // 默认值

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }

        public int getMaxLength() {
            return maxLength;
        }

        public void setMaxLength(int maxLength) {
            this.maxLength = maxLength;
        }
    }
}
