# 当前状态

- 最后更新时间：2026-08-11
- 当前分支：`main`
- 第一大部分：M0–M10 已完成、提交并同步
- 第二大部分：M11–M20 已完成并验证
- 当前开发单元：M20 作品对照室 — `DONE`
- 任务状态：M20 已完整验证、提交并同步；当前阶段交付闭合

## 工作区与 Git

M20 的 27 个代码、测试与文档文件已由 `004e033 feat: complete M20 collection comparison room` 保存，并从 `f52649a` 普通快进推送到 `origin/main`。此前 `.git/index.lock: Permission denied` 与 GitHub HTTPS 路由超时/重置均已在有限重试中恢复，没有更换远端、强推或改写历史。

本阶段没有切换分支、覆盖用户修改或提交 `target/`、日志、截图及本机专属配置。本同步状态修正文档提交推送后，`main` 与 `origin/main` 应一致且工作区干净；以最终 Git 复核为准。

## M20 完成范围

- 新增 `/compare` 作品对照室：以两个可选 ID 请求时读取既有条目，不创建对照实体、快照或新的业务数据。
- 公共对照统一呈现媒体类型、状态、评分、平台和日期，标记相同/不同；书籍、影视、游戏分别保留自然的专属字段，不强行使用同一套空字段。
- 标签分为共同、左侧独有和右侧独有三组；重复选择进入明确引导，空库、单件和仅预选一侧都有可操作状态。详情页可预选当前作品。
- JavaScript 只增加一键交换并立即重提交流程；无脚本时两个原生选择框和 GET 提交完整可用。首页、详情、帮助和 Spotlight 均有入口。
- 视觉采用“平行典藏柜”：双封面展台、中央对照轴、公共刻度账册、标签共鸣室和双份专属档案。没有数据库结构、Flyway、依赖、环境变量、外部服务或密钥变化。

## 最近验证

- `ComparisonServiceTests`、`ComparisonControllerTests` 及 CollectionItem/Home/Help 回归定向测试共 38 个通过。
- `.\mvnw.cmd test` 与 `.\mvnw.cmd package`：140 个测试，0 失败、0 错误，并生成可执行 JAR；共享 JavaScript 使用工作区 Node 完成语法检查。
- 打包 JAR 显式连接独立测试库，临时创建书籍/游戏各一件及 3 个标签；公共刻度、书籍/游戏专属档案、共同/独有标签、详情预选、交换、重复选择和坏图全部通过。
- 1440/1024/390/320px、日夜主题、减少动态效果、无 JavaScript、逐项 reveal、控制台和根级横向溢出单独通过；临时条目和标签全部清理，应用停止，8080 端口释放。

## 保留问题与外部验证

- KI-008（`WORKAROUND`）：当前本机 Java 访问 Open Library 超时；不影响作品对照室。
- KI-006（`OPEN`）：体验记录数据库列仍为 `TINYTEXT`；M20 不读取或修改体验记录。
- KI-005（`WORKAROUND`）：本机 MySQL 认证在部分命令中需要仅限回环地址的进程级 JDBC URL 覆盖；公共配置未放宽。
- Docker 文件和说明完整，但本机没有 Docker，因此镜像构建与 Compose 启动仍需外部环境验证。
- Mockito/Byte Buddy 的未来 JDK 动态代理警告为非阻塞 KI-001。

## 准确下一步

先完成本同步状态文档提交的 SHA、远程引用与干净工作区复核。M20 已闭合；后续若继续开发，先依据新的明确范围定义 M21 的单一产品目标、验收矩阵和文档边界，不重复实现 M11–M20。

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
