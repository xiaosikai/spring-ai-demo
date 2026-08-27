package com.example.springai;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SpringAiDemoApplicationTest {

    @Test
    void startupGuideContainsEveryFeatureAndVerificationCommand() {
        String guide = SpringAiDemoApplication.startupGuide("http://localhost:18080");

        assertTrue(guide.contains("图片理解"));
        assertTrue(guide.contains("POST /api/ai/vision"));
        assertTrue(guide.contains("文件解析与摘要"));
        assertTrue(guide.contains("POST /api/ai/document"));
        assertTrue(guide.contains("可观测性"));
        assertTrue(guide.contains("/api/monitoring/stats"));
        assertTrue(guide.contains("curl -N 'http://localhost:18080/api/chat/stream/simple?message=你好&enableThinking=true'"));
    }
}
