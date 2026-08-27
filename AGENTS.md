# AGENTS.md — AI Agent 项目操作手册

本文件为 AI Agent（Codex / Claude Code / Cursor 等）提供本项目的操作边界、必读文档和协作规范。目标：让 Agent 行为可控、可复现、可审计。

## 1. 项目定位与边界

本项目是基于 **Java 17 + Spring Boot 4.1.1 + Spring AI 2.0** 的学习型示例服务，通过「一个能力一个端点」的方式演示 Spring AI 常用功能。

**允许的操作**

- 阅读、修改、扩展 `src/` 下的生产代码与测试代码。
- 维护 `docs/` 中的项目说明、编码规范、接口与功能文档。
- 调整 `application.yml` 中的模型与服务配置（禁止写入真实密钥）。
- 运行 `mvn test`、`mvn clean package` 等本地构建验证命令。

**禁止的操作**

- 提交或写入任何 API Key、`.env`、本地配置和用户数据。
- 未经用户确认执行破坏性操作（如删除文件、重置 Git 历史、强制推送）。
- 引入与当前功能无关的大型框架或过度抽象。
- 绕过测试直接声称改动已完成。

## 2. 每次任务前必读

按任务类型选择对应文档，控制上下文长度，避免一次性读取全部代码：

| 任务类型 | 必读文档 |
|---|---|
| 所有任务 | `docs/architecture.md`、`docs/coding-standards.md` |
| 新增/修改接口 | `docs/api-guide.md`、对应 Controller/Service |
| 新增/修改 AI 能力 | `docs/features.md`、`AdvancedAiService` |
| 调整配置 | `application.yml`、`docs/architecture.md` |
| 参与贡献 | `docs/contributing.md`、`docs/security.md` |

## 3. 目录结构与职责

```text
├── AGENTS.md                  # Agent 操作手册（本文件）
├── README.md                  # 项目入口与快速开始
├── docs/
│   ├── architecture.md        # 项目架构与模块关系（vibecoding 基准文档）
│   ├── coding-standards.md    # 编码规范与依赖约定（vibecoding 基准文档）
│   ├── api-guide.md           # 全部 REST 接口调用指南
│   ├── features.md            # Spring AI 功能学习手册
│   ├── contributing.md        # 贡献流程
│   └── security.md            # 安全策略
├── src/main/java/com/example/springai/
│   ├── config/                # ChatClient、ChatMemory、指标装配
│   ├── controller/            # REST 端点，只做协议转换
│   ├── service/               # 业务逻辑与 Spring AI 模型调用
│   └── tools/                 # @Tool 本地工具示例
├── src/main/resources/
│   ├── application.yml        # 模型与服务配置（密钥走环境变量）
│   └── static/index.html      # Web 演示与功能实验台
└── src/test/java/             # 本地化测试，不消耗真实 API
```

## 4. 构建与验证命令

```bash
export OPENAI_API_KEY=sk-your-key        # 仅本地运行需要
mvn test                                 # 运行测试
mvn clean package                        # 构建可执行 JAR
mvn spring-boot:run                      # 启动开发服务（默认 8080）
```

要求：

- 涉及行为的改动必须运行 `mvn test`，全部通过后才算完成。
- 涉及 HTTP 协议的测试使用本地 Mock 服务，不得消耗真实 API 费用。
- 无法运行测试时，必须明确说明原因和风险，不得虚构测试结果。

## 5. 编码规范摘要

完整规范见 `docs/coding-standards.md`，要点如下：

- Java 17，四空格缩进，无独立 formatter，以现有风格为准。
- 类名 `PascalCase`，方法/字段 `camelCase`，常量 `SCREAMING_SNAKE_CASE`。
- Controller 只做参数校验与协议转换，业务逻辑和模型调用放在 Service。
- 优先构造器注入，保持与相邻代码一致的 Spring 注解用法。
- 新增行为必须补充聚焦测试，测试类以 `Test` 结尾并放在对应包下。
- 单个文件避免过大；职责膨胀时优先拆分模块，而不是继续打补丁。

## 6. 文档规范（vibecoding）

本项目按 vibecoding「面向文档编程」原则维护两类基准文档：

1. **项目说明文档**：`docs/architecture.md`，描述背景、架构分层、模块关系与数据流。
2. **编码规范文档**：`docs/coding-standards.md`，描述代码风格、依赖关系、测试与安全约束。

文档更新要求：

- 所有文档默认使用简体中文；命令、路径、代码标识符保留原文。
- 接口或架构变更时，同步更新对应文档，保持文档与代码一致。
- 文档修改需说明「为什么」，不只是罗列「是什么」。
- 避免在多个文档重复维护同一信息；入口统一放 `README.md`，详情放 `docs/`。

## 7. 安全红线

- API Key 只能通过 `${OPENAI_API_KEY}` 环境变量注入，服务商地址通过 `SPRING_AI_OPENAI_BASE_URL` 覆盖。
- 禁止提交 `.env`、`*.local.yml`、真实密钥、用户数据或企业文档。
- Tool Calling 只暴露最小权限的确定性方法，禁止暴露文件写入、数据库凭据等敏感能力。
- 当前内存记忆与内存 RAG 仅用于教学，不得宣称适用于生产。

## 8. 交付标准

一次合格的改动应同时满足：

1. 需求理解正确，改动范围聚焦，未夹带无关重构。
2. 代码遵循本文件与 `docs/coding-standards.md`。
3. 相关测试已补充并通过 `mvn test`。
4. 相关文档已同步更新。
5. 最终汇报包含：变更文件、验证结果、遗留风险和下一步建议。
