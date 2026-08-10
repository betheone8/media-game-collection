# 当前状态

- 最后更新时间：2026-08-10
- 当前分支：`main`
- 第一大部分功能提交：`85a0a44 feat: complete first release and M10 metadata enhancements`
- 当前 HEAD：本文件将随推送状态记录提交；以 `git rev-parse HEAD` 为准
- 远程 `origin/main`：最后成功核验仍为 `ff8bab5d5c8765e0447c24bd0896fbb1b4fa7aa4`
- 当前里程碑：M10 可选增强 — `DONE`
- 项目阶段：第一大部分（M0–M10、第一版及可选资料增强）实现与本地验证完成；第二大部分尚未定义、尚未开始

## 工作区与 Git

第一大部分功能已提交为 `85a0a44`。本文件和相关交接记录是推送失败后的状态修正，提交后工作区应干净。已提交批次包含：

1. Windows 一键启动入口：根目录 `start.cmd`、`scripts/start-mediashelf.ps1` 及说明。
2. 第一版收尾：重复导入副作用、体验记录长度提示、创作者搜索、卡片/紧凑列表及测试。
3. M10：Open Library 书籍资料、TVmaze 剧集资料、资料源入口、人工确认预填及测试。
4. 与实际状态同步的 README、使用说明、计划、日志、决策、问题、验证与交接文档。

2026-08-10 用户已明确授权同步本批次。本地提交成功，但 `git fetch`、`git ls-remote` 和第一次 `git push origin main` 均因无法连接 `github.com:443` 失败；没有认证失败或远程冲突证据。当前本地 `main` 领先 `origin/main`，远程尚未包含第一大部分收尾；不得强推或改写历史。

## 第一大部分完成范围

- M0–M9 第一版功能和工程化里程碑均为 `DONE`。
- 第一版完成性复核的四项缺口已关闭：重复导入不再创建孤立标签；体验记录超限有友好提示；关键词覆盖类型专属创作者；收藏库支持卡片/紧凑列表。
- M10 资料入口 `GET /metadata` 已完成。
- Open Library 书籍查询 `GET /metadata/books` 可预填标题、作者、ISBN 和封面；当前本机 Java 网络路径按 KI-008 在约 5 秒友好降级，Mock HTTP 测试覆盖成功映射。
- TVmaze 剧集查询 `GET /metadata/series` 已真实取得候选，可预填标题、首播日期、单集时长、封面以及 `SERIES/WISHLIST` 默认值。
- 所有外部结果都只预填新增表单，用户主动保存前不写数据库；外部失败不影响本地收藏。
- 电影资料源 TMDB、游戏资料源 RAWG/IGDB 和外部 AI 推荐均需 API Key、账号授权或令牌，按 M10 的既定安全边界标记为 `DEFERRED`，不属于未完成缺陷。

## 最近验证

- 定向元数据与表单测试：37 个测试，0 失败、0 错误。
- 第一次直接执行 `.\mvnw.cmd clean test` 因本机 KI-005 的 MySQL 认证差异失败：`Public Key Retrieval is not allowed`；这不是代码回归。
- 按 KI-005 仅在当前进程、仅对 `127.0.0.1` 测试库覆盖 JDBC URL 后，`.\mvnw.cmd clean test` 通过：104 个测试，0 失败、0 错误。
- 使用相同本机测试覆盖执行 `.\mvnw.cmd package` 通过：104 个测试全部通过并生成可执行 JAR。
- 打包应用连接独立测试库、端口 18084 的真实 HTTP 验收：`/metadata` 200；TVmaze `Dark` 实际候选显示；剧集预填页面标题、类型、日期、时长正确；Open Library 请求约 5.0 秒后友好降级。
- 验收没有提交表单、没有新增收藏；应用 PID 已停止，端口 18084 无监听。
- 数据库结构没有变化，Flyway 仍为 V1–V3，没有新增迁移；开发库个人数据未触碰。

## 保留问题与外部验证

- KI-008（`WORKAROUND`）：当前本机 Java 访问 Open Library 超时；不得关闭 TLS 校验或硬编码第三方 IP。此问题不影响 TVmaze 和本地核心功能。
- KI-006（`OPEN`）：体验记录数据库列仍为 `TINYTEXT`，当前产品限制为 UTF-8 255 字节；如第二大部分需要长篇记录，必须新增 V4+ 迁移。
- KI-005（`WORKAROUND`）：本机 MySQL 认证需要仅限回环地址的进程级 JDBC URL 覆盖；公共配置未放宽。
- Docker 文件和说明完整，但本机没有 Docker，因此镜像构建与 Compose 启动仍需外部环境验证。
- Mockito/Byte Buddy 的未来 JDK 动态代理警告为非阻塞 KI-001。

## 新对话的准确起点

1. 依次读取 `AGENTS.md`、`HANDOFF_GUIDE.md`、本文件、`PROJECT_PLAN.md`、`DEVELOPMENT_LOG.md`、`KNOWN_ISSUES.md`、`TECHNICAL_DECISIONS.md`、`VERIFICATION.md`。
2. 执行下方只读命令，确认当前 HEAD、工作区和远程差异；文档与事实冲突时以 Git、代码和测试为准。
3. 第二大部分开始前先执行 `git push origin main` 恢复同步；若 GitHub 仍不可达，保留本地提交并报告。出现远程冲突或认证失败时立即停止，不得自动合并、变基或强推。
4. 第一大部分不再继续堆叠功能。第二大部分必须由用户重新确认目标和优先级，再建立新的里程碑；不要默认继续接入需要密钥的电影、游戏或 AI 服务。

## 恢复与复核命令

```powershell
git status --short --branch
git log -8 --oneline --decorate
git remote -v
Get-Content -Raw -Encoding UTF8 AGENTS.md
Get-Content -Raw -Encoding UTF8 docs/HANDOFF_GUIDE.md
Get-Content -Raw -Encoding UTF8 docs/CURRENT_STATUS.md
$env:SPRING_DATASOURCE_URL='jdbc:mysql://127.0.0.1:3306/media_game_collection_test?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&characterEncoding=utf8'
.\mvnw.cmd clean test
.\mvnw.cmd package
```

上述 URL 只能用于已确认目标为本机 `127.0.0.1` 的测试库，不得写入公共配置、日志或用于远程数据库；不得输出 `MYSQL_PASSWORD` 的值。
