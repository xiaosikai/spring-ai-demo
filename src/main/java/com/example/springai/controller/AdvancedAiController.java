package com.example.springai.controller;

import com.example.springai.service.AdvancedAiService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AdvancedAiController {

    private final AdvancedAiService advancedAiService;

    public AdvancedAiController(AdvancedAiService advancedAiService) {
        this.advancedAiService = advancedAiService;
    }

    @GetMapping("/features")
    public List<Map<String, String>> features() {
        return List.of(
            feature("memory", "POST /api/ai/memory：带会话记忆的多轮对话"),
            feature("structured-output", "POST /api/ai/structured：把模型输出转换为 Java 对象"),
            feature("tool-calling", "POST /api/ai/tool：让模型调用本地 @Tool 方法"),
            feature("embedding", "POST /api/ai/embedding：文本向量化"),
            feature("rag", "POST /api/ai/rag：内存向量检索 + 提示增强"),
            feature("vision", "POST /api/ai/vision：图片理解与图片问答"),
            feature("document", "POST /api/ai/document：PDF/Office/HTML 文件解析与摘要"),
            feature("image", "POST /api/ai/image：文生图"),
            feature("tts", "POST /api/ai/speech：文本转语音"),
            feature("transcription", "POST /api/ai/transcription：音频转文字"),
            feature("moderation", "POST /api/ai/moderation：内容审查"),
            feature("observability", "GET /api/monitoring/stats：AI 请求、耗时与错误指标")
        );
    }

    @PostMapping("/memory")
    public AdvancedAiService.ConversationMessage chatWithMemory(@RequestBody MemoryRequest request) {
        return new AdvancedAiService.ConversationMessage(
            "assistant",
            advancedAiService.chatWithMemory(request.conversationId(), request.message())
        );
    }

    @GetMapping("/memory/{conversationId}")
    public List<AdvancedAiService.ConversationMessage> history(@PathVariable String conversationId) {
        return advancedAiService.conversationHistory(conversationId);
    }

    @DeleteMapping("/memory/{conversationId}")
    public Map<String, String> clearHistory(@PathVariable String conversationId) {
        advancedAiService.clearConversation(conversationId);
        return Map.of("status", "cleared");
    }

    @PostMapping("/structured")
    public AdvancedAiService.StudyPlan structuredOutput(@RequestBody StructuredRequest request) {
        return advancedAiService.structuredOutput(request.topic(), request.days());
    }

    @PostMapping("/tool")
    public Map<String, String> toolCalling(@RequestBody ToolRequest request) {
        return Map.of("answer", advancedAiService.toolCalling(request.question()));
    }

    @PostMapping("/embedding")
    public AdvancedAiService.EmbeddingResult embed(@RequestBody EmbeddingRequest request) {
        return advancedAiService.embed(request.inputs());
    }

    @PostMapping("/rag")
    public AdvancedAiService.RagResult rag(@RequestBody RagRequest request) {
        if (request.documents() != null && !request.documents().isEmpty()) {
            advancedAiService.ingestDocuments(request.documents());
        }
        return advancedAiService.retrieveAugmentedAnswer(request.question(), request.topK());
    }

    @PostMapping(value = "/vision", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AdvancedAiService.VisionResult vision(
        @RequestParam("file") MultipartFile file,
        @RequestParam(defaultValue = "请描述这张图片的关键内容。") String question
    ) throws IOException {
        return advancedAiService.analyzeImage(toResource(file), file.getContentType() == null
            ? MediaType.APPLICATION_OCTET_STREAM
            : MediaType.parseMediaType(file.getContentType()), question);
    }

    @PostMapping(value = "/document", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AdvancedAiService.DocumentParsingResult document(
        @RequestParam("file") MultipartFile file,
        @RequestParam(defaultValue = "false") boolean summarize,
        @RequestParam(defaultValue = "请用中文简洁总结这份文档。") String question
    ) throws IOException {
        return summarize
            ? advancedAiService.summarizeDocument(toResource(file), question)
            : advancedAiService.parseDocument(toResource(file));
    }

    @PostMapping("/image")
    public AdvancedAiService.ImageResult image(@RequestBody ImageRequest request) {
        return advancedAiService.generateImage(request.prompt());
    }

    @PostMapping(value = "/speech", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public ResponseEntity<byte[]> speech(@RequestBody SpeechRequest request) {
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType("audio/mpeg"))
            .body(advancedAiService.synthesizeSpeech(request.text()));
    }

    @PostMapping(value = "/transcription", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, String> transcription(@RequestParam("file") MultipartFile file) throws IOException {
        ByteArrayResource resource = new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return file.getOriginalFilename();
            }
        };
        return Map.of("text", advancedAiService.transcribe(resource));
    }

    @PostMapping("/moderation")
    public AdvancedAiService.ModerationResult moderation(@RequestBody ModerationRequest request) {
        return advancedAiService.moderate(request.input());
    }

    private Map<String, String> feature(String name, String description) {
        return Map.of("name", name, "description", description);
    }

    private ByteArrayResource toResource(MultipartFile file) throws IOException {
        return new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return file.getOriginalFilename();
            }
        };
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleAiFailure(Exception exception) {
        String message = exception.getMessage() == null ? "AI 服务调用失败" : exception.getMessage();
        return ResponseEntity.badRequest().body(Map.of(
            "error", "AI_SERVICE_ERROR",
            "message", message,
            "hint", "请检查模型、音色和服务商是否支持当前能力"
        ));
    }

    public record MemoryRequest(String conversationId, String message) {
    }

    public record StructuredRequest(String topic, int days) {
    }

    public record ToolRequest(String question) {
    }

    public record EmbeddingRequest(List<String> inputs) {
    }

    public record RagRequest(List<String> documents, String question, int topK) {
    }

    public record ImageRequest(String prompt) {
    }

    public record SpeechRequest(String text) {
    }

    public record ModerationRequest(String input) {
    }
}
