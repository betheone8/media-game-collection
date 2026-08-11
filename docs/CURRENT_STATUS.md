# 当前状态

- 最后更新时间：2026-08-11
- 当前分支：`main`
- 第一大部分：M0–M10 已完成、提交并同步
- 第二大部分：M11–M15 已完成、验证并同步
- 当前开发单元：M15 年度时光回廊 — `DONE`
- 任务状态：完整 M15 保存并同步后暂停，等待用户下一条指令

## 工作区与 Git

M14 基线为 `ca2d355 feat: complete M14 day night archive theme`。M15 代码、测试与文档由本里程碑提交统一保存并普通推送；准确提交 ID 和同步关系必须以 `git rev-parse HEAD`、`git rev-parse origin/main` 与 `git status --short --branch` 复核。

本阶段没有切换分支、覆盖用户修改或提交 `target/`、日志、截图及本机专属配置。阶段交付后工作区应干净，`main` 与 `origin/main` 应指向同一提交。

## M15 完成范围

- 新增 `/review` 年度时光回廊，默认展示当前年份，并可在真实有数据年份间切换；首页主操作、帮助页地图与 Spotlight 均可直接进入。
- 年度统计复用既有数据：按 `createdAt` 计算入藏、按 `finishDate` 计算完成、按 `recordedAt` 计算体验记录；同时生成年度均分、四媒体类型分布、12 月完成节奏、评分优先的 8 件精选作品和最近 24 个合并时刻。
- 年度年份列表自动合并当前年份、所选年份、完成年份、入藏年份和记录年份；过大/过小年份在服务层收敛到安全范围，空年份提供直接可操作的引导。
- 页面采用“年度档案电影片头”视觉：深墨蓝年度舞台、轨道年章、叠层指标、月度光柱、类型星图、横向作品胶卷和纵向时刻线；完整适配日间/夜间、1440–320px、封面坏图回退、减少动态效果、强制色彩与无 JavaScript。
- 没有新增数据库表、Flyway 迁移、Maven/前端依赖、环境变量、外部服务或密钥；年度回顾为只读聚合，不修改用户收藏。

## 最近验证

- 新增 `AnnualReviewServiceTests` 与 `AnnualReviewControllerTests`，并扩展 Home/Help 契约；定向 8 个测试通过。
- `.\mvnw.cmd test`：118 个测试，0 失败、0 错误；Spring Boot 上下文、Spring Data 年份查询和 MySQL/Flyway V1–V3 全部通过。
- `.\mvnw.cmd package`：118 个测试全部通过并生成可执行 JAR。
- 打包 JAR 连接独立 `media_game_collection_test`，临时创建 4 个媒体类型和 2 条体验记录；Edge/Chromium 覆盖 1440×1000、1024×768、390×844、320×640，年度指标、月度节奏、四类型星图、坏封面回退、精选作品、合并时间线、首页/Spotlight 入口、空年份、日夜主题与横向溢出均通过。
- 单独复核减少动态效果与无 JavaScript；桌面日间和 320px 夜间长截图目视确认层级、可读性与横向作品胶卷正常。临时条目全部删除，验收应用停止，8080 端口释放。

## 保留问题与外部验证

- KI-008（`WORKAROUND`）：当前本机 Java 访问 Open Library 超时；不影响本地收藏与 M15。
- KI-006（`OPEN`）：体验记录数据库列仍为 `TINYTEXT`，产品限制为 UTF-8 255 字节；M15 只读取现有内容。
- KI-005（`WORKAROUND`）：本机 MySQL 认证在部分命令中需要仅限回环地址的进程级 JDBC URL 覆盖；公共配置未放宽。
- Docker 文件和说明完整，但本机没有 Docker，因此镜像构建与 Compose 启动仍需外部环境验证。
- Mockito/Byte Buddy 的未来 JDK 动态代理警告为非阻塞 KI-001。

## 准确下一步

不自动开始 M16。用户已明确以完整 M13、M14、M15 等里程碑作为保存、上传和暂停单位，不使用字母子阶段作为等待点。收到下一条指令后先只读复核 Git 与文档，再将目标收敛为一个完整里程碑；不得自动扩展数据库、凭据型资料服务或外部 AI。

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
