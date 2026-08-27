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
import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class StreamingChatServiceTest {

    private static final HttpServer HTTP_SERVER;
    private static final AtomicInteger REQUEST_COUNT = new AtomicInteger();
    private static final AtomicReference<String> LATEST_REQUEST_BODY = new AtomicReference<>();

    static {
        try {
            HTTP_SERVER = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            HTTP_SERVER.createContext("/v1/chat/completions", exchange -> {
                int requestCount = REQUEST_COUNT.incrementAndGet();
                LATEST_REQUEST_BODY.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
                String firstChunk = """
                    {"id":"test","object":"chat.completion.chunk","created":1,"model":"Qwen/Qwen3.5-27B","choices":[{"index":0,"delta":{"role":"assistant","reasoning_content":"正在思考"},"finish_reason":null}]}
                    """;
                String emptyAnswerChunk = """
                    {"id":"test","object":"chat.completion.chunk","created":1,"model":"Qwen/Qwen3.5-27B","choices":[{"index":0,"delta":{"content":""},"finish_reason":null}]}
                    """;
                String answerChunk = """
                    {"id":"test","object":"chat.completion.chunk","created":1,"model":"Qwen/Qwen3.5-27B","choices":[{"index":0,"delta":{"content":"最终答案"},"finish_reason":"stop"}]}
                    """;
                String body = requestCount == 1
                    ? "data: " + emptyAnswerChunk + "\n\ndata: " + firstChunk + "\n\ndata: [DONE]\n\n"
                    : "data: " + answerChunk + "\n\ndata: [DONE]\n\n";
                byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "text/event-stream");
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
    private StreamingChatService streamingChatService;

    @Test
    void reasoningContentAndAnswerAreEmittedSeparately() {
        REQUEST_COUNT.set(0);
        List<StreamingChatService.StreamEvent> events = streamingChatService
            .streamChat("讲一个故事", true)
            .collectList()
            .block(Duration.ofSeconds(10));

        assertEquals(2, events.size());
        assertEquals(new StreamingChatService.StreamEvent("reasoning", "正在思考"), events.get(0));
        assertEquals(new StreamingChatService.StreamEvent("answer", "最终答案"), events.get(1));
        String requestBody = LATEST_REQUEST_BODY.get();
        assertTrue(requestBody.contains("\"role\":\"system\""));
        assertTrue(requestBody.contains("默认使用简体中文回答"));
    }

    @AfterAll
    static void stopServer() {
        HTTP_SERVER.stop(0);
    }
}
