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
        System.out.println(startupGuide(baseUrl));
    }

    static String startupGuide(String baseUrl) {
        return """
            ========================================
            🚀 Spring AI 2.0 示例项目启动成功！
            ========================================
            📚 功能与验证方式（请把 file/image/audio 换成本地文件）

            1. 功能首页
               端点: GET %s/
               验证: open %s/ ，简单对话框支持粘贴图片、上传图片并发起图片问答

            2. 简单对话
               端点: POST /api/chat/simple
               验证: curl -X POST %s/api/chat/simple \\
                 -H 'Content-Type: application/json' \\
                 -d '{"message":"你好"}'

            3. 流式对话
               端点: GET /api/chat/stream/simple
               验证: curl -N '%s/api/chat/stream/simple?message=你好&enableThinking=true'

            4. 多轮记忆
               端点: POST /api/ai/memory
               验证: curl -X POST %s/api/ai/memory \\
                 -H 'Content-Type: application/json' \\
                 -d '{"conversationId":"startup-demo","message":"我叫小明"}'
               历史: curl %s/api/ai/memory/startup-demo

            5. 结构化输出
               端点: POST /api/ai/structured
               验证: curl -X POST %s/api/ai/structured \\
                 -H 'Content-Type: application/json' \\
                 -d '{"topic":"Spring AI","days":3}'

            6. Tool Calling
               端点: POST /api/ai/tool
               验证: curl -X POST %s/api/ai/tool \\
                 -H 'Content-Type: application/json' \\
                 -d '{"question":"今天几号？"}'

            7. Embedding
               端点: POST /api/ai/embedding
               验证: curl -X POST %s/api/ai/embedding \\
                 -H 'Content-Type: application/json' \\
                 -d '{"inputs":["Spring AI","向量检索"]}'

            8. RAG
               端点: POST /api/ai/rag
               验证: curl -X POST %s/api/ai/rag \\
                 -H 'Content-Type: application/json' \\
                 -d '{"documents":["Spring AI 提供 ChatClient 抽象。"],"question":"ChatClient 是什么？","topK":1}'

            9. 图片理解
               端点: POST /api/ai/vision
               验证: curl -X POST %s/api/ai/vision \\
                 -F 'file=@image.png' \\
                 -F 'question=描述这张图片'

            10. 文件解析与摘要
                端点: POST /api/ai/document
                验证: curl -X POST %s/api/ai/document \\
                  -F 'file=@document.pdf' \\
                  -F 'summarize=true' \\
                  -F 'question=总结关键内容'

            11. 图像生成
                端点: POST /api/ai/image
                验证: curl -X POST %s/api/ai/image \\
                  -H 'Content-Type: application/json' \\
                  -d '{"prompt":"一只学习 Spring AI 的猫"}'

            12. 文本转语音
                端点: POST /api/ai/speech
                验证: curl -X POST %s/api/ai/speech \\
                  -H 'Content-Type: application/json' \\
                  -d '{"text":"你好，Spring AI"}' \\
                  --output speech.mp3

            13. 语音转文字
                端点: POST /api/ai/transcription
                验证: curl -X POST %s/api/ai/transcription \\
                  -F 'file=@speech.mp3'

            14. 内容审查
                端点: POST /api/ai/moderation
                验证: curl -X POST %s/api/ai/moderation \\
                  -H 'Content-Type: application/json' \\
                  -d '{"input":"安全测试文本"}'

            15. 功能目录
                端点: GET /api/ai/features
                验证: curl %s/api/ai/features

            16. 可观测性
                指标: curl %s/api/monitoring/stats
                健康: curl %s/actuator/health
                Prometheus: curl %s/actuator/prometheus

            ⚠️ 图片理解、文件摘要、生成类能力会消耗模型额度；请先设置 OPENAI_API_KEY。
            📖 完整说明: README.md、docs/features.md
            ========================================""".formatted(
            baseUrl, baseUrl,
            baseUrl,
            baseUrl,
            baseUrl, baseUrl,
            baseUrl,
            baseUrl,
            baseUrl,
            baseUrl,
            baseUrl,
            baseUrl,
            baseUrl,
            baseUrl,
            baseUrl,
            baseUrl,
            baseUrl,
            baseUrl,
            baseUrl,
            baseUrl,
            baseUrl
        );
    }
}
