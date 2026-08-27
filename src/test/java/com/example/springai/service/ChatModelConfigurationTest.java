package com.example.springai.service;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

@SpringBootTest(properties = "spring.ai.openai.api-key=test-key")
class ChatModelConfigurationTest {

    @Autowired
    private ChatModel chatModel;

    @Test
    void qwenThinkingModeIsDisabled() {
        OpenAiChatOptions options = assertInstanceOf(OpenAiChatOptions.class, chatModel.getDefaultOptions());

        assertEquals(Map.of("enable_thinking", false, "thinking_budget", 512), options.getExtraBody());
        assertEquals(8000, options.getMaxTokens());
        assertEquals("Qwen/Qwen3.5-27B", options.getModel());
    }
}
