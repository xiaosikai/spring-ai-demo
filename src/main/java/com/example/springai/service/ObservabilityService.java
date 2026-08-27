package com.example.springai.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Spring AI 可观测性服务
 *
 * 展示Spring AI 2.0中的可观测性最佳实践：
 * 1. 请求指标监控
 * 2. Token使用统计
 * 3. 错误追踪
 * 4. 性能监控
 */
@Service
public class ObservabilityService {

    private final MeterRegistry registry;
    private final ConcurrentHashMap<String, AtomicLong> modelUsageStats = new ConcurrentHashMap<>();

    public ObservabilityService(MeterRegistry registry) {
        this.registry = registry;
        initializeMetrics();
    }

    /**
     * 初始化自定义指标
     */
    private void initializeMetrics() {
        // 模型使用次数统计
        Gauge.builder("ai.model.usage", modelUsageStats, map -> map.values().stream().mapToLong(AtomicLong::get).sum())
            .description("AI模型使用次数")
            .tag("type", "model_usage")
            .register(registry);
    }

    /**
     * 记录AI请求指标
     */
    public void recordAiRequest(String modelName, String operation, long durationMs, boolean success) {
        // 请求计数
        Counter.builder("ai.requests.total")
            .description("AI请求总数")
            .tag("model", modelName)
            .tag("operation", operation)
            .tag("status", success ? "success" : "error")
            .register(registry)
            .increment();

        // 响应时间
        Timer.builder("ai.response.time")
            .description("AI响应时间")
            .tag("model", modelName)
            .tag("operation", operation)
            .register(registry)
            .record(durationMs, java.util.concurrent.TimeUnit.MILLISECONDS);

        // 模型使用统计
        modelUsageStats.computeIfAbsent(modelName, k -> new AtomicLong(0)).incrementAndGet();

        if (!success) {
            // 错误计数
            Counter.builder("ai.errors.total")
                .description("AI错误总数")
                .tag("model", modelName)
                .tag("operation", operation)
                .register(registry)
                .increment();
        }
    }

    /**
     * 记录Token使用情况
     */
    public void recordTokenUsage(String modelName, int promptTokens, int completionTokens) {
        // 输入Token计数
        Counter.builder("ai.tokens.prompt")
            .description("输入Token总数")
            .tag("model", modelName)
            .register(registry)
            .increment(promptTokens);

        // 输出Token计数
        Counter.builder("ai.tokens.completion")
            .description("输出Token总数")
            .tag("model", modelName)
            .register(registry)
            .increment(completionTokens);

        // 总Token计数
        Counter.builder("ai.tokens.total")
            .description("总Token数")
            .tag("model", modelName)
            .register(registry)
            .increment(promptTokens + completionTokens);
    }

    /**
     * 记录流式请求指标
     */
    public void recordStreamingRequest(String modelName, int chunkCount, long durationMs) {
        // 流式请求计数
        Counter.builder("ai.streaming.requests")
            .description("流式请求总数")
            .tag("model", modelName)
            .register(registry)
            .increment();

        // 平均chunk大小
        Gauge.builder("ai.streaming.chunks", () -> chunkCount)
            .description("流式响应chunk数量")
            .tag("model", modelName)
            .register(registry);

        // 流式响应时间
        Timer.builder("ai.streaming.duration")
            .description("流式响应时间")
            .tag("model", modelName)
            .register(registry)
            .record(durationMs, java.util.concurrent.TimeUnit.MILLISECONDS);
    }

    /**
     * 获取当前统计数据
     */
    public java.util.Map<String, Object> getStatistics() {
        List<java.util.Map<String, Object>> metrics = new ArrayList<>();
        registry.getMeters().stream()
            .filter(meter -> meter.getId().getName().startsWith("ai."))
            .forEach(meter -> {
                java.util.Map<String, Object> snapshot = new LinkedHashMap<>();
                snapshot.put("name", meter.getId().getName());
                snapshot.put("type", meter.getId().getType().toString().toLowerCase());
                snapshot.put("tags", new LinkedHashMap<>(meter.getId().getTags().stream()
                    .collect(java.util.stream.Collectors.toMap(
                        io.micrometer.core.instrument.Tag::getKey,
                        io.micrometer.core.instrument.Tag::getValue,
                        (left, right) -> left,
                        LinkedHashMap::new
                    ))));
                snapshot.put("value", readMeter(meter));
                metrics.add(snapshot);
            });

        java.util.Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("metricCount", metrics.size());
        stats.put("metrics", metrics);
        return stats;
    }

    private Object readMeter(io.micrometer.core.instrument.Meter meter) {
        if (meter instanceof Counter counter) {
            return counter.count();
        }
        if (meter instanceof Timer timer) {
            return java.util.Map.of(
                "count", timer.count(),
                "meanMs", timer.mean(TimeUnit.MILLISECONDS),
                "totalMs", timer.totalTime(TimeUnit.MILLISECONDS)
            );
        }
        if (meter instanceof Gauge gauge) {
            return gauge.value();
        }
        if (meter instanceof io.micrometer.core.instrument.DistributionSummary summary) {
            return java.util.Map.of(
                "count", summary.count(),
                "mean", summary.mean(),
                "max", summary.max()
            );
        }
        return null;
    }
}
