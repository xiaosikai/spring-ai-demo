package com.example.springai.service;

import com.example.springai.tools.LearningTools;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.audio.tts.TextToSpeechPrompt;
import org.springframework.ai.audio.tts.TextToSpeechResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.image.Image;
import org.springframework.ai.image.ImageGeneration;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.moderation.Moderation;
import org.springframework.ai.moderation.ModerationModel;
import org.springframework.ai.moderation.ModerationPrompt;
import org.springframework.ai.moderation.ModerationResponse;
import org.springframework.ai.moderation.ModerationResult;
import org.springframework.ai.moderation.Generation;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdvancedAiServiceTest {

    private ChatClient chatClient;
    private ChatModel chatModel;
    private ChatMemory chatMemory;
    private EmbeddingModel embeddingModel;
    private AdvancedAiService service;

    @BeforeEach
    void setUp() {
        chatClient = mock(ChatClient.class);
        chatModel = mock(ChatModel.class);
        chatMemory = mock(ChatMemory.class);
        embeddingModel = mock(EmbeddingModel.class);
        service = newService(
            mock(ImageModel.class),
            mock(TextToSpeechModel.class),
            mock(TranscriptionModel.class),
            mock(ModerationModel.class)
        );
    }

    private AdvancedAiService newService(
        ImageModel imageModel,
        TextToSpeechModel speechModel,
        TranscriptionModel transcriptionModel,
        ModerationModel moderationModel
    ) {
        return new AdvancedAiService(
            chatClient,
            chatModel,
            chatMemory,
            new LearningTools(),
            embeddingModel,
            imageModel,
            speechModel,
            transcriptionModel,
            moderationModel,
            mock(ObservabilityService.class),
            "chat-model",
            "embedding-model",
            "image-model",
            "speech-model",
            "transcription-model",
            "moderation-model",
            "vision-model"
        );
    }

    @Test
    void memoryHistoryUsesSpringAiMessages() {
        var userMessage = mock(org.springframework.ai.chat.messages.UserMessage.class);
        var assistantMessage = mock(org.springframework.ai.chat.messages.AssistantMessage.class);
        when(userMessage.getMessageType()).thenReturn(org.springframework.ai.chat.messages.MessageType.USER);
        when(userMessage.getText()).thenReturn("我叫小明");
        when(assistantMessage.getMessageType()).thenReturn(org.springframework.ai.chat.messages.MessageType.ASSISTANT);
        when(assistantMessage.getText()).thenReturn("已记住");
        when(chatMemory.get("chat-1")).thenReturn(List.of(userMessage, assistantMessage));

        var history = service.conversationHistory("chat-1");

        assertEquals(2, history.size());
        assertEquals(new AdvancedAiService.ConversationMessage("user", "我叫小明"), history.get(0));
        assertEquals(new AdvancedAiService.ConversationMessage("assistant", "已记住"), history.get(1));
    }

    @Test
    void ragRanksDocumentsByCosineSimilarity() {
        when(embeddingModel.embed(List.of("Spring AI 提供ChatClient。", "今天天气很好。")))
            .thenReturn(List.of(new float[]{1, 0}, new float[]{0, 1}));
        when(embeddingModel.embed("什么是ChatClient？")).thenReturn(new float[]{1, 0});

        var requestSpec = mock(ChatClient.ChatClientRequestSpec.class);
        var callSpec = mock(ChatClient.CallResponseSpec.class);
        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.system(anyString())).thenReturn(requestSpec);
        when(requestSpec.user(anyString())).thenReturn(requestSpec);
        when(requestSpec.call()).thenReturn(callSpec);
        when(callSpec.content()).thenReturn("ChatClient 是 Spring AI 的聊天客户端。");

        service.ingestDocuments(List.of("Spring AI 提供ChatClient。", "今天天气很好。"));
        var result = service.retrieveAugmentedAnswer("什么是ChatClient？", 1);

        assertEquals("ChatClient 是 Spring AI 的聊天客户端。", result.answer());
        assertEquals(1, result.documents().size());
        assertEquals("Spring AI 提供ChatClient。", result.documents().get(0).text());
        assertEquals(1.0, result.documents().get(0).score(), 0.000001);
    }

    @Test
    void imageAndSpeechUseDedicatedSpringAiModels() {
        ImageModel imageModel = mock(ImageModel.class);
        TextToSpeechModel speechModel = mock(TextToSpeechModel.class);
        AdvancedAiService dedicatedService = newService(
            imageModel, speechModel, mock(TranscriptionModel.class), mock(ModerationModel.class)
        );

        Image image = new Image("https://example.test/image.png", null);
        ImageGeneration generation = new ImageGeneration(image);
        when(imageModel.call(any(ImagePrompt.class))).thenReturn(new ImageResponse(List.of(generation)));
        TextToSpeechResponse speechResponse = mock(TextToSpeechResponse.class);
        when(speechResponse.getResult()).thenReturn(new org.springframework.ai.audio.tts.Speech("audio-bytes".getBytes()));
        when(speechModel.call(any(TextToSpeechPrompt.class))).thenReturn(speechResponse);

        assertEquals("https://example.test/image.png", dedicatedService.generateImage("一只学习 AI 的猫").url());
        assertArrayEquals("audio-bytes".getBytes(), dedicatedService.synthesizeSpeech("你好"));
        verify(imageModel).call(any(ImagePrompt.class));
        verify(speechModel).call(any(TextToSpeechPrompt.class));
    }

    @Test
    void transcriptionAndModerationUseDedicatedSpringAiModels() {
        TranscriptionModel transcriptionModel = mock(TranscriptionModel.class);
        ModerationModel moderationModel = mock(ModerationModel.class);
        AdvancedAiService dedicatedService = newService(
            mock(ImageModel.class), mock(TextToSpeechModel.class), transcriptionModel, moderationModel
        );

        AudioTranscriptionResponse transcriptionResponse = mock(AudioTranscriptionResponse.class);
        var transcriptionResult = mock(org.springframework.ai.audio.transcription.AudioTranscription.class);
        when(transcriptionResult.getOutput()).thenReturn("你好");
        when(transcriptionResponse.getResult()).thenReturn(transcriptionResult);
        when(transcriptionModel.call(any(AudioTranscriptionPrompt.class))).thenReturn(transcriptionResponse);

        ModerationResponse moderationResponse = mock(ModerationResponse.class);
        Generation moderationGeneration = mock(Generation.class);
        ModerationResult moderationResult = ModerationResult.builder().flagged(false).build();
        Moderation moderation = Moderation.builder()
            .id("moderation-id")
            .model("test-moderation")
            .results(List.of(moderationResult))
            .build();
        when(moderationGeneration.getOutput()).thenReturn(moderation);
        when(moderationResponse.getResult()).thenReturn(moderationGeneration);
        when(moderationModel.call(any(ModerationPrompt.class))).thenReturn(moderationResponse);

        assertEquals("你好", dedicatedService.transcribe(mock(Resource.class)));
        assertFalse(dedicatedService.moderate("正常内容").flagged());
        verify(transcriptionModel).call(any(AudioTranscriptionPrompt.class));
        verify(moderationModel).call(any(ModerationPrompt.class));
    }

    @Test
    void embeddingResultReportsDimensionsWithoutExposingVectors() {
        when(embeddingModel.embed(List.of("你好", "Spring AI"))).thenReturn(List.of(new float[4], new float[4]));

        var result = service.embed(List.of("你好", "Spring AI"));

        assertEquals(List.of("你好", "Spring AI"), result.inputs());
        assertEquals(List.of(4, 4), result.dimensions());
    }

    @Test
    void documentTextCanBeUsedForEmbeddingInput() {
        var document = Document.builder().text("Spring AI").build();

        assertInstanceOf(String.class, document.getText());
        assertEquals("Spring AI", document.getText());
    }

    @Test
    void parseDocumentExtractsSpringAiDocumentText() {
        var resource = new org.springframework.core.io.ByteArrayResource("Spring AI 文档".getBytes()) {
            @Override
            public String getFilename() {
                return "spring-ai.txt";
            }
        };

        var result = service.parseDocument(resource);

        assertEquals("Spring AI 文档", result.text());
        assertEquals(12, result.characterCount());
    }

    @Test
    void imageUnderstandingUsesMultimodalPromptAndVisionModel() {
        var chatResponse = mock(ChatResponse.class);
        var generation = mock(org.springframework.ai.chat.model.Generation.class);
        var assistantMessage = mock(AssistantMessage.class);
        when(chatModel.call(any(Prompt.class))).thenReturn(chatResponse);
        when(chatResponse.getResult()).thenReturn(generation);
        when(generation.getOutput()).thenReturn(assistantMessage);
        when(assistantMessage.getText()).thenReturn("这是一张图片");

        var result = service.analyzeImage(mock(Resource.class), MediaType.IMAGE_PNG, "图片里有什么？");

        assertEquals("这是一张图片", result.answer());
        assertEquals("vision-model", result.model());
        verify(chatModel).call(any(Prompt.class));
    }
}
