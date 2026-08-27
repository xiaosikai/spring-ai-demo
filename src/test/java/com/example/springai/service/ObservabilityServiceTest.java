package com.example.springai.service;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ObservabilityServiceTest {

    @Test
    void statisticsKeepMeterTagsAndTimerValuesSeparate() {
        var registry = new SimpleMeterRegistry();
        var service = new ObservabilityService(registry);

        service.recordAiRequest("chat-model", "vision", 12, true);
        service.recordAiRequest("embedding-model", "embedding", 20, false);

        var statistics = service.getStatistics();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> metrics = (List<Map<String, Object>>) statistics.get("metrics");

        assertEquals(metrics.size(), statistics.get("metricCount"));
        assertTrue(metrics.stream().anyMatch(metric ->
            metric.get("name").equals("ai.requests.total")
                && metric.get("tags").equals(Map.of("model", "chat-model", "operation", "vision", "status", "success"))
        ));
        assertTrue(metrics.stream().anyMatch(metric ->
            metric.get("name").equals("ai.errors.total")
                && metric.get("tags").equals(Map.of("model", "embedding-model", "operation", "embedding"))
        ));
    }
}
