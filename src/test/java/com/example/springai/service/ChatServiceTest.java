package com.example.springai.service;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class ChatServiceTest {

    private static final HttpServer HTTP_SERVER;
    private static final AtomicReference<String> LATEST_REQUEST_BODY = new AtomicReference<>();

    static {
        try {
            HTTP_SERVER = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            HTTP_SERVER.createContext("/v1/chat/completions", exchange -> {
                LATEST_REQUEST_BODY.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
                String body = """
                    {"id":"test","object":"chat.completion","created":1,"model":"test-model",
                     "choices":[{"index":0,"message":{"role":"assistant","content":"本地测试回复"},"finish_reason":"stop"}]}
                    """;
                byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, bytes.length);
                exchange.getResponseBody().write(bytes);
                exchange.close();
            });
            HTTP_SERVER.start();
        } catch (IOException exception) {
            throw new IllegalStateException(exception);
        }
    }

    @DynamicPropertySource
    static void openAiProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.ai.openai.api-key", () -> "test-key");
        registry.add("spring.ai.openai.base-url",
            () -> "http://127.0.0.1:" + HTTP_SERVER.getAddress().getPort() + "/v1");
    }

    @Autowired
    private ChatService chatService;

    @Test
    void simpleChatUsesConfiguredSystemPromptAndUserMessage() {
        String response = chatService.simpleChat("什么是 Spring AI？");

        assertEquals("本地测试回复", response);
        String requestBody = LATEST_REQUEST_BODY.get();
        assertTrue(requestBody.contains("\"role\":\"system\""));
        assertTrue(requestBody.contains("默认使用简体中文回答"));
        assertTrue(requestBody.contains("什么是 Spring AI？"));
    }

    @Test
    void promptTemplateCreatesParameterizedPrompt() {
        String response = chatService.templateChat("Spring AI", "通俗易懂");

        assertEquals("本地测试回复", response);
        String requestBody = LATEST_REQUEST_BODY.get();
        assertTrue(requestBody.contains("通俗易懂"));
        assertTrue(requestBody.contains("Spring AI"));
    }

    @Test
    void rolePlayUsesRoleSpecificSystemMessage() {
        String response = chatService.rolePlayChat("teacher", "什么是 Java？");

        assertEquals("本地测试回复", response);
        String requestBody = LATEST_REQUEST_BODY.get();
        assertTrue(requestBody.contains("经验丰富的老师"));
        assertTrue(requestBody.contains("什么是 Java？"));
    }

    @AfterAll
    static void stopServer() {
        HTTP_SERVER.stop(0);
    }
}
