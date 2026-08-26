package com.example.springai.service;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ChatService 测试类
 *
 * 展示如何测试 Spring AI 的功能
 * 注意：运行这些测试需要配置有效的 OPENAI_API_KEY
 *
 * 运行测试：
 * mvn test -Dspring.ai.openai.api-key=your-key-here
 *
 * 或者设置环境变量：
 * export OPENAI_API_KEY=your-key-here
 * mvn test
 */
@SpringBootTest
class ChatServiceTest {

    @Autowired
    private ChatClient chatClient;

    @Autowired
    private ChatService chatService;

    /**
     * 测试基础的 ChatClient 功能
     */
    @Test
    void testBasicChatClient() {
        // 新版本API：使用新的调用方式
        String response = chatClient.prompt()
            .user("你好，请用一句话介绍你自己。")
            .call()
            .content();

        // 验证响应
        assertNotNull(response, "响应不应该为 null");
        assertFalse(response.isEmpty(), "响应内容不应该为空");

        System.out.println("AI 回复: " + response);
    }

    /**
     * 测试简单对话功能
     */
    @Test
    void testSimpleChat() {
        String userInput = "什么是 Spring Boot？请用一句话回答。";

        String response = chatService.simpleChat(userInput);

        assertNotNull(response, "响应不应该为 null");
        assertFalse(response.isEmpty(), "响应不应该为空");

        System.out.println("简单对话测试结果: " + response);
    }

    /**
     * 测试模板化对话
     */
    @Test
    void testTemplateChat() {
        String topic = "人工智能";
        String style = "通俗易懂";

        String response = chatService.templateChat(topic, style);

        assertNotNull(response, "响应不应该为 null");
        assertFalse(response.isEmpty(), "响应不应该为空");

        System.out.println("模板对话测试结果: " + response);
    }

    /**
     * 测试角色扮演对话
     */
    @Test
    void testRolePlayChat() {
        String role = "teacher";
        String question = "什么是面向对象编程？";

        String response = chatService.rolePlayChat(role, question);

        assertNotNull(response, "响应不应该为 null");
        assertFalse(response.isEmpty(), "响应不应该为空");

        System.out.println("角色扮演测试结果: " + response);
    }

    /**
     * 测试代码解释功能
     */
    @Test
    void testExplainCode() {
        String code = "public static void main(String[] args) { System.out.println(\"Hello World!\"); }";
        String language = "Java";

        String response = chatService.explainCode(code, language);

        assertNotNull(response, "响应不应该为 null");
        assertFalse(response.isEmpty(), "响应不应该为空");

        System.out.println("代码解释测试结果: " + response);
    }

    /**
     * 测试翻译功能
     */
    @Test
    void testTranslate() {
        String text = "Hello, World!";
        String targetLanguage = "中文";

        String response = chatService.translate(text, targetLanguage);

        assertNotNull(response, "响应不应该为 null");
        assertFalse(response.isEmpty(), "响应不应该为空");

        System.out.println("翻译测试结果: " + response);
    }

    /**
     * 测试文本摘要功能
     */
    @Test
    void testSummarize() {
        String longText = """
            人工智能（Artificial Intelligence，简称 AI）是计算机科学的一个分支，
            它企图了解智能的实质，并生产出一种新的能以人类智能相似的方式做出反应的智能机器。
            该领域的研究包括机器人、语言识别、图像识别、自然语言处理和专家系统等。
            人工智能从诞生以来，理论和技术日益成熟，应用领域也不断扩大。
            """;

        String response = chatService.summarize(longText, 50);

        assertNotNull(response, "响应不应该为 null");
        assertFalse(response.isEmpty(), "响应不应该为空");
        assertTrue(response.length() <= 100, "摘要长度应该限制在大约 100 字以内");

        System.out.println("摘要测试结果: " + response);
    }

    /**
     * 性能测试 - 测试响应时间
     */
    @Test
    void testPerformance() {
        String message = "你好";

        long startTime = System.currentTimeMillis();
        String response = chatService.simpleChat(message);
        long endTime = System.currentTimeMillis();

        long duration = endTime - startTime;

        assertNotNull(response);
        System.out.println("响应时间: " + duration + "ms");

        // 验证响应时间在合理范围内（根据网络情况，这里设置为 10 秒）
        assertTrue(duration < 10000, "响应时间应该在 10 秒以内");
    }

    /**
     * 并发测试 - 测试多个并发请求
     */
    @Test
    void testConcurrentRequests() throws InterruptedException {
        String message = "你好";

        int threadCount = 3;
        Thread[] threads = new Thread[threadCount];

        for (int i = 0; i < threadCount; i++) {
            final int threadNum = i;
            threads[i] = new Thread(() -> {
                try {
                    String response = chatService.simpleChat(message + " " + threadNum);
                    assertNotNull(response);
                    System.out.println("线程 " + threadNum + " 收到响应: " + response.substring(0, Math.min(50, response.length())));
                } catch (Exception e) {
                    System.err.println("线程 " + threadNum + " 发生错误: " + e.getMessage());
                }
            });
        }

        // 启动所有线程
        for (Thread thread : threads) {
            thread.start();
        }

        // 等待所有线程完成
        for (Thread thread : threads) {
            thread.join();
        }

        System.out.println("并发测试完成，共测试了 " + threadCount + " 个并发请求");
    }
}