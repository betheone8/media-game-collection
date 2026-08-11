# 当前状态

- 最后更新时间：2026-08-11
- 当前分支：`main`
- 第一大部分：M0–M10 已完成、提交并同步
- 第二大部分：M11–M19 已完成并验证
- 当前开发单元：M19 典藏年轮 — `DONE`
- 任务状态：M19 完整保存并同步后按用户授权直接进入 M20

## 工作区与 Git

M18 基线为 `e5bb6ce feat: complete M18 thematic exhibition halls`，已普通推送。M19 代码、测试与文档由本里程碑提交统一保存并普通推送；准确提交 ID 和同步关系以 Git 命令复核。

本阶段没有切换分支、覆盖用户修改或提交 `target/`、日志、截图及本机专属配置。阶段交付后工作区应干净，`main` 与 `origin/main` 应指向同一提交。

## M19 完成范围

- 新增 `/chronicle` 典藏年轮：合并全部作品入藏时间、完成日期和体验记录时间，形成跨年份的只读生涯档案。
- 年份摘要覆盖完整历史并保留入藏/完成/记录精确计数、相对强度和代表作品；每个年份可直接进入 `/review?year=` 单年回顾。
- 生涯摘要展示作品、完成、记录和总事件数；四媒体构成按作品去重统计。页面时间线有界渲染最近 96 个事件，更早事件仍计入年份并可从年度回顾进入。
- JavaScript 渐进增强提供入藏/完成/记录筛选、实时数量和 Escape 复位；无脚本仍展示全部服务端事件。首页、年度回顾、帮助和 Spotlight 均有入口。
- 视觉采用“私人编年史”：同心年轮、生涯刻度、年份封面册、四媒体轨道和纵向事件脊线。没有数据库结构、Flyway、依赖、环境变量、外部服务或密钥变化。

## 最近验证

- `ChronicleServiceTests`、`ChronicleControllerTests` 及 AnnualReview/Home/Help 回归定向测试共 11 个通过。
- `.\mvnw.cmd test` 与 `.\mvnw.cmd package`：135 个测试，0 失败、0 错误，并生成可执行 JAR；共享 JavaScript 使用工作区 Node 完成语法检查。
- 打包 JAR 显式连接独立测试库，临时创建 8 件四媒体样本和 2 条体验记录，形成 4 个年份、18 个事件；年份计数、四媒体构成、三类筛选 8/8/2、Escape、年度跳转和坏图全部通过。
- 1024/390/320px、日夜主题、减少动态效果、无 JavaScript、控制台和根级横向溢出单独通过；临时条目和记录全部清理，应用停止，8080 端口释放。

## 保留问题与外部验证

- KI-008（`WORKAROUND`）：当前本机 Java 访问 Open Library 超时；不影响典藏年轮。
- KI-006（`OPEN`）：体验记录数据库列仍为 `TINYTEXT`；M19 只读现有短记录，不改变列结构。
- KI-005（`WORKAROUND`）：本机 MySQL 认证在部分命令中需要仅限回环地址的进程级 JDBC URL 覆盖；公共配置未放宽。
- Docker 文件和说明完整，但本机没有 Docker，因此镜像构建与 Compose 启动仍需外部环境验证。
- Mockito/Byte Buddy 的未来 JDK 动态代理警告为非阻塞 KI-001。

## 准确下一步

按用户授权，在 M19 提交和普通推送、工作区/端口复核后直接进入完整 M20“作品对照室”。恢复时先复核 Git、文档、135 项测试基线和独立测试库状态；不要重复实现 M16–M19，也不要自行扩展数据库、凭据型服务或外部 AI。

## 恢复与复核命令

```powershell
git status --short --branch
git log -8 --oneline --decorate
git rev-parse HEAD
git rev-parse origin/main
Get-Content -Raw -Encoding UTF8 docs/CURRENT_STATUS.md
$env:SPRING_DATASOURCE_URL='jdbc:mysql://127.0.0.1:3306/media_game_collection_test?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&characterEncoding=utf8'
.\mvnw.cmd test
.\mvnw.cmd package
```

上述 URL 只能用于已确认目标为本机 `127.0.0.1` 的测试库，不得写入公共配置或用于远程数据库；不得输出 `MYSQL_PASSWORD` 的值。
