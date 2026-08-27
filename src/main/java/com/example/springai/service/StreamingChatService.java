package com.example.springai.service;

import com.openai.client.OpenAIClientImpl;
import com.openai.core.ClientOptions;
import com.openai.core.JsonValue;
import com.openai.core.http.StreamResponse;
import com.openai.models.chat.completions.ChatCompletionChunk;
import com.openai.models.chat.completions.ChatCompletionCreateParams;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.http.okhttp.SpringAiOpenAiHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;
import reactor.core.scheduler.Schedulers;

@Service
public class StreamingChatService {

    private final OpenAIClientImpl openAiClient;
    private final OpenAiChatOptions chatOptions;
    private final int thinkingBudget;
    private final String systemPrompt;

    public StreamingChatService(
        OpenAiChatModel chatModel,
        @Value("${spring.ai.openai.api-key}") String apiKey,
        @Value("${spring.ai.openai.base-url}") String baseUrl,
        @Value("${spring.ai.openai.chat.extra-body.thinking_budget:256}") int thinkingBudget,
        @Value("${spring.ai.openai.chat.system-prompt:}") String systemPrompt
    ) {
        ClientOptions clientOptions = ClientOptions.builder()
            .httpClient(SpringAiOpenAiHttpClient.builder().build())
            .baseUrl(baseUrl)
            .apiKey(apiKey)
            .build();
        this.openAiClient = new OpenAIClientImpl(clientOptions);
        this.chatOptions = chatModel.getOptions();
        this.thinkingBudget = thinkingBudget;
        this.systemPrompt = systemPrompt;
    }

    public Flux<StreamEvent> streamChat(String userInput, boolean enableThinking) {
        ChatCompletionCreateParams.Builder requestBuilder = ChatCompletionCreateParams.builder()
            .model(chatOptions.getModel())
            .maxTokens(chatOptions.getMaxTokens())
            .temperature(chatOptions.getTemperature())
            .putAdditionalBodyProperty("enable_thinking", JsonValue.from(enableThinking));

        if (!systemPrompt.isBlank()) {
            requestBuilder.addSystemMessage(systemPrompt);
        }
        requestBuilder.addUserMessage(userInput);

        if (enableThinking) {
            requestBuilder.putAdditionalBodyProperty("thinking_budget", JsonValue.from(thinkingBudget));
        }

        return Flux.<StreamEvent>create(sink -> {
            boolean hasAnswer = emitStreamEvents(requestBuilder.build(), sink);
            if (enableThinking && !hasAnswer) {
                ChatCompletionCreateParams fallbackRequest = requestBuilder
                    .putAdditionalBodyProperty("enable_thinking", JsonValue.from(false))
                    .removeAdditionalBodyProperty("thinking_budget")
                    .build();
                emitStreamEvents(fallbackRequest, sink);
            }
            sink.complete();
        }).subscribeOn(Schedulers.boundedElastic());
    }

    private boolean emitStreamEvents(ChatCompletionCreateParams request, FluxSink<StreamEvent> sink) {
        try (StreamResponse<ChatCompletionChunk> response = openAiClient.chat()
            .completions()
            .createStreaming(request)) {

            boolean[] hasAnswer = { false };
            response.stream().forEach(chunk -> {
                if (chunk.choices().isEmpty()) {
                    return;
                }

                ChatCompletionChunk.Choice.Delta delta = chunk.choices().get(0).delta();
                String reasoning = additionalText(delta, "reasoning_content");
                if (reasoning != null) {
                    sink.next(new StreamEvent("reasoning", reasoning));
                }

                String answer = delta.content().orElse(null);
                if (answer != null) {
                    if (!answer.isBlank()) {
                        hasAnswer[0] = true;
                    }
                    if (hasAnswer[0]) {
                        sink.next(new StreamEvent("answer", answer));
                    }
                }
            });
            return hasAnswer[0];
        } catch (Exception exception) {
            sink.error(exception);
            return true;
        }
    }

    private String additionalText(ChatCompletionChunk.Choice.Delta delta, String name) {
        JsonValue value = delta._additionalProperties().get(name);
        return value == null ? null : value.convert(String.class);
    }

    public record StreamEvent(String type, String content) {
    }
}
