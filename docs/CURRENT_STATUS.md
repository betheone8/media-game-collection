# 当前状态

- 最后更新时间：2026-08-11
- 当前分支：`main`
- 第一大部分：M0–M10 已完成、提交并同步
- 第二大部分：M11–M16 已完成并验证
- 当前开发单元：M16 今日策展厅 — `DONE`
- 任务状态：M16 已完成验证，进入用户授权的下一完整里程碑 M17

## 工作区与 Git

M15 基线为 `788087c feat: complete M15 annual memory corridor`。M16 代码、测试与文档由本里程碑提交统一保存并普通推送；准确提交 ID 和同步关系以 Git 命令复核。

本阶段没有切换分支、覆盖用户修改或提交 `target/`、日志、截图及本机专属配置。阶段交付后工作区应干净，`main` 与 `origin/main` 应指向同一提交。

## M16 完成范围

- 新增 `/discover` 今日策展：按当天日期和可选种子，从现有收藏稳定生成主推作品、继续体验、久别重逢、待评分与随机书架；“换一件看看”可得到另一组结果。
- 策展只读取既有状态、完成日期、评分和更新时间，不写数据库、不冒充 AI 推荐，也不请求外部服务；相同日期与种子的结果可复现。
- 页面采用“私人夜场策展”视觉，包含聚光主舞台、横向画廊、编辑部清单和错落书脊；首页、帮助页和 Spotlight 均提供入口。
- 完整适配日间/夜间、1024–320px、坏封面回退、减少动态效果、强制色彩和无 JavaScript；空收藏提供直接添加入口。
- 没有数据库结构、Flyway、依赖、环境变量或密钥变化。

## 最近验证

- `DiscoveryServiceTests`、`DiscoveryControllerTests` 及 Home/Help 入口定向测试 8 个通过。
- `.\mvnw.cmd test` 与 `.\mvnw.cmd package`：122 个测试，0 失败、0 错误，并生成可执行 JAR。
- 打包 JAR 显式连接独立测试库，临时创建 8 件四媒体样本；Edge/Chromium 验证种子稳定性与变化、四组策展、坏封面、空收藏、1024/390/320px、日夜主题和根级横向溢出，均通过且无非预期控制台错误。
- 减少动态效果与无 JavaScript 单独通过；临时条目全部清理，应用停止，8080 端口释放。

## 保留问题与外部验证

- KI-008（`WORKAROUND`）：当前本机 Java 访问 Open Library 超时；不影响本地策展。
- KI-006（`OPEN`）：体验记录数据库列仍为 `TINYTEXT`，产品限制为 UTF-8 255 字节；M16 不读取该字段。
- KI-005（`WORKAROUND`）：本机 MySQL 认证在部分命令中需要仅限回环地址的进程级 JDBC URL 覆盖；公共配置未放宽。
- Docker 文件和说明完整，但本机没有 Docker，因此镜像构建与 Compose 启动仍需外部环境验证。
- Mockito/Byte Buddy 的未来 JDK 动态代理警告为非阻塞 KI-001。

## 准确下一步

按用户本轮授权继续完整 M17“收藏星图”：复用现有条目、媒体类型和标签，构建可筛选、键盘可用且无 JavaScript 仍可阅读的关系视图；不新增数据库结构、依赖、凭据型服务或外部 AI。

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
