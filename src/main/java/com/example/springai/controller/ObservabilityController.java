package com.example.springai.controller;

import com.example.springai.service.ObservabilityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 可观测性监控端点
 *
 * 提供AI调用的实时监控数据
 */
@RestController
@RequestMapping("/api/monitoring")
public class ObservabilityController {

    @Autowired
    private ObservabilityService observabilityService;

    /**
     * 获取AI使用统计信息
     *
     * @return 统计数据
     */
    @GetMapping("/stats")
    public Map<String, Object> getStatistics() {
        return observabilityService.getStatistics();
    }

    /**
     * 健康检查端点
     */
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of(
            "status", "UP",
            "service", "spring-ai-demo",
            "monitoring", "enabled"
        );
    }
}