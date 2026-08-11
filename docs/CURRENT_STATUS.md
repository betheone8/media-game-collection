# 当前状态

- 最后更新时间：2026-08-11
- 当前分支：`main`
- 第一大部分：M0–M10 已完成、提交并同步
- 第二大部分：M11–M20 已完成并验证
- 当前开发单元：M20 作品对照室 — `DONE`
- 任务状态：M20 已完整验证，本文件所在里程碑提交负责本地保存；GitHub HTTPS 路由仍异常，远程同步待恢复

## 工作区与 Git

M20 的 27 个代码、测试与文档文件已经精确暂存并由本文件所在里程碑提交本地保存，`git diff --cached --check` 通过。此前 `.git/index.lock: Permission denied` 已在 2026-08-11 16:02 恢复；当前 `origin/main` 仍为 `f52649a feat: complete M19 lifetime archive chronicle`，因为 `github.com:443` 的 Git HTTPS 路由仍发生超时或连接重置。GitHub API 与 `ssh.github.com:443` 可达，但本机没有 GitHub SSH 公钥，因此没有擅自更换远端或认证方式。

本阶段没有切换分支、覆盖用户修改或暂存 `target/`、日志、截图及本机专属配置。本地提交完成后工作区应为干净状态，`main` 预计领先 `origin/main` 1 个提交；以提交后的 `git status` 与 SHA 复核为准。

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

先对本文件所在 M20 提交完成本地 SHA 与干净工作区复核；GitHub HTTPS 路由恢复后执行 `git push origin main` 并确认 `HEAD == origin/main`。远程同步闭合后，才可依据用户最新“继续执行”指令定义 M21；不得在 M20 尚未上传时继续扩大开发范围。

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
