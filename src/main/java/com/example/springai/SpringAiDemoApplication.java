package com.example.springai;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.Environment;

/**
 * Spring AI 示例项目主应用类
 *
 * 这是一个学习 Spring AI 框架的示例项目，展示了常用的 AI 功能：
 * - 简单的对话交互
 * - 角色扮演对话
 * - 流式响应
 * - 可观测性监控
 *
 * @author Spring AI 学习者
 * @version 2.0.0
 */
@SpringBootApplication
public class SpringAiDemoApplication implements ApplicationRunner {

    private final Environment environment;

    public SpringAiDemoApplication(Environment environment) {
        this.environment = environment;
    }

    public static void main(String[] args) {
        SpringApplication.run(SpringAiDemoApplication.class, args);
    }

    @Override
    public void run(ApplicationArguments args) {
        String port = environment.getProperty("server.port", "8080");
        String baseUrl = "http://localhost:" + port;

        System.out.println("========================================");
        System.out.println("🚀 Spring AI 2.0 示例项目启动成功！");
        System.out.println("========================================");

        System.out.println("📱 主要功能端点:");
        System.out.println("  首页:           " + baseUrl + "/");
        System.out.println("  简单对话:       POST " + baseUrl + "/api/chat/simple");
        System.out.println("  流式对话:       POST " + baseUrl + "/api/chat/stream/simple");
        System.out.println("  模板对话:       POST " + baseUrl + "/api/chat/template");
        System.out.println("  角色扮演:       POST " + baseUrl + "/api/chat/roleplay");

        System.out.println("\n📊 可观测性监控端点:");
        System.out.println("  健康检查:       GET  " + baseUrl + "/actuator/health");
        System.out.println("  指标数据:       GET  " + baseUrl + "/actuator/metrics");
        System.out.println("  Prometheus:     GET  " + baseUrl + "/actuator/prometheus");
        System.out.println("  自定义监控:     GET  " + baseUrl + "/api/monitoring/stats");

        System.out.println("\n🔧 可观测性使用指南:");
        System.out.println("  1. 查看AI指标统计:");
        System.out.println("     curl " + baseUrl + "/actuator/metrics?tag=name:ai.*");

        System.out.println("  2. 查看请求总数:");
        System.out.println("     curl " + baseUrl + "/actuator/metrics/ai.requests.total");

        System.out.println("  3. 查看响应时间:");
        System.out.println("     curl " + baseUrl + "/actuator/metrics/ai.response.time");

        System.out.println("  4. 查看Token使用:");
        System.out.println("     curl " + baseUrl + "/actuator/metrics/ai.tokens.total");

        System.out.println("  5. 获取Prometheus格式指标:");
        System.out.println("     curl " + baseUrl + "/actuator/prometheus | grep ai_");

        System.out.println("  6. 查看自定义统计:");
        System.out.println("     curl " + baseUrl + "/api/monitoring/stats");

        System.out.println("\n📈 可观测性指标说明:");
        System.out.println("  • ai.requests.total       - AI请求总数（按模型/操作/状态分类）");
        System.out.println("  • ai.response.time        - AI响应时间分布");
        System.out.println("  • ai.errors.total         - AI错误计数");
        System.out.println("  • ai.tokens.prompt       - 输入Token统计");
        System.out.println("  • ai.tokens.completion   - 输出Token统计");
        System.out.println("  • ai.tokens.total        - 总Token消耗");
        System.out.println("  • ai.model.usage          - 模型使用次数统计");

        System.out.println("\n🎯 测试示例:");
        System.out.println("  curl -X POST " + baseUrl + "/api/chat/simple \\");
        System.out.println("    -H \"Content-Type: application/json\" \\");
        System.out.println("    -d '{\"message\": \"你好\"}'");

        System.out.println("\n📚 更多信息请参考 README.md");
        System.out.println("========================================");
    }
}