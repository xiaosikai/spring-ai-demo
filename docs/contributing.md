# 贡献指南

感谢关注这个 Spring AI 学习项目！欢迎通过 Issue 和 Pull Request 参与改进。

## 开发准备

1. Java 17+
2. Maven 3.6+
3. 设置 `OPENAI_API_KEY` 环境变量用于本地运行

## 贡献流程

1. Fork 仓库并创建独立分支。
2. 保持改动聚焦，避免混合无关重构。
3. 为行为变化补充或调整测试。
4. 运行 `mvn test` 并确认全部通过。
5. 提交语义清晰的 Commit，并发起 Pull Request。

## 约定

- Java 使用四空格缩进，遵循现有包结构和构造器注入风格。
- 不提交 API Key、`.env`、本地配置或用户数据。
- 文档默认使用简体中文，命令、路径和代码保持原文。

## 发布到 GitHub

1. 在 GitHub 创建空仓库，不要勾选自动生成 README、`.gitignore` 或 License。
2. 确认 `git status` 中没有密钥、`.env`、本地 IDE 配置或构建产物。
3. 提交并推送代码：

```bash
git remote add origin git@github.com:<your-username>/<your-repo>.git
git push -u origin main
```

4. 在 GitHub 仓库 `Settings -> General -> Features` 中启用 Issues、Pull Requests 和 Security Advisories。
5. 使用 GitHub Actions 的 `CI` 工作流作为 Pull Request 必选检查。
