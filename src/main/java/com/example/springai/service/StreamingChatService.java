package com.example.springai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;

/**
 * 流式对话服务 - 展示如何使用流式响应
 *
 * 流式响应的优势：
 * 1. 更好的用户体验 - 可以逐字显示响应
 * 2. 降低首字节延迟 - 不需要等待完整响应
 * 3. 更适合长文本生成 - 用户可以看到实时进度
 *
 * 技术实现：
 * - 使用 Reactor（响应式编程）
 * - 支持订阅者模式处理流式数据
 */
@Service
public class StreamingChatService {

    private final ChatClient chatClient;

    public StreamingChatService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    /**
     * 流式对话方法
     *
     * 这个方法返回一个 Flux，订阅者可以逐个接收响应片段
     *
     * @param userInput 用户输入
     * @return 响应式流，可以订阅获取流式响应
     */
    public Flux<String> streamChat(String userInput) {
        // 新版本API：使用ChatClient的stream方法
        return chatClient.prompt()
            .user(userInput)
            .stream()
            .content();
    }
}