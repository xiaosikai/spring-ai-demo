package com.example.springai.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.Counter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Spring AI 可观测性配置
 *
 * 这个配置类展示了如何在Spring AI 2.0中实现可观测性：
 * 1. 自定义指标收集
 * 2. 请求计数和响应时间监控
 * 3. 成功/失败率统计
 */
@Configuration
public class ObservabilityConfig {

    /**
     * 请求计数器 - 统计AI请求总数
     */
    @Bean
    public Counter aiRequestCounter(MeterRegistry registry) {
        return Counter.builder("ai.requests.total")
            .description("AI请求总数")
            .tag("type", "chat")
            .register(registry);
    }

    /**
     * 响应时间计时器 - 记录AI调用耗时
     */
    @Bean
    public Timer aiResponseTimer(MeterRegistry registry) {
        return Timer.builder("ai.response.time")
            .description("AI响应时间")
            .tag("type", "chat")
            .register(registry);
    }

    /**
     * 错误计数器 - 统计AI调用失败次数
     */
    @Bean
    public Counter aiErrorCounter(MeterRegistry registry) {
        return Counter.builder("ai.errors.total")
            .description("AI错误总数")
            .tag("type", "chat")
            .register(registry);
    }
}
