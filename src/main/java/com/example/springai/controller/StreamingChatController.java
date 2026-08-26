package com.example.springai.controller;

import com.example.springai.service.StreamingChatService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import reactor.core.publisher.Flux;

/**
 * 流式聊天控制器 - 提供 Server-Sent Events (SSE) 接口
 *
 * SSE 是一种实现服务器推送的标准 HTTP 技术
 * 适合流式传输实时数据
 *
 * 前端可以这样使用：
 *
 * const eventSource = new EventSource('/api/chat/stream/simple');
 * eventSource.onmessage = (event) => {
 *     console.log(event.data); // 逐块显示
 * };
 */
@RestController
@RequestMapping("/api/chat/stream")
public class StreamingChatController {

    private final StreamingChatService streamingChatService;

    public StreamingChatController(StreamingChatService streamingChatService) {
        this.streamingChatService = streamingChatService;
    }

    /**
     * 简单的流式对话接口
     *
     * 这个接口使用 Server-Sent Events (SSE) 来实现流式响应
     * 客户端可以逐字看到 AI 的响应
     *
     * @param message 用户消息
     * @return SSE 发射器，用于发送流式数据
     */
    @PostMapping(value = "/simple", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamChat(@RequestParam String message) {
        // 创建 SSE 发射器，超时时间 30 秒
        SseEmitter emitter = new SseEmitter(30000L);

        // 获取流式响应
        Flux<String> flux = streamingChatService.streamChat(message);

        // 订阅流式数据
        flux.subscribe(
            item -> {
                try {
                    // 发送每个响应片段到客户端
                    emitter.send(SseEmitter.event().data(item));
                } catch (Exception e) {
                    // 发送失败时完成发射器
                    emitter.completeWithError(e);
                }
            },
            throwable -> {
                // 发生错误时完成发射器
                emitter.completeWithError(throwable);
            },
            () -> {
                // 完成时关闭发射器
                emitter.complete();
            }
        );

        return emitter;
    }

    /**
     * 替代的流式接口 - 使用请求体而不是查询参数
     *
     * @param request 聊天请求
     * @return SSE 发射器
     */
    @PostMapping(value = "/request", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamChatWithBody(@RequestBody ChatController.ChatRequest request) {
        return streamChat(request.getMessage());
    }

    /**
     * 一个简单的 HTML 示例页面，展示如何在前端使用 SSE
     *
     * 访问 http://localhost:8080/api/chat/stream/demo 可以看到演示页面
     */
    @GetMapping("/demo")
    public String streamDemo() {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <title>流式聊天演示</title>
                <style>
                    body { font-family: Arial, sans-serif; margin: 20px; }
                    #output { border: 1px solid #ccc; padding: 10px; min-height: 200px; }
                    input, button { padding: 10px; margin: 5px; }
                    button { background: #4CAF50; color: white; border: none; cursor: pointer; }
                    button:hover { background: #45a049; }
                </style>
            </head>
            <body>
                <h2>Spring AI 流式聊天演示</h2>
                <input type="text" id="message" placeholder="输入你的问题...">
                <button onclick="sendMessage()">发送</button>
                <div id="output"></div>

                <script>
                function sendMessage() {
                    const message = document.getElementById('message').value;
                    const output = document.getElementById('output');
                    output.innerHTML = '';

                    // 创建 SSE 连接
                    const eventSource = new EventSource(
                        '/api/chat/stream/simple?message=' + encodeURIComponent(message)
                    );

                    // 接收每个消息片段
                    eventSource.onmessage = (event) => {
                        output.innerHTML += event.data;
                    };

                    // 连接关闭时的处理
                    eventSource.onerror = () => {
                        eventSource.close();
                    };

                    // 连接完成时的处理
                    eventSource.addEventListener('done', () => {
                        eventSource.close();
                    });
                }
                </script>
            </body>
            </html>
            """;
    }
}