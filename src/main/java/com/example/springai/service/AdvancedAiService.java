package com.example.springai.service;

import com.example.springai.tools.LearningTools;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.audio.tts.TextToSpeechPrompt;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.moderation.ModerationModel;
import org.springframework.ai.moderation.ModerationPrompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.core.io.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.MimeType;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CopyOnWriteArrayList;
import java.nio.charset.StandardCharsets;

@Service
public class AdvancedAiService {

    private final ChatClient chatClient;
    private final ChatModel chatModel;
    private final ChatMemory chatMemory;
    private final LearningTools learningTools;
    private final EmbeddingModel embeddingModel;
    private final ImageModel imageModel;
    private final TextToSpeechModel textToSpeechModel;
    private final TranscriptionModel transcriptionModel;
    private final ModerationModel moderationModel;
    private final ObservabilityService observabilityService;
    private final String chatModelName;
    private final String embeddingModelName;
    private final String imageModelName;
    private final String speechModelName;
    private final String transcriptionModelName;
    private final String moderationModelName;
    private final String visionModelName;
    private final List<KnowledgeEntry> knowledgeBase = new CopyOnWriteArrayList<>();

    public AdvancedAiService(
        ChatClient chatClient,
        ChatModel chatModel,
        ChatMemory chatMemory,
        LearningTools learningTools,
        EmbeddingModel embeddingModel,
        ImageModel imageModel,
        TextToSpeechModel textToSpeechModel,
        TranscriptionModel transcriptionModel,
        ModerationModel moderationModel,
        ObservabilityService observabilityService,
        @Value("${spring.ai.openai.chat.model}") String chatModelName,
        @Value("${spring.ai.openai.embedding.model}") String embeddingModelName,
        @Value("${spring.ai.openai.image.model}") String imageModelName,
        @Value("${spring.ai.openai.audio.speech.model}") String speechModelName,
        @Value("${spring.ai.openai.audio.transcription.model}") String transcriptionModelName,
        @Value("${spring.ai.openai.moderation.model}") String moderationModelName,
        @Value("${app.ai.vision-model}") String visionModelName
    ) {
        this.chatClient = chatClient;
        this.chatModel = chatModel;
        this.chatMemory = chatMemory;
        this.learningTools = learningTools;
        this.embeddingModel = embeddingModel;
        this.imageModel = imageModel;
        this.textToSpeechModel = textToSpeechModel;
        this.transcriptionModel = transcriptionModel;
        this.moderationModel = moderationModel;
        this.observabilityService = observabilityService;
        this.chatModelName = chatModelName;
        this.embeddingModelName = embeddingModelName;
        this.imageModelName = imageModelName;
        this.speechModelName = speechModelName;
        this.transcriptionModelName = transcriptionModelName;
        this.moderationModelName = moderationModelName;
        this.visionModelName = visionModelName;
    }

    public String chatWithMemory(String conversationId, String message) {
        return observe("chat-memory", chatModelName, () -> chatClient.prompt()
            .system("你是 Spring AI 学习助手。回答时优先利用会话历史，不确定就明确说明。")
            .user(message)
            .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, conversationId))
            .advisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
            .call()
            .content());
    }

    public List<ConversationMessage> conversationHistory(String conversationId) {
        return chatMemory.get(conversationId).stream()
            .map(message -> new ConversationMessage(message.getMessageType().getValue(), message.getText()))
            .toList();
    }

    public void clearConversation(String conversationId) {
        chatMemory.clear(conversationId);
    }

    public StudyPlan structuredOutput(String topic, int days) {
        return observe("structured-output", chatModelName, () -> chatClient.prompt()
            .system("你是课程设计师。只输出符合要求的结构化学习计划。")
            .user("请为主题「%s」设计 %d 天学习计划。每个阶段包含标题、重点和一个动手练习。".formatted(topic, days))
            .call()
            .entity(StudyPlan.class));
    }

    public String toolCalling(String question) {
        return observe("tool-calling", chatModelName, () -> chatClient.prompt()
            .system("必要时调用可用工具，并清楚说明你使用了哪个工具以及参数。")
            .user(question)
            .tools(learningTools)
            .call()
            .content());
    }

    public EmbeddingResult embed(List<String> inputs) {
        return observe("embedding", embeddingModelName, () -> {
            List<float[]> vectors = embeddingModel.embed(inputs);
            return new EmbeddingResult(inputs, vectors.stream().map(v -> v.length).toList());
        });
    }

    public synchronized void ingestDocuments(List<String> documents) {
        List<Document> parsedDocuments = documents.stream()
            .map(text -> Document.builder()
                .id(UUID.nameUUIDFromBytes(text.getBytes(StandardCharsets.UTF_8)).toString())
                .text(text)
                .build())
            .toList();
        observe("rag-ingest", embeddingModelName, () -> {
            List<float[]> vectors = embeddingModel.embed(parsedDocuments.stream().map(Document::getText).toList());
            for (int index = 0; index < parsedDocuments.size(); index++) {
                String id = parsedDocuments.get(index).getId();
                String text = parsedDocuments.get(index).getText();
                KnowledgeEntry previous = knowledgeBase.stream()
                    .filter(entry -> id.equals(entry.id()))
                    .findFirst()
                    .orElse(null);
                if (previous != null) {
                    knowledgeBase.remove(previous);
                }
                knowledgeBase.add(new KnowledgeEntry(id, text, vectors.get(index)));
            }
            return null;
        });
    }

    public RagResult retrieveAugmentedAnswer(String question, int topK) {
        return observe("rag-retrieve", chatModelName, () -> {
            float[] questionVector = embeddingModel.embed(question);
            List<RetrievedDocument> documents = knowledgeBase.stream()
                .map(entry -> new RetrievedDocument(entry.text(), cosine(entry.vector(), questionVector)))
                .sorted(Comparator.comparingDouble(RetrievedDocument::score).reversed())
                .limit(Math.max(1, topK))
                .toList();

            String context = documents.stream()
                .map(RetrievedDocument::text)
                .reduce("", (left, right) -> left + "\n---\n" + right);
            String answer = chatClient.prompt()
                .system("只根据参考资料回答；资料不足时明确说明，不要编造。")
                .user("问题：%s\n\n参考资料：%s".formatted(question, context))
                .call()
                .content();
            return new RagResult(documents, answer);
        });
    }

    public ImageResult generateImage(String prompt) {
        return observe("image-generation", imageModelName, () -> {
            var image = imageModel.call(new ImagePrompt(prompt)).getResult().getOutput();
            return new ImageResult(image.getUrl(), image.getB64Json());
        });
    }

    public byte[] synthesizeSpeech(String text) {
        return observe("text-to-speech", speechModelName, () ->
            textToSpeechModel.call(new TextToSpeechPrompt(text)).getResult().getOutput());
    }

    public String transcribe(Resource audio) {
        return observe("audio-transcription", transcriptionModelName, () ->
            transcriptionModel.call(new AudioTranscriptionPrompt(audio)).getResult().getOutput());
    }

    public ModerationResult moderate(String input) {
        return observe("moderation", moderationModelName, () -> {
            var result = moderationModel.call(new ModerationPrompt(input)).getResult().getOutput().getResults().get(0);
            return new ModerationResult(result.isFlagged(), result.getCategories(), result.getCategoryScores());
        });
    }

    public VisionResult analyzeImage(Resource image, MimeType mimeType, String question) {
        return observe("image-understanding", visionModelName, () -> {
            UserMessage userMessage = UserMessage.builder()
                .text(question)
                .media(new Media(mimeType, image))
                .build();
            ChatOptions options = OpenAiChatOptions.builder()
                .model(visionModelName)
                .build();
            ChatResponse response = chatModel.call(new Prompt(
                List.of(new SystemMessage("你是可靠的图像分析助手。请基于图片内容准确回答。"), userMessage),
                options
            ));
            return new VisionResult(response.getResult().getOutput().getText(), visionModelName);
        });
    }

    public DocumentParsingResult parseDocument(Resource document) {
        return observe("document-parsing", "apache-tika", () -> {
            List<Document> documents = new TikaDocumentReader(document).get();
            if (documents.isEmpty()) {
                return new DocumentParsingResult("", 0, Map.of(), null);
            }

            Document parsed = documents.get(0);
            String text = parsed.getText() == null ? "" : parsed.getText().stripTrailing();
            return new DocumentParsingResult(text, text.length(), parsed.getMetadata(), null);
        });
    }

    public DocumentParsingResult summarizeDocument(Resource document, String question) {
        DocumentParsingResult parsed = parseDocument(document);
        String sourceText = parsed.text().length() > 12000 ? parsed.text().substring(0, 12000) : parsed.text();
        String answer = observe("document-summary", chatModelName, () -> chatClient.prompt()
            .system("你只根据用户提供的文档内容回答；如果文档没有答案，请明确说明。")
            .user("问题：%s\n\n文档内容：\n%s".formatted(question, sourceText))
            .call()
            .content());
        return new DocumentParsingResult(parsed.text(), parsed.characterCount(), parsed.metadata(), answer);
    }

    private double cosine(float[] left, float[] right) {
        double dotProduct = 0.0;
        double leftNorm = 0.0;
        double rightNorm = 0.0;
        for (int index = 0; index < left.length; index++) {
            dotProduct += left[index] * right[index];
            leftNorm += left[index] * left[index];
            rightNorm += right[index] * right[index];
        }
        double denominator = Math.sqrt(leftNorm) * Math.sqrt(rightNorm);
        return denominator == 0 ? 0.0 : dotProduct / denominator;
    }

    private <T> T observe(String operation, String model, Callable<T> action) {
        long startTime = System.nanoTime();
        try {
            T result = action.call();
            observabilityService.recordAiRequest(model, operation, duration(startTime), true);
            return result;
        } catch (Exception error) {
            observabilityService.recordAiRequest(model, operation, duration(startTime), false);
            throw error instanceof RuntimeException runtimeError ? runtimeError : new IllegalStateException(error);
        }
    }

    private long duration(long startTime) {
        return (long) ((System.nanoTime() - startTime) / 1_000_000.0);
    }

    public record ConversationMessage(String role, String content) {
    }

    public record StudyPlan(String topic, int totalDays, List<StudyStage> stages) {
    }

    public record StudyStage(int day, String title, List<String> keyPoints, String exercise) {
    }

    public record EmbeddingResult(List<String> inputs, List<Integer> dimensions) {
    }

    public record RetrievedDocument(String text, double score) {
    }

    public record RagResult(List<RetrievedDocument> documents, String answer) {
    }

    public record ImageResult(String url, String base64Image) {
    }

    public record ModerationResult(boolean flagged, Object categories, Object categoryScores) {
    }

    public record VisionResult(String answer, String model) {
    }

    public record DocumentParsingResult(String text, int characterCount, Map<String, Object> metadata, String answer) {
    }

    private record KnowledgeEntry(String id, String text, float[] vector) {
    }
}
